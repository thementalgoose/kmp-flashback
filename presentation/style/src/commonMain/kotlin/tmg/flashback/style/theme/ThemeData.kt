package tmg.flashback.style.theme

import androidx.compose.ui.graphics.Color

/**
 * The colours from [tmg.flashback.style.AppColors] that are driven by the custom theme. All other colours
 * (surfaces, navigation, system bars etc.) are kept from the default light / dark palettes.
 */
data class ThemeColorSet(
    val primary: Color,
    val primaryInverse: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val tertiary: Color,
    val onTertiary: Color,

    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
)

data class ThemeData(
    val light: ThemeColorSet,
    val dark: ThemeColorSet,
)
