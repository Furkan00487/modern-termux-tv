package com.termux.app.tv

import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Switch
import androidx.tv.material3.Text
import com.termux.R
import com.termux.shared.termux.TermuxConstants
import com.termux.shared.webkit.TermuxWebViewHelper

internal fun FocusRequester.requestFocusSafely() {
    try {
        requestFocus().let { }
    } catch (_: Throwable) {
    }
}

/**
 * Reusable Compose for TV dialog overlay host for terminal dialogs in {@link com.termux.app.TermuxActivity}.
 */
object TvStylingDialogHost {
    @JvmStatic
    fun show(
        composeView: ComposeView,
        onInstall: () -> Unit,
        onDismiss: () -> Unit,
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed,
        )
        composeView.visibility = View.VISIBLE
        composeView.setContent {
            TermuxTvTheme {
                TvStylingDialogOverlay(
                    onInstall = {
                        hide(composeView)
                        onInstall()
                    },
                    onDismiss = {
                        hide(composeView)
                        onDismiss()
                    },
                )
            }
        }
        composeView.requestFocus()
    }

    @JvmStatic
    fun showReportIssueConfirmation(
        composeView: ComposeView,
        onIncludeDebug: () -> Unit,
        onExcludeDebug: () -> Unit,
        onDismiss: () -> Unit,
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed,
        )
        composeView.visibility = View.VISIBLE
        composeView.setContent {
            TermuxTvTheme {
                TvReportIssueConfirmationOverlay(
                    onIncludeDebug = {
                        hide(composeView)
                        onIncludeDebug()
                    },
                    onExcludeDebug = {
                        hide(composeView)
                        onExcludeDebug()
                    },
                    onDismiss = {
                        hide(composeView)
                        onDismiss()
                    },
                )
            }
        }
        composeView.requestFocus()
    }

    @JvmStatic
    fun showKillSessionConfirmation(
        composeView: ComposeView,
        pid: Int,
        onConfirm: () -> Unit,
        onDismiss: () -> Unit,
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed,
        )
        composeView.visibility = View.VISIBLE
        composeView.setContent {
            TermuxTvTheme {
                TvKillSessionConfirmationOverlay(
                    pid = pid,
                    onConfirm = {
                        hide(composeView)
                        onConfirm()
                    },
                    onDismiss = {
                        hide(composeView)
                        onDismiss()
                    },
                )
            }
        }
        composeView.requestFocus()
    }

    @JvmStatic
    fun showWebFallback(
        composeView: ComposeView,
        title: String,
        url: String,
        onOpenInBrowser: (String) -> Unit,
        onClose: () -> Unit,
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed,
        )
        composeView.visibility = View.VISIBLE
        composeView.setContent {
            TermuxTvTheme {
                TvWebViewerContent(
                    initialTitle = title,
                    initialUrl = url,
                    onClose = {
                        hide(composeView)
                        onClose()
                    },
                    onOpenInBrowser = onOpenInBrowser,
                )
            }
        }
        composeView.requestFocus()
    }

    @JvmStatic
    fun showTerminalMenu(
        composeView: ComposeView,
        config: TvTerminalMenuConfig,
        onAction: (TvTerminalMenuAction) -> Unit,
        onToggleKeepScreenOn: () -> Boolean,
        onDismiss: () -> Unit,
        onAfterMenuClose: () -> Unit,
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed,
        )
        composeView.visibility = View.VISIBLE
        composeView.setContent {
            TermuxTvTheme {
                TvTerminalMenuOverlay(
                    config = config,
                    onAction = { action ->
                        hide(composeView)
                        onAction(action)
                        onAfterMenuClose()
                    },
                    onToggleKeepScreenOn = onToggleKeepScreenOn,
                    onDismiss = {
                        hide(composeView)
                        onDismiss()
                        onAfterMenuClose()
                    },
                )
            }
        }
        composeView.requestFocus()
    }

    @JvmStatic
    fun showUrlSelection(
        composeView: ComposeView,
        urls: List<String>,
        onOpenExternalUrl: (String) -> Unit,
        onDismiss: () -> Unit,
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed,
        )
        composeView.visibility = View.VISIBLE
        composeView.setContent {
            TermuxTvTheme {
                TvUrlSelectionOverlay(
                    urls = urls,
                    onOpenUrl = { url ->
                        if (TermuxWebViewHelper.isHttpOrHttpsUrl(url)) {
                            showWebViewer(
                                composeView = composeView,
                                title = url,
                                url = url,
                                onOpenInBrowser = onOpenExternalUrl,
                                onDismiss = onDismiss,
                            )
                        } else {
                            hide(composeView)
                            onOpenExternalUrl(url)
                            onDismiss()
                        }
                    },
                    onDismiss = {
                        hide(composeView)
                        onDismiss()
                    },
                )
            }
        }
        composeView.requestFocus()
    }

    @JvmStatic
    fun showWebViewer(
        composeView: ComposeView,
        title: String,
        url: String,
        onOpenInBrowser: (String) -> Unit,
        onDismiss: () -> Unit,
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed,
        )
        composeView.visibility = View.VISIBLE
        composeView.setContent {
            TermuxTvTheme {
                TvWebViewerOverlay(
                    initialTitle = title,
                    initialUrl = url,
                    onClose = {
                        hide(composeView)
                        onDismiss()
                    },
                    onOpenInBrowser = onOpenInBrowser,
                )
            }
        }
        composeView.requestFocus()
    }

    @JvmStatic
    fun hide(composeView: ComposeView?) {
        if (composeView == null) return
        composeView.setContent {}
        composeView.visibility = View.GONE
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TvStylingDialogOverlay(
    onInstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val installFocusRequester = remember { FocusRequester() }
    val stylingHost = remember {
        TermuxWebViewHelper.extractHostLabel(TermuxConstants.TERMUX_STYLING_FDROID_PACKAGE_URL)
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        installFocusRequester.requestFocusSafely()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .padding(48.dp)
            .focusProperties {
                onExit = { cancelFocusChange() }
            }
            .focusGroup()
            .onPreviewKeyEvent { event ->
                val isBackKey = event.key == Key.Back || event.key == Key.Escape
                when {
                    isBackKey && event.type == KeyEventType.KeyDown -> true

                    isBackKey && event.type == KeyEventType.KeyUp -> {
                        onDismiss()
                        true
                    }

                    else -> false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            colors = SurfaceDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
            tonalElevation = 8.dp,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .testTag("tv_styling_dialog_overlay"),
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        colors = SurfaceDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.action_style_terminal),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Text(
                    text = stringResource(R.string.error_styling_not_installed),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.widthIn(max = 560.dp),
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    colors = SurfaceDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "$stylingHost • ${TermuxConstants.TERMUX_STYLING_PACKAGE_NAME}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Button(
                        onClick = onInstall,
                        modifier = Modifier
                            .focusRequester(installFocusRequester)
                            .testTag("tv_styling_install_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_styling_install))
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("tv_styling_cancel_button"),
                    ) {
                        Text(text = stringResource(android.R.string.cancel))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun TvReportIssueConfirmationOverlay(
    onIncludeDebug: () -> Unit,
    onExcludeDebug: () -> Unit,
    onDismiss: () -> Unit,
) {
    val includeFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        includeFocusRequester.requestFocusSafely()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .padding(48.dp)
            .focusProperties {
                onExit = { cancelFocusChange() }
            }
            .focusGroup()
            .onPreviewKeyEvent { event ->
                val isBackKey = event.key == Key.Back || event.key == Key.Escape
                when {
                    isBackKey && event.type == KeyEventType.KeyDown -> true

                    isBackKey && event.type == KeyEventType.KeyUp -> {
                        onDismiss()
                        true
                    }

                    else -> false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            colors = SurfaceDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
            tonalElevation = 8.dp,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .testTag("tv_report_issue_confirm_overlay"),
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        colors = SurfaceDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BugReport,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.action_report_issue),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Text(
                    text = stringResource(R.string.msg_add_termux_debug_info),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.widthIn(max = 600.dp),
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    colors = SurfaceDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.report_confirm_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = onIncludeDebug,
                        modifier = Modifier
                            .focusRequester(includeFocusRequester)
                            .testTag("tv_report_confirm_include_debug_button"),
                    ) {
                        Text(text = stringResource(R.string.action_report_include_debug))
                    }

                    OutlinedButton(
                        onClick = onExcludeDebug,
                        modifier = Modifier.testTag("tv_report_confirm_exclude_debug_button"),
                    ) {
                        Text(text = stringResource(R.string.action_report_exclude_debug))
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("tv_report_confirm_cancel_button"),
                    ) {
                        Text(text = stringResource(R.string.action_report_cancel))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TvKillSessionConfirmationOverlay(
    pid: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cancelFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        cancelFocusRequester.requestFocusSafely()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .padding(48.dp)
            .focusProperties {
                onExit = { cancelFocusChange() }
            }
            .focusGroup()
            .onPreviewKeyEvent { event ->
                val isBackKey = event.key == Key.Back || event.key == Key.Escape
                when {
                    isBackKey && event.type == KeyEventType.KeyDown -> true

                    isBackKey && event.type == KeyEventType.KeyUp -> {
                        onDismiss()
                        true
                    }

                    else -> false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            colors = SurfaceDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
            tonalElevation = 8.dp,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .testTag("tv_kill_session_dialog_overlay"),
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        colors = SurfaceDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.title_kill_process_dialog),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Text(
                    text = stringResource(R.string.title_confirm_kill_process),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.widthIn(max = 560.dp),
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    colors = SurfaceDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.msg_kill_process_pid_badge, pid),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .focusRequester(cancelFocusRequester)
                            .testTag("tv_kill_session_cancel_button"),
                    ) {
                        Text(text = stringResource(android.R.string.cancel))
                    }

                    OutlinedButton(
                        onClick = onConfirm,
                        colors = OutlinedButtonDefaults.colors(
                            contentColor = MaterialTheme.colorScheme.error,
                            focusedContainerColor = MaterialTheme.colorScheme.error,
                            focusedContentColor = MaterialTheme.colorScheme.onError,
                            pressedContainerColor = MaterialTheme.colorScheme.error,
                            pressedContentColor = MaterialTheme.colorScheme.onError,
                        ),
                        modifier = Modifier.testTag("tv_kill_session_confirm_button"),
                    ) {
                        Text(text = stringResource(R.string.action_confirm_kill_process))
                    }
                }
            }
        }
    }
}

enum class TvTerminalMenuAction {
    SELECT_URL,
    SHARE_TRANSCRIPT,
    SHARE_SELECTED_TEXT,
    AUTOFILL_USERNAME,
    AUTOFILL_PASSWORD,
    RESET_TERMINAL,
    KILL_PROCESS,
    STYLING,
    HELP,
    SETTINGS,
    REPORT_ISSUE,
}

data class TvTerminalMenuConfig(
    val pid: Int,
    val isSessionRunning: Boolean,
    val hasSelectedText: Boolean,
    val autoFillEnabled: Boolean,
    val keepScreenOn: Boolean,
)

private data class TvTerminalMenuRow(
    val tag: String,
    val label: String,
    val icon: ImageVector,
    val action: TvTerminalMenuAction? = null,
    val enabled: Boolean = true,
    val isDestructive: Boolean = false,
    val isKeepScreenOnToggle: Boolean = false,
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TvTerminalMenuOverlay(
    config: TvTerminalMenuConfig,
    onAction: (TvTerminalMenuAction) -> Unit,
    onToggleKeepScreenOn: () -> Boolean,
    onDismiss: () -> Unit,
) {
    val firstItemFocusRequester = remember { FocusRequester() }
    var keepScreenOn by remember(config.keepScreenOn) { mutableStateOf(config.keepScreenOn) }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        firstItemFocusRequester.requestFocusSafely()
    }

    val rows = buildList {
        add(TvTerminalMenuRow("tv_more_menu_item_select_url", stringResource(R.string.action_select_url), Icons.Rounded.Link, TvTerminalMenuAction.SELECT_URL))
        add(TvTerminalMenuRow("tv_more_menu_item_share_transcript", stringResource(R.string.action_share_transcript), Icons.Rounded.Description, TvTerminalMenuAction.SHARE_TRANSCRIPT))
        if (config.hasSelectedText) {
            add(TvTerminalMenuRow("tv_more_menu_item_share_selected", stringResource(R.string.action_share_selected_text), Icons.Rounded.Share, TvTerminalMenuAction.SHARE_SELECTED_TEXT))
        }
        if (config.autoFillEnabled) {
            add(TvTerminalMenuRow("tv_more_menu_item_autofill_username", stringResource(R.string.action_autofill_username), Icons.Rounded.Person, TvTerminalMenuAction.AUTOFILL_USERNAME))
            add(TvTerminalMenuRow("tv_more_menu_item_autofill_password", stringResource(R.string.action_autofill_password), Icons.Rounded.Key, TvTerminalMenuAction.AUTOFILL_PASSWORD))
        }
        add(TvTerminalMenuRow("tv_more_menu_item_reset", stringResource(R.string.action_reset_terminal), Icons.Rounded.Refresh, TvTerminalMenuAction.RESET_TERMINAL))
        add(
            TvTerminalMenuRow(
                tag = "tv_more_menu_item_kill_process",
                label = stringResource(R.string.action_kill_process, config.pid),
                icon = Icons.Rounded.PowerSettingsNew,
                action = TvTerminalMenuAction.KILL_PROCESS,
                enabled = config.isSessionRunning,
                isDestructive = true,
            ),
        )
        add(TvTerminalMenuRow("tv_more_menu_item_style", stringResource(R.string.action_style_terminal), Icons.Rounded.Palette, TvTerminalMenuAction.STYLING))
        add(
            TvTerminalMenuRow(
                tag = "tv_more_menu_item_keep_screen_on",
                label = stringResource(R.string.action_toggle_keep_screen_on),
                icon = Icons.Rounded.BrightnessHigh,
                isKeepScreenOnToggle = true,
            ),
        )
        add(TvTerminalMenuRow("tv_more_menu_item_help", stringResource(R.string.action_open_help), Icons.AutoMirrored.Rounded.HelpOutline, TvTerminalMenuAction.HELP))
        add(TvTerminalMenuRow("tv_more_menu_item_settings", stringResource(R.string.action_open_settings), Icons.Rounded.Settings, TvTerminalMenuAction.SETTINGS))
        add(TvTerminalMenuRow("tv_more_menu_item_report_issue", stringResource(R.string.action_report_issue), Icons.Rounded.BugReport, TvTerminalMenuAction.REPORT_ISSUE))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        BackHandler(enabled = true) {
            onDismiss()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000))
                .padding(horizontal = 48.dp, vertical = 28.dp)
                .onPreviewKeyEvent { event ->
                    val isBackKey = event.key == Key.Back || event.key == Key.Escape
                    when {
                        isBackKey && event.type == KeyEventType.KeyDown -> true

                        isBackKey && event.type == KeyEventType.KeyUp -> {
                            onDismiss()
                            true
                        }

                        else -> false
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                colors = SurfaceDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .focusProperties {
                        onExit = { cancelFocusChange() }
                    }
                    .focusGroup()
                    .testTag("tv_more_menu_overlay"),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            colors = SurfaceDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreHoriz,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.title_more_menu_dialog),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        colors = SurfaceDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val noScale = ListItemDefaults.scale(
                                focusedScale = 1.0f,
                                pressedScale = 1.0f,
                                focusedSelectedScale = 1.0f,
                                pressedSelectedScale = 1.0f,
                            )
                            rows.forEachIndexed { idx, row ->
                                val itemModifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .let { base ->
                                        if (idx == 0) base.focusRequester(firstItemFocusRequester) else base
                                    }
                                    .testTag(row.tag)

                                when {
                                    row.isDestructive -> {
                                        ListItem(
                                            selected = false,
                                            enabled = row.enabled,
                                            onClick = { row.action?.let(onAction) },
                                            modifier = itemModifier,
                                            scale = noScale,
                                            colors = ListItemDefaults.colors(
                                                containerColor = MaterialTheme.colorScheme.error,
                                                contentColor = MaterialTheme.colorScheme.onError,
                                                focusedContainerColor = MaterialTheme.colorScheme.error,
                                                focusedContentColor = MaterialTheme.colorScheme.onError,
                                                pressedContainerColor = MaterialTheme.colorScheme.error,
                                                pressedContentColor = MaterialTheme.colorScheme.onError,
                                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                            border = ListItemDefaults.border(
                                                focusedBorder = Border(BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface)),
                                                pressedBorder = Border(BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface)),
                                            ),
                                            leadingContent = {
                                                Icon(
                                                    imageVector = row.icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            },
                                            headlineContent = {
                                                Text(
                                                    text = row.label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                    }

                                    row.isKeepScreenOnToggle -> {
                                        ListItem(
                                            selected = keepScreenOn,
                                            onClick = { keepScreenOn = onToggleKeepScreenOn() },
                                            modifier = itemModifier,
                                            scale = noScale,
                                            colors = ListItemDefaults.colors(
                                                containerColor = MaterialTheme.colorScheme.surface,
                                                contentColor = MaterialTheme.colorScheme.onSurface,
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            ),
                                            leadingContent = {
                                                Icon(
                                                    imageVector = row.icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            },
                                            headlineContent = {
                                                Text(
                                                    text = row.label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                            trailingContent = {
                                                Switch(
                                                    checked = keepScreenOn,
                                                    onCheckedChange = null,
                                                    modifier = Modifier.testTag("tv_more_menu_keep_screen_on_switch"),
                                                )
                                            },
                                        )
                                    }

                                    else -> {
                                        ListItem(
                                            selected = false,
                                            enabled = row.enabled,
                                            onClick = { row.action?.let(onAction) },
                                            modifier = itemModifier,
                                            scale = noScale,
                                            colors = ListItemDefaults.colors(
                                                containerColor = MaterialTheme.colorScheme.surface,
                                                contentColor = MaterialTheme.colorScheme.onSurface,
                                            ),
                                            leadingContent = {
                                                Icon(
                                                    imageVector = row.icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            },
                                            headlineContent = {
                                                Text(
                                                    text = row.label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("tv_more_menu_close_button"),
                        ) {
                            Text(text = stringResource(R.string.action_more_menu_close))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TvUrlSelectionOverlay(
    urls: List<String>,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val firstOpenFocusRequester = remember { FocusRequester() }
    val closeFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val noScale = OutlinedButtonDefaults.scale(
        focusedScale = 1.0f,
        pressedScale = 1.0f,
    )

    LaunchedEffect(urls) {
        withFrameNanos { }
        val target = if (urls.isEmpty()) closeFocusRequester else firstOpenFocusRequester
        target.requestFocusSafely()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        BackHandler(enabled = true) {
            onDismiss()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000))
                .focusProperties {
                    onExit = { cancelFocusChange() }
                }
                .focusGroup()
                .padding(horizontal = 40.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(min = 420.dp, max = 660.dp)
                    .heightIn(max = 540.dp)
                    .testTag("tv_url_selection_overlay"),
                shape = RoundedCornerShape(20.dp),
                colors = SurfaceDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                border = Border(
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.border),
                ),
                tonalElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = SurfaceDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (urls.isEmpty()) Icons.Rounded.LinkOff else Icons.Rounded.Link,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.action_select_url),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (urls.isNotEmpty()) {
                                Text(
                                    text = stringResource(R.string.title_select_url_dialog),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    if (urls.isEmpty()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tv_url_selection_empty"),
                            shape = RoundedCornerShape(14.dp),
                            colors = SurfaceDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.background,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            border = Border(
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.border.copy(alpha = 0.7f)),
                            ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LinkOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = stringResource(R.string.title_select_url_none_found),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            shape = RoundedCornerShape(14.dp),
                            colors = SurfaceDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.background,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            border = Border(
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.border.copy(alpha = 0.7f)),
                            ),
                        ) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                itemsIndexed(urls, key = { idx, url -> "$idx:$url" }) { idx, url ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = SurfaceDefaults.colors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        ),
                                        border = Border(
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.border.copy(alpha = 0.5f)),
                                        ),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Text(
                                                text = url,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("tv_url_selection_text_$idx"),
                                            )

                                            OutlinedButton(
                                                onClick = { onOpenUrl(url) },
                                                scale = noScale,
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                                colors = OutlinedButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    focusedContainerColor = MaterialTheme.colorScheme.primary,
                                                    focusedContentColor = MaterialTheme.colorScheme.onPrimary,
                                                    pressedContainerColor = MaterialTheme.colorScheme.primary,
                                                    pressedContentColor = MaterialTheme.colorScheme.onPrimary,
                                                ),
                                                modifier = Modifier
                                                    .then(
                                                        if (idx == 0) {
                                                            Modifier.focusRequester(firstOpenFocusRequester)
                                                        } else {
                                                            Modifier
                                                        },
                                                    )
                                                    .testTag("tv_url_selection_open_$idx"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = stringResource(R.string.action_open_url),
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            scale = noScale,
                            modifier = Modifier
                                .then(
                                    if (urls.isEmpty()) {
                                        Modifier.focusRequester(closeFocusRequester)
                                    } else {
                                        Modifier
                                    },
                                )
                                .testTag("tv_url_selection_close_button"),
                        ) {
                            Text(text = stringResource(R.string.action_more_menu_close))
                        }
                    }
                }
            }
        }
    }
}
