package com.termux.app.tv

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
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
        assertFalse(siblings.any { (_, url) -> url == TermuxConstants.MODERN_TERMUX_STANDARD_GITHUB_REPO_URL })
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
                    onOpenUrl = { _, _ -> },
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
            context.getString(R.string.tv_settings_about_report_issue, TermuxConstants.MODERN_TERMUX_VARIANT_NAME),
        ).assertIsDisplayed()

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_docs_link"))
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_docs_title))
            .assertIsDisplayed()

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_legacy_wiki_link"))
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_legacy_wiki_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_legacy_wiki_summary))
            .assertIsDisplayed()

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_packages_wiki_link"))
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_packages_wiki_title))
            .assertIsDisplayed()

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_upstream_issues_link"))
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_upstream_issues_title))
            .assertIsDisplayed()

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_license_link"))
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_license_title))
            .assertIsDisplayed()

        composeRule.onNodeWithTag("tv_about_list")
            .performScrollToNode(hasTestTag("tv_about_notice_link"))
        composeRule.onNodeWithText(context.getString(R.string.tv_settings_about_notice_title))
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
                    onOpenInBrowser = { openedExternally = it },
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
                    onDismiss = {},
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

    @Test
    fun tvWebViewerOverlayUpdatesStateWhenInitialUrlChangesWhileComposed() {
        var title by mutableStateOf("First Title")
        var url by mutableStateOf("https://github.com/Furkan00487/modern-termux-tv")
        var callbackTag by mutableStateOf("first")
        val opened = mutableListOf<String>()

        composeRule.setContent {
            TermuxTvTheme {
                TvWebViewerOverlay(
                    initialTitle = title,
                    initialUrl = url,
                    onClose = {},
                    onOpenInBrowser = { opened += "$callbackTag:$it" },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("First Title").assertIsDisplayed()
        composeRule.onNodeWithText("github.com").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_web_open_in_browser")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        assertEquals(listOf("first:https://github.com/Furkan00487/modern-termux-tv"), opened)

        composeRule.runOnIdle {
            title = "Termux Docs"
            url = "https://termux.dev/docs"
            callbackTag = "second"
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Termux Docs").assertIsDisplayed()
        composeRule.onNodeWithText("termux.dev").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_web_open_in_browser")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        assertEquals(
            listOf(
                "first:https://github.com/Furkan00487/modern-termux-tv",
                "second:https://termux.dev/docs",
            ),
            opened,
        )
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tvWebViewerOverlayDismissesOnBackAndEscapeKeys() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        var showWeb by mutableStateOf(true)

        composeRule.setContent {
            TermuxTvTheme {
                if (showWeb) {
                    TvWebViewerOverlay(
                        initialTitle = "Docs",
                        initialUrl = TermuxConstants.TERMUX_DOCS_URL,
                        onClose = { showWeb = false },
                        onOpenInBrowser = {},
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_web_back_button")
            .assertIsDisplayed()
            .assertIsFocused()
            .performKeyInput { pressKey(Key.Escape) }
        composeRule.waitForIdle()
        assertFalse(showWeb)
        composeRule.onNodeWithTag("tv_web_viewer_overlay").assertDoesNotExist()

        composeRule.runOnIdle { showWeb = true }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_web_back_button")
            .assertIsDisplayed()
            .assertIsFocused()
            .performKeyInput { pressKey(Key.Back) }
        composeRule.waitForIdle()
        assertFalse(showWeb)
        composeRule.onNodeWithTag("tv_web_viewer_overlay").assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tvSystemReportOverlayDismissesOnBackAndEscapeKeys() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val context = RuntimeEnvironment.getApplication()
        val info = TvPreferencesStore.loadAboutInfo(context)
        var showReport by mutableStateOf(true)

        composeRule.setContent {
            TermuxTvTheme {
                if (showReport) {
                    TvSystemReportOverlay(
                        aboutInfo = info,
                        onDismiss = { showReport = false },
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_system_report_row_0")
            .assertIsDisplayed()
            .assertIsFocused()
            .performKeyInput { pressKey(Key.Escape) }
        composeRule.waitForIdle()
        assertFalse(showReport)
        composeRule.onNodeWithTag("tv_system_report_overlay").assertDoesNotExist()

        composeRule.runOnIdle { showReport = true }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tv_system_report_row_0")
            .assertIsDisplayed()
            .assertIsFocused()
            .performKeyInput { pressKey(Key.Back) }
        composeRule.waitForIdle()
        assertFalse(showReport)
        composeRule.onNodeWithTag("tv_system_report_overlay").assertDoesNotExist()
    }
}
