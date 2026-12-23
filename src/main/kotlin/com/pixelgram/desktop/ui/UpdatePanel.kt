package com.pixelgram.desktop.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.outlined.SystemUpdate
import com.pixelgram.desktop.ui.components.expressive.AlertDialog
import com.pixelgram.desktop.ui.components.expressive.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.pixelgram.desktop.ui.components.expressive.OutlinedButton
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.BuildConfig
import com.pixelgram.desktop.core.UpdateState
import com.pixelgram.desktop.core.Updater
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

@Composable
fun UpdatePanel(onBeforeExit: () -> Unit, modifier: Modifier = Modifier, showActions: Boolean = true) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val build = if (BuildConfig.COMMIT != "dev") "${BuildConfig.VERSION} (${BuildConfig.COMMIT.take(7)})" else "${BuildConfig.VERSION} (dev build)"
        Text(com.pixelgram.desktop.core.tr("Installed: {build}").replace("{build}", build), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        when (val state = Updater.state) {
            UpdateState.Idle -> Unit
            UpdateState.Checking -> Text("Checking…")
            UpdateState.UpToDate -> Text("You have the latest nightly.")
            UpdateState.Unavailable -> Text("Updates are unavailable right now.")
            UpdateState.Building -> Text("A new version is being built. Try again in a few minutes.")
            is UpdateState.Available -> Text(
                state.version?.let { com.pixelgram.desktop.core.tr("pixelGram {version} is out ({commit})").replace("{version}", it).replace("{commit}", state.commit) }
                    ?: com.pixelgram.desktop.core.tr("New nightly {commit} is out").replace("{commit}", state.commit),
                style = MaterialTheme.typography.titleMedium,
            )
            is UpdateState.Downloading -> {
                Text(com.pixelgram.desktop.core.tr("Downloading {name}… {percent}%").replace("{name}", state.version?.let { "pixelGram $it" } ?: state.asset.name).replace("{percent}", (Updater.progress * 100).toInt().toString()))
                LinearWavyProgressIndicator(progress = { Updater.progress }, modifier = Modifier.fillMaxWidth())
            }
            is UpdateState.Ready -> {
                Text(com.pixelgram.desktop.core.tr("Downloaded {file}.").replace("{file}", state.file.name))
                state.manual?.let { step ->
                    Text(step, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            is UpdateState.Failed -> Text(state.message, color = MaterialTheme.colorScheme.error)
        }
        if (showActions) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { UpdateActions(onBeforeExit) }
    }
}

@Composable
fun UpdateActions(onBeforeExit: () -> Unit) {
    when (val state = Updater.state) {
        is UpdateState.Available -> Button(onClick = Updater::download) { Text("Download") }
        is UpdateState.Ready -> {
            if (state.manual == null) {
                Button(onClick = { Updater.install(onBeforeExit) }) { Text("Update") }
            } else {
                if (state.file.name.endsWith(".pkg.tar.zst")) {
                    Button(onClick = { Updater.install(onBeforeExit) }) { Text("Update") }
                    OutlinedButton(onClick = {
                        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(Updater.manualStep(state.file).orEmpty()), null)
                    }) { Text("Copy command") }
                } else {
                    Button(onClick = { Updater.openFolder(state.file.parentFile) }) { Text("Show file") }
                }
            }
        }
        is UpdateState.Downloading, UpdateState.Checking -> Unit
        else -> OutlinedButton(onClick = Updater::check, enabled = Updater.enabled) { Text("Check for updates") }
    }
}

@Composable
fun UpdateDialog(onBeforeExit: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.SystemUpdate, contentDescription = null) },
        title = { Text("Update") },
        text = { UpdatePanel(onBeforeExit, showActions = false) },
        confirmButton = { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { UpdateActions(onBeforeExit) } },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Close") } },
    )
}
