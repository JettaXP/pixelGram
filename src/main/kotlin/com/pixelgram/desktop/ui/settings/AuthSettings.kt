package com.pixelgram.desktop.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import com.pixelgram.desktop.ui.components.settingsScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import com.pixelgram.desktop.ui.components.expressive.PressListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.core.AppPaths
import com.pixelgram.desktop.core.I18n
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.ui.OnEscape
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.components.expressive.IconButton
import com.pixelgram.desktop.ui.components.expressive.TextButton
import com.pixelgram.desktop.ui.components.groupShapes
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.automirrored.filled.ArrowBack
import com.pixelgram.desktop.ui.icons.filled.Close
import com.pixelgram.desktop.ui.icons.outlined.Translate

private enum class AuthSettingsTab(val title: String) {
    General("General"),
    Proxy("Proxy"),
}

private enum class AuthSettingsPage { Main, Language }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthSettingsDialog(
    telegram: Telegram,
    settings: AppSettings,
    onDismiss: () -> Unit,
) {
    OnEscape {
        onDismiss()
        true
    }
    var tab by remember { mutableStateOf(AuthSettingsTab.General) }
    var page by remember { mutableStateOf(AuthSettingsPage.Main) }
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.widthIn(min = 380.dp, max = 460.dp).height(520.dp),
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(start = 24.dp, top = 16.dp, end = 8.dp),
                ) {
                    Text("Settings", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }
                PrimaryTabRow(selectedTabIndex = tab.ordinal, containerColor = androidx.compose.ui.graphics.Color.Transparent) {
                    AuthSettingsTab.entries.forEach { item ->
                        Tab(
                            selected = tab == item,
                            onClick = {
                                tab = item
                                page = AuthSettingsPage.Main
                            },
                            text = { Text(item.title) },
                        )
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth().settingsScroll(rememberScrollState()).padding(16.dp),
                ) {
                    when (tab) {
                        AuthSettingsTab.Proxy -> ProxySection(telegram, settings)
                        AuthSettingsTab.General -> when (page) {
                            AuthSettingsPage.Language -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { page = AuthSettingsPage.Main }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                    }
                                    Text("Language", style = MaterialTheme.typography.titleMedium)
                                }
                                LanguageSection(settings)
                            }
                            AuthSettingsPage.Main -> GeneralAuthSettings(settings) { page = AuthSettingsPage.Language }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                ) {
                    TextButton(onClick = onDismiss) { Text("Done") }
                }
            }
        }
    }
}

@Composable
private fun GeneralAuthSettings(settings: AppSettings, onOpenLanguage: () -> Unit) {
    val language = I18n.languages.firstOrNull { it.code == I18n.code }?.english ?: "English"
    SegmentedGroup {
        PressListItem(
            colors = com.pixelgram.desktop.ui.components.rowColors(),
            onClick = onOpenLanguage,
            shapes = groupShapes(0, 1),
            leadingContent = { Icon(Icons.Outlined.Translate, contentDescription = null) },
            trailingContent = {
                Text(language, color = MaterialTheme.colorScheme.primary)
            },
        ) {
            Text("Language")
        }
    }
    val rows = buildList {
        if (AppPaths.isWindows) {
            add(SwitchData("System accent color", "Follow the accent color from Windows personalization.", settings.systemAccent.value) { value: Boolean ->
                settings.systemAccent.value = value
                if (value) settings.wallpaperColors.value = false
            })
        }
        add(SwitchData("Show tray icon", "Keep pixelGram in the system tray when the window is closed.", settings.trayIcon.value) { value: Boolean -> settings.trayIcon.value = value })
        if (settings.trayIcon.value) {
            add(SwitchData("Use monochrome icon", if (AppPaths.isMac) "Applies after restarting pixelGram." else "Draw the tray icon in a single color that follows the theme.", settings.trayMonochrome.value) { value: Boolean -> settings.trayMonochrome.value = value })
        }
        if (!AppPaths.isMac) {
            add(SwitchData("Use system window frame", "Draw the window title bar with the system style instead of the pixelGram one.", !settings.customTitleBar.value) { value: Boolean -> settings.customTitleBar.value = !value })
        }
    }
    Header("Appearance and window")
    SegmentedGroup {
        rows.forEachIndexed { index, row ->
            SwitchRow(index, rows.size, row.title, row.subtitle, row.checked, row.onChange)
        }
    }
    Header("Interface scale")
    InterfaceScaleRows(settings)
}

private data class SwitchData(
    val title: String,
    val subtitle: String,
    val checked: Boolean,
    val onChange: (Boolean) -> Unit,
)
