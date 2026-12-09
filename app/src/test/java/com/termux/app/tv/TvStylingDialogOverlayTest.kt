package com.termux.app.tv

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.test.platform.app.InstrumentationRegistry
import com.termux.R
import com.termux.shared.termux.TermuxConstants
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class, qualifiers = "w960dp-h540dp-land")
class TvStylingDialogOverlayTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tvStylingOverlayFocusesInstallHandlesClickAndDismissesOnEscapeAndBack() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val context = RuntimeEnvironment.getApplication()
        var installed = false
        var showDialog by mutableStateOf(true)

        composeRule.setContent {
            TermuxTvTheme {
                if (showDialog) {
                    TvStylingDialogOverlay(
                        onInstall = { installed = true },
                        onDismiss = { showDialog = false }
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_styling_dialog_overlay").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.action_style_terminal)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.error_styling_not_installed)).assertIsDisplayed()
        composeRule.onNodeWithText("f-droid.org • ${TermuxConstants.TERMUX_STYLING_PACKAGE_NAME}").assertIsDisplayed()

        composeRule.onNodeWithTag("tv_styling_install_button")
            .assertIsDisplayed()
            .assertIsFocused()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        assertTrue(installed)

        composeRule.onNodeWithTag("tv_styling_install_button")
            .performKeyInput { pressKey(Key.Escape) }
        composeRule.waitForIdle()
        assertFalse(showDialog)
        composeRule.onNodeWithTag("tv_styling_dialog_overlay").assertDoesNotExist()

        composeRule.runOnIdle { showDialog = true }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_styling_install_button")
            .assertIsFocused()
            .performKeyInput { pressKey(Key.Back) }
        composeRule.waitForIdle()
        assertFalse(showDialog)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tvKillSessionOverlayFocusesCancelHandlesConfirmAndDismissesOnBack() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val context = RuntimeEnvironment.getApplication()
        var confirmed = false
        var showDialog by mutableStateOf(true)

        composeRule.setContent {
            TermuxTvTheme {
                if (showDialog) {
                    TvKillSessionConfirmationOverlay(
                        pid = 4242,
                        onConfirm = { confirmed = true },
                        onDismiss = { showDialog = false }
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_kill_session_dialog_overlay").assertIsDisplayed()
        composeRule.onAllNodesWithText(context.getString(R.string.title_kill_process_dialog))
            .assertCountEquals(2)
            .onFirst()
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.title_confirm_kill_process)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.msg_kill_process_pid_badge, 4242)).assertIsDisplayed()

        // Safe Cancel button gets initial focus; destructive button still triggers confirm
        composeRule.onNodeWithTag("tv_kill_session_cancel_button")
            .assertIsDisplayed()
            .assertIsFocused()

        composeRule.onNodeWithTag("tv_kill_session_confirm_button")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        assertTrue(confirmed)

        composeRule.onNodeWithTag("tv_kill_session_cancel_button")
            .performKeyInput { pressKey(Key.Back) }
        composeRule.waitForIdle()
        assertFalse(showDialog)
        composeRule.onNodeWithTag("tv_kill_session_dialog_overlay").assertDoesNotExist()
    }
}
