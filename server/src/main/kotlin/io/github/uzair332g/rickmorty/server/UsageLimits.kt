package io.github.uzair332g.rickmorty.server

import java.net.InetAddress
import java.time.LocalDate
import java.time.ZoneOffset

// Counts model calls per client and in total, starting again each day (UTC).
// Kept in memory, so counts are per instance and reset on restart. The hard cost limit has to be set at the providers.
class UsageLimits(
    private val perClient: Int,
    private val total: Int,
    private val today: () -> LocalDate = { LocalDate.now(ZoneOffset.UTC) }
) {
    private var day = today()
    private var used = 0
    private val usedByClient = mutableMapOf<String, Int>()

    @Synchronized
    fun tryAcquire(client: String): Boolean {
        val now = today()
        if (now != day) {
            day = now
            used = 0
            usedByClient.clear()
        }
        val usedByThisClient = usedByClient[client] ?: 0
        if (used >= total || usedByThisClient >= perClient) return false
        used++
        usedByClient[client] = usedByThisClient + 1
        return true
    }
}

// Cloud Run appends the real address to X-Forwarded-For. Earlier entries come from the caller and can be made up.
internal fun clientId(forwardedFor: String?, remoteAddress: String): String {
    val address = forwardedFor?.substringAfterLast(',')?.trim()?.takeIf { it.isNotEmpty() } ?: remoteAddress
    if (':' !in address) return address
    // One IPv6 connection usually gets a whole /64 network, so count that as one client.
    val bytes = runCatching { InetAddress.getByName(address).address }.getOrNull() ?: return address
    return if (bytes.size == 16) bytes.take(8).joinToString("") { "%02x".format(it) } else address
}
