package io.github.uzair332g.rickmorty.server

import java.time.Duration
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class UsageLimitsTest {

    @Test
    fun limitsEachClientAndTheTotalAndResetsTheNextDay() {
        var now = Instant.parse("2026-01-01T10:00:00Z")
        val limits = UsageLimits(perClient = 2, total = 3, now = { now })

        assertTrue(limits.tryAcquire("a"))
        assertTrue(limits.tryAcquire("a"))
        assertFalse(limits.tryAcquire("a"), "client limit")
        assertTrue(limits.tryAcquire("b"), "a refused call must not count towards the total")
        assertFalse(limits.tryAcquire("c"), "total limit")

        now = now.plus(Duration.ofDays(1))
        assertTrue(limits.tryAcquire("a"))
    }

    @Test
    fun limitsBurstsPerClientWithinAMinute() {
        var now = Instant.parse("2026-01-01T10:00:00Z")
        val limits = UsageLimits(perClient = 10, total = 10, perClientPerMinute = 2, now = { now })

        assertTrue(limits.tryAcquire("a"))
        assertTrue(limits.tryAcquire("a"))
        assertFalse(limits.tryAcquire("a"), "burst limit")
        assertTrue(limits.tryAcquire("b"), "other clients are not slowed down")

        now = now.plusSeconds(60)
        assertTrue(limits.tryAcquire("a"))
    }

    @Test
    fun clientIdIgnoresMadeUpForwardedAddresses() {
        assertEquals("203.0.113.7", clientId("1.2.3.4, 203.0.113.7", "10.0.0.1"))
        assertEquals("10.0.0.1", clientId(null, "10.0.0.1"))
    }

    @Test
    fun clientIdTreatsOneIpv6NetworkAsOneClient() {
        assertEquals(clientId("2001:db8:1:2::1", ""), clientId("2001:db8:1:2:ffff::9", ""))
        assertNotEquals(clientId("2001:db8:1:2::1", ""), clientId("2001:db8:1:3::1", ""))
    }
}
