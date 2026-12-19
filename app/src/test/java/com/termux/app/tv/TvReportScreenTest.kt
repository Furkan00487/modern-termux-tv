package com.termux.app.tv

import android.app.Application
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class, qualifiers = "w960dp-h540dp-land")
class TvReportScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tvReportSectionBodyIsFocusableAndCopyButtonsAreRemoved() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val longLogs = (1..120).joinToString("\n") { line ->
            "12-09 10:14:20.${line.toString().padStart(3, '0')} 21742 21742 W InputMethodManager: Long diagnostic logcat line #$line with wide payload suffix END_$line"
        }
        val markdown = buildString {
            append("## Logcat Dump\n\n```\n")
            append(longLogs)
            append("\n```\n##\n\n## Tail Section\n\nFinal section line\n")
        }

        composeRule.setContent {
            TermuxTvTheme {
                TvReportScreen(
                    title = "Modern Termux Report Issue",
                    subtitle = "report issue from transcript",
                    previewMarkdown = markdown,
                    isTruncated = false,
                    saveFilePath = "/storage/emulated/0/report.log",
                    onBack = {},
                    onShareFullReport = {},
                    onSaveToFile = {},
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        // Share is focused initially and no clipboard Copy buttons exist on TV
        composeRule.onNodeWithTag("tv_report_share_button").assertIsDisplayed().assertIsFocused()
        composeRule.onNodeWithTag("tv_report_copy_button").assertDoesNotExist()
        composeRule.onNodeWithTag("tv_report_section_copy_0").assertDoesNotExist()

        val logBody = composeRule.onNodeWithTag("tv_report_section_body_0")
        logBody.assertIsDisplayed()
        logBody.performSemanticsAction(SemanticsActions.RequestFocus)
        composeRule.waitForIdle()
        logBody.assertIsFocused()

        // Scroll horizontally and vertically through long logcat lines while focused inside the card
        logBody.performKeyInput {
            pressKey(Key.DirectionRight)
            pressKey(Key.DirectionDown)
            pressKey(Key.PageDown)
        }
        composeRule.waitForIdle()
        logBody.assertIsFocused()

        // Reach the second section card and toggle Ham Markdown cleanly
        composeRule.onNodeWithTag("tv_report_section_list")
            .performScrollToNode(hasTestTag("tv_report_section_1"))
        composeRule.onNodeWithTag("tv_report_section_body_1").assertIsDisplayed()

        composeRule.onNodeWithTag("tv_report_mode_toggle")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tv_report_raw_markdown_box").assertIsDisplayed()
    }
}
