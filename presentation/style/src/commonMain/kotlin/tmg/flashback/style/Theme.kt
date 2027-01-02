package tmg.flashback.style

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import org.koin.compose.koinInject
import tmg.flashback.infrastructure.log.logDebug
import tmg.flashback.style.theme.LocalDarkMode
import tmg.flashback.style.theme.NightMode
import tmg.flashback.style.theme.Theme
import tmg.flashback.style.theme.ThemeData
import tmg.flashback.style.theme.ThemeManager
import tmg.flashback.style.theme.customLightMode
import tmg.flashback.xr.LocalXR
import tmg.flashback.xr.XR
import tmg.flashback.xr.noopXr
import tmg.flashback.xr.xr

object AppTheme {
    var appTheme: Theme = Theme.Default

    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalColors.current

    val typography: AppTypography
        @Composable
        get() = AppTypography()

    val dimens: AppDimensions = AppDimensions()

    internal val disabledAlpha = 0.4f
}

@Composable
fun ApplicationTheme(
    content: @Composable () -> Unit
) {
    val themeManager = koinInject<ThemeManager>()
    val themeState by themeManager.themeState.collectAsState()
    val theme = themeState.theme

    logDebug("Theme", "Theme: $theme")
    logDebug("Theme", "DarkMode: ${!LocalDarkMode.current}")

    customLightMode = when (themeManager.currentNightMode) {
        NightMode.DEFAULT -> null
        NightMode.DAY -> true
        NightMode.NIGHT -> false
    }

    AppTheme.appTheme = theme

    val customThemeData = if (theme == Theme.Custom) {
        themeManager.getCustomThemeData(
            primary = themeState.customPrimary ?: BRAND_PRIMARY,
            secondary = themeState.customSecondary ?: BRAND_SECONDARY
        )
    } else null

    CompositionLocalProvider(
        LocalDarkMode provides customLightMode,
        LocalXR provides xr()
    ) {
        key(customLightMode) {
            setSystemBarsIconColours(LocalDarkMode.current)
            ApplicationTheme(
                isLight = LocalDarkMode.current,
                theme = theme,
                customThemeData = customThemeData,
                content = content
            )
        }
    }
}

@Composable
fun ApplicationTheme(
    isLight: Boolean,
    theme: Theme,
    xr: XR = xr(),
    customThemeData: ThemeData? = null,
    content: @Composable () -> Unit
) {
    val appColours = getColours(theme)
    val baseColors = when (isLight) {
        true -> appColours.lightColours
        false -> appColours.darkColours
    }
    val colors = when {
        theme == Theme.Custom && customThemeData != null -> baseColors.custom(
            if (isLight) customThemeData.light else customThemeData.dark
        )
        else -> baseColors
    }

    CompositionLocalProvider(
        LocalColors provides colors,
        LocalXR provides xr
    ) {
        MaterialTheme(
            colorScheme = colors.appColors
        ) {
            content()
        }
    }
}

@Composable
fun ApplicationThemePreview(
    isLight: Boolean = LocalDarkMode.current,
    theme: Theme = Theme.Default,
    content: @Composable () -> Unit,
) {
    return ApplicationTheme(
        isLight = isLight,
        theme = theme,
        xr = noopXr(),
        content = content
    )
}

data class ThemeColours(
    val lightColours: AppColors,
    val darkColours: AppColors,
)

expect fun getColours(theme: Theme): ThemeColours

@Composable
expect fun setSystemBarsIconColours(isLight: Boolean)