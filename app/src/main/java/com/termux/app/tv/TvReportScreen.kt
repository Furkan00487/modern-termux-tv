package com.termux.app.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.IconButton
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.termux.R

internal data class TvReportSection(
    val id: String,
    val title: String,
    val body: String
)

/** Splits a CommonMark diagnostic report into heading sections while ignoring fenced code blocks. */
internal fun parseTvReportSections(markdown: String, fallbackTitle: String): List<TvReportSection> {
    if (markdown.isBlank()) return emptyList()

    val sections = mutableListOf<TvReportSection>()
    var currentTitle = fallbackTitle
    val currentLines = mutableListOf<String>()
    var openFenceChar: Char? = null
    var openFenceLen = 0

    fun flushSection() {
        val cleaned = currentLines.joinToString("\n").trim()
        if (cleaned.isNotEmpty()) {
            val sectionIndex = sections.size
            sections.add(
                TvReportSection(
                    id = "tv_section_${sectionIndex}_${currentTitle.hashCode()}",
                    title = currentTitle,
                    body = stripTvOuterFence(cleaned)
                )
            )
        }
        currentLines.clear()
    }

    for (line in markdown.lineSequence()) {
        val trimmed = line.trimStart()
        val fenceChar = trimmed.firstOrNull()?.takeIf { it == '`' || it == '~' }
        if (fenceChar != null) {
            val fenceLen = trimmed.takeWhile { it == fenceChar }.length
            if (fenceLen >= 3) {
                if (openFenceChar == null) {
                    openFenceChar = fenceChar
                    openFenceLen = fenceLen
                } else if (openFenceChar == fenceChar && fenceLen >= openFenceLen && trimmed.drop(fenceLen).isBlank()) {
                    openFenceChar = null
                    openFenceLen = 0
                }
            }
        }

        if (openFenceChar == null) {
            when {
                trimmed == "##" -> {
                    flushSection()
                    currentTitle = fallbackTitle
                    continue
                }
                trimmed.startsWith("## ") -> {
                    flushSection()
                    currentTitle = trimmed.removePrefix("## ").trim().ifEmpty { fallbackTitle }
                    continue
                }
            }
        }
        currentLines.add(line)
    }

    flushSection()
    return sections
}

private fun stripTvOuterFence(block: String): String {
    val lines = block.lines()
    if (lines.size < 2) return block
    val first = lines.first().trim()
    val last = lines.last().trim()
    val fenceChar = first.firstOrNull()?.takeIf { it == '`' || it == '~' } ?: return block
    val fenceLen = first.takeWhile { it == fenceChar }.length
    val isClosing = last.length >= fenceLen && last.all { it == fenceChar }
    return if (fenceLen >= 3 && isClosing) {
        lines.subList(1, lines.size - 1).joinToString("\n").trimEnd()
    } else {
        block
    }
}

@Composable
fun TvReportScreen(
    title: String,
    subtitle: String?,
    previewMarkdown: String,
    isTruncated: Boolean,
    saveFilePath: String?,
    onBack: () -> Unit,
    onCopyFullReport: () -> Unit,
    onCopySection: (String) -> Unit,
    onShareFullReport: () -> Unit,
    onSaveToFile: () -> Unit
) {
    val primaryActionFocus = remember { FocusRequester() }
    var showRawMarkdown by remember { mutableStateOf(false) }
    val fallbackSectionTitle = stringResource(R.string.title_report_text)
    val sections = remember(previewMarkdown, fallbackSectionTitle) {
        parseTvReportSections(previewMarkdown, fallbackSectionTitle)
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { primaryActionFocus.requestFocus() }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        colors = SurfaceDefaults.colors(
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("tv_report_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.tv_settings_close)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val metaLine = subtitle ?: stringResource(R.string.report_section_badge)
                        Text(
                            text = metaLine,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onCopyFullReport,
                        modifier = Modifier
                            .focusRequester(primaryActionFocus)
                            .testTag("tv_report_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.report_action_copy))
                    }

                    OutlinedButton(
                        onClick = onShareFullReport,
                        modifier = Modifier.testTag("tv_report_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.report_action_share))
                    }

                    if (!saveFilePath.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = onSaveToFile,
                            modifier = Modifier.testTag("tv_report_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = stringResource(R.string.report_action_save))
                        }
                    }

                    OutlinedButton(
                        onClick = { showRawMarkdown = !showRawMarkdown },
                        modifier = Modifier.testTag("tv_report_mode_toggle")
                    ) {
                        Text(
                            text = stringResource(
                                if (showRawMarkdown) {
                                    R.string.report_mode_sections
                                } else {
                                    R.string.report_mode_markdown
                                }
                            )
                        )
                    }
                }
            }

            if (!saveFilePath.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.report_save_target_label, saveFilePath),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isTruncated) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    colors = SurfaceDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = Border(BorderStroke(1.dp, MaterialTheme.colorScheme.error)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tv_report_truncated_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.report_truncated_notice),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (showRawMarkdown || sections.isEmpty()) {
                TvReportMarkdownBox(
                    markdown = previewMarkdown,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("tv_report_raw_markdown_box")
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("tv_report_section_list"),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(
                        items = sections,
                        key = { _, section -> section.id },
                        contentType = { _, _ -> "tv_report_section" }
                    ) { index, section ->
                        TvReportSectionCard(
                            section = section,
                            onCopy = { onCopySection(section.body) },
                            modifier = Modifier.testTag("tv_report_section_$index")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvReportSectionCard(
    section: TvReportSection,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(14.dp)
    var sectionFocused by remember { mutableStateOf(false) }

    Surface(
        shape = cardShape,
        colors = SurfaceDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = Border(
            BorderStroke(
                width = if (sectionFocused) 2.dp else 1.dp,
                color = if (sectionFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.border
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { sectionFocused = it.hasFocus }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BugReport,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onCopy,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.report_action_copy))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.border, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = section.body,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                )
            }
        }
    }
}

@Composable
private fun TvReportMarkdownBox(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val reportShape = RoundedCornerShape(12.dp)
    val vScroll = rememberScrollState()
    val hScroll = rememberScrollState()
    var markdownFocused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .heightIn(min = 160.dp)
            .clip(reportShape)
            .background(MaterialTheme.colorScheme.background, reportShape)
            .border(
                width = if (markdownFocused) 2.dp else 1.dp,
                color = if (markdownFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.border,
                shape = reportShape
            )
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
    ) {
        Text(
            text = markdown,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .verticalScroll(vScroll)
                .horizontalScroll(hScroll)
        )
    }
}
