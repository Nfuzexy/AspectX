package com.aspectx.display

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.view.*
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.aspectx.BuildConfig
import com.aspectx.core.AppConfig
import com.aspectx.diagnostics.AppLog
import com.aspectx.shizuku.IStretchService
import com.aspectx.shizuku.StretchService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

/** Shows a 1440 × 1080 buffer across the whole panel. Leaving this screen ends the session. */
class StretchHostActivity : ComponentActivity(), SurfaceHolder.Callback, ServiceConnection {
    private val args by lazy {
        Shizuku.UserServiceArgs(ComponentName(packageName, StretchService::class.java.name))
            .daemon(false).processNameSuffix("stretch").version(BuildConfig.VERSION_CODE)
    }
    private lateinit var view: SurfaceView
    private lateinit var status: TextView
    private var bound = false
    private var owner = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        owner = guard.acquire()
        if (!owner) { finish(); return }
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        window.setDecorFitsSystemWindows(false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        view = SurfaceView(this).apply {
            holder.setFixedSize(AppConfig.DEFAULT_RENDER_WIDTH, AppConfig.DEFAULT_RENDER_HEIGHT)
            holder.addCallback(this@StretchHostActivity)
        }
        status = TextView(this).apply { setTextColor(-1); text = "Starting…"; setPadding(80, 900, 40, 0) }
        val stop = Button(this).apply { text = "Stop test"; setOnClickListener { finish() } }
        setContentView(FrameLayout(this).apply {
            addView(view); addView(status)
            addView(stop, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.END))
        })
        window.insetsController?.hide(WindowInsets.Type.systemBars())
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        if (bound || width != AppConfig.DEFAULT_RENDER_WIDTH || height != AppConfig.DEFAULT_RENDER_HEIGHT) return
        bound = true
        runCatching { Shizuku.bindUserService(args, this) }.onFailure { fail(it) }
    }
    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
        val service = IStretchService.Stub.asInterface(binder ?: return)
        lifecycleScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { service.start(view.holder.surface, 1440, 1080) }
            }.onSuccess {
                val (x, y) = DisplayMath.scale(Size(1440, 1080), Size(view.width, view.height))
                status.text = "Display $it. Shown ${view.width} × ${view.height}, scale %.3f × %.3f".format(x, y)
                AppLog.i(status.text.toString())
            }.onFailure { fail(it) }
        }
    }
    override fun onServiceDisconnected(name: ComponentName?) { status.text = "Shizuku service disconnected." }
    private fun fail(error: Throwable) {
        status.text = "Failed: ${error.message}"
        AppLog.e(status.text.toString(), error)
    }
    override fun surfaceCreated(holder: SurfaceHolder) {}
    override fun surfaceDestroyed(holder: SurfaceHolder) { release(); finish() }
    override fun onDestroy() { release(); if (owner) guard.release(); super.onDestroy() }
    /** Removing the service process releases the virtual display. */
    private fun release() {
        if (!bound) return
        bound = false
        runCatching { Shizuku.unbindUserService(args, this, true) }.onFailure { AppLog.e("Release failed", it) }
    }
    private companion object { val guard = SessionGuard() }
}
