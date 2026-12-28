package com.aspectx.shizuku

import java.io.InputStream
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

data class CommandResult(val exitCode: Int, val output: String, val error: String) {
    val ok get() = exitCode == 0
}

object CommandRunner {
    private const val LIMIT = 8_000

    fun run(argv: List<String>, timeoutMs: Long = 5_000, limit: Int = LIMIT): CommandResult = try {
        val process = ProcessBuilder(argv).start()
        try {
            process.outputStream.close()
            val out = StringBuffer()
            val err = StringBuffer()
            val readers = listOf(drain(process.inputStream, out, limit), drain(process.errorStream, err, limit))
            val finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
            if (!finished) process.destroyForcibly()
            readers.forEach { it.join(1_000) }
            if (finished) CommandResult(process.exitValue(), out.toString().trim(), err.toString().trim())
            else CommandResult(-1, out.toString().trim(), "Timed out after $timeoutMs ms")
        } finally {
            process.destroy()
        }
    } catch (e: Exception) {
        CommandResult(-1, "", "${e.javaClass.simpleName}: ${e.message}")
    }

    /** Reads to the end so the process never blocks, but keeps at most LIMIT characters. */
    private fun drain(stream: InputStream, into: StringBuffer, limit: Int) = thread {
        runCatching {
            stream.bufferedReader().use { reader ->
                val chunk = CharArray(1024)
                while (true) {
                    val n = reader.read(chunk)
                    if (n < 0) break
                    into.append(chunk, 0, minOf(n, limit - into.length))
                }
            }
        }
    }
}
