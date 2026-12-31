package com.pixelgram.desktop.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pixelgram.desktop.ui.icons.outlined.ContentCopy
import com.pixelgram.desktop.ui.icons.outlined.ContentPaste
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.width
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

class MenuEntry(
    val icon: ImageVector?,
    val label: String,
    val color: Color = Color.Unspecified,
    val trailing: ImageVector? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GroupedMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    offset: DpOffset = DpOffset.Zero,
    content: @Composable ColumnScope.() -> Unit,
) {
    com.pixelgram.desktop.ui.OnEscape(overlay = true) {
        if (expanded) {
            onDismiss()
            true
        } else {
            false
        }
    }
    DropdownMenuPopup(expanded = expanded, onDismissRequest = onDismiss, offset = offset, content = content)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun MenuGroups(
    groups: List<List<MenuEntry>>,
    width: androidx.compose.ui.unit.Dp = MenuWidth,
    compact: Boolean = false,
    onHover: ((MenuEntry) -> Unit)? = null,
    leading: (@Composable ColumnScope.() -> Unit)? = null,
    trailing: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val shown = groups.filter { it.isNotEmpty() }
    Column(Modifier.padding(MenuShadow), verticalArrangement = Arrangement.spacedBy(MenuDefaults.GroupSpacing)) {
        if (leading != null) {
            Surface(
                shape = groupShapes(0, 1).shape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = MenuShadow,
                modifier = Modifier.width(width - MenuShadow * 2),
            ) {
                Column(content = leading)
            }
        }
        shown.forEachIndexed { group, entries ->
            DropdownMenuGroup(
                shapes = MenuDefaults.groupShape(group, shown.size),
                modifier = Modifier.width(width - MenuShadow * 2),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            ) {
                entries.forEach { entry ->
                    DropdownMenuItem(
                        onClick = entry.onClick,
                        enabled = entry.enabled,
                        modifier = Modifier.fillMaxWidth()
                            .then(if (compact) Modifier.height(40.dp) else Modifier)
                            .then(if (onHover == null) Modifier else Modifier.onPointerEvent(androidx.compose.ui.input.pointer.PointerEventType.Enter) { onHover(entry) }),
                        text = { Text(entry.label, maxLines = if (compact) 1 else Int.MAX_VALUE, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                        leadingIcon = entry.icon?.let { icon -> { Icon(icon, contentDescription = null, modifier = if (compact) Modifier.size(20.dp) else Modifier) } },
                        trailingIcon = entry.trailing?.let { icon -> { Icon(icon, contentDescription = null) } },
                        colors = MenuDefaults.itemColors(
                            textColor = entry.color,
                            leadingIconColor = entry.color,
                            trailingIconColor = entry.color,
                        ),
                    )
                }
            }
        }
        if (footer != null) Box(Modifier.width(width - MenuShadow * 2)) { footer() }
        if (trailing != null) {
            Surface(
                shape = groupShapes(0, 1).shape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = MenuShadow,
                modifier = Modifier.width(width - MenuShadow * 2),
            ) {
                Column(content = trailing)
            }
        }
    }
}

private val MenuShadow = 2.dp
private val MenuWidth = 240.dp

object PixelContextMenu : androidx.compose.foundation.ContextMenuRepresentation {
    @Composable
    override fun Representation(state: androidx.compose.foundation.ContextMenuState, items: () -> List<androidx.compose.foundation.ContextMenuItem>) {
        val status = state.status
        var anchor by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
        var shown by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<List<androidx.compose.foundation.ContextMenuItem>>(emptyList()) }
        val open = status is androidx.compose.foundation.ContextMenuState.Status.Open
        if (status is androidx.compose.foundation.ContextMenuState.Status.Open && anchor != status.rect) {
            anchor = status.rect
            shown = items()
        }
        val rect = anchor ?: return
        val density = androidx.compose.ui.platform.LocalDensity.current
        val close = { state.status = androidx.compose.foundation.ContextMenuState.Status.Closed }
        androidx.compose.foundation.layout.Box(
            Modifier.offset(with(density) { rect.left.toDp() }, with(density) { rect.bottom.toDp() }),
        ) {
            GroupedMenu(expanded = open && shown.isNotEmpty(), onDismiss = close) {
                MenuGroups(listOf(shown.map { item ->
                    MenuEntry(contextIcon(item.label), item.label) {
                        close()
                        item.onClick()
                    }
                }), width = ContextMenuWidth)
            }
        }
    }

    private val ContextMenuWidth = 200.dp

    private fun contextIcon(label: String): androidx.compose.ui.graphics.vector.ImageVector? {
        val key = label.lowercase()
        return when {
            key.startsWith("cop") || key.startsWith("копир") || key.startsWith("העתק") -> com.pixelgram.desktop.ui.icons.Icons.Outlined.ContentCopy
            key.startsWith("paste") || key.startsWith("встав") || key.startsWith("הדבק") -> com.pixelgram.desktop.ui.icons.Icons.Outlined.ContentPaste
            else -> null
        }
    }
}

@Composable
fun AboveMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val visible = androidx.compose.runtime.remember { androidx.compose.animation.core.MutableTransitionState(false) }
    visible.targetState = expanded
    if (!visible.currentState && !visible.targetState) return
    com.pixelgram.desktop.ui.OnEscape(overlay = true) {
        if (visible.targetState) {
            onDismiss()
            true
        } else {
            false
        }
    }
    val gap = with(androidx.compose.ui.platform.LocalDensity.current) { AboveGap.roundToPx() }
    val provider = androidx.compose.runtime.remember(gap) {
        object : androidx.compose.ui.window.PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: androidx.compose.ui.unit.IntRect,
                windowSize: androidx.compose.ui.unit.IntSize,
                layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                popupContentSize: androidx.compose.ui.unit.IntSize,
            ): androidx.compose.ui.unit.IntOffset {
                val x = (anchorBounds.right - popupContentSize.width).coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
                val y = (anchorBounds.top - popupContentSize.height - gap).coerceAtLeast(0)
                return androidx.compose.ui.unit.IntOffset(x, y)
            }
        }
    }
    androidx.compose.ui.window.Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.PopupProperties(focusable = true),
    ) {
        androidx.compose.animation.AnimatedVisibility(
            visibleState = visible,
            enter = androidx.compose.animation.fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                androidx.compose.animation.scaleIn(MaterialTheme.motionScheme.fastSpatialSpec(), initialScale = 0.8f),
            exit = androidx.compose.animation.fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                androidx.compose.animation.scaleOut(MaterialTheme.motionScheme.fastSpatialSpec(), targetScale = 0.8f),
        ) {
            Column(content = content)
        }
    }
}

private val AboveGap = 4.dp
