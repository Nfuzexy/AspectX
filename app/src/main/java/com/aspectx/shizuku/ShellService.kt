package com.aspectx.shizuku

import android.os.Bundle
import android.os.Process
import kotlin.system.exitProcess

/** Runs in a short-lived Shizuku process. Needs the no-argument constructor. */
class ShellService : IShellService.Stub() {
    override fun run(commandId: Int): Bundle {
        val command = ShellCommand.fromId(commandId)
        val result = when {
            Process.myUid() != Process.SHELL_UID -> CommandResult(-1, "", "Refused: not the shell user")
            command == null -> CommandResult(-1, "", "Unknown command")
            else -> CommandRunner.run(command.argv)
        }
        return Bundle().apply {
            putInt("code", result.exitCode); putString("out", result.output); putString("err", result.error)
        }
    }
    override fun destroy() { exitProcess(0) }
}
