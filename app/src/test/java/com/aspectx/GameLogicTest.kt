package com.aspectx

import com.aspectx.games.*
import org.junit.Assert.*
import org.junit.Test

class GameLogicTest {
    private val game = GameInfo("a.game", "Racer", autoGame = true, launchable = true)
    private val notes = GameInfo("a.notes", "Notes", autoGame = false, launchable = false)
    private val apps = listOf(game, notes)

    @Test fun detectionDoesNotSelect() {
        assertTrue(game.autoGame); assertFalse(Selection().contains(game))
    }
    @Test fun selectionIsExplicitForGamesAndNonGames() {
        val picked = Selection().add("a.notes").add("a.game")
        assertTrue(picked.contains(notes)); assertTrue(picked.contains(game))
        assertFalse(picked.remove("a.game").contains(game))
    }
    @Test fun uninstalledReferencesArePruned() =
        assertEquals(Selection(setOf("a.notes")), Selection(setOf("a.notes", "gone.app")).prune { it != "gone.app" })
    @Test fun searchAndFilters() {
        assertEquals(listOf(notes), GameDetector.filter(apps, Selection(), GameFilter.ALL, " not "))
        assertEquals(listOf(game), GameDetector.filter(apps, Selection(), GameFilter.DETECTED, ""))
        assertEquals(emptyList<GameInfo>(), GameDetector.filter(apps, Selection(), GameFilter.SELECTED, ""))
        assertEquals(listOf(notes), GameDetector.filter(apps, Selection().add("a.notes"), GameFilter.SELECTED, ""))
    }
    @Test fun launchFailuresHaveMessages() {
        assertNotNull(GameLauncher.launch<String>(false, "x") {})
        assertNotNull(GameLauncher.launch<String>(true, null) {})
        assertNotNull(GameLauncher.launch(true, "x") { throw SecurityException() })
        assertNull(GameLauncher.launch(true, "x") {})
    }
}
