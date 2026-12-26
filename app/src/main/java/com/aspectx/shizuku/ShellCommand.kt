package com.aspectx.shizuku

/** The complete allow-list. Read only, fixed argv, no shell interpreter, no parameters. */
enum class ShellCommand(val id: Int, val title: String, val argv: List<String>) {
    IDENTITY(1, "Shell identity", listOf("/system/bin/id")),
    SDK(2, "Android SDK", listOf("/system/bin/getprop", "ro.build.version.sdk")),
    DISPLAY_SIZE(3, "Display size", listOf("/system/bin/wm", "size")),
    DISPLAY_DENSITY(4, "Display density", listOf("/system/bin/wm", "density"));

    companion object { fun fromId(id: Int) = entries.firstOrNull { it.id == id } }
}
