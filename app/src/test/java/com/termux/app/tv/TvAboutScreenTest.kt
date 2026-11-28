package com.termux.app.tv

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.platform.app.InstrumentationRegistry
import com.termux.R
import com.termux.shared.termux.TermuxConstants
import org.junit.Assert.assertEquals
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
class TvAboutScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun siblingReposExcludeActiveTvRepo() {
        val siblings = TvPreferencesStore.siblingModernTermuxRepos()
        assertFalse(siblings.any { (_, url) -> url == TermuxConstants.MODERN_TERMUX_GITHUB_REPO_URL })
        assertTrue(siblings.any { (_, url) -> url == TermuxConstants.MODERN_TERMUX_STANDARD_GITHUB_REPO_URL })
        assertTrue(siblings.any { (_, url) -> url == TermuxConstants.MODERN_TERMUX_ADVANCED_GITHUB_REPO_URL })
        assertTrue(siblings.any { (_, url) -> url == TermuxConstants.MODERN_TERMUX_MOTD_GITHUB_REPO_URL })
    }

    @Test
    fun tvAboutPaneShowsHeroSystemReportOverlayAndClearUpstreamLabels() {
        val context = RuntimeEnvironment.getApplication()
        val info = TvPreferencesStore.loadAboutInfo(context)
        var showReport = false

        composeRule.setContent {
            TermuxTvTheme {
                TvAboutPane(
                    aboutInfo = info,
                    showDonate = true,
                    onOpenReportOverlay = { showReport = true },
                    onOpenUrl = { _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("tv_about_hero_card").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_about_hero_logo", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tv_about_copy_report").assertDoesNotExist()
        composeRule.onNodeWithTag("tv_about_view_system_report")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        assertTrue(showReport)

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_report_issue"))
        composeRule.onNodeWithText(
            context.getString(R.string.tv_settings_about_report_issue, TermuxConstants.MODERN_TERMUX_VARIANT_NAME)
        ).assertIsDisplayed()

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_docs_link"))
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_docs_title))
            .assertIsDisplayed()

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_packages_wiki_link"))
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_packages_wiki_title))
            .assertIsDisplayed()

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_upstream_issues_link"))
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_upstream_issues_title))
            .assertIsDisplayed()
    }

    @Test
    fun tvWebViewerOverlayExposesTopRightOpenInBrowserAction() {
        val url = TermuxConstants.TERMUX_GITHUB_ISSUES_REPO_URL
        var openedExternally: String? = null

        composeRule.setContent {
            TermuxTvTheme {
                TvWebViewerOverlay(
                    initialTitle = "Termux Issues (Upstream)",
                    initialUrl = url,
                    onClose = {},
                    onOpenInBrowser = { openedExternally = it }
                )
            }
        }

        composeRule.onNodeWithTag("tv_web_viewer_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_web_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_web_open_in_browser")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        assertEquals(url, openedExternally)
    }

    @Test
    fun tvSystemReportOverlaySupportsDpadFocusableRowsAndMarkdownScrollWithoutCopy() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val context = RuntimeEnvironment.getApplication()
        val info = TvPreferencesStore.loadAboutInfo(context)

        composeRule.setContent {
            TermuxTvTheme {
                TvSystemReportOverlay(
                    aboutInfo = info,
                    onDismiss = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_system_report_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_system_report_summary_list").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_system_report_row_0")
            .assertIsDisplayed()
            .assertIsFocused()
            .assertHasClickAction()

        composeRule.onNodeWithTag("tv_system_report_summary_list")
            .performScrollToNode(hasTestTag("tv_system_report_row_10"))
        composeRule.onNodeWithTag("tv_system_report_row_10").assertIsDisplayed()

        composeRule.onNodeWithTag("tv_system_report_mode_toggle")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tv_system_report_markdown_box")
            .assertIsDisplayed()
            .assertIsFocused()
    }
}
