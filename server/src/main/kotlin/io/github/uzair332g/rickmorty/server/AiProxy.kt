package io.github.uzair332g.rickmorty.server

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsBytes
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.ByteArrayContent
import io.ktor.http.isSuccess
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.log
import io.ktor.server.plugins.origin
import io.ktor.server.request.receiveChannel
import io.ktor.server.response.respondBytes
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.utils.io.readRemaining
import kotlinx.io.IOException
import kotlinx.io.readByteArray
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

// Must match the models in the app's AiModule. Anything else is refused, so the keys can't be used for other models.
internal const val GEMINI_MODEL = "gemini-3.5-flash-lite"
internal val GROQ_MODELS = setOf("openai/gpt-oss-120b", "openai/gpt-oss-20b")

private const val GEMINI_CALL = "$GEMINI_MODEL:generateContent"
private const val GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_CALL"
private const val GROQ_URL = "https://api.groq.com/openai/v1/chat/completions"

private const val MAX_BODY_BYTES = 256 * 1024

// Caps what one call can cost. The app's answers are short; gpt-oss counts its reasoning in this too.
internal const val MAX_OUTPUT_TOKENS = 4096

// Shorter than the app's 30 s socket timeout, so the app gets a clear 504 and can switch provider.
private const val PROVIDER_TIMEOUT_MILLIS = 25_000L

private class Provider(val name: String, val url: String, val keyHeader: String, val keyValue: String?)

/**
 * Forwards the app's AI calls and adds the API key, so no key ships in the app.
 * A provider without a key is turned off. The live server only has a Groq key.
 */
fun Application.aiProxy(
    config: ProxyConfig,
    client: HttpClient,
    limits: UsageLimits = UsageLimits(config.callsPerClientPerDay, config.callsPerDay, config.callsPerClientPerMinute),
) {
    val http = client.config {
        install(HttpTimeout) { requestTimeoutMillis = PROVIDER_TIMEOUT_MILLIS }
        followRedirects = false
    }
    val gemini = Provider("Gemini", GEMINI_URL, "x-goog-api-key", config.geminiKey)
    val groq = Provider("Groq", GROQ_URL, HttpHeaders.Authorization, config.groqKey?.let { "Bearer $it" })

    routing {
        get("/health") { call.respondText("ok") }

        post("/gemini/v1beta/models/{call}") {
            if (call.parameters["call"] != GEMINI_CALL) return@post call.fail(HttpStatusCode.NotFound)
            val body = call.bodyWithinLimit() ?: return@post call.fail(HttpStatusCode.PayloadTooLarge)
            val limited = limitedGeminiBody(body) ?: return@post call.fail(HttpStatusCode.BadRequest)
            forward(call, http, gemini, limits, limited)
        }

        post("/groq/v1/chat/completions") {
            val body = call.bodyWithinLimit() ?: return@post call.fail(HttpStatusCode.PayloadTooLarge)
            val limited = limitedGroqBody(body) ?: return@post call.fail(HttpStatusCode.BadRequest)
            forward(call, http, groq, limits, limited)
        }
    }
}

private suspend fun Application.forward(
    call: ApplicationCall,
    http: HttpClient,
    provider: Provider,
    limits: UsageLimits,
    body: ByteArray,
) {
    val key = provider.keyValue ?: return call.fail(HttpStatusCode.ServiceUnavailable)
    val forwardedFor = call.request.headers.getAll(HttpHeaders.XForwardedFor)?.joinToString(",")
    val client = clientId(forwardedFor, call.request.origin.remoteAddress)
    if (!limits.tryAcquire(client)) return call.fail(HttpStatusCode.TooManyRequests)

    try {
        val response = http.post(provider.url) {
            header(provider.keyHeader, key)
            setBody(ByteArrayContent(body, ContentType.Application.Json))
        }
        if (response.status.isSuccess()) {
            call.respondBytes(response.bodyAsBytes(), ContentType.Application.Json)
            return
        }
        // Only the status and safe enum-like error code/type are logged: provider error texts can contain the key.
        val providerBody = response.bodyAsBytes().decodeToString()
        val errorCode = safeErrorCode(providerBody)
        val detail = errorCode?.let { " (code=$it)" }.orEmpty()
        log.warn("${provider.name} answered ${response.status.value}$detail")
        call.fail(statusForApp(response.status, providerBody, errorCode))
    } catch (_: HttpRequestTimeoutException) {
        log.warn("${provider.name} timed out")
        call.fail(HttpStatusCode.GatewayTimeout)
    } catch (e: IOException) {
        log.warn("${provider.name} could not be reached: ${e::class.simpleName}")
        call.fail(HttpStatusCode.BadGateway)
    }
}

