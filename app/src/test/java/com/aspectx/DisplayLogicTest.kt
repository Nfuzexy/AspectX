package com.aspectx

import com.aspectx.display.*
import org.junit.Assert.*
import org.junit.Test

class DisplayLogicTest {
    @Test fun parsesPhysicalAndOverride() = assertEquals(
        DisplayConfig(Size(1080, 2400), Size(1080, 1440), 440, null),
        DisplayMath.parse("Physical size: 1080x2400\nOverride size: 1080x1440", "Physical density: 440"))
    @Test fun unreadableOutputIsRejected() = assertNull(DisplayMath.parse("", "Physical density: 440"))
    @Test fun stretchFactors() =
        assertEquals(2400f / 1440 to 1f, DisplayMath.scale(Size(1440, 1080), Size(2400, 1080)))
    @Test fun shizukuFailureBlocksTheTest() {
        assertNotNull(DisplayMath.blocker(false, 34)); assertNull(DisplayMath.blocker(true, 34))
    }
    @Test fun sessionsCannotOverlap() {
        val g = SessionGuard()
        assertTrue(g.acquire()); assertFalse(g.acquire()); g.release(); assertTrue(g.acquire())
    }
}
