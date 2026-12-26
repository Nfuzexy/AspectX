package com.aspectx

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.aspectx.games.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class GameSelectionStoreTest {
    @Test fun selectionSurvivesRecreation() = runBlocking {
        val file = File.createTempFile("sel", ".preferences_pb").apply { delete() }
        suspend fun <R> session(block: suspend (GameSelectionStore) -> R): R {
            val job = Job()
            val data = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
            return try { block(GameSelectionStore(data)) } finally { job.cancelAndJoin() }
        }
        session { assertTrue(it.update { s -> s.add("a.b") }) }
        assertEquals(Selection(setOf("a.b")), session { it.selection.first() })
    }
}
