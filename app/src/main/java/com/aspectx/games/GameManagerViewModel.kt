package com.aspectx.games

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aspectx.core.AspectXApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LibraryState(
    val apps: List<GameInfo>? = null, val error: Boolean = false,
    val filter: GameFilter = GameFilter.SELECTED, val query: String = "", val message: String? = null)

class GameManagerViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AspectXApp
    val repository = app.games
    private val _state = MutableStateFlow(LibraryState())
    val state = _state.asStateFlow()
    val selection = app.selection.selection
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Selection())
    private var loading: Job? = null

    fun reload() {
        if (loading?.isActive == true) return
        loading = viewModelScope.launch {
            repository.load().fold({ apps ->
                _state.update { it.copy(apps = apps, error = false) }
                // An empty list means the query was restricted, not that everything was removed.
                if (apps.isNotEmpty()) app.selection.update { s -> s.prune(repository::isInstalled) }
            }, { _state.update { it.copy(error = true) } })
        }
    }
    fun setFilter(filter: GameFilter) = _state.update { it.copy(filter = filter, message = null) }
    fun setQuery(query: String) = _state.update { it.copy(query = query) }
    fun setSelected(pkg: String, selected: Boolean) = viewModelScope.launch {
        if (!app.selection.update { if (selected) it.add(pkg) else it.remove(pkg) })
            _state.update { it.copy(message = "Could not save your change.") }
    }
    fun launchGame(pkg: String) = _state.update { it.copy(message = repository.launch(pkg)) }
}
