package com.smoothx.gaming

import android.content.Context

object Prefs {
    fun sp(c: Context) = c.getSharedPreferences("smoothx", Context.MODE_PRIVATE)
}

val CrosshairColors = listOf(
    0xFF35D9FF, 0xFFFF3B3B, 0xFF39FF14, 0xFFFFE600, 0xFFFFFFFF, 0xFFFF2BD6, 0xFFFF9500
).map { it.toInt() }

data class CrosshairConfig(
    val enabled: Boolean = true,
    val style: Int = 2,
    val color: Int = CrosshairColors[0],
    val size: Int = 12,
    val thickness: Int = 2,
    val gap: Int = 4,
    val opacity: Int = 90,
    val offsetX: Int = 0,
    val offsetY: Int = 0,
    val outline: Boolean = true
) {
    fun save(c: Context) {
        Prefs.sp(c).edit()
            .putBoolean("ch_enabled", enabled).putInt("ch_style", style)
            .putInt("ch_color", color).putInt("ch_size", size)
            .putInt("ch_thick", thickness).putInt("ch_gap", gap)
            .putInt("ch_opacity", opacity).putInt("ch_ox", offsetX)
            .putInt("ch_oy", offsetY).putBoolean("ch_outline", outline)
            .apply()
    }

    companion object {
        fun load(c: Context): CrosshairConfig {
            val d = CrosshairConfig()
            val p = Prefs.sp(c)
            return CrosshairConfig(
                p.getBoolean("ch_enabled", d.enabled), p.getInt("ch_style", d.style),
                p.getInt("ch_color", d.color), p.getInt("ch_size", d.size),
                p.getInt("ch_thick", d.thickness), p.getInt("ch_gap", d.gap),
                p.getInt("ch_opacity", d.opacity), p.getInt("ch_ox", d.offsetX),
                p.getInt("ch_oy", d.offsetY), p.getBoolean("ch_outline", d.outline)
            )
        }
    }
}

val SENSI_LABELS = listOf("General", "Red Dot", "Scope 2x", "Scope 4x", "AWM", "Free Look")
val SENSI_PRESETS = listOf(
    "Licin" to listOf(95, 90, 85, 80, 65, 90),
    "Seimbang" to listOf(85, 80, 75, 70, 55, 80),
    "Kontrol" to listOf(70, 65, 60, 55, 45, 65)
)

object SensiStore {
    fun load(c: Context): List<Int> {
        val s = Prefs.sp(c).getString("sensi", null)
        val l = s?.split(",")?.mapNotNull { it.toIntOrNull() }
        return if (l != null && l.size == SENSI_LABELS.size) l else SENSI_PRESETS[0].second
    }

    fun save(c: Context, v: List<Int>) {
        Prefs.sp(c).edit().putString("sensi", v.joinToString(",")).apply()
    }
}
