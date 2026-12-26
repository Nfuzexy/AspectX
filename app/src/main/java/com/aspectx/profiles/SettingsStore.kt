package com.aspectx.profiles

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.aspectx.diagnostics.AppLog
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal val Context.store by preferencesDataStore("settings")
data class Settings(val keepScreenOn: Boolean = false, val profiles: Map<String, GameProfile> = emptyMap())

class SettingsStore(private val context: Context) {
    private val screenKey = booleanPreferencesKey("keep_screen_on")
    private val profilesKey = stringSetPreferencesKey("profiles")

    val settings = context.store.data
        .catch { AppLog.e("Settings read failed", it); emit(emptyPreferences()) }
        .map { p ->
            Settings(p[screenKey] ?: false,
                p[profilesKey].orEmpty().mapNotNull(ProfileCodec::decode).associateBy { it.packageName })
        }

    suspend fun setKeepScreenOn(value: Boolean) = edit { it[screenKey] = value }
    suspend fun setProfile(packageName: String, profile: GameProfile?) = edit { p ->
        val others = p[profilesKey].orEmpty().filterNot { it.startsWith("$packageName|") }.toSet()
        p[profilesKey] = if (profile == null) others else others + ProfileCodec.encode(profile)
    }
    private suspend fun edit(block: (MutablePreferences) -> Unit) {
        try {
            context.store.edit(block)
        } catch (e: java.io.IOException) {
            AppLog.e("Settings write failed", e)
        }
    }
}
