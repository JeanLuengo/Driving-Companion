package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ObdRetryPolicyTest {
    @Test fun `transient failures use deterministic exponential delays after initial attempt`() {
        val policy = ObdRetryPolicy(maxAttempts = 5, initialDelayMillis = 100L, maxDelayMillis = 1_000L)

        assertEquals(100L, policy.delayAfterFailure(1, ObdFailureCategory.TRANSIENT_TRANSPORT))
        assertEquals(200L, policy.delayAfterFailure(2, ObdFailureCategory.TRANSIENT_TRANSPORT))
        assertEquals(400L, policy.delayAfterFailure(3, ObdFailureCategory.TRANSIENT_TRANSPORT))
        assertEquals(800L, policy.delayAfterFailure(4, ObdFailureCategory.TRANSIENT_TRANSPORT))
        assertNull(policy.delayAfterFailure(5, ObdFailureCategory.TRANSIENT_TRANSPORT))
    }

    @Test fun `backoff reaches explicit ceiling`() {
        val policy = ObdRetryPolicy(maxAttempts = 8, initialDelayMillis = 300L, maxDelayMillis = 1_000L)

        assertEquals(300L, policy.delayAfterFailure(1, ObdFailureCategory.TRANSIENT_TRANSPORT))
        assertEquals(600L, policy.delayAfterFailure(2, ObdFailureCategory.TRANSIENT_TRANSPORT))
        assertEquals(1_000L, policy.delayAfterFailure(3, ObdFailureCategory.TRANSIENT_TRANSPORT))
        assertEquals(1_000L, policy.delayAfterFailure(7, ObdFailureCategory.TRANSIENT_TRANSPORT))
    }

    @Test fun `classified non transient failures are terminal`() {
        val policy = ObdRetryPolicy()
        ObdFailureCategory.entries.filter { it != ObdFailureCategory.TRANSIENT_TRANSPORT }.forEach { category ->
            assertNull("$category must not retry", policy.delayAfterFailure(1, category))
        }
    }

    @Test fun `constructor and failed attempt reject zero or negative bounds`() {
        assertThrows(IllegalArgumentException::class.java) { ObdRetryPolicy(maxAttempts = 0) }
        assertThrows(IllegalArgumentException::class.java) { ObdRetryPolicy(initialDelayMillis = 0L) }
        assertThrows(IllegalArgumentException::class.java) { ObdRetryPolicy(maxDelayMillis = 0L) }
        assertThrows(IllegalArgumentException::class.java) { ObdRetryPolicy(maxDelayMillis = -1L) }
        assertThrows(IllegalArgumentException::class.java) {
            ObdRetryPolicy().delayAfterFailure(0, ObdFailureCategory.TRANSIENT_TRANSPORT)
        }
    }

    @Test fun `large attempt number caps without overflow or unbounded doubling`() {
        val policy = ObdRetryPolicy(
            maxAttempts = Int.MAX_VALUE,
            initialDelayMillis = Long.MAX_VALUE / 4L,
            maxDelayMillis = Long.MAX_VALUE
        )

        assertEquals(Long.MAX_VALUE, policy.delayAfterFailure(Int.MAX_VALUE - 1, ObdFailureCategory.TRANSIENT_TRANSPORT))
    }
}
