package com.pixelgram.desktop.core

import com.sun.jna.Callback
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure
import java.awt.Rectangle
import javax.swing.SwingUtilities

object WindowsFrame {
    @Suppress("FunctionName")
    private interface User32 : Library {
        fun GetWindowLongPtrW(hwnd: Pointer, index: Int): Long
        fun SetWindowLongPtrW(hwnd: Pointer, index: Int, value: Long): Long
        fun SetWindowLongPtrW(hwnd: Pointer, index: Int, value: WndProc): Long
        fun CallWindowProcW(previous: Long, hwnd: Pointer, message: Int, wParam: Long, lParam: Long): Long
        fun SetWindowPos(hwnd: Pointer, after: Pointer?, x: Int, y: Int, cx: Int, cy: Int, flags: Int): Boolean
        fun GetWindowRect(hwnd: Pointer, rect: Rect): Boolean
        fun EnumChildWindows(hwnd: Pointer, callback: EnumChildren, lParam: Pointer?): Boolean
        fun IsZoomed(hwnd: Pointer): Boolean
        fun ShowWindow(hwnd: Pointer, command: Int): Boolean
        fun MonitorFromWindow(hwnd: Pointer, flags: Int): Pointer?
        fun GetMonitorInfoW(monitor: Pointer, info: MonitorInfo): Boolean
        fun TrackMouseEvent(event: TrackMouseEvent): Boolean
    }

    fun interface WndProc : Callback {
        fun callback(hwnd: Pointer, message: Int, wParam: Long, lParam: Long): Long
    }

    private fun interface EnumChildren : Callback {
        fun callback(hwnd: Pointer, lParam: Pointer?): Boolean
    }

    @Structure.FieldOrder("left", "top", "right", "bottom")
    class Rect : Structure() {
        @JvmField var left = 0
        @JvmField var top = 0
        @JvmField var right = 0
        @JvmField var bottom = 0
    }

    @Structure.FieldOrder("cbSize", "rcMonitor", "rcWork", "dwFlags")
    class MonitorInfo : Structure() {
        @JvmField var cbSize = size()
        @JvmField var rcMonitor = Rect()
        @JvmField var rcWork = Rect()
        @JvmField var dwFlags = 0
    }

    @Structure.FieldOrder("cbSize", "dwFlags", "hwndTrack", "dwHoverTime")
    class TrackMouseEvent : Structure() {
        @JvmField var cbSize = size()
        @JvmField var dwFlags = 0
        @JvmField var hwndTrack: Pointer? = null
        @JvmField var dwHoverTime = 0
    }

    private class State(
        val user32: User32,
        val frame: Pointer,
        @Volatile var onMaximize: (() -> Unit)?,
        @Volatile var onMaximized: ((Boolean) -> Unit)?,
        @Volatile var onMaxHover: ((Boolean) -> Unit)?,
        @Volatile var onMaxPress: ((Boolean) -> Unit)?,
    ) {
        val previous = HashMap<Long, Long>()
        lateinit var proc: WndProc
        @Volatile var caption: Rectangle? = null
        @Volatile var maximize: Rectangle? = null
        @Volatile var composeWidth = 0
        @Volatile var topEdgePx = 0
        @Volatile var maximized = false
        @Volatile var maxHovered = false
        @Volatile var maxPressed = false

        fun previous(hwnd: Pointer): Long = previous[Pointer.nativeValue(hwnd)] ?: 0L

        fun pass(hwnd: Pointer, message: Int, wParam: Long, lParam: Long): Long =
            user32.CallWindowProcW(previous(hwnd), hwnd, message, wParam, lParam)
    }

    private const val GwlStyle = -16
    private const val GwlpWndProc = -4
    private const val WsCaption = 0x00C00000L
    private const val WsSysMenu = 0x00080000L
    private const val WsMinimizeBox = 0x00020000L
    private const val WsMaximizeBox = 0x00010000L
    private const val WsThickFrame = 0x00040000L
    private const val WmSize = 0x0005
    private const val WmNcDestroy = 0x0082
    private const val WmNcCalcSize = 0x0083
    private const val WmNcHitTest = 0x0084
    private const val WmNcActivate = 0x0086
    private const val WmNcMouseMove = 0x00A0
    private const val WmNcLButtonDown = 0x00A1
    private const val WmNcLButtonUp = 0x00A2
    private const val WmMouseMove = 0x0200
    private const val WmParentNotify = 0x0210
    private const val WmNcMouseLeave = 0x02A2
    private const val WmCreate = 1L
    private const val SizeRestored = 0L
    private const val SizeMaximized = 2L
    private const val HtTransparent = -1L
    private const val HtClient = 1L
    private const val HtCaption = 2L
    private const val HtMaxButton = 9L
    private const val SwMaximize = 3
    private const val SwRestore = 9
    private const val MonitorDefaultToNearest = 2
    private const val TmeLeave = 0x00000002
    private const val TmeNonClient = 0x00000010
    private const val SwpFrameChanged = 0x0020
    private const val SwpKeep = 0x0001 or 0x0002 or 0x0004 or 0x0010

