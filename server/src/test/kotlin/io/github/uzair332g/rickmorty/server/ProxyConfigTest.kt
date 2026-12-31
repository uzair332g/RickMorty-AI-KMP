package io.github.uzair332g.rickmorty.server

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ProxyConfigTest {

    @Test
    fun namesTheVariableWhenANumberIsInvalid() {
        val error = assertFailsWith<IllegalArgumentException> {
            ProxyConfig.from(mapOf("CALLS_PER_DAY" to "lots"))
        }
        assertTrue("CALLS_PER_DAY" in error.message.orEmpty(), error.message)
        assertFailsWith<IllegalArgumentException> { ProxyConfig.from(mapOf("PORT" to "0")) }
    }

    @Test
    fun readsNumbersAndTrimsKeys() {
        val config = ProxyConfig.from(mapOf("GROQ_API_KEY" to "key\n", "CALLS_PER_CLIENT_PER_MINUTE" to " 5 "))
        assertEquals("key", config.groqKey)
        assertEquals(5, config.callsPerClientPerMinute)
    }
}
