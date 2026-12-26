package com.aspectx

import com.aspectx.profiles.ProfileCodec
import com.aspectx.shizuku.*
import org.junit.Assert.*
import org.junit.Test

class ShellLogicTest {
    @Test fun unknownCommandIdIsRejected() = assertNull(ShellCommand.fromId(99))
    @Test fun capturesOutputAndExitCode() {
        val r = CommandRunner.run(listOf("sh", "-c", "echo hi; echo bad >&2; exit 3"))
        assertEquals(CommandResult(3, "hi", "bad"), r)
    }
    @Test fun slowCommandTimesOut() = assertEquals(-1, CommandRunner.run(listOf("sleep", "5"), 200).exitCode)
    @Test fun missingBinaryIsReported() = assertFalse(CommandRunner.run(listOf("/no/such")).ok)
    @Test fun hostileProfileIsRejected() = assertNull(ProfileCodec.decode("a;reboot|1440|1080"))
}
