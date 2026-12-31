package io.github.uzair332g.rickmorty.server

class ProxyConfig(
    val geminiKey: String?,
    val groqKey: String?,
    val port: Int = DEFAULT_PORT,
    val callsPerClientPerDay: Int = DEFAULT_CALLS_PER_CLIENT_PER_DAY,
    val callsPerDay: Int = DEFAULT_CALLS_PER_DAY,
    val callsPerClientPerMinute: Int = DEFAULT_CALLS_PER_CLIENT_PER_MINUTE,
) {
    companion object {
        private const val DEFAULT_PORT = 8080
        private const val DEFAULT_CALLS_PER_CLIENT_PER_DAY = 60
        private const val DEFAULT_CALLS_PER_DAY = 600

        // One question can take several model calls (tool steps, fallback models).
        private const val DEFAULT_CALLS_PER_CLIENT_PER_MINUTE = 20

        // Keys are trimmed because a secret pasted in a terminal often ends with a line break.
        fun from(env: Map<String, String>): ProxyConfig {
            fun text(name: String) = env[name]?.trim()?.takeIf { it.isNotEmpty() }
            fun number(name: String, default: Int): Int {
                val value = text(name) ?: return default
                return requireNotNull(value.toIntOrNull()?.takeIf { it > 0 }) {
                    "$name must be a positive whole number, but is \"$value\""
                }
            }
            return ProxyConfig(
                geminiKey = text("GEMINI_API_KEY"),
                groqKey = text("GROQ_API_KEY"),
                port = number("PORT", DEFAULT_PORT),
                callsPerClientPerDay = number("CALLS_PER_CLIENT_PER_DAY", DEFAULT_CALLS_PER_CLIENT_PER_DAY),
                callsPerDay = number("CALLS_PER_DAY", DEFAULT_CALLS_PER_DAY),
                callsPerClientPerMinute = number("CALLS_PER_CLIENT_PER_MINUTE", DEFAULT_CALLS_PER_CLIENT_PER_MINUTE),
            )
        }
    }
}
