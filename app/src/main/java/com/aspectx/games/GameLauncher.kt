package com.aspectx.games

object GameLauncher {
    /** Returns null on success, otherwise a message for the user. Generic so it is testable on the JVM. */
    fun <T : Any> launch(installed: Boolean, intent: T?, start: (T) -> Unit): String? = when {
        !installed -> "This app is no longer installed."
        intent == null -> "This app has no screen that can be opened."
        else -> try {
            start(intent); null
        } catch (e: SecurityException) {
            "Android did not allow AspectX to open this app."
        } catch (e: RuntimeException) { // includes ActivityNotFoundException
            "The app could not be opened (${e.javaClass.simpleName})."
        }
    }
}
