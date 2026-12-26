package com.aspectx.games

/** Explicit user choice only. Detection (GameInfo.autoGame) never adds anything here. */
data class Selection(val selected: Set<String> = emptySet()) {
    fun contains(game: GameInfo) = game.packageName in selected
    fun add(pkg: String) = Selection(selected + pkg)
    fun remove(pkg: String) = Selection(selected - pkg)
    fun prune(installed: (String) -> Boolean) = Selection(selected.filter(installed).toSet())
}

enum class GameFilter(val label: String) { SELECTED("Selected"), DETECTED("Detected"), ALL("All apps") }

object GameDetector {
    fun filter(apps: List<GameInfo>, selection: Selection, filter: GameFilter, query: String) =
        apps.filter { app ->
            val inFilter = when (filter) {
                GameFilter.SELECTED -> selection.contains(app)
                GameFilter.DETECTED -> app.autoGame
                GameFilter.ALL -> true
            }
            inFilter && app.label.contains(query.trim(), ignoreCase = true)
        }
}
