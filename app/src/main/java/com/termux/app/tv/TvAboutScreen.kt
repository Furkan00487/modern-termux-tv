package com.termux.app.tv

import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.IconButton
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.termux.BuildConfig
import com.termux.R
import com.termux.shared.termux.TermuxConstants
import com.termux.shared.webkit.TermuxWebViewHelper

private data class TvAboutLinkItem(
    val title: String,
    val summary: String,
    val url: String,
    val testTag: String? = null,
)

@Composable
fun TvAboutPane(
    aboutInfo: TvAboutInfo?,
    showDonate: Boolean,
    onOpenReportOverlay: () -> Unit,
    onOpenUrl: (title: String, url: String) -> Unit,
    modifier: Modifier = Modifier,
    reportButtonFocus: FocusRequester? = null,
) {
    val versionName = aboutInfo?.versionName ?: BuildConfig.VERSION_NAME
    val versionCode = aboutInfo?.versionCode ?: BuildConfig.VERSION_CODE.toString()
    val abiLabel = aboutInfo?.primaryAbi?.takeIf { it.isNotBlank() && it != "unknown" }

    val releaseTitle = stringResource(
        R.string.tv_settings_about_release_notes,
        TermuxConstants.MODERN_TERMUX_VARIANT_NAME,
    )
    val releaseSummary = stringResource(
        R.string.tv_settings_about_release_notes_summary,
        TermuxConstants.MODERN_TERMUX_GITHUB_RELEASES_URL.removePrefix("https://"),
    )

    val projectLinks = buildList {
        add(
            TvAboutLinkItem(
                title = TermuxConstants.MODERN_TERMUX_VARIANT_NAME,
                summary = stringResource(
                    R.string.tv_settings_about_active_repo_summary,
                    TermuxConstants.MODERN_TERMUX_GITHUB_REPO_URL.removePrefix("https://"),
                ),
                url = TermuxConstants.MODERN_TERMUX_GITHUB_REPO_URL,
                testTag = "tv_about_active_repo",
            ),
        )
        add(
            TvAboutLinkItem(
                title = stringResource(
                    R.string.tv_settings_about_report_issue,
                    TermuxConstants.MODERN_TERMUX_VARIANT_NAME,
                ),
                summary = stringResource(
                    R.string.tv_settings_about_report_issue_summary,
                    TermuxConstants.MODERN_TERMUX_GITHUB_ISSUES_REPO_URL.removePrefix("https://"),
                ),
                url = TermuxConstants.MODERN_TERMUX_GITHUB_ISSUES_REPO_URL,
                testTag = "tv_about_report_issue",
            ),
        )
        TvPreferencesStore.siblingModernTermuxRepos().forEach { (appName, url) ->
            add(
                TvAboutLinkItem(
                    title = appName,
                    summary = stringResource(
                        R.string.tv_settings_about_sibling_repo_summary,
                        url.removePrefix("https://"),
                    ),
                    url = url,
                ),
            )
        }
        val licenseUrl = "${TermuxConstants.MODERN_TERMUX_GITHUB_REPO_URL}/blob/master/LICENSE"
        val noticeUrl = "${TermuxConstants.MODERN_TERMUX_GITHUB_REPO_URL}/blob/master/NOTICE"
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_license_title),
                summary = stringResource(
                    R.string.tv_settings_about_license_summary,
                    licenseUrl.removePrefix("https://"),
                ),
                url = licenseUrl,
                testTag = "tv_about_license_link",
            ),
        )
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_notice_title),
                summary = stringResource(
                    R.string.tv_settings_about_notice_summary,
                    noticeUrl.removePrefix("https://"),
                ),
                url = noticeUrl,
                testTag = "tv_about_notice_link",
            ),
        )
    }

    val upstreamLinks = buildList {
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_docs_title),
                summary = stringResource(R.string.tv_settings_about_docs_summary),
                url = TermuxConstants.TERMUX_DOCS_URL,
                testTag = "tv_about_docs_link",
            ),
        )
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_legacy_wiki_title),
                summary = stringResource(R.string.tv_settings_about_legacy_wiki_summary),
                url = TermuxConstants.TERMUX_LEGACY_WIKI_URL,
                testTag = "tv_about_legacy_wiki_link",
            ),
        )
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_packages_wiki_title),
                summary = stringResource(R.string.tv_settings_about_packages_wiki_summary),
                url = TermuxConstants.TERMUX_PACKAGES_GITHUB_WIKI_REPO_URL,
                testTag = "tv_about_packages_wiki_link",
            ),
        )
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_upstream_title),
                summary = TermuxConstants.TERMUX_GITHUB_REPO_URL,
                url = TermuxConstants.TERMUX_GITHUB_REPO_URL,
            ),
        )
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_upstream_issues_title),
                summary = TermuxConstants.TERMUX_GITHUB_ISSUES_REPO_URL,
                url = TermuxConstants.TERMUX_GITHUB_ISSUES_REPO_URL,
                testTag = "tv_about_upstream_issues_link",
            ),
        )
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_packages_title),
                summary = TermuxConstants.TERMUX_PACKAGES_GITHUB_REPO_URL,
                url = TermuxConstants.TERMUX_PACKAGES_GITHUB_REPO_URL,
            ),
        )
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_reddit_title),
                summary = stringResource(R.string.tv_settings_about_reddit_summary),
                url = TermuxConstants.TERMUX_REDDIT_SUBREDDIT_URL,
            ),
        )
        add(
            TvAboutLinkItem(
                title = stringResource(R.string.tv_settings_about_support_email_title),
                summary = stringResource(R.string.tv_settings_about_support_email_summary),
                url = TermuxConstants.TERMUX_SUPPORT_EMAIL_MAILTO_URL,
            ),
        )
        if (showDonate) {
            add(
                TvAboutLinkItem(
                    title = stringResource(R.string.tv_settings_about_donate_upstream_title),
                    summary = stringResource(R.string.tv_settings_about_donate_summary),
                    url = TermuxConstants.TERMUX_DONATE_URL,
                ),
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("tv_about_list"),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "tv_about_hero") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                colors = SurfaceDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(16.dp),
                    )
                    .testTag("tv_about_hero_card"),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_modern_termux_logo),
                            contentDescription = aboutInfo?.variantName ?: TermuxConstants.MODERN_TERMUX_VARIANT_NAME,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("tv_about_hero_logo"),
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = aboutInfo?.variantName ?: TermuxConstants.MODERN_TERMUX_VARIANT_NAME,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (!abiLabel.isNullOrBlank()) {
                                    "v$versionName ($versionCode) · $abiLabel · GPLv3"
                                } else {
                                    "v$versionName ($versionCode) · GPLv3"
                                },
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.tv_settings_about_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Button(
                        onClick = onOpenReportOverlay,
                        modifier = Modifier
                            .let {
                                if (reportButtonFocus != null) it.focusRequester(reportButtonFocus) else it
                            }
                            .testTag("tv_about_view_system_report"),
                    ) {
                        Text(text = stringResource(R.string.tv_settings_about_view_system_report))
                    }
                }
            }
        }

        item(key = "tv_about_header_version") {
            TvGroupHeader(text = stringResource(R.string.tv_settings_about_group_version_system))
        }

        item(key = "tv_about_release_notes") {
            TvAboutLinkRow(
                title = releaseTitle,
                summary = releaseSummary,
                onClick = { onOpenUrl(releaseTitle, TermuxConstants.MODERN_TERMUX_GITHUB_RELEASES_URL) },
                modifier = Modifier.testTag("tv_about_release_notes"),
            )
        }

        item(key = "tv_about_header_project") {
            TvGroupHeader(text = stringResource(R.string.tv_settings_about_group_project))
        }

        itemsIndexed(projectLinks, key = { idx, item -> "proj_${idx}_${item.url}" }) { _, item ->
            TvAboutLinkRow(
                title = item.title,
                summary = item.summary,
                onClick = { onOpenUrl(item.title, item.url) },
                modifier = item.testTag?.let { Modifier.testTag(it) } ?: Modifier,
            )
        }

        item(key = "tv_about_header_upstream") {
            TvGroupHeader(text = stringResource(R.string.tv_settings_about_group_upstream))
        }

        itemsIndexed(upstreamLinks, key = { idx, item -> "up_${idx}_${item.url}" }) { _, item ->
            TvAboutLinkRow(
                title = item.title,
                summary = item.summary,
                onClick = { onOpenUrl(item.title, item.url) },
                modifier = item.testTag?.let { Modifier.testTag(it) } ?: Modifier,
            )
        }
    }
}

