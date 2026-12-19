package com.termux.app.tv

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.IconButton
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Switch
import androidx.tv.material3.Text
import com.termux.R
import com.termux.shared.termux.settings.preferences.TermuxAPIAppSharedPreferences
import com.termux.shared.termux.settings.preferences.TermuxAppSharedPreferences
import com.termux.shared.termux.settings.preferences.TermuxFloatAppSharedPreferences
import com.termux.shared.termux.settings.preferences.TermuxTaskerAppSharedPreferences
import com.termux.shared.termux.settings.preferences.TermuxWidgetAppSharedPreferences
import com.termux.shared.webkit.TermuxWebViewHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class ActiveLogLevelPicker(
    val currentLevel: Int,
    val onSelect: (Int) -> Unit,
)

object TvSettingsHost {
    @JvmStatic
    fun attach(activity: ComponentActivity) {
        activity.setContent {
            TermuxTvTheme {
                TvSettingsScreen(onBack = { activity.finish() })
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TvSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { TermuxAppSharedPreferences.build(context, false) }
    val categories = remember(context) { TvPreferencesStore.buildAvailableCategories(context) }
    val logLevelOptions = remember(context) { TvPreferencesStore.buildLogLevelOptions(context) }
    val showDonate = remember(context) { TvPreferencesStore.shouldShowDonate(context) }

    var selectedSection by remember(categories) {
        mutableStateOf(categories.firstOrNull()?.section ?: SettingsSection.TERMUX_DEBUGGING)
    }
    var refreshRevision by remember { mutableIntStateOf(0) }
    var activePicker by remember { mutableStateOf<ActiveLogLevelPicker?>(null) }
    var showSystemReport by remember { mutableStateOf(false) }
    var activeWebPage by remember { mutableStateOf<TvWebPage?>(null) }
    var aboutInfo by remember { mutableStateOf<TvAboutInfo?>(null) }

    LaunchedEffect(context) {
        aboutInfo = withContext(Dispatchers.IO) {
            TvPreferencesStore.loadAboutInfo(context)
        }
    }

    val initialRailFocus = remember { FocusRequester() }
    val rightPaneFocus = remember(selectedSection) { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        initialRailFocus.requestFocusSafely()
    }

    BackHandler(enabled = activePicker == null && !showSystemReport && activeWebPage == null) {
        onBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .onPreviewKeyEvent { event ->
                val isBackKey = event.key == Key.Back || event.key == Key.Escape
                when {
                    isBackKey && event.type == KeyEventType.KeyDown -> true

                    isBackKey && event.type == KeyEventType.KeyUp -> {
                        onBack()
                        true
                    }

                    else -> false
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.onPreviewKeyEvent { event ->
                        when (event.key) {
                            Key.DirectionRight -> {
                                if (event.type == KeyEventType.KeyDown) {
                                    rightPaneFocus.requestFocusSafely()
                                }
                                true
                            }

                            Key.DirectionLeft, Key.DirectionUp -> true

                            else -> false
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_cancel),
                    )
                }
                Text(
                    text = stringResource(R.string.title_activity_termux_settings),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .width(300.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(categories, key = { _, item -> item.section.name }) { idx, item ->
                        val mod = Modifier
                            .let {
                                if (idx == 0) it.focusRequester(initialRailFocus) else it
                            }
                            .onPreviewKeyEvent { event ->
                                if (event.key == Key.DirectionRight) {
                                    if (event.type == KeyEventType.KeyDown) {
                                        rightPaneFocus.requestFocusSafely()
                                    }
                                    true
                                } else {
                                    false
                                }
                            }
                            .testTag("tv_settings_category_${item.section.name}")
                        ListItem(
                            selected = selectedSection == item.section,
                            onClick = { selectedSection = item.section },
                            modifier = mod,
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            headlineContent = {
                                Text(
                                    text = item.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            supportingContent = {
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    when (selectedSection) {
                        SettingsSection.TERMUX_DEBUGGING -> {
                            val currentLevel = remember(refreshRevision, prefs) {
                                prefs?.logLevel ?: 1
                            }
                            val toggles = remember(refreshRevision, prefs) {
                                if (prefs != null) {
                                    TvPreferencesStore.buildDebuggingToggles(context, prefs)
                                } else {
                                    emptyList()
                                }
                            }
                            SettingsToggleAndPickerPane(
                                currentLogLevelLabel = logLevelOptions.firstOrNull {
                                    it.value == currentLevel.toString()
                                }?.label ?: currentLevel.toString(),
                                onOpenLogLevel = if (prefs != null) {
                                    {
                                        activePicker = ActiveLogLevelPicker(currentLevel) { level ->
                                            TvPreferencesStore.setTermuxLogLevel(context, prefs, level)
                                            refreshRevision++
                                        }
                                    }
                                } else {
                                    null
                                },
                                toggles = toggles,
                                onToggle = { toggle ->
                                    if (prefs != null) {
                                        TvPreferencesStore.setBooleanPreference(
                                            prefs,
                                            toggle.key,
                                            !toggle.checked,
                                        )
                                        refreshRevision++
                                    }
                                },
                                firstFocusRequester = rightPaneFocus,
                            )
                        }

                        SettingsSection.TERMUX_TERMINAL_IO -> {
                            val toggles = remember(refreshRevision, prefs) {
                                if (prefs != null) {
                                    TvPreferencesStore.buildTerminalIoToggles(context, prefs)
                                } else {
                                    emptyList()
                                }
                            }
                            SettingsToggleAndPickerPane(
                                currentLogLevelLabel = null,
                                onOpenLogLevel = null,
                                toggles = toggles,
                                onToggle = { toggle ->
                                    if (prefs != null) {
                                        TvPreferencesStore.setBooleanPreference(
                                            prefs,
                                            toggle.key,
                                            !toggle.checked,
                                        )
                                        refreshRevision++
                                    }
                                },
                                firstFocusRequester = rightPaneFocus,
                            )
                        }

                        SettingsSection.TERMUX_TERMINAL_VIEW -> {
                            val toggles = remember(refreshRevision, prefs) {
                                if (prefs != null) {
                                    TvPreferencesStore.buildTerminalViewToggles(context, prefs)
                                } else {
                                    emptyList()
                                }
                            }
                            SettingsToggleAndPickerPane(
                                currentLogLevelLabel = null,
                                onOpenLogLevel = null,
                                toggles = toggles,
                                onToggle = { toggle ->
                                    if (prefs != null) {
                                        TvPreferencesStore.setBooleanPreference(
                                            prefs,
                                            toggle.key,
                                            !toggle.checked,
                                        )
                                        refreshRevision++
                                    }
                                },
                                firstFocusRequester = rightPaneFocus,
                            )
                        }

                        SettingsSection.ADDON_API,
                        SettingsSection.ADDON_FLOAT,
                        SettingsSection.ADDON_TASKER,
                        SettingsSection.ADDON_WIDGET,
                        -> {
                            val currentLevel = remember(selectedSection, refreshRevision) {
                                readAddonLogLevel(context, selectedSection)
                            }
                            SettingsToggleAndPickerPane(
                                currentLogLevelLabel = logLevelOptions.firstOrNull {
                                    it.value == currentLevel.toString()
                                }?.label ?: currentLevel.toString(),
                                onOpenLogLevel = {
                                    activePicker = ActiveLogLevelPicker(currentLevel) { level ->
                                        writeAddonLogLevel(context, selectedSection, level)
                                        refreshRevision++
                                    }
                                },
                                toggles = emptyList(),
                                onToggle = {},
                                firstFocusRequester = rightPaneFocus,
                            )
                        }

                        SettingsSection.ABOUT -> {
                            TvAboutPane(
                                aboutInfo = aboutInfo,
                                showDonate = showDonate,
                                onOpenReportOverlay = { showSystemReport = true },
                                onOpenUrl = { title, url ->
                                    if (TermuxWebViewHelper.isHttpOrHttpsUrl(url)) {
                                        activeWebPage = TvWebPage(title = title, url = url)
                                    } else {
                                        TvPreferencesStore.openExternalUrl(context, url)
                                    }
                                },
                                reportButtonFocus = rightPaneFocus,
                            )
                        }
                    }
                }
            }
        }

        val picker = activePicker
        if (picker != null) {
            LogLevelPickerOverlay(
                options = logLevelOptions,
                selectedValue = picker.currentLevel.toString(),
                onSelect = { level ->
                    picker.onSelect(level)
                    activePicker = null
                },
                onDismiss = { activePicker = null },
            )
        }

        if (showSystemReport) {
            TvSystemReportOverlay(
                aboutInfo = aboutInfo,
                onDismiss = { showSystemReport = false },
            )
        }

        val webPage = activeWebPage
        if (webPage != null) {
            TvWebViewerOverlay(
                initialTitle = webPage.title,
                initialUrl = webPage.url,
                onClose = { activeWebPage = null },
                onOpenInBrowser = { targetUrl ->
                    TvPreferencesStore.openExternalUrl(context, targetUrl)
                },
            )
        }
    }
}

@Composable
private fun SettingsToggleAndPickerPane(
    currentLogLevelLabel: String?,
    onOpenLogLevel: (() -> Unit)?,
    toggles: List<ToggleSettingState>,
    onToggle: (ToggleSettingState) -> Unit,
    firstFocusRequester: FocusRequester? = null,
) {
    val hasLogLevelItem = currentLogLevelLabel != null && onOpenLogLevel != null
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (hasLogLevelItem) {
            item(key = "log_level") {
                ListItem(
                    selected = false,
                    onClick = onOpenLogLevel,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .let {
                            if (firstFocusRequester != null) it.focusRequester(firstFocusRequester) else it
                        }
                        .testTag("tv_settings_log_level_item"),
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    headlineContent = {
                        Text(text = stringResource(R.string.termux_log_level_title))
                    },
                    supportingContent = {
                        Text(
                            text = currentLogLevelLabel,
                            style = MaterialTheme.typography.bodyMedium,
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
        }

        itemsIndexed(toggles, key = { _, item -> item.key }) { idx, toggle ->
            ListItem(
                selected = toggle.checked,
                onClick = { onToggle(toggle) },
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .let {
                        if (!hasLogLevelItem && idx == 0 && firstFocusRequester != null) {
                            it.focusRequester(firstFocusRequester)
                        } else {
                            it
                        }
                    },
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                headlineContent = {
                    Text(text = toggle.title)
                },
                supportingContent = {
                    Text(
                        text = toggle.summary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                trailingContent = {
                    Switch(
                        checked = toggle.checked,
                        onCheckedChange = null,
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LogLevelPickerOverlay(
    options: List<PickerOption>,
    selectedValue: String,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val selectedFocus = remember { FocusRequester() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BackHandler(enabled = true) {
            onDismiss()
        }

        LaunchedEffect(selectedValue, options) {
            withFrameNanos { }
            selectedFocus.requestFocusSafely()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000))
                .padding(horizontal = 48.dp, vertical = 32.dp)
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
                .testTag("tv_log_level_picker_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                colors = SurfaceDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .heightIn(max = 460.dp)
                    .focusProperties {
                        onExit = { cancelFocusChange() }
                    }
                    .focusGroup(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.tv_settings_choose_value),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        itemsIndexed(options, key = { _, option -> option.value }) { index, option ->
                            val isSelected = option.value == selectedValue
                            val itemMod = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .let {
                                    if (isSelected || (options.none { it.value == selectedValue } && index == 0)) {
                                        it.focusRequester(selectedFocus)
                                    } else {
                                        it
                                    }
                                }
                                .testTag("tv_log_level_option_${option.value}")
                            ListItem(
                                selected = isSelected,
                                onClick = {
                                    val parsed = option.value.toIntOrNull()
                                    if (parsed != null) onSelect(parsed)
                                },
                                modifier = itemMod,
                                scale = ListItemDefaults.scale(
                                    focusedScale = 1.0f,
                                    pressedScale = 1.0f,
                                ),
                                colors = ListItemDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                headlineContent = {
                                    Text(text = option.label)
                                },
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("tv_log_level_picker_cancel"),
                    ) {
                        Text(text = stringResource(R.string.action_cancel))
                    }
                }
            }
        }
    }
}

private fun readAddonLogLevel(context: Context, section: SettingsSection): Int = when (section) {
    SettingsSection.ADDON_API -> TermuxAPIAppSharedPreferences.build(context, false)?.getLogLevel(true) ?: 1
    SettingsSection.ADDON_FLOAT -> TermuxFloatAppSharedPreferences.build(context, false)?.getLogLevel(true) ?: 1
    SettingsSection.ADDON_TASKER -> TermuxTaskerAppSharedPreferences.build(context, false)?.getLogLevel(true) ?: 1
    SettingsSection.ADDON_WIDGET -> TermuxWidgetAppSharedPreferences.build(context, false)?.getLogLevel(true) ?: 1
    else -> 1
}

private fun writeAddonLogLevel(context: Context, section: SettingsSection, level: Int) {
    when (section) {
        SettingsSection.ADDON_API -> TermuxAPIAppSharedPreferences.build(context, false)?.setLogLevel(context, level, true)
        SettingsSection.ADDON_FLOAT -> TermuxFloatAppSharedPreferences.build(context, false)?.setLogLevel(context, level, true)
        SettingsSection.ADDON_TASKER -> TermuxTaskerAppSharedPreferences.build(context, false)?.setLogLevel(context, level, true)
        SettingsSection.ADDON_WIDGET -> TermuxWidgetAppSharedPreferences.build(context, false)?.setLogLevel(context, level, true)
        else -> Unit
    }
}
