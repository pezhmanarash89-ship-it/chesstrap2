package com.example.config

import com.example.BuildConfig

/**
 * Central access configuration for ChessTrap.
 *
 * To change the activation code or default free trap ratio before building a release APK,
 * edit PREMIUM_ACTIVATION_CODE and FREE_TRAP_RATIO in app/build.gradle.kts (defaultConfig).
 */
object AppAccessConfig {
    val PREMIUM_ACTIVATION_CODE: String
        get() = BuildConfig.PREMIUM_ACTIVATION_CODE

    val FREE_TRAP_RATIO: Double
        get() = BuildConfig.FREE_TRAP_RATIO.coerceIn(0.0, 1.0)

    /**
     * Deterministically assigns FREE vs LOCKED status based solely on the trap's stable ID.
     * Adding new traps later never changes the free/locked status of existing traps, and
     * across categories it naturally maintains the configured FREE_TRAP_RATIO (default 25%).
     */
    fun isTrapFreeByDefault(trapId: String, ratio: Double = FREE_TRAP_RATIO): Boolean {
        val threshold = (ratio.coerceIn(0.0, 1.0) * 10000).toInt()
        if (threshold <= 0) return false
        if (threshold >= 10000) return true
        // FNV-1a 32-bit hash (unsigned mod 10000) for uniform distribution across categories
        var hash = 0x811c9dc5.toInt()
        for (ch in trapId) {
            hash = hash xor ch.code
            hash *= 0x01000193
        }
        val bucket = ((hash.toLong() and 0xFFFFFFFFL) % 10000L).toInt()
        return bucket < threshold
    }
}
