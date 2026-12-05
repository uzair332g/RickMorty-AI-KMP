package io.github.uzair332g.rickmorty.server

class ProxyConfig(
    val geminiKey: String?,
    val groqKey: String?,
    val port: Int = DEFAULT_PORT,
    val callsPerClientPerDay: Int = DEFAULT_CALLS_PER_CLIENT_PER_DAY,
    val callsPerDay: Int = DEFAULT_CALLS_PER_DAY,
) {
    companion object {
        private const val DEFAULT_PORT = 8080
        private const val DEFAULT_CALLS_PER_CLIENT_PER_DAY = 60
        private const val DEFAULT_CALLS_PER_DAY = 600

        // Keys are trimmed because a secret pasted in a terminal often ends with a line break.
        fun from(env: Map<String, String>): ProxyConfig {
            fun text(name: String) = env[name]?.trim()?.takeIf { it.isNotEmpty() }
            fun number(name: String, default: Int) = text(name)?.toInt() ?: default
            return ProxyConfig(
                geminiKey = text("GEMINI_API_KEY"),
                groqKey = text("GROQ_API_KEY"),
                port = number("PORT", DEFAULT_PORT),
                callsPerClientPerDay = number("CALLS_PER_CLIENT_PER_DAY", DEFAULT_CALLS_PER_CLIENT_PER_DAY),
                callsPerDay = number("CALLS_PER_DAY", DEFAULT_CALLS_PER_DAY),
            )
        }
    }
}
