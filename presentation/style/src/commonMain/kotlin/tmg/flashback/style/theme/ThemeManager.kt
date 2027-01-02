package tmg.flashback.style.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.Single
import tmg.flashback.infrastructure.extensions.toEnum
import tmg.flashback.preferences.manager.PreferenceManager
import tmg.flashback.style.textDark
import tmg.flashback.style.textLight

data class ThemeState(
    val theme: Theme,
    val customPrimary: Color?,
    val customSecondary: Color?,
)

interface ThemeManager {
    val themeState: StateFlow<ThemeState>

    var currentTheme: Theme
    var currentNightMode: NightMode
    var customPrimary: Color?
    var customSecondary: Color?

    fun getCustomThemeData(primary: Color, secondary: Color): ThemeData
}

@Single
internal class ThemeManagerImpl(
    private val preferenceManager: PreferenceManager
): ThemeManager {

    companion object {
        private const val PREFERENCE_THEME = "THEME_CHOICE"
        private const val PREFERENCE_NIGHT_MODE = "THEME" // Used to be called theme
        internal const val PREFERENCE_THEME_CUSTOM_PRIMARY = "THEME_CUSTOM_PRIMARY"
        internal const val PREFERENCE_THEME_CUSTOM_SECONDARY = "THEME_CUSTOM_SECONDARY"

        // Custom theme colour modifications (fraction of lightness moved towards white / black)
        private const val LIGHT_INVERSE = 0.5f
        private const val LIGHT_CONTAINER = 0.8f
        private const val LIGHT_ON_CONTAINER = 0.3f
        private const val DARK_INVERSE = 0.5f
        private const val DARK_CONTAINER = 0.6f
        private const val DARK_ON_CONTAINER = 0.7f
        private const val TERTIARY_SHIFT = 0.15f
        private const val CONTRAST_LUMINANCE_THRESHOLD = 0.5f
    }

    private val Theme.saveKey: String
        get() = when (this) {
            Theme.Default -> "default"
            Theme.MaterialYou -> "material_you"
            Theme.Custom -> "custom"
        }

    private val NightMode.saveKey: String
        get() = when (this) {
            NightMode.DEFAULT -> "AUTO"
            NightMode.DAY -> "DAY"
            NightMode.NIGHT -> "NIGHT"
        }

    private val _themeState = MutableStateFlow(readThemeState())
    override val themeState: StateFlow<ThemeState> = _themeState.asStateFlow()

    private fun readThemeState() = ThemeState(
        theme = currentTheme,
        customPrimary = customPrimary,
        customSecondary = customSecondary,
    )

    override var currentTheme: Theme
        get() = preferenceManager.getString(PREFERENCE_THEME)
            ?.toEnum<Theme>() { it.saveKey }
            ?: Theme.Default
        set(value) {
            preferenceManager.save(PREFERENCE_THEME, value.saveKey)
            _themeState.update { it.copy(theme = value) }
        }

    override var currentNightMode: NightMode
        get() = preferenceManager.getString(PREFERENCE_NIGHT_MODE)
            ?.toEnum<NightMode> { it.saveKey }
            ?: NightMode.DEFAULT
        set(value) {
            preferenceManager.save(PREFERENCE_NIGHT_MODE, value.saveKey)
            customLightMode = (value == NightMode.DAY).takeIf { value != NightMode.DEFAULT }
        }

    override var customPrimary: Color?
        get() = preferenceManager.getString(PREFERENCE_THEME_CUSTOM_PRIMARY)?.toColorOrNull()
        set(value) {
            if (value != null) {
                preferenceManager.save(PREFERENCE_THEME_CUSTOM_PRIMARY, value.toHex())
                _themeState.update { it.copy(customPrimary = value) }
            }
        }

    override var customSecondary: Color?
        get() = preferenceManager.getString(PREFERENCE_THEME_CUSTOM_SECONDARY)?.toColorOrNull()
        set(value) {
            if (value != null) {
                preferenceManager.save(PREFERENCE_THEME_CUSTOM_SECONDARY, value.toHex())
                _themeState.update { it.copy(customSecondary = value) }
            }
        }

    override fun getCustomThemeData(primary: Color, secondary: Color): ThemeData {
        val lightTertiary = secondary.darken(TERTIARY_SHIFT)
        val darkTertiary = secondary.lighten(TERTIARY_SHIFT)
        return ThemeData(
            light = ThemeColorSet(
                primary = primary,
                primaryInverse = primary.lighten(LIGHT_INVERSE),
                onPrimary = primary.onColor(),
                secondary = secondary,
                onSecondary = secondary.onColor(),
                tertiary = lightTertiary,
                onTertiary = lightTertiary.onColor(),
                primaryContainer = primary.lighten(LIGHT_CONTAINER),
                onPrimaryContainer = primary.darken(LIGHT_ON_CONTAINER),
                secondaryContainer = secondary.lighten(LIGHT_CONTAINER),
                onSecondaryContainer = secondary.darken(LIGHT_ON_CONTAINER),
                tertiaryContainer = lightTertiary.lighten(LIGHT_CONTAINER),
                onTertiaryContainer = lightTertiary.darken(LIGHT_ON_CONTAINER),
            ),
            dark = ThemeColorSet(
                primary = primary,
                primaryInverse = primary.darken(DARK_INVERSE),
                onPrimary = primary.onColor(),
                secondary = secondary,
                onSecondary = secondary.onColor(),
                tertiary = darkTertiary,
                onTertiary = darkTertiary.onColor(),
                primaryContainer = primary.darken(DARK_CONTAINER),
                onPrimaryContainer = primary.lighten(DARK_ON_CONTAINER),
                secondaryContainer = secondary.darken(DARK_CONTAINER),
                onSecondaryContainer = secondary.lighten(DARK_ON_CONTAINER),
                tertiaryContainer = darkTertiary.darken(DARK_CONTAINER),
                onTertiaryContainer = darkTertiary.lighten(DARK_ON_CONTAINER),
            )
        )
    }

    private fun Color.onColor(): Color =
        if (luminance() > CONTRAST_LUMINANCE_THRESHOLD) textDark else textLight
}
