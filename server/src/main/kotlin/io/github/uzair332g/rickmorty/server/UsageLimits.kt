package io.github.uzair332g.rickmorty.server

import java.net.InetAddress
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

// Counts model calls per client and in total, starting again each day (UTC), and stops one client from
// using its whole day in a burst. Kept in memory, so counts are per instance and reset on restart.
// The hard cost limit has to be set at the providers.
class UsageLimits(
    private val perClient: Int,
    private val total: Int,
    private val perClientPerMinute: Int = Int.MAX_VALUE,
    private val now: () -> Instant = Instant::now,
) {
    private var day = now().atZone(ZoneOffset.UTC).toLocalDate()
    private var used = 0
    private val usedByClient = mutableMapOf<String, Int>()
    private val recentCallsByClient = mutableMapOf<String, ArrayDeque<Instant>>()

    @Synchronized
    fun tryAcquire(client: String): Boolean {
        val time = now()
        val today = time.atZone(ZoneOffset.UTC).toLocalDate()
        if (today != day) {
            day = today
            used = 0
            usedByClient.clear()
            recentCallsByClient.clear()
        }
        val usedByThisClient = usedByClient[client] ?: 0
        val recentCalls = recentCallsByClient.getOrPut(client) { ArrayDeque() }
        while (recentCalls.isNotEmpty() && Duration.between(recentCalls.first(), time) >= ONE_MINUTE) {
            recentCalls.removeFirst()
        }
        if (used >= total || usedByThisClient >= perClient || recentCalls.size >= perClientPerMinute) return false
        used++
        usedByClient[client] = usedByThisClient + 1
        recentCalls.addLast(time)
        return true
    }
}

private val ONE_MINUTE = Duration.ofMinutes(1)

// Cloud Run appends the real address to X-Forwarded-For. Earlier entries come from the caller and can be made up.
internal fun clientId(forwardedFor: String?, remoteAddress: String): String {
    val address = forwardedFor?.substringAfterLast(',')?.trim()?.takeIf { it.isNotEmpty() } ?: remoteAddress
    if (':' !in address) return address
    // One IPv6 connection usually gets a whole /64 network, so count that as one client.
    val bytes = runCatching { InetAddress.getByName(address).address }.getOrNull()
    return if (bytes != null && bytes.size == IPV6_BYTES) {
        bytes.take(IPV6_NETWORK_BYTES).joinToString("") { "%02x".format(it) }
    } else {
        address
    }
}

private const val IPV6_BYTES = 16
private const val IPV6_NETWORK_BYTES = 8 // A /64 network is the first 64 bits.
