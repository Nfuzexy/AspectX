package com.aspectx.diagnostics

/** Bounded, thread-safe, in-memory log. Pure Kotlin so it can be unit tested. */
class LogBuffer(private val capacity: Int) {
    private val lines = ArrayDeque<String>()
    @Synchronized fun add(line: String) {
        if (lines.size == capacity) lines.removeFirst()
        lines.addLast(line)
    }
    @Synchronized fun snapshot(): List<String> = lines.toList()
}
