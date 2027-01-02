package tmg.flashback.style.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Converts to a `#RRGGBB` hex string (alpha is dropped).
 */
fun Color.toHex(): String {
    val rgb = toArgb() and 0xFFFFFF
    return "#" + rgb.toString(16).padStart(6, '0').uppercase()
}

/**
 * Parses `#RRGGBB` / `RRGGBB` into an opaque colour, or null if invalid.
 */
fun String.toColorOrNull(): Color? {
    val hex = removePrefix("#")
    if (hex.length != 6) return null
    val value = hex.toIntOrNull(16) ?: return null
    return Color(0xFF000000.toInt() or value)
}

/**
 * Moves the lightness towards white by [fraction] (0..1) of the remaining distance.
 */
internal fun Color.lighten(fraction: Float): Color {
    val (h, s, l) = toHsl()
    return hslToColor(h, s, l + (1f - l) * fraction)
}

/**
 * Moves the lightness towards black by [fraction] (0..1).
 */
internal fun Color.darken(fraction: Float): Color {
    val (h, s, l) = toHsl()
    return hslToColor(h, s, l * (1f - fraction))
}

private fun Color.toHsl(): Triple<Float, Float, Float> {
    val r = red
    val g = green
    val b = blue
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val l = (maxC + minC) / 2f
    val d = maxC - minC
    if (d == 0f) return Triple(0f, 0f, l)
    val s = d / (1f - abs(2f * l - 1f))
    val h = when (maxC) {
        r -> ((g - b) / d).mod(6f)
        g -> (b - r) / d + 2f
        else -> (r - g) / d + 4f
    } * 60f
    return Triple(h, s, l)
}

private fun hslToColor(h: Float, s: Float, l: Float): Color {
    return Color.hsl(h.mod(360f), s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
}
