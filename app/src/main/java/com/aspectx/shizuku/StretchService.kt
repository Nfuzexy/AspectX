package com.aspectx.shizuku

import android.content.AttributionSource
import android.content.Context
import android.content.ContextWrapper
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Process
import android.view.Surface
import kotlin.system.exitProcess

/** EXPERIMENTAL, unverified on device. Creates a separate display; never writes the default display. */
class StretchService(private val base: Context) : IStretchService.Stub() {
    private var display: VirtualDisplay? = null

    @android.annotation.SuppressLint("NewApi") // gated to Android 14 by the lab screen
    override fun start(surface: Surface, width: Int, height: Int): Int = try {
        check(Process.myUid() == Process.SHELL_UID) { "Not the shell user" }
        require(width in 240..4096 && height in 240..4096) { "Size out of range" }
        display?.release()
        // DisplayManager requires a package name that matches the calling UID.
        val shell = object : ContextWrapper(base) {
            override fun getPackageName() = "com.android.shell"
            override fun getOpPackageName() = "com.android.shell"
            override fun getAttributionSource() =
                AttributionSource.Builder(Process.SHELL_UID).setPackageName("com.android.shell").build()
        }
        val manager = DisplayManager::class.java.getDeclaredConstructor(Context::class.java)
            .apply { isAccessible = true }.newInstance(shell)
        // PUBLIC, OWN_CONTENT_ONLY, SUPPORTS_TOUCH, DESTROY_CONTENT_ON_REMOVAL, TRUSTED (last three are hidden)
        val flags = 1 or 8 or (1 shl 6) or (1 shl 8) or (1 shl 10)
        val created = checkNotNull(manager.createVirtualDisplay("AspectX-test", width, height, 440, surface, flags))
        display = created
        val id = created.display.displayId
        val result = CommandRunner.run(listOf("/system/bin/am", "start", "--display", id.toString(),
            "-n", "com.aspectx/com.aspectx.display.PatternActivity"))
        check(result.ok && "Error" !in result.output + result.error) { "Launch failed: ${result.error}" }
        id
    } catch (e: Exception) {
        display?.release()
        throw IllegalStateException(e.cause?.message ?: e.message ?: e.javaClass.simpleName)
    }

    override fun destroy() { display?.release(); exitProcess(0) }
}
