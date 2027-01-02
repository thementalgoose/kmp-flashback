package tmg.flashback.composeApp.presentation.settings.theme

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import flashback.presentation.localisation.generated.resources.Res.string
import flashback.presentation.localisation.generated.resources.settings_theme_restart_may_be_required
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import tmg.flashback.analytics.usecases.LogEventUseCase
import org.koin.core.annotation.KoinViewModel
import tmg.flashback.infrastructure.device.Device
import tmg.flashback.style.BRAND_PRIMARY
import tmg.flashback.style.BRAND_SECONDARY
import tmg.flashback.style.theme.Theme
import tmg.flashback.style.theme.toHex
import tmg.flashback.style.theme.ThemeManager
import tmg.flashback.ui.toasts.ToastManager

@KoinViewModel
class SettingsThemeViewModel(
    private val themeManager: ThemeManager,
    private val toastManager: ToastManager,
    private val logEventUseCase: LogEventUseCase
): ViewModel() {

    private val _uiState: MutableStateFlow<SettingsThemeUIState> = MutableStateFlow(
        buildState()
    )
    val uiState: StateFlow<SettingsThemeUIState> = _uiState

    fun refresh() {
        _uiState.update { buildState() }
    }

    private fun buildState() = SettingsThemeUIState(
        isMonetThemeEnabled = Device.isMonetThemeSupported,
        theme = themeManager.currentTheme,
        customPrimary = themeManager.customPrimary ?: BRAND_PRIMARY,
        customSecondary = themeManager.customSecondary ?: BRAND_SECONDARY,
    )

    fun updateCustomPrimary(color: Color) {
        logEventUseCase.logEvent("change_custom_primary", mapOf("color" to color.toHex()))
        themeManager.customPrimary = color
        refresh()
        toastManager.showMessage(string.settings_theme_restart_may_be_required)
    }

    fun updateCustomSecondary(color: Color) {
        logEventUseCase.logEvent("change_custom_secondary", mapOf("color" to color.toHex()))
        themeManager.customSecondary = color
        refresh()
        toastManager.showMessage(string.settings_theme_restart_may_be_required)
    }

    fun updateSelection(theme: Theme) {
        logEventUseCase.logEvent("change_appearance", mapOf("theme" to theme.label))
        themeManager.currentTheme = theme
        refresh()
        toastManager.showMessage(string.settings_theme_restart_may_be_required)
    }

    private val Theme.label: String
        get() = when (this) {
            Theme.Default -> "default"
            Theme.MaterialYou -> "material_you"
            Theme.Custom -> "custom"
        }
}