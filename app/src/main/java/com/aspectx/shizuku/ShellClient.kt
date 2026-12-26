package com.aspectx.shizuku

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import com.aspectx.BuildConfig
import com.aspectx.diagnostics.AppLog
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import rikka.shizuku.Shizuku
import kotlin.coroutines.resume

/** Binds, runs one batch, then removes the process. Nothing stays alive between calls. */
class ShellClient {
    private val mutex = Mutex()
    private val args = Shizuku.UserServiceArgs(
        ComponentName(BuildConfig.APPLICATION_ID, ShellService::class.java.name))
        .daemon(false).processNameSuffix("shell")
        .debuggable(BuildConfig.DEBUG).version(BuildConfig.VERSION_CODE)

    suspend fun execute(commands: List<ShellCommand>): Result<Map<ShellCommand, CommandResult>> = mutex.withLock {
        withContext(Dispatchers.Main) {
            var connection: ServiceConnection? = null
            try {
                check(Shizuku.getUid() == android.os.Process.SHELL_UID) {
                    "Shizuku is not running as shell (adb). Root mode is not supported."
                }
                val binder = withTimeoutOrNull(10_000) {
                    suspendCancellableCoroutine<IBinder?> { continuation ->
                        val c = object : ServiceConnection {
                            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                                if (continuation.isActive) continuation.resume(service)
                            }
                            override fun onServiceDisconnected(name: ComponentName?) {
                                if (continuation.isActive) continuation.resume(null)
                            }
                        }
                        connection = c
                        Shizuku.bindUserService(args, c)
                    }
                }
                check(binder != null && binder.pingBinder()) { "Shell service did not start" }
                val service = IShellService.Stub.asInterface(binder)
                Result.success(withContext(Dispatchers.IO) {
                    commands.associateWith {
                        val b = service.run(it.id)
                        CommandResult(b.getInt("code", -1), b.getString("out").orEmpty(), b.getString("err").orEmpty())
                    }
                })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.e("Shell execution failed: ${e.message}", e)
                Result.failure(e)
            } finally {
                connection?.let { c ->
                    runCatching { Shizuku.unbindUserService(args, c, true) }
                        .onFailure { AppLog.e("Unbind failed", it) }
                }
            }
        }
    }
}
