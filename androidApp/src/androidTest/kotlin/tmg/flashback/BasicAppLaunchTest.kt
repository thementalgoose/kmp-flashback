package tmg.flashback

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BasicAppLaunchTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunch_dismissOnboarding_homepageVisible() {
        composeTestRule.waitUntil(timeoutMillis = 30_000) {
            composeTestRule
                .onAllNodesWithTag("App")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.waitUntil(timeoutMillis = 25_000) {
            composeTestRule
                .onAllNodesWithText(
                    text = "Australian Grand Prix",
                    substring = false,
                    ignoreCase = false,
                    useUnmergedTree = true
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        val matchingNodes = composeTestRule
            .onAllNodesWithText(
                text = "Australian Grand Prix",
                substring = false,
                ignoreCase = false,
                useUnmergedTree = true
            )
            .fetchSemanticsNodes()
        assertTrue(
            "Expected 'Australian Grand Prix' to be visible",
            matchingNodes.isNotEmpty()
        )
    }
}
