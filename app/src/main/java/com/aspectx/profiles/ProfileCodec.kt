package com.aspectx.profiles

enum class ScaleMode { STRETCH, FIT, CROP }

/** width = height = 0 means the panel's native size. */
data class GameProfile(val packageName: String, val width: Int, val height: Int,
    val dpi: Int = 440, val mode: ScaleMode = ScaleMode.STRETCH)

object ProfileCodec {
    private val packagePattern = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+")
    fun valid(p: GameProfile) = packagePattern.matches(p.packageName) && p.dpi in 120..640 &&
        ((p.width == 0 && p.height == 0) || (p.width in 240..4096 && p.height in 240..4096))

    fun encode(p: GameProfile) = "${p.packageName}|${p.width}|${p.height}|${p.dpi}|${p.mode}"

    /** Also reads the older three-field format. */
    fun decode(raw: String): GameProfile? {
        val f = raw.split('|')
        if (f.size != 3 && f.size != 5) return null
        return GameProfile(f[0], f[1].toIntOrNull() ?: return null, f[2].toIntOrNull() ?: return null,
            if (f.size == 5) f[3].toIntOrNull() ?: return null else 440,
            if (f.size == 5) ScaleMode.entries.firstOrNull { it.name == f[4] } ?: return null else ScaleMode.STRETCH
        ).takeIf(::valid)
    }
    fun replace(all: Set<String>, pkg: String, profile: GameProfile?): Set<String> {
        val others = all.filterNot { it.startsWith("$pkg|") }.toSet()
        return if (profile == null) others else others + encode(profile)
    }
}
