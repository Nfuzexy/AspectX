package com.aspectx.shizuku

import android.content.AttributionSource
import android.content.Context
import android.content.ContextWrapper
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.hardware.input.InputManager
import android.os.Debug
import android.os.Process
import android.os.SystemClock
import android.view.InputEvent
import android.view.MotionEvent
import android.view.Surface
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.system.exitProcess

/** EXPERIMENTAL, unverified on device. Creates a separate display; never writes the default display. */
class StretchService(private val base: Context) : IStretchService.Stub() {
    private var display: VirtualDisplay? = null
    // Looked up once: touch() runs for every pointer event.
    private val setDisplayId by lazy { MotionEvent::class.java.getMethod("setDisplayId", Int::class.javaPrimitiveType) }
    private val inject by lazy {
        InputManager::class.java.getMethod("injectInputEvent", InputEvent::class.java, Int::class.javaPrimitiveType)
    }
    // Temporary diagnostics. Binder threads write them, so they are atomic.
    private val injected = AtomicInteger()
    private val rejected = AtomicInteger()
    private val maxDelay = AtomicLong()
    private val input by lazy { base.getSystemService(InputManager::class.java) }

    /**
     * WrongConstant is suppressed for this one call: a trusted display needs flags that the SDK
     * hides, so no expression made only of public constants can express them.
     * Values match AOSP DisplayManager on Android 14.
     */
    @android.annotation.SuppressLint("WrongConstant")
    private fun createTrusted(manager: DisplayManager, width: Int, height: Int, dpi: Int, surface: Surface): VirtualDisplay? {
        val supportsTouch = 1 shl 6
        val destroyContentOnRemoval = 1 shl 8
        val trusted = 1 shl 10
        val ownFocus = 1 shl 14 // Android 14: keeps focus while the phone display is touched
        val flags = DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC or
            DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY or
            supportsTouch or destroyContentOnRemoval or trusted or ownFocus
        return manager.createVirtualDisplay("AspectX-test", width, height, dpi, surface, flags)
    }

    @android.annotation.SuppressLint("NewApi") // gated to Android 14 by the lab screen
    override fun start(surface: Surface, width: Int, height: Int, dpi: Int, component: String?): Int = try {
        check(Process.myUid() == Process.SHELL_UID) { "Not the shell user" }
        require(width in 240..4096 && height in 240..4096) { "Size out of range" }
        require(dpi in 120..640) { "Density out of range" }
        require(component == null || Regex("[A-Za-z0-9_.]+/[A-Za-z0-9_.$]+").matches(component)) { "Bad component" }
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
        val created = checkNotNull(createTrusted(manager, width, height, dpi, surface))
        display = created
        val id = created.display.displayId
        val result = CommandRunner.run(listOfNotNull("/system/bin/am", "start",
            if (component != null) "-S" else null, // restart the game so it opens on this display
            "--display", id.toString(), "-a", "android.intent.action.MAIN",
            "-c", "android.intent.category.LAUNCHER",
            "-n", component ?: "com.aspectx/com.aspectx.display.PatternActivity"))
        check(result.ok && "Error" !in result.output + result.error) { "Launch failed: ${result.error}" }
        id
    } catch (e: Exception) {
        display?.release()
        throw IllegalStateException(e.cause?.message ?: e.message ?: e.javaClass.simpleName)
    }

    override fun isOnDisplay(packageName: String): Boolean {
        val id = display?.display?.displayId ?: return false
        val dump = CommandRunner.run(listOf("/system/bin/dumpsys", "activity", "activities"), limit = 400_000)
        return com.aspectx.display.Geometry.onDisplay(dump.output, id, packageName)
    }
    /** Forwards the user's own touches, already mapped to display coordinates. */
    override fun touch(event: MotionEvent) {
        val id = display?.display?.displayId ?: return
        runCatching {
            setDisplayId.invoke(event, id)
            maxDelay.accumulateAndGet(SystemClock.uptimeMillis() - event.eventTime) { a, b -> maxOf(a, b) }
            if (inject.invoke(input, event, 0) == true) injected.incrementAndGet() else rejected.incrementAndGet()
        }.onFailure { android.util.Log.e("AspectX", "Touch injection failed", it); rejected.incrementAndGet() }
        // Each parcelled event owns native memory; release it now instead of waiting for GC.
        event.recycle()
    }
    override fun stats(): String = "injected=${injected.getAndSet(0)} rejected=${rejected.getAndSet(0)} " +
        "maxDelayMs=${maxDelay.getAndSet(0)} serviceNativeKb=${Debug.getNativeHeapAllocatedSize() / 1024}"
    /** null while the host is in the background: the game is paused instead of destroyed. */
    override fun setSurface(surface: Surface?) { display?.setSurface(surface) }
    override fun destroy() { display?.release(); exitProcess(0) }
}
