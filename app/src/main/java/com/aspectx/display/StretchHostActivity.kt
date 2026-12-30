package com.aspectx.display

import android.content.ComponentName
import android.content.ServiceConnection
import android.graphics.Matrix
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import com.aspectx.profiles.ScaleMode
import kotlinx.coroutines.delay
import android.os.Bundle
import android.os.IBinder
import android.os.PowerManager
import android.view.*
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.aspectx.BuildConfig
import com.aspectx.diagnostics.AppLog
import com.aspectx.shizuku.IStretchService
import com.aspectx.shizuku.StretchService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

/**
 * Lives on the phone's own display and shows the virtual display's surface full screen.
 * Game sessions have no AspectX views on top; only the Stretch Lab shows status and Stop.
 * A game session survives Home and Recent Apps; removing AspectX from Recents ends it.
 */
class StretchHostActivity : ComponentActivity(), SurfaceHolder.Callback, ServiceConnection {
    private val args by lazy {
        Shizuku.UserServiceArgs(ComponentName(packageName, StretchService::class.java.name))
            .daemon(false).processNameSuffix("stretch").version(BuildConfig.VERSION_CODE)
    }
    private val isLab get() = component == null
    private lateinit var view: SurfaceView
    private lateinit var status: TextView
    private var bound = false
    private var owner = false
    private var service: IStretchService? = null
    private val component by lazy { intent.getStringExtra("component") }
    private val target by lazy { component?.substringBefore('/') }
    private val dpi by lazy { intent.getIntExtra("dpi", 440) }
    private val mode by lazy { ScaleMode.valueOf(intent.getStringExtra("mode") ?: "STRETCH") }
    private lateinit var render: Size
    private lateinit var shown: Viewport
    private val toDisplay by lazy {
        Matrix().apply {
            postTranslate(-shown.left.toFloat(), -shown.top.toFloat())
            postScale(render.width.toFloat() / shown.width, render.height.toFloat() / shown.height)
        }
    }
    private val touches = TouchStats()
    private val thermal = PowerManager.OnThermalStatusChangedListener { AppLog.i("Thermal status=$it") }
    // Event-driven diagnostics only: nothing here requests audio focus or polls.
    private val audio by lazy { getSystemService(AudioManager::class.java) }
    private var players = -1
    private val playback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>) {
            if (configs.size != players) { players = configs.size; AppLog.i("Audio players=$players") }
        }
    }
    private val devices = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) =
            AppLog.i("Audio device added: ${added.map { it.type }}")
        override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) =
            AppLog.i("Audio device removed: ${removed.map { it.type }}")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        owner = guard.acquire()
        if (!owner) { finish(); return }
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        window.setDecorFitsSystemWindows(false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val panel = windowManager.maximumWindowMetrics.bounds.let {
            Size(maxOf(it.width(), it.height()), minOf(it.width(), it.height()))
        }
        render = Size(intent.getIntExtra("width", 1440), intent.getIntExtra("height", 1080))
            .takeIf { it.width > 0 } ?: panel
        shown = Geometry.viewport(render, panel, mode)
        report(Phase.APPLYING)
        view = SurfaceView(this).apply {
            holder.setFixedSize(render.width, render.height)
            holder.addCallback(this@StretchHostActivity)
        }
        status = TextView(this).apply { setTextColor(-1); text = "Starting…"; setPadding(80, 40, 40, 0) }
        val stop = Button(this).apply { text = "Stop test"; setOnClickListener { finish() } }
        setContentView(FrameLayout(this).apply {
            addView(view, FrameLayout.LayoutParams(shown.width, shown.height, Gravity.CENTER))
            if (isLab) {
                addView(status)
                addView(stop, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.END))
            }
            setOnTouchListener { _, event -> forward(event); true }
        })
        enterImmersive()
        audio.registerAudioPlaybackCallback(playback, null)
        audio.registerAudioDeviceCallback(devices, null)
        AppLog.i("Session created")
        getSystemService(PowerManager::class.java).addThermalStatusListener(mainExecutor, thermal)
    }

    override fun onTopResumedActivityChanged(isTop: Boolean) {
        super.onTopResumedActivityChanged(isTop)
        AppLog.i("Host topResumed=$isTop")
    }
    override fun onResume() {
        super.onResume()
        enterImmersive()
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        AppLog.i("Host focus=$hasFocus")
        if (hasFocus) enterImmersive()
    }
    /** Applies to this window only. A swipe from the edge still shows the bars temporarily. */
    private fun enterImmersive() {
        window.insetsController?.apply {
            systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        if (width != render.width || height != render.height) return
        if (bound) { // returning from the background
            service?.let { remote -> runCatching { remote.setSurface(holder.surface) }.onFailure { fail(it) } }
            return
        }
        bound = true
        runCatching { Shizuku.bindUserService(args, this) }.onFailure { fail(it) }
    }
    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
        val remote = IStretchService.Stub.asInterface(binder ?: return)
        lifecycleScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val id = remote.start(view.holder.surface, render.width, render.height, dpi, component)
                    delay(2_000) // one check, no polling
                    id to (target?.let(remote::isOnDisplay) ?: true)
                }
            }.onSuccess { (id, verified) ->
                service = remote
                status.text = "Display $id, ${render.width} × ${render.height} → ${view.width} × ${view.height}"
                if (verified) {
                    report(Phase.APPLIED, status.text.toString())
                    // Touching this window must not take top focus away from the game.
                    if (!isLab) window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
                }
                else fail(IllegalStateException("The game did not stay on the virtual display"))
                AppLog.i(status.text.toString())
            }.onFailure { fail(it) }
        }
    }
    override fun onServiceDisconnected(name: ComponentName?) {
        service = null
        if (!bound || isFinishing) return // expected while we are releasing
        fail(IllegalStateException("Shizuku service disconnected"))
    }
    private fun forward(event: MotionEvent) {
        val remote = service ?: return
        val copy = MotionEvent.obtain(event)
        copy.transform(toDisplay)
        touches.record(event, shown.left + shown.width / 2)?.let { summary ->
            lifecycleScope.launch(Dispatchers.IO) {
                runCatching { AppLog.i("$summary | ${remote.stats()}") }.onFailure { AppLog.e("Stats failed", it) }
            }
        }
        runCatching { remote.touch(copy) }.onFailure { AppLog.e("Touch forwarding failed", it) }
        copy.recycle()
    }
    private fun report(phase: Phase, detail: String = "") {
        target?.let { Session.info.value = SessionInfo(it, phase, detail) }
    }
    private fun fail(error: Throwable) {
        status.text = "Failed: ${error.message}"
        report(Phase.FAILED, status.text.toString())
        AppLog.e(status.text.toString(), error)
        // A failed game session has no overlay: say why once, then close and release.
        if (!isLab) {
            Toast.makeText(this, status.text, Toast.LENGTH_LONG).show()
            finish()
        }
    }
    override fun surfaceCreated(holder: SurfaceHolder) {}
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        AppLog.i("Surface destroyed")
        val remote = service
        if (!isLab && remote != null && !isFinishing) {
            runCatching { remote.setSurface(null) }.onFailure { fail(it) }
        } else {
            release()
            finish()
        }
    }
    override fun onDestroy() {
        release()
        if (owner) {
            audio.unregisterAudioPlaybackCallback(playback)
            audio.unregisterAudioDeviceCallback(devices)
            AppLog.i("Session destroyed")
            getSystemService(PowerManager::class.java).removeThermalStatusListener(thermal)
            guard.release()
            if (Session.info.value?.phase != Phase.FAILED) Session.info.value = null
        }
        super.onDestroy()
    }
    /** Removing the service process releases the virtual display. */
    private fun release() {
        if (!bound) return
        bound = false
        runCatching { Shizuku.unbindUserService(args, this, true) }.onFailure { AppLog.e("Release failed", it) }
    }
    private companion object { val guard = SessionGuard() }
}
