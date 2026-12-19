package com.termux.app.tv

import android.app.Application
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.termux.R
import com.termux.shared.logger.Logger
import com.termux.shared.termux.settings.preferences.TermuxAppSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class, qualifiers = "w960dp-h540dp-land")
class TvSettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tvSettingsScreenLoadsAboutInfoViaCoroutineAndDisplaysSystemReport() {
        composeRule.setContent {
            TermuxTvTheme {
                TvSettingsScreen(onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_settings_category_${SettingsSection.ABOUT.name}")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_about_view_system_report")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tv_system_report_summary_list")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("tv_system_report_summary_list").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun logLevelPickerOverlayDismissesOnBackAndEscapeWithoutInvokingOuterOnBack() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val context = RuntimeEnvironment.getApplication()
        val expectedLevel = TermuxAppSharedPreferences.build(context, false)?.logLevel
            ?: Logger.DEFAULT_LOG_LEVEL
        var backCount = 0

        composeRule.setContent {
            TermuxTvTheme {
                TvSettingsScreen(onBack = { backCount++ })
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_settings_log_level_item")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_log_level_picker_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_log_level_option_$expectedLevel")
            .assertIsDisplayed()
            .assertIsFocused()
            .performKeyInput { pressKey(Key.Escape) }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_log_level_picker_overlay").assertDoesNotExist()
        assertEquals(0, backCount)

        composeRule.onNodeWithTag("tv_settings_log_level_item")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_log_level_picker_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_log_level_option_$expectedLevel")
            .assertIsDisplayed()
            .assertIsFocused()
            .performKeyInput { pressKey(Key.Back) }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_log_level_picker_overlay").assertDoesNotExist()
        assertEquals(0, backCount)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tvSettingsScreenInvokesOnBackOnEscapeAndBackWhenNoOverlayOpen() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        var backCount = 0

        composeRule.setContent {
            TermuxTvTheme {
                TvSettingsScreen(onBack = { backCount++ })
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        val firstCategoryTag = "tv_settings_category_${SettingsSection.TERMUX_DEBUGGING.name}"
        composeRule.onNodeWithTag(firstCategoryTag)
            .assertIsDisplayed()
            .assertIsFocused()
            .performKeyInput { pressKey(Key.Escape) }
        composeRule.waitForIdle()
        assertEquals(1, backCount)

        composeRule.onNodeWithTag(firstCategoryTag)
            .performKeyInput { pressKey(Key.Back) }
        composeRule.waitForIdle()
        assertEquals(2, backCount)
    }

    @Test
    fun logLevelPickerOverlayKeepsCancelButtonUnclippedOn1080pTvViewport() {
        val context = RuntimeEnvironment.getApplication()
        composeRule.setContent {
            TermuxTvTheme {
                TvSettingsScreen(onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_settings_log_level_item")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_log_level_picker_overlay").assertIsDisplayed()

        val cancelButtonNode = composeRule.onNodeWithTag("tv_log_level_picker_cancel")
            .assertIsDisplayed()
            .fetchSemanticsNode()
        val cancelHeightDp = with(composeRule.density) { cancelButtonNode.size.height.toDp() }
        assertTrue(
            "Expected cancel button height >= 36.dp on 540dp TV viewport, got $cancelHeightDp",
            cancelHeightDp >= 36.dp,
        )

        val cancelLabelNode = composeRule.onNodeWithText(context.getString(R.string.action_cancel))
            .assertIsDisplayed()
            .fetchSemanticsNode()
        assertTrue("Expected cancel label to have non-zero measured height", cancelLabelNode.size.height > 0)
    }
}
