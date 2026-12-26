package com.aspectx.profiles

data class GameProfile(val packageName: String, val width: Int, val height: Int)

object ProfileCodec {
    private val packagePattern = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+")
    fun encode(p: GameProfile) = "${p.packageName}|${p.width}|${p.height}"
    fun decode(raw: String): GameProfile? {
        val parts = raw.split('|')
        if (parts.size != 3 || !packagePattern.matches(parts[0])) return null
        val w = parts[1].toIntOrNull()?.takeIf { it in 240..4096 } ?: return null
        val h = parts[2].toIntOrNull()?.takeIf { it in 240..4096 } ?: return null
        return GameProfile(parts[0], w, h)
    }
}
