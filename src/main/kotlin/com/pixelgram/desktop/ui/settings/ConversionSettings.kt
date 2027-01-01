package com.pixelgram.desktop.ui.settings

import com.pixelgram.desktop.ui.components.expressive.PressListItem
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.components.groupShapes
import com.pixelgram.desktop.core.ChatConversions
import com.pixelgram.desktop.core.ConversionPrefs
import com.pixelgram.desktop.core.Quantity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
private fun ConversionPicker(
    title: String, value: String, options: List<String>, index: Int, count: Int,
    label: (String) -> String = { it }, select: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        PressListItem(
            onClick = { expanded = true },
            colors = com.pixelgram.desktop.ui.components.rowColors(),
            shapes = groupShapes(index, count),
            trailingContent = { Text(label(value), color = MaterialTheme.colorScheme.primary) },
        ) { Text(title) }
        DropdownMenu(expanded, { expanded = false }, modifier = Modifier.heightIn(max = 360.dp)) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(label(option)) },
                    leadingIcon = { RadioButton(selected = value == option, onClick = null) },
                    onClick = {
                        expanded = false
                        select(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun UnitPickers(prefs: ConversionPrefs, alternate: Boolean, change: ((ConversionPrefs) -> ConversionPrefs) -> Unit) {
    Header(if (alternate) "Convert my units to" else "My units")
    SegmentedGroup {
        Quantity.entries.forEachIndexed { index, q ->
            val title = when (q) {
                Quantity.Length -> "Length"
                Quantity.Distance -> "Distance"
                Quantity.Mass -> "Mass"
                Quantity.Volume -> "Liquid volume"
                Quantity.Temperature -> "Temperature"
                Quantity.Speed -> "Speed"
            }
            val options = q.units.filterNot { alternate && it == prefs.home(q) }
            val current = if (alternate) prefs.other(q) else prefs.home(q)
            ConversionPicker(title, current.symbol, options.map { it.symbol }, index, Quantity.entries.size) { symbol ->
                val selected = options.first { it.symbol == symbol }
                change {
                    if (alternate) it.copy(alternatives = it.alternatives + (q to selected))
                    else it.copy(preferred = it.preferred + (q to selected))
                }
            }
        }
    }
}

@Composable
internal fun ConversionSettings(settings: AppSettings) {
    val prefs = remember(settings.conversions.value) { ConversionPrefs.decode(settings.conversions.value) }
    val change: ((ConversionPrefs) -> ConversionPrefs) -> Unit = { transform ->
        settings.conversions.value = transform(ConversionPrefs.decode(settings.conversions.value)).encode()
    }
    Header("Exchange rates in chats")
    SegmentedGroup {
        SwitchRow(0, 2, "Highlight foreign amounts", "Click a price or crypto amount to see its local value.", settings.chatRates.value) { settings.chatRates.value = it }
        SwitchRow(1, 2, "Currency suggestions", "Type 8 UAH= and press Space or → to insert the conversion.", settings.inlineRates.value) { settings.inlineRates.value = it }
    }
    Header("Time zone")
    SegmentedGroup {
        val device = "Device time zone"
        ConversionPicker("Time zone", prefs.zone, listOf("") + ChatConversions.zones, 0, 3,
            label = { if (it.isEmpty()) device else "UTC$it" }) { zone -> change { it.copy(zone = zone) } }
        SwitchRow(1, 3, "Highlight times with a time zone", "8:00 UTC−3 · 8 MSK", prefs.times) { flag -> change { it.copy(times = flag) } }
        SwitchRow(2, 3, "Time suggestions", "8:00 UTC−3=", prefs.inlineTimes) { flag -> change { it.copy(inlineTimes = flag) } }
    }
    Header("Units of measurement")
    SegmentedGroup {
        SwitchRow(0, 3, "Also highlight my units", "Tap the result to choose another unit.", prefs.showOwn) { flag -> change { it.copy(showOwn = flag) } }
        SwitchRow(1, 3, "Highlight measurements", "10 cm · 5 kg · 2 L", prefs.units) { flag -> change { it.copy(units = flag) } }
        SwitchRow(2, 3, "Unit suggestions", "10cm= · 5kg= · 2L=", prefs.inlineUnits) { flag -> change { it.copy(inlineUnits = flag) } }
    }
    UnitPickers(prefs, false, change)
    androidx.compose.animation.AnimatedVisibility(prefs.showOwn) {
        Column { UnitPickers(prefs, true, change) }
    }
}
