package tmg.flashback.composeApp.presentation.settings.theme

import app.cash.turbine.test
import dev.mokkery.MockMode.autoUnit
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import flashback.presentation.localisation.generated.resources.Res.string
import flashback.presentation.localisation.generated.resources.settings_theme_restart_may_be_required
import kotlinx.coroutines.test.runTest
import tmg.flashback.analytics.usecases.LogEventUseCase
import androidx.compose.ui.graphics.Color
import tmg.flashback.style.theme.Theme.Custom
import tmg.flashback.style.theme.Theme.Default
import tmg.flashback.style.theme.Theme.MaterialYou
import tmg.flashback.style.theme.ThemeManager
import tmg.flashback.ui.toasts.ToastManager
import kotlin.test.Test
import kotlin.test.assertEquals

internal class SettingsThemeViewModelTest {

    private lateinit var underTest: SettingsThemeViewModel

    private val mockThemeManager: ThemeManager = mock(autoUnit)
    private val mockToastManager: ToastManager = mock(autoUnit)
    private val mockLogEventUseCase: LogEventUseCase = mock(autoUnit)

    private fun initUnderTest() {
        underTest = SettingsThemeViewModel(
            themeManager = mockThemeManager,
            toastManager = mockToastManager,
            logEventUseCase = mockLogEventUseCase
        )
    }

    private fun stubDefaults() {
        every { mockThemeManager.customPrimary } returns null
        every { mockThemeManager.customSecondary } returns null
    }

    @Test
    fun `updating custom primary saves colour`() = runTest {
        stubDefaults()
        every { mockThemeManager.currentTheme } returns Custom
        initUnderTest()

        underTest.updateCustomPrimary(Color(0xFF123456))

        verify {
            mockThemeManager.customPrimary = Color(0xFF123456)
            mockLogEventUseCase.logEvent(any(), any())
        }
    }

    @Test
    fun `updating custom secondary saves colour`() = runTest {
        stubDefaults()
        every { mockThemeManager.currentTheme } returns Custom
        initUnderTest()

        underTest.updateCustomSecondary(Color(0xFF654321))

        verify {
            mockThemeManager.customSecondary = Color(0xFF654321)
            mockLogEventUseCase.logEvent(any(), any())
        }
    }

    @Test
    fun `theme state is populated from theme manager`() = runTest {
        stubDefaults()
        every { mockThemeManager.currentTheme } returns Default
        initUnderTest()
        underTest.uiState.test {
            assertEquals(Default, awaitItem().theme)
        }
    }

    @Test
    fun `updating theme saves state`() = runTest {
        stubDefaults()
        every { mockThemeManager.currentTheme } returns MaterialYou
        initUnderTest()
        underTest.uiState.test {
            assertEquals(MaterialYou, awaitItem().theme)

            underTest.updateSelection(MaterialYou)

            verify {
                mockThemeManager.currentTheme = MaterialYou
                mockToastManager.showMessage(string.settings_theme_restart_may_be_required)
                mockLogEventUseCase.logEvent(any(), any())
            }
        }
    }
}