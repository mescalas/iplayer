package com.iplayer.tv.data

import org.junit.Assert.*
import org.junit.Test

class RefreshPolicyTest {
    private val day = 86_400_000L
    private val now = 10 * day

    @Test fun `fresh catalogue and failed attempts both prevent another import for 24 hours`() {
        assertFalse(RefreshPolicy.CATALOG.due(now, now - 1, 0))
        assertFalse(RefreshPolicy.CATALOG.due(now, now - 2 * day, now - day + 1))
        assertTrue(RefreshPolicy.CATALOG.due(now, now - 2 * day, now - day))
        assertTrue(RefreshPolicy.CATALOG.due(now, 0, 0))
    }

    @Test fun `guide has its own cooldown even after a failure`() {
        assertFalse(RefreshPolicy.GUIDE.due(now, 0, now - day / 2 + 1))
        assertTrue(RefreshPolicy.GUIDE.due(now, now - day / 2, 0))
    }

    @Test fun `remote input restarts the entire idle period`() {
        assertEquals(90_000L, idleTimeRemaining(0, 0))
        assertEquals(89_000L, idleTimeRemaining(90_000, 89_000))
        assertEquals(0L, idleTimeRemaining(179_000, 89_000))
    }
}
