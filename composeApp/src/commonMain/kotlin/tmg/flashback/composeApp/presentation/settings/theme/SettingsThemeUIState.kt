package tmg.flashback.composeApp.presentation.settings.theme

import androidx.compose.ui.graphics.Color
import tmg.flashback.style.BRAND_PRIMARY
import tmg.flashback.style.BRAND_SECONDARY
import tmg.flashback.style.theme.Theme

data class SettingsThemeUIState(
    val isMonetThemeEnabled: Boolean,
    val theme: Theme,
    val customPrimary: Color = BRAND_PRIMARY,
    val customSecondary: Color = BRAND_SECONDARY,
)
