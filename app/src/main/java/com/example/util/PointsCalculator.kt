package com.example.util

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object PointsCalculator {
    const val DAILY_REWARD_COINS = 25L
    const val DAILY_REWARD_COOLDOWN_MS = 20L * 60L * 60L * 1000L // Matches 20h server rule

    /**
     * ArenaX24 Verified Points System:
     * - #1 Booyah: 25 pts, #2: 18 pts, #3: 15 pts, #4: 12 pts, #5: 10 pts,
     *   #6-#10: 6 pts, #11+: 2 pts participation.
     * - +4 pts per verified elimination (kill).
     */
    fun calculateMatchPoints(placement: Int, kills: Int): Long {
        val safeKills = kills.coerceAtLeast(0)
        val placementPts = when {
            placement <= 1 -> 25L
            placement == 2 -> 18L
            placement == 3 -> 15L
            placement == 4 -> 12L
            placement == 5 -> 10L
            placement in 6..10 -> 6L
            else -> 2L
        }
        return placementPts + (safeKills * 4L)
    }

    fun calculateRecommendedCoins(placement: Int, kills: Int, baseRewardCoins: Long): Long {
        val placementBonus = when {
            placement <= 1 -> (baseRewardCoins * 0.45).toLong().coerceAtLeast(30L)
            placement == 2 -> (baseRewardCoins * 0.25).toLong().coerceAtLeast(20L)
            placement == 3 -> (baseRewardCoins * 0.15).toLong().coerceAtLeast(15L)
            else -> 10L // Participation coins
        }
        return (placementBonus + kills.coerceAtLeast(0) * 2L).coerceIn(10L, 10000L)
    }

    fun generateReferralCode(uid: String, displayName: String): String {
        val prefix = displayName.uppercase(Locale.US)
            .filter { it in 'A'..'Z' || it in '0'..'9' }
            .take(4)
            .ifEmpty { "AX24" }
        val suffix = uid.uppercase(Locale.US)
            .filter { it in 'A'..'Z' || it in '0'..'9' }
            .takeLast(4)
            .padStart(4, '7')
        return "AX$prefix$suffix".take(12)
    }

    fun isDailyClaimAvailable(lastClaim: Timestamp?, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (lastClaim == null) return true
        val elapsed = nowMs - lastClaim.toDate().time
        return elapsed >= DAILY_REWARD_COOLDOWN_MS
    }

    fun formatDailyCooldownRemaining(lastClaim: Timestamp?, nowMs: Long = System.currentTimeMillis()): String {
        if (lastClaim == null) return "Ready now"
        val remaining = (lastClaim.toDate().time + DAILY_REWARD_COOLDOWN_MS) - nowMs
        if (remaining <= 0L) return "Ready now"
        val hours = TimeUnit.MILLISECONDS.toHours(remaining)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(remaining) % 60
        return "${hours}h ${minutes}m"
    }

    fun formatCountdown(targetTimestamp: Timestamp?, nowMs: Long = System.currentTimeMillis()): String {
        if (targetTimestamp == null) return "TBD"
        val diff = targetTimestamp.toDate().time - nowMs
        if (diff <= 0L) return "LIVE NOW"
        val days = TimeUnit.MILLISECONDS.toDays(diff)
        val hours = TimeUnit.MILLISECONDS.toHours(diff) % 24
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diff) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(diff) % 60
        return when {
            days > 0 -> "${days}d ${hours}h ${minutes}m"
            hours > 0 -> String.format(Locale.US, "%02dh %02dm %02ds", hours, minutes, seconds)
            else -> String.format(Locale.US, "%02dm %02ds", minutes, seconds)
        }
    }

    fun formatTimestamp(ts: Timestamp?): String {
        if (ts == null) return "Just now"
        val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
        return sdf.format(Date(ts.toDate().time))
    }

    fun isValidFreeFireUid(uid: String): Boolean {
        val trimmed = uid.trim()
        return trimmed.length in 5..16 && trimmed.all { it.isDigit() }
    }
}
