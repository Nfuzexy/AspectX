package com.aspectx

import com.aspectx.diagnostics.LogBuffer
import com.aspectx.profiles.*
import org.junit.Assert.*
import org.junit.Test

class CoreLogicTest {
    @Test fun logIsBounded() {
        val log = LogBuffer(2); listOf("a", "b", "c").forEach(log::add)
        assertEquals(listOf("b", "c"), log.snapshot())
    }
    @Test fun profilesRoundTripAndRejectBadInput() {
        val p = GameProfile("a.b", 1440, 1080)
        assertEquals(p, ProfileCodec.decode(ProfileCodec.encode(p)))
        assertNull(ProfileCodec.decode("a.b|0|1080"))
        assertNull(ProfileCodec.decode("junk"))
    }
}
