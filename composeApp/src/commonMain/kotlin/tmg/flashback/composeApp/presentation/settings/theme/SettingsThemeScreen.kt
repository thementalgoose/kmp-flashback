package tmg.flashback.composeApp.presentation.settings.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import flashback.presentation.localisation.generated.resources.Res.string
import flashback.presentation.localisation.generated.resources.settings_theme_custom_title
import flashback.presentation.localisation.generated.resources.settings_theme_theme_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tmg.flashback.analytics.presentation.ScreenView
import tmg.flashback.composeApp.presentation.settings.PrefSection
import tmg.flashback.composeApp.presentation.settings.SettingColor
import tmg.flashback.composeApp.presentation.settings.SettingRadio
import tmg.flashback.composeApp.presentation.settings.Settings
import tmg.flashback.style.theme.Theme
import tmg.flashback.style.theme.Theme.Custom
import tmg.flashback.style.theme.Theme.Default
import tmg.flashback.style.theme.Theme.MaterialYou
import tmg.flashback.ui.components.colorpicker.ColorPickerBottomSheet
import tmg.flashback.ui.components.header.Header
import tmg.flashback.ui.components.header.HeaderAction

@Composable
fun SettingsThemeScreen(
    actionUpClicked: () -> Unit,
    insetPadding: PaddingValues,
    showBack: Boolean,
    viewModel: SettingsThemeViewModel = koinViewModel()
) {
    ScreenView(screenName = "Settings - Theme")

    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    SettingsThemeScreen(
        actionUpClicked = actionUpClicked,
        insetPadding = insetPadding,
        showBack = showBack,
        uiState = uiState.value,
        clickTheme = viewModel::updateSelection,
        clickCustomPrimary = viewModel::updateCustomPrimary,
        clickCustomSecondary = viewModel::updateCustomSecondary
    )
}

@Composable
private fun SettingsThemeScreen(
    uiState: SettingsThemeUIState,
    showBack: Boolean,
    clickTheme: (Theme) -> Unit,
    clickCustomPrimary: (Color) -> Unit,
    clickCustomSecondary: (Color) -> Unit,
    insetPadding: PaddingValues,
    actionUpClicked: () -> Unit,
) {
    val showPrimaryPicker = remember { mutableStateOf(false) }
    val showSecondaryPicker = remember { mutableStateOf(false) }
    if (showPrimaryPicker.value) {
        ColorPickerBottomSheet(
            selected = uiState.customPrimary,
            show = showPrimaryPicker,
            onColorSelected = clickCustomPrimary
        )
    }
    if (showSecondaryPicker.value) {
        ColorPickerBottomSheet(
            selected = uiState.customSecondary,
            show = showSecondaryPicker,
            onColorSelected = clickCustomSecondary
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = insetPadding
    ) {
        item("header") {
            Header(
                text = stringResource(string.settings_theme_theme_title),
                actionUpClicked = actionUpClicked,
                action = HeaderAction.BACK.takeIf { showBack }
            )
        }
        PrefSection(
            title = string.settings_theme_theme_title,
            content = {
                SettingRadio(
                    item = Settings.Theme.ThemeDefault,
                    itemClicked = {
                        clickTheme(Default)
                    },
                    isChecked = uiState.theme == Default
                )
                if (uiState.isMonetThemeEnabled) {
                    SettingRadio(
                        item = Settings.Theme.ThemeMaterialYou,
                        itemClicked = {
                            clickTheme(MaterialYou)
                        },
                        isChecked = uiState.theme == MaterialYou
                    )
                }
                SettingRadio(
                    item = Settings.Theme.ThemeCustom,
                    itemClicked = {
                        clickTheme(Custom)
                    },
                    isChecked = uiState.theme == Custom
                )
            }
        )
        PrefSection(
            title = string.settings_theme_custom_title,
            content = {
                val isEnabled = uiState.theme == Custom
                SettingColor(
                    item = Settings.Theme.CustomPrimary,
                    color = uiState.customPrimary,
                    itemClicked = { showPrimaryPicker.value = true },
                    isEnabled = isEnabled
                )
                SettingColor(
                    item = Settings.Theme.CustomSecondary,
                    color = uiState.customSecondary,
                    itemClicked = { showSecondaryPicker.value = true },
                    isEnabled = isEnabled
                )
            }
        )
    }
}