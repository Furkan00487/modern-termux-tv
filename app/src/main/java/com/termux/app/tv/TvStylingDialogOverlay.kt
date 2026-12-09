package com.termux.app.tv

import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.termux.R
import com.termux.shared.termux.TermuxConstants
import com.termux.shared.webkit.TermuxWebViewHelper

/**
 * Reusable Compose for TV dialog overlay host for terminal dialogs in {@link com.termux.app.TermuxActivity}.
 */
object TvStylingDialogHost {
    @JvmStatic
    fun show(
        composeView: ComposeView,
        onInstall: () -> Unit,
        onDismiss: () -> Unit
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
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
                    }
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
        onDismiss: () -> Unit
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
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
                    }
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
        onDismiss: () -> Unit
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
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
                    }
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
        onClose: () -> Unit
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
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
                    onOpenInBrowser = onOpenInBrowser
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
    onDismiss: () -> Unit
) {
    val installFocusRequester = remember { FocusRequester() }
    val stylingHost = remember {
        TermuxWebViewHelper.extractHostLabel(TermuxConstants.TERMUX_STYLING_FDROID_PACKAGE_URL)
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { installFocusRequester.requestFocus() }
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
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            colors = SurfaceDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
            tonalElevation = 8.dp,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .testTag("tv_styling_dialog_overlay")
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        colors = SurfaceDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.action_style_terminal),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = stringResource(R.string.error_styling_not_installed),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.widthIn(max = 560.dp)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    colors = SurfaceDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$stylingHost • ${TermuxConstants.TERMUX_STYLING_PACKAGE_NAME}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = onInstall,
                        modifier = Modifier
                            .focusRequester(installFocusRequester)
                            .testTag("tv_styling_install_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_styling_install))
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("tv_styling_cancel_button")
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
    onDismiss: () -> Unit
) {
    val includeFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { includeFocusRequester.requestFocus() }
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
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            colors = SurfaceDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
            tonalElevation = 8.dp,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .testTag("tv_report_issue_confirm_overlay")
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        colors = SurfaceDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BugReport,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.action_report_issue),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = stringResource(R.string.msg_add_termux_debug_info),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.widthIn(max = 600.dp)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    colors = SurfaceDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.report_confirm_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onIncludeDebug,
                        modifier = Modifier
                            .focusRequester(includeFocusRequester)
                            .testTag("tv_report_confirm_include_debug_button")
                    ) {
                        Text(text = stringResource(R.string.action_report_include_debug))
                    }

                    OutlinedButton(
                        onClick = onExcludeDebug,
                        modifier = Modifier.testTag("tv_report_confirm_exclude_debug_button")
                    ) {
                        Text(text = stringResource(R.string.action_report_exclude_debug))
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("tv_report_confirm_cancel_button")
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
    onDismiss: () -> Unit
) {
    val cancelFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { cancelFocusRequester.requestFocus() }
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
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            colors = SurfaceDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
            tonalElevation = 8.dp,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .testTag("tv_kill_session_dialog_overlay")
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        colors = SurfaceDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.title_kill_process_dialog),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = stringResource(R.string.title_confirm_kill_process),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.widthIn(max = 560.dp)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    colors = SurfaceDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.border)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.msg_kill_process_pid_badge, pid),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .focusRequester(cancelFocusRequester)
                            .testTag("tv_kill_session_cancel_button")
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
                            pressedContentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.testTag("tv_kill_session_confirm_button")
                    ) {
                        Text(text = stringResource(R.string.action_confirm_kill_process))
                    }
                }
            }
        }
    }
}
