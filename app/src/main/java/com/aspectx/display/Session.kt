package com.aspectx.display

import kotlinx.coroutines.flow.MutableStateFlow

enum class Phase(val label: String) { APPLYING("Applying"), APPLIED("Applied"), FAILED("Failed") }
data class SessionInfo(val packageName: String, val phase: Phase, val detail: String = "")

/** Live session status, in memory only, so "Applied" never outlives the display. */
object Session { val info = MutableStateFlow<SessionInfo?>(null) }