    private val user32: User32? by lazy {
        if (!AppPaths.isWindows) return@lazy null
        runCatching {
            System.setProperty("jna.tmpdir", AppPaths.nativesDir.absolutePath)
            Native.load("user32", User32::class.java)
        }.onFailure { AppLog.write("user32 is not available", it) }.getOrNull()
    }

    private val states = HashMap<Long, State>()

    fun setCaptionArea(windowHandle: Long, rect: Rectangle?, composeWidth: Int = 0, topEdgePx: Int = 0) {
        val state = states[windowHandle] ?: return
        state.caption = rect
        if (composeWidth > 0) state.composeWidth = composeWidth
        if (topEdgePx > 0) state.topEdgePx = topEdgePx
        if (state.previous.size <= 1) hookChildren(state)
    }

    fun setMaximizeArea(windowHandle: Long, rect: Rectangle?, composeWidth: Int = 0, topEdgePx: Int = 0) {
        val state = states[windowHandle] ?: return
        state.maximize = rect
        if (composeWidth > 0) state.composeWidth = composeWidth
        if (topEdgePx > 0) state.topEdgePx = topEdgePx
        if (state.previous.size <= 1) hookChildren(state)
    }

    fun toggleMaximized(windowHandle: Long): Boolean {
        val state = states[windowHandle] ?: return false
        return runCatching {
            val zoomed = state.user32.IsZoomed(state.frame)
            state.user32.ShowWindow(state.frame, if (zoomed) SwRestore else SwMaximize)
            true
        }.getOrDefault(false)
    }

    fun release(windowHandle: Long) {
        if (windowHandle == 0L) return
        val state = states.remove(windowHandle) ?: return
        state.caption = null
        state.maximize = null
        state.onMaximize = null
        state.onMaximized = null
        state.onMaxHover = null
        state.onMaxPress = null
    }

    fun nativeAnimations(
        windowHandle: Long,
        onMaximize: (() -> Unit)? = null,
        onMaximized: ((Boolean) -> Unit)? = null,
        onMaxHover: ((Boolean) -> Unit)? = null,
        onMaxPress: ((Boolean) -> Unit)? = null,
    ): Boolean {
        if (windowHandle == 0L) return false
        states[windowHandle]?.let { return true }
        val user32 = user32 ?: return false
        return runCatching {
            val hwnd = Pointer(windowHandle)
            val state = State(user32, hwnd, onMaximize, onMaximized, onMaxHover, onMaxPress)
            state.proc = WndProc { h, message, wParam, lParam -> dispatch(state, h, message, wParam, lParam) }
            if (!subclass(state, hwnd)) return@runCatching false
            hookChildren(state)
            states[windowHandle] = state
            val style = user32.GetWindowLongPtrW(hwnd, GwlStyle)
            user32.SetWindowLongPtrW(hwnd, GwlStyle, style or WsCaption or WsSysMenu or WsMinimizeBox or WsMaximizeBox or WsThickFrame)
            user32.SetWindowPos(hwnd, null, 0, 0, 0, 0, SwpFrameChanged or SwpKeep)
            state.maximized = user32.IsZoomed(hwnd)
            if (state.maximized) onMaximized?.invoke(true)
            true
        }.onFailure { AppLog.write("Native window frame failed", it) }.getOrDefault(false)
    }

    private fun hookChildren(state: State) {
        state.user32.EnumChildWindows(state.frame, EnumChildren { child, _ -> subclass(state, child); true }, null)
    }

    private fun subclass(state: State, hwnd: Pointer): Boolean {
        val id = Pointer.nativeValue(hwnd)
        if (id == 0L || state.previous.containsKey(id)) return state.previous.containsKey(id)
        val previous = state.user32.SetWindowLongPtrW(hwnd, GwlpWndProc, state.proc)
        if (previous == 0L) return false
        state.previous[id] = previous
        return true
    }