@Composable
private fun TvGroupHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun TvAboutLinkRow(
    title: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        selected = false,
        onClick = onClick,
        modifier = modifier.widthIn(max = 680.dp),
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        headlineContent = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
            )
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TvSystemReportOverlay(
    aboutInfo: TvAboutInfo?,
    onDismiss: () -> Unit,
) {
    val reportStartFocus = remember { FocusRequester() }
    val markdownFocus = remember { FocusRequester() }
    var showMarkdown by remember { mutableStateOf(false) }
    var requestedSummaryFocus by remember { mutableStateOf(false) }

    val fallbackReport = "${TermuxConstants.MODERN_TERMUX_VARIANT_NAME} v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
    val reportText = aboutInfo?.markdownReport ?: fallbackReport

    val reportShape = RoundedCornerShape(12.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BackHandler(enabled = true) {
            onDismiss()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xDD000000))
                .padding(horizontal = 36.dp, vertical = 20.dp)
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
                }
                .testTag("tv_system_report_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                colors = SurfaceDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .focusProperties {
                        onExit = { cancelFocusChange() }
                    }
                    .focusGroup(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.tv_settings_about_report_dialog_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    if (showMarkdown) {
                                        requestedSummaryFocus = false
                                    }
                                    showMarkdown = !showMarkdown
                                },
                                modifier = Modifier.testTag("tv_system_report_mode_toggle"),
                            ) {
                                Text(
                                    text = stringResource(
                                        if (showMarkdown) {
                                            R.string.tv_settings_about_report_mode_summary
                                        } else {
                                            R.string.tv_settings_about_report_mode_markdown
                                        },
                                    ),
                                )
                            }
                            Button(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("tv_system_report_close"),
                            ) {
                                Text(text = stringResource(R.string.tv_settings_close))
                            }
                        }
                    }

                    if (showMarkdown || aboutInfo == null) {
                        val vScroll = rememberScrollState()
                        val hScroll = rememberScrollState()
                        var markdownFocused by remember { mutableStateOf(false) }

                        LaunchedEffect(Unit) {
                            withFrameNanos { }
                            markdownFocus.requestFocusSafely()
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(min = 160.dp)
                                .clip(reportShape)
                                .background(MaterialTheme.colorScheme.background, reportShape)
                                .border(
                                    width = if (markdownFocused) 2.dp else 1.dp,
                                    color = if (markdownFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.border,
                                    shape = reportShape,
                                )
                                .focusRequester(markdownFocus)
                                .onFocusChanged { markdownFocused = it.isFocused }
                                .focusable()
                                .onPreviewKeyEvent { event ->
                                    if (event.type == KeyEventType.KeyDown) {
                                        when (event.key) {
                                            Key.DirectionDown -> {
                                                if (vScroll.value < vScroll.maxValue) {
                                                    vScroll.dispatchRawDelta(140f)
                                                    true
                                                } else {
                                                    false
                                                }
                                            }

                                            Key.DirectionUp -> {
                                                if (vScroll.value > 0) {
                                                    vScroll.dispatchRawDelta(-140f)
                                                    true
                                                } else {
                                                    false
                                                }
                                            }

                                            Key.DirectionRight -> {
                                                if (hScroll.value < hScroll.maxValue) {
                                                    hScroll.dispatchRawDelta(140f)
                                                    true
                                                } else {
                                                    false
                                                }
                                            }

                                            Key.DirectionLeft -> {
                                                if (hScroll.value > 0) {
                                                    hScroll.dispatchRawDelta(-140f)
                                                    true
                                                } else {
                                                    false
                                                }
                                            }

                                            else -> false
                                        }
                                    } else {
                                        false
                                    }
                                }
                                .padding(14.dp)
                                .testTag("tv_system_report_markdown_box"),
                        ) {
                            Text(
                                text = reportText,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier
                                    .verticalScroll(vScroll)
                                    .horizontalScroll(hScroll),
                            )
                        }
                    } else {
                        val rows = listOfNotNull(
                            stringResource(R.string.tv_settings_about_field_variant) to aboutInfo.variantName,
                            stringResource(R.string.tv_settings_about_field_package) to aboutInfo.packageName,
                            stringResource(R.string.tv_settings_about_field_version) to "${aboutInfo.versionName} (${aboutInfo.versionCode})",
                            stringResource(R.string.tv_settings_about_field_bootstrap) to "${aboutInfo.packageVariant} / ${aboutInfo.packageManager}",
                            stringResource(R.string.tv_settings_about_field_uid_sdk) to "${aboutInfo.uid} / API ${aboutInfo.targetSdk}",
                            stringResource(R.string.tv_settings_about_field_build_type) to if (aboutInfo.debuggable) "debug" else "release",
                            aboutInfo.apkRelease.takeIf {
                                it.isNotBlank() && !it.equals("unknown", ignoreCase = true)
                            }?.let {
                                stringResource(R.string.tv_settings_about_field_apk_release) to it
                            },
                            stringResource(R.string.tv_settings_about_field_sha256) to aboutInfo.signingSha256,
                            stringResource(R.string.tv_settings_about_field_selinux) to aboutInfo.seContext,
                            stringResource(R.string.tv_settings_about_field_device) to aboutInfo.deviceModel,
                            stringResource(R.string.tv_settings_about_field_android) to aboutInfo.androidVersion,
                            aboutInfo.securityPatch?.let {
                                stringResource(R.string.tv_settings_about_field_security_patch) to it
                            },
                            stringResource(R.string.tv_settings_about_field_abis) to aboutInfo.abiList,
                            aboutInfo.filesDirWarning?.let {
                                stringResource(R.string.tv_settings_about_field_files_warning) to it
                            },
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(min = 160.dp)
                                .clip(reportShape)
                                .background(MaterialTheme.colorScheme.background, reportShape)
                                .border(1.dp, MaterialTheme.colorScheme.border, reportShape),
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tv_system_report_summary_list"),
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                itemsIndexed(rows) { idx, (label, value) ->
                                    if (idx == 0 && !requestedSummaryFocus) {
                                        LaunchedEffect(Unit) {
                                            requestedSummaryFocus = true
                                            withFrameNanos { }
                                            reportStartFocus.requestFocusSafely()
                                        }
                                    }
                                    val rowModifier = Modifier
                                        .let {
                                            if (idx == 0) it.focusRequester(reportStartFocus) else it
                                        }
                                        .testTag("tv_system_report_row_$idx")
                                    ListItem(
                                        selected = false,
                                        onClick = {},
                                        modifier = rowModifier,
                                        scale = ListItemDefaults.scale(
                                            focusedScale = 1.0f,
                                            pressedScale = 1.0f,
                                        ),
                                        colors = ListItemDefaults.colors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            focusedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            focusedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        ),
                                        border = ListItemDefaults.border(
                                            focusedBorder = Border(
                                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                                shape = RoundedCornerShape(10.dp),
                                            ),
                                        ),
                                        headlineContent = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        },
                                        supportingContent = {
                                            Text(
                                                text = value,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 13.sp,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TvWebViewerOverlay(
    initialTitle: String,
    initialUrl: String,
    onClose: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        TvWebViewerContent(
            initialTitle = initialTitle,
            initialUrl = initialUrl,
            onClose = onClose,
            onOpenInBrowser = onOpenInBrowser,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TvWebViewerContent(
    initialTitle: String,
    initialUrl: String,
    onClose: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val latestOnOpenInBrowser by rememberUpdatedState(onOpenInBrowser)
    var currentUrl by remember { mutableStateOf(initialUrl) }
    var pageTitle by remember { mutableStateOf(initialTitle) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    val closeFocus = remember { FocusRequester() }

    val webView = remember(context) {
        WebView(context).apply {
            TermuxWebViewHelper.configureWebView(
                this,
                object : TermuxWebViewHelper.Callback {
                    override fun onPageStarted(url: String?, webCanGoBack: Boolean) {
                        if (!url.isNullOrBlank()) currentUrl = url
                        canGoBack = webCanGoBack
                    }

                    override fun onPageFinished(url: String?, webCanGoBack: Boolean) {
                        if (!url.isNullOrBlank()) currentUrl = url
                        canGoBack = webCanGoBack
                        loadProgress = 100
                    }

                    override fun onProgressChanged(progress: Int) {
                        loadProgress = progress
                    }

                    override fun onReceivedTitle(title: String) {
                        pageTitle = title
                    }

                    override fun onOpenExternalUrl(url: String) {
                        latestOnOpenInBrowser(url)
                    }
                },
            )
        }
    }

    LaunchedEffect(webView, initialUrl, initialTitle) {
        currentUrl = initialUrl
        pageTitle = initialTitle
        loadProgress = 0
        canGoBack = webView.canGoBack()
        webView.loadUrl(initialUrl)
    }

    DisposableEffect(webView) {
        onDispose {
            try {
                webView.stopLoading()
                webView.destroy()
            } catch (_: Throwable) {
            }
        }
    }

    BackHandler(enabled = true) {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            onClose()
        }
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        closeFocus.requestFocusSafely()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .focusProperties {
                onExit = { cancelFocusChange() }
            }
            .focusGroup()
            .onPreviewKeyEvent { event ->
                val isBackKey = event.key == Key.Back || event.key == Key.Escape
                when {
                    isBackKey && event.type == KeyEventType.KeyDown -> true

                    isBackKey && event.type == KeyEventType.KeyUp -> {
                        if (webView.canGoBack()) {
                            webView.goBack()
                        } else {
                            onClose()
                        }
                        true
                    }

                    else -> false
                }
            }
            .testTag("tv_web_viewer_overlay"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconButton(
                onClick = {
                    if (webView.canGoBack()) {
                        webView.goBack()
                    } else {
                        onClose()
                    }
                },
                modifier = Modifier
                    .focusRequester(closeFocus)
                    .testTag("tv_web_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.tv_settings_back),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = pageTitle.ifBlank { initialTitle },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val hostLabel = remember(currentUrl) {
                    TermuxWebViewHelper.extractHostLabel(currentUrl)
                }
                Text(
                    text = hostLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            OutlinedButton(
                onClick = { latestOnOpenInBrowser(currentUrl) },
                modifier = Modifier.testTag("tv_web_open_in_browser"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.tv_settings_web_open_in_browser),
                    maxLines = 1,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(MaterialTheme.colorScheme.border),
        ) {
            if (loadProgress in 1..99) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(loadProgress / 100f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }

        AndroidView(
            factory = { webView },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        )
    }
}
