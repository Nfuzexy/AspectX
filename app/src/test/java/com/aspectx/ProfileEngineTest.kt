package com.aspectx

import com.aspectx.display.*
import com.aspectx.profiles.*
import org.junit.Assert.*
import org.junit.Test

class ProfileEngineTest {
    @Test fun viewports() {
        val r = Size(1440, 1080); val p = Size(2400, 1080)
        assertEquals(Viewport(0, 0, 2400, 1080), Geometry.viewport(r, p, ScaleMode.STRETCH))
        assertEquals(Viewport(480, 0, 1440, 1080), Geometry.viewport(r, p, ScaleMode.FIT))
        assertEquals(Viewport(0, -360, 2400, 1800), Geometry.viewport(r, p, ScaleMode.CROP))
    }
    @Test fun profilesStayIsolatedAndOldDataLoads() {
        val a = GameProfile("a.one", 1280, 960, 320, ScaleMode.FIT)
        val set = ProfileCodec.replace(setOf("a.two|1440|1080"), "a.one", a)
        assertEquals(a, ProfileCodec.decode(ProfileCodec.encode(a)))
        assertEquals(setOf("a.two|1440|1080"), ProfileCodec.replace(set, "a.one", null))
        assertEquals(GameProfile("a.two", 1440, 1080), ProfileCodec.decode("a.two|1440|1080"))
    }
    @Test fun findsGameOnCorrectDisplay() {
        val dump = "Display #0 (x)\n * ActivityRecord{1 u0 a.home/.M}\nDisplay #7 (x)\n * ActivityRecord{2 u0 a.game/.M}"
        assertTrue(Geometry.onDisplay(dump, 7, "a.game")); assertFalse(Geometry.onDisplay(dump, 0, "a.game"))
    }
}
