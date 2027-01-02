package tmg.flashback.style.theme

import dev.mokkery.MockMode.autoUnit
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import tmg.flashback.preferences.manager.PreferenceManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import tmg.flashback.style.textDark
import tmg.flashback.style.textLight
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertEquals

internal class ThemeManagerTest {

    private lateinit var underTest: ThemeManagerImpl

    private val mockPreferenceManager: PreferenceManager = mock(autoUnit)

    private fun initUnderTest() {
        every { mockPreferenceManager.getString(any()) } returns null
        underTest = ThemeManagerImpl(
            preferenceManager = mockPreferenceManager
        )
    }

    private val Theme.expectedSaveKey: String
        get() = when (this) {
            Theme.Default -> "default"
            Theme.MaterialYou -> "material_you"
            Theme.Custom -> "custom"
        }

    private val NightMode.expectedSaveKey: String
        get() = when (this) {
            NightMode.DEFAULT -> "AUTO"
            NightMode.DAY -> "DAY"
            NightMode.NIGHT -> "NIGHT"
        }

    @Test
    fun `getting current default theme saves expected key`() {
        initUnderTest()
        every { mockPreferenceManager.getString(EXPECTED_PREFERENCE_THEME) } returns Theme.Default.expectedSaveKey

        assertEquals(Theme.Default, underTest.currentTheme)
    }

    @Test
    fun `getting current material you theme saves expected key`() {
        initUnderTest()
        every { mockPreferenceManager.getString(EXPECTED_PREFERENCE_THEME) } returns Theme.MaterialYou.expectedSaveKey

        assertEquals(Theme.MaterialYou, underTest.currentTheme)
    }

    @Test
    fun `saving current theme saves key`() {
        initUnderTest()
        underTest.currentTheme = Theme.Default

        verify {
            mockPreferenceManager.save(EXPECTED_PREFERENCE_THEME, Theme.Default.expectedSaveKey)
        }
    }

    @ParameterizedTest
    @EnumSource(NightMode::class)
    fun `getting current night mode`(nightMode: NightMode) {
        initUnderTest()
        every { mockPreferenceManager.getString(EXPECTED_PREFERENCE_NIGHT_MODE) } returns nightMode.expectedSaveKey

        assertEquals(nightMode, underTest.currentNightMode)
    }

    @Test
    fun `saving current night mode`() {
        initUnderTest()
        underTest.currentNightMode = NightMode.NIGHT

        verify {
            mockPreferenceManager.save(EXPECTED_PREFERENCE_NIGHT_MODE, NightMode.NIGHT.expectedSaveKey)
        }
    }

    @Test
    fun `saving custom primary saves hex`() {
        initUnderTest()
        underTest.customPrimary = Color(0xFF0274D1)

        verify {
            mockPreferenceManager.save("THEME_CUSTOM_PRIMARY", "#0274D1")
        }
    }

    @Test
    fun `saving custom secondary saves hex`() {
        initUnderTest()
        underTest.customSecondary = Color(0xFF00E2E4)

        verify {
            mockPreferenceManager.save("THEME_CUSTOM_SECONDARY", "#00E2E4")
        }
    }

    @Test
    fun `getting custom colours parses hex`() {
        initUnderTest()
        every { mockPreferenceManager.getString("THEME_CUSTOM_PRIMARY") } returns "#0274D1"
        every { mockPreferenceManager.getString("THEME_CUSTOM_SECONDARY") } returns null

        assertEquals(Color(0xFF0274D1), underTest.customPrimary)
        assertNull(underTest.customSecondary)
    }

    @Test
    fun `custom theme data uses contrast text colours`() {
        initUnderTest()
        val data = underTest.getCustomThemeData(primary = Color(0xFFFFFF00), secondary = Color(0xFF000080))

        assertEquals(textDark, data.light.onPrimary)
        assertEquals(textLight, data.light.onSecondary)
        assertEquals(Color(0xFFFFFF00), data.dark.primary)
    }

    @Test
    fun `custom theme data container and inverse shift lightness`() {
        initUnderTest()
        val primary = Color(0xFF0274D1)
        val data = underTest.getCustomThemeData(primary = primary, secondary = Color(0xFF00E2E4))

        assertTrue(data.light.primaryContainer.luminance() > primary.luminance())
        assertTrue(data.light.primaryInverse.luminance() > primary.luminance())
        assertTrue(data.dark.primaryContainer.luminance() < primary.luminance())
        assertTrue(data.dark.primaryInverse.luminance() < primary.luminance())
    }

    @Test
    fun `themeState emits updates when theme and custom colours change`() {
        initUnderTest()
        assertEquals(ThemeState(Theme.Default, null, null), underTest.themeState.value)

        underTest.currentTheme = Theme.Custom
        assertEquals(ThemeState(Theme.Custom, null, null), underTest.themeState.value)

        val primary = Color(0xFF0274D1)
        val secondary = Color(0xFF00E2E4)
        underTest.customPrimary = primary
        underTest.customSecondary = secondary
        assertEquals(ThemeState(Theme.Custom, primary, secondary), underTest.themeState.value)
    }

    companion object {
        private const val EXPECTED_PREFERENCE_THEME = "THEME_CHOICE"
        private const val EXPECTED_PREFERENCE_NIGHT_MODE = "THEME" // Used to be called theme
    }
}