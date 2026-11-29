package io.github.uzair332g.rickmorty.server

class ProxyConfig(
    val geminiKey: String?,
    val groqKey: String?,
    val port: Int = 8080,
    val callsPerClientPerDay: Int = 60,
    val callsPerDay: Int = 600
) {
    companion object {
        // Keys are trimmed because a secret pasted in a terminal often ends with a line break.
        fun from(env: Map<String, String>): ProxyConfig {
            fun text(name: String) = env[name]?.trim()?.takeIf { it.isNotEmpty() }
            fun number(name: String, default: Int) = text(name)?.toInt() ?: default
            return ProxyConfig(
                geminiKey = text("GEMINI_API_KEY"),
                groqKey = text("GROQ_API_KEY"),
                port = number("PORT", 8080),
                callsPerClientPerDay = number("CALLS_PER_CLIENT_PER_DAY", 60),
                callsPerDay = number("CALLS_PER_DAY", 600)
            )
        }
    }
}
