package com.iplayer.tv.data

internal fun idleTimeRemaining(now: Long, lastInteraction: Long): Long =
    (90_000L - (now - lastInteraction)).coerceAtLeast(0L)

internal enum class RefreshPolicy(private val intervalMs: Long) {
    CATALOG(24 * 3_600_000L),
    GUIDE(12 * 3_600_000L);

    fun due(now: Long, lastSuccess: Long, lastAttempt: Long): Boolean =
        listOf(lastSuccess, lastAttempt).none { it > 0 && now - it in 0 until intervalMs }
}
