package com.snapnag.app

import android.graphics.Color
import java.util.Calendar
import kotlin.random.Random

/**
 * Picks the "vibe of the moment". The colour is derived from the exact time the
 * app is opened (down to the millisecond) so every launch looks different, and
 * the chosen hex code is shown on screen for fun.
 */
data class Vibe(
    val background: Int,
    val accent: Int,
    val onBackground: Int,
    val hex: String
)

object ColorMagic {

    fun ofThisMoment(): Vibe {
        val now = Calendar.getInstance()
        // Seed from the time of opening: hour, minute, second + millis.
        val seed = (now.get(Calendar.HOUR_OF_DAY) * 3_600_000L) +
            (now.get(Calendar.MINUTE) * 60_000L) +
            (now.get(Calendar.SECOND) * 1_000L) +
            now.get(Calendar.MILLISECOND)
        val rnd = Random(seed)

        // Vibrant but not eye-searing.
        val hue = rnd.nextFloat() * 360f
        val sat = 0.55f + rnd.nextFloat() * 0.40f
        val value = 0.78f + rnd.nextFloat() * 0.20f
        val background = Color.HSVToColor(floatArrayOf(hue, sat, value))

        // Accent is the complementary-ish hue, punchier.
        val accentHue = (hue + 150f + rnd.nextFloat() * 60f) % 360f
        val accent = Color.HSVToColor(floatArrayOf(accentHue, 0.85f, 0.95f))

        val onBackground = if (luminance(background) > 0.55) Color.parseColor("#1A1A1A") else Color.WHITE
        val hex = String.format("#%06X", 0xFFFFFF and background)

        return Vibe(background, accent, onBackground, hex)
    }

    private fun luminance(color: Int): Double {
        val r = Color.red(color) / 255.0
        val g = Color.green(color) / 255.0
        val b = Color.blue(color) / 255.0
        return 0.299 * r + 0.587 * g + 0.114 * b
    }
}
