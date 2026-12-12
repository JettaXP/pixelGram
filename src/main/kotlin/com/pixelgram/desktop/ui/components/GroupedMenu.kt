package com.pixelgram.desktop.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pixelgram.desktop.ui.icons.outlined.ContentCopy
import com.pixelgram.desktop.ui.icons.outlined.ContentPaste
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MenuGroups(
    groups: List<List<MenuEntry>>,
    width: androidx.compose.ui.unit.Dp = MenuWidth,
    leading: (@Composable ColumnScope.() -> Unit)? = null,
    trailing: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    leadingWidth: androidx.compose.ui.unit.Dp = width,
) {
    val shown = groups.filter { it.isNotEmpty() }
    val scope = rememberCoroutineScope()
    Column(Modifier.padding(MenuShadow), verticalArrangement = Arrangement.spacedBy(GroupGap)) {
        if (leading != null) {
            Surface(
                shape = groupShapes(0, 1).shape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = MenuShadow,
                modifier = Modifier.width(leadingWidth - MenuShadow * 2),
            ) {
                Column(content = leading)
            }
        }
        shown.forEach { entries ->
            Column(Modifier.width(width - MenuShadow * 2), verticalArrangement = Arrangement.spacedBy(ItemGap)) {
                entries.forEachIndexed { index, entry ->
                    val base = if (entry.color == Color.Unspecified) MaterialTheme.colorScheme.onSurfaceVariant else entry.color
                    val tint = if (entry.enabled) base else base.copy(alpha = DisabledAlpha)
                    val shape = groupShapes(index, entries.size).shape
                    Surface(
                        onClick = { scope.launch { entry.onClick() } },
                        enabled = entry.enabled,
                        shape = shape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shadowElevation = MenuShadow,
                        modifier = Modifier.fillMaxWidth().height(ItemHeight).focusProperties { canFocus = false },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(ItemPadding),
                            modifier = Modifier.padding(horizontal = ItemPadding),
                        ) {
                            entry.icon?.let { icon -> Icon(icon, contentDescription = null, tint = tint) }
                            Text(
                                entry.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (entry.enabled) entry.color.takeOrElse { MaterialTheme.colorScheme.onSurface } else MaterialTheme.colorScheme.onSurface.copy(alpha = DisabledAlpha),
                                maxLines = 1,
                                modifier = Modifier.weight(1f),
                            )
                            entry.trailing?.let { icon -> Icon(icon, contentDescription = null, tint = tint) }
                        }
                    }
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

private val GroupGap = 6.dp
private val ItemGap = 2.dp
private val ItemHeight = 40.dp
private val ItemPadding = 12.dp
private val MenuShadow = 2.dp
private val MenuWidth = 240.dp

private const val DisabledAlpha = 0.38f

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
