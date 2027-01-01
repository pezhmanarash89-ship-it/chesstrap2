package com.example.config

import com.example.BuildConfig

/** Central access configuration for ChessTrap. */
object AppAccessConfig {
    val FREE_TRAP_RATIO: Double
        get() = BuildConfig.FREE_TRAP_RATIO.coerceIn(0.0, 1.0)

    /** Stable assignment: adding traps later does not change existing free/locked status. */
    fun isTrapFreeByDefault(trapId: String, ratio: Double = FREE_TRAP_RATIO): Boolean {
        val threshold = (ratio.coerceIn(0.0, 1.0) * 10000).toInt()
        if (threshold <= 0) return false
        if (threshold >= 10000) return true
        var hash = 0x811c9dc5.toInt()
        for (ch in trapId) {
            hash = hash xor ch.code
            hash *= 0x01000193
        }
        val bucket = ((hash.toLong() and 0xFFFFFFFFL) % 10000L).toInt()
        return bucket < threshold
    }
}
