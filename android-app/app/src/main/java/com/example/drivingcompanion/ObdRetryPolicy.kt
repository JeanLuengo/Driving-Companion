package com.example.drivingcompanion

/** Failure classes used by the OBD retry decision; only transport failures are retryable. */
enum class ObdFailureCategory {
    TRANSIENT_TRANSPORT,
    PERMISSION_REQUIRED,
    BLUETOOTH_DISABLED,
    DEVICE_NOT_PAIRED,
    UNSUPPORTED_TRANSPORT,
    PERMANENT_FAILURE
}

/** Pure exponential backoff. maxAttempts includes the initial attempt; no jitter is applied. */
data class ObdRetryPolicy(
    val maxAttempts: Int = 5,
    val initialDelayMillis: Long = 500L,
    val maxDelayMillis: Long = 8_000L
) {
    init {
        require(maxAttempts > 0) { "maxAttempts must be positive" }
        require(initialDelayMillis > 0L) { "initialDelayMillis must be positive" }
        require(maxDelayMillis > 0L) { "maxDelayMillis must be positive" }
        require(maxDelayMillis >= initialDelayMillis) { "maxDelayMillis must be at least initialDelayMillis" }
    }

    /** Returns the delay after this failed attempt, or null when retry is terminal. */
    fun delayAfterFailure(failedAttempt: Int, category: ObdFailureCategory): Long? {
        require(failedAttempt > 0) { "failedAttempt is one-based and must be positive" }
        if (category != ObdFailureCategory.TRANSIENT_TRANSPORT || failedAttempt >= maxAttempts) return null

        var delay = initialDelayMillis
        var doublingsRemaining = failedAttempt - 1
        while (doublingsRemaining > 0 && delay < maxDelayMillis) {
            delay = if (delay > maxDelayMillis / 2L) maxDelayMillis else delay * 2L
            doublingsRemaining--
        }
        return minOf(delay, maxDelayMillis)
    }
}