private val SAFE_ERROR_CODE = Regex("""^[a-zA-Z0-9_.-]{1,64}$""")

// Reads only short enum-like error.code/error.type fields so logs stay useful without ever logging error.message.
private fun safeErrorCode(body: String): String? {
    val error = jsonObjectIn(body)?.get("error") as? JsonObject ?: return null
    val raw = error["code"].textOrNull() ?: error["type"].textOrNull() ?: return null
    return raw.takeIf { SAFE_ERROR_CODE.matches(it) }
}

// A rejected key or provider tool-call hiccup is not the user's fault, so map it to 502 for fallback.
private fun statusForApp(status: HttpStatusCode, body: String, errorCode: String?): HttpStatusCode {
    val keyRejected = status == HttpStatusCode.Unauthorized || status == HttpStatusCode.Forbidden ||
        (status == HttpStatusCode.BadRequest && "API_KEY_INVALID" in body)
    val toolUseFailed = status == HttpStatusCode.BadRequest && errorCode == "tool_use_failed"
    val isError = status.value >= HttpStatusCode.BadRequest.value
    return if (keyRejected || toolUseFailed || !isError) {
        HttpStatusCode.BadGateway
    } else {
        HttpStatusCode.fromValue(status.value)
    }
}

private suspend fun ApplicationCall.bodyWithinLimit(): ByteArray? =
    receiveChannel().readRemaining(MAX_BODY_BYTES + 1L).readByteArray().takeIf { it.size <= MAX_BODY_BYTES }

// The proxy only serves this app, so a call must look like the app's: an allowed model, one answer
// (n = 1) and at most MAX_OUTPUT_TOKENS. Anything else is refused (null) before it costs anything.
internal fun limitedGroqBody(body: ByteArray): ByteArray? {
    val json = jsonObjectIn(body) ?: return null
    if (json["model"].textOrNull() !in GROQ_MODELS || !isOneOrAbsent(json["n"])) return null
    val requested = listOf("max_completion_tokens", "max_tokens").mapNotNull { json[it].intOrNull() }.minOrNull()
    val limited = JsonObject(
        json - "max_tokens" + ("max_completion_tokens" to JsonPrimitive(outputTokens(requested))),
    )
    return limited.toString().encodeToByteArray()
}

internal fun limitedGeminiBody(body: ByteArray): ByteArray? {
    val json = jsonObjectIn(body)
    val config = json?.get("generationConfig") ?: JsonObject(emptyMap())
    if (json == null || config !is JsonObject || !isOneOrAbsent(config["candidateCount"])) return null
    val limitedConfig =
        config + ("maxOutputTokens" to JsonPrimitive(outputTokens(config["maxOutputTokens"].intOrNull())))
    return JsonObject(json + ("generationConfig" to JsonObject(limitedConfig))).toString().encodeToByteArray()
}

private fun outputTokens(requested: Int?) = requested?.coerceAtMost(MAX_OUTPUT_TOKENS) ?: MAX_OUTPUT_TOKENS

private fun jsonObjectIn(body: ByteArray): JsonObject? = jsonObjectIn(body.decodeToString())

private fun jsonObjectIn(body: String): JsonObject? =
    runCatching { Json.parseToJsonElement(body) as? JsonObject }.getOrNull()

private fun JsonElement?.textOrNull(): String? = (this as? JsonPrimitive)?.takeIf { it.isString }?.content

private fun JsonElement?.intOrNull(): Int? = (this as? JsonPrimitive)?.takeIf { !it.isString }?.content?.toIntOrNull()

private fun isOneOrAbsent(element: JsonElement?) = element == null || element is JsonNull || element.intOrNull() == 1

private suspend fun ApplicationCall.fail(status: HttpStatusCode) = respondText(
    """{"error":{"code":${status.value},"message":"${status.description}"}}""",
    ContentType.Application.Json,
    status,
)