    private fun dispatch(
        state: State,
        hwnd: Pointer,
        message: Int,
        wParam: Long,
        lParam: Long,
    ): Long {
        val frame = hwnd == state.frame
        return when {
            frame && message == WmNcCalcSize && wParam != 0L -> {
                if (lParam != 0L && state.user32.IsZoomed(hwnd)) adjustMaximizedBounds(state, hwnd, lParam)
                0L
            }
            frame && message == WmNcActivate -> state.user32.CallWindowProcW(state.previous(hwnd), hwnd, message, wParam, -1L)
            frame && message == WmParentNotify && (wParam and 0xFFFF) == WmCreate -> {
                hookChildren(state)
                state.pass(hwnd, message, wParam, lParam)
            }
            message == WmNcHitTest -> hitTest(state, hwnd, frame, lParam)
            frame && message == WmNcMouseMove -> {
                setMaxHover(state, wParam == HtMaxButton)
                state.pass(hwnd, message, wParam, lParam)
            }
            frame && message == WmNcMouseLeave -> {
                if (state.maxPressed) SwingUtilities.invokeLater { state.onMaxPress?.invoke(false) }
                state.maxPressed = false
                setMaxHover(state, false)
                state.pass(hwnd, message, wParam, lParam)
            }
            frame && message == WmNcLButtonDown && wParam == HtMaxButton -> {
                SwingUtilities.invokeLater { state.onMaxPress?.invoke(true) }
                state.maxPressed = true
                0L
            }
            frame && message == WmNcLButtonUp && state.maxPressed -> {
                state.maxPressed = false
                SwingUtilities.invokeLater { state.onMaxPress?.invoke(false) }
                if (wParam == HtMaxButton) {
                    SwingUtilities.invokeLater { state.onMaximize?.invoke() }
                    0L
                } else {
                    state.pass(hwnd, message, wParam, lParam)
                }
            }
            message == WmMouseMove -> {
                if (state.maxHovered) setMaxHover(state, false)
                if (state.maxPressed) SwingUtilities.invokeLater { state.onMaxPress?.invoke(false) }
                state.maxPressed = false
                state.pass(hwnd, message, wParam, lParam)
            }
            frame && message == WmSize -> {
                if (wParam == SizeMaximized && !state.maximized) {
                    state.maximized = true
                    SwingUtilities.invokeLater { state.onMaximized?.invoke(true) }
                } else if (wParam == SizeRestored && state.maximized) {
                    state.maximized = false
                    SwingUtilities.invokeLater { state.onMaximized?.invoke(false) }
                }
                state.pass(hwnd, message, wParam, lParam)
            }
            frame && message == WmNcDestroy -> {
                val result = state.pass(hwnd, message, wParam, lParam)
                states.remove(Pointer.nativeValue(hwnd))
                state.previous.clear()
                result
            }
            else -> state.pass(hwnd, message, wParam, lParam)
        }
    }

    private fun setMaxHover(state: State, hovered: Boolean) {
        if (state.maxHovered == hovered) return
        state.maxHovered = hovered
        if (hovered) {
            runCatching {
                state.user32.TrackMouseEvent(
                    TrackMouseEvent().apply {
                        dwFlags = TmeLeave or TmeNonClient
                        hwndTrack = state.frame
                    },
                )
            }
        }
        SwingUtilities.invokeLater { state.onMaxHover?.invoke(hovered) }
    }

    private fun adjustMaximizedBounds(state: State, hwnd: Pointer, lParam: Long) {
        val monitor = state.user32.MonitorFromWindow(hwnd, MonitorDefaultToNearest) ?: return
        val info = MonitorInfo()
        if (!state.user32.GetMonitorInfoW(monitor, info)) return
        val work = info.rcWork
        val mon = info.rcMonitor
        val autoHide = work.left == mon.left && work.top == mon.top && work.right == mon.right && work.bottom == mon.bottom
        val out = Pointer(lParam)
        out.setInt(0L, work.left)
        out.setInt(4L, work.top)
        out.setInt(8L, work.right)
        out.setInt(12L, if (autoHide) work.bottom - 1 else work.bottom)
    }

    private fun hitTest(state: State, hwnd: Pointer, frame: Boolean, lParam: Long): Long {
        val result = state.pass(hwnd, WmNcHitTest, 0L, lParam)
        if (result != HtClient) return result
        val rect = Rect()
        if (!state.user32.GetWindowRect(state.frame, rect)) return result
        var x = lowWord(lParam) - rect.left
        var y = highWord(lParam) - rect.top
        val frameWidth = rect.right - rect.left
        val composeWidth = state.composeWidth
        if (frameWidth > 0 && composeWidth > 0 && frameWidth != composeWidth) {
            x = x * composeWidth / frameWidth
            y = y * composeWidth / frameWidth
        }
        val zoomed = state.user32.IsZoomed(state.frame)
        if (!zoomed && y < state.topEdgePx) return result
        val maximize = state.maximize
        val caption = state.caption
        val inMax = maximize != null && maximize.contains(x, y)
        val inCap = !inMax && caption != null && caption.contains(x, y)
        if (!inMax && !inCap) return result
        if (!frame) return HtTransparent
        return if (inMax) HtMaxButton else HtCaption
    }

    private fun lowWord(value: Long): Int = (value and 0xFFFF).toInt().let { if (it >= 0x8000) it - 0x10000 else it }

    private fun highWord(value: Long): Int = ((value shr 16) and 0xFFFF).toInt().let { if (it >= 0x8000) it - 0x10000 else it }
}
