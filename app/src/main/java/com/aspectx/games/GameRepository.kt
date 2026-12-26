package com.aspectx.games

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.aspectx.diagnostics.AppLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GameRepository(private val context: Context) {
    private val pm = context.packageManager
    private val icons = LruCache<String, ImageBitmap>(120)

    suspend fun load(): Result<List<GameInfo>> = withContext(Dispatchers.IO) {
        runCatching {
            val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(query, 0).map { it.activityInfo.applicationInfo }
                .distinctBy { it.packageName }
                .filter { it.packageName != context.packageName }
                .map {
                    GameInfo(it.packageName, pm.getApplicationLabel(it).toString(),
                        it.category == ApplicationInfo.CATEGORY_GAME,
                        pm.getLaunchIntentForPackage(it.packageName) != null)
                }
                .sortedBy { it.label.lowercase() }
        }.onFailure { AppLog.e("Could not list apps", it) }
    }

    /** Only a definite "not found" counts as uninstalled. */
    fun isInstalled(pkg: String) = try {
        pm.getPackageInfo(pkg, 0); true
    } catch (e: PackageManager.NameNotFoundException) { false }

    suspend fun icon(pkg: String): ImageBitmap? = icons.get(pkg) ?: withContext(Dispatchers.IO) {
        runCatching { pm.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap() }
            .getOrNull()?.also { icons.put(pkg, it) }
    }

    fun launch(pkg: String): String? = GameLauncher.launch(
        isInstalled(pkg), pm.getLaunchIntentForPackage(pkg)
    ) { context.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
