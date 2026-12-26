package com.aspectx.games

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.aspectx.diagnostics.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class GameSelectionStore(private val store: DataStore<Preferences>) {
    private val added = stringSetPreferencesKey("games_added")

    val selection = store.data
        .catch { AppLog.e("Selection read failed", it); emit(emptyPreferences()) }
        .map(::read)

    /** Returns false if the write failed. */
    suspend fun update(change: (Selection) -> Selection): Boolean = try {
        store.edit { p ->
            p[added] = change(read(p)).selected
        }
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppLog.e("Selection write failed", e)
        false
    }

    private fun read(p: Preferences) = Selection(p[added].orEmpty())
}
