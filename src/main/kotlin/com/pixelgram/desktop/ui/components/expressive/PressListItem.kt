package com.pixelgram.desktop.ui.components.expressive

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.SegmentedListItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pixelgram.desktop.ui.components.rememberImmediatePress

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PressListItem(
    onClick: () -> Unit,
    shapes: ListItemShapes,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    enabled: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    overlineContent: (@Composable () -> Unit)? = null,
    colors: ListItemColors = ListItemDefaults.segmentedColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val feedback = rememberImmediatePress(interactionSource)
    val tracked = feedback.track(modifier, enabled, onClick)
    if (selected == null) {
        SegmentedListItem(
            onClick = onClick, shapes = shapes, modifier = tracked, enabled = enabled,
            leadingContent = leadingContent, trailingContent = trailingContent, supportingContent = supportingContent,
            overlineContent = overlineContent, colors = colors, interactionSource = feedback,
        ) { content() }
    } else {
        SegmentedListItem(
            selected = selected, onClick = onClick, shapes = shapes, modifier = tracked, enabled = enabled,
            leadingContent = leadingContent, trailingContent = trailingContent, supportingContent = supportingContent,
            overlineContent = overlineContent, colors = colors, interactionSource = feedback,
        ) { content() }
    }
}
