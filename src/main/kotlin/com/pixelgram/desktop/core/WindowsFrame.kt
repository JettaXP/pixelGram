package com.pixelgram.desktop.core

import com.sun.jna.Callback
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure
import java.awt.Rectangle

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

    private class State(val user32: User32, val frame: Pointer) {
        val previous = HashMap<Long, Long>()
        lateinit var proc: WndProc
        var caption: Rectangle? = null
        var maximize: Rectangle? = null

        @Volatile var originX = 0
        @Volatile var originY = 0
        @Volatile var maximized = false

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
    private const val WmMove = 0x0003
    private const val WmSize = 0x0005
    private const val WmNcCalcSize = 0x0083
    private const val WmNcActivate = 0x0086
    private const val WmNcHitTest = 0x0084
    private const val WmNcLButtonDown = 0x00A1
    private const val WmSysCommand = 0x0112
    private const val ScMaximize = 0xF030L
    private const val SizeRestored = 0L
    private const val SizeMaximized = 2L
    private const val HtClient = 1L
    private const val HtCaption = 2L
    private const val HtMaxButton = 9L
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

    fun setCaptionArea(windowHandle: Long, rect: Rectangle?) {
        states[windowHandle]?.caption = rect
    }

    fun setMaximizeArea(windowHandle: Long, rect: Rectangle?) {
        states[windowHandle]?.maximize = rect
    }

    fun nativeAnimations(
        windowHandle: Long,
        onMaximize: (() -> Unit)? = null,
        onMaximized: ((Boolean) -> Unit)? = null,
    ): Boolean {
        if (windowHandle == 0L) return false
        states[windowHandle]?.let { return true }
        val user32 = user32 ?: return false
        return runCatching {
            val hwnd = Pointer(windowHandle)
            val state = State(user32, hwnd)
            state.proc = WndProc { h, message, wParam, lParam -> dispatch(state, h, message, wParam, lParam, onMaximize, onMaximized) }
            if (!subclass(state, hwnd)) return@runCatching false
            user32.EnumChildWindows(hwnd, EnumChildren { child, _ -> subclass(state, child) }, null)
            val rect = Rect()
            if (user32.GetWindowRect(hwnd, rect)) {
                state.originX = rect.left
                state.originY = rect.top
            }
            states[windowHandle] = state
            val style = user32.GetWindowLongPtrW(hwnd, GwlStyle)
            user32.SetWindowLongPtrW(hwnd, GwlStyle, style or WsCaption or WsSysMenu or WsMinimizeBox or WsMaximizeBox or WsThickFrame)
            user32.SetWindowPos(hwnd, null, 0, 0, 0, 0, SwpFrameChanged or SwpKeep)
            true
        }.onFailure { AppLog.write("Native window frame failed", it) }.getOrDefault(false)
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
        onMaximize: (() -> Unit)?,
        onMaximized: ((Boolean) -> Unit)?,
    ): Long {
        val frame = hwnd == state.frame
        return when {
            frame && message == WmNcCalcSize && wParam != 0L -> 0L
            frame && message == WmNcActivate -> state.user32.CallWindowProcW(state.previous(hwnd), hwnd, message, wParam, -1L)
            message == WmNcHitTest -> hitTest(state, hwnd, lParam)
            message == WmNcLButtonDown && wParam == HtMaxButton -> {
                onMaximize?.invoke()
                0L
            }
            message == WmSysCommand && (wParam and 0xFFF0) == ScMaximize -> {
                onMaximize?.invoke()
                0L
            }
            frame && message == WmMove -> {
                val x = lowWord(lParam)
                val y = highWord(lParam)
                state.originX = x
                state.originY = y
                state.pass(hwnd, message, wParam, lParam)
            }
            frame && message == WmSize -> {
                if (wParam == SizeMaximized && !state.maximized) {
                    state.maximized = true
                    onMaximized?.invoke(true)
                } else if (wParam == SizeRestored && state.maximized) {
                    state.maximized = false
                    onMaximized?.invoke(false)
                }
                state.pass(hwnd, message, wParam, lParam)
            }
            else -> state.pass(hwnd, message, wParam, lParam)
        }
    }

    private fun hitTest(state: State, hwnd: Pointer, lParam: Long): Long {
        val result = state.pass(hwnd, WmNcHitTest, 0L, lParam)
        if (result != HtClient) return result
        val x = lowWord(lParam) - state.originX
        val y = highWord(lParam) - state.originY
        val maximize = state.maximize
        if (maximize != null && maximize.contains(x, y)) return HtMaxButton
        val caption = state.caption
        if (caption != null && caption.contains(x, y)) return HtCaption
        return result
    }

    private fun lowWord(value: Long): Int = (value and 0xFFFF).toInt().let { if (it >= 0x8000) it - 0x10000 else it }

    private fun highWord(value: Long): Int = ((value shr 16) and 0xFFFF).toInt().let { if (it >= 0x8000) it - 0x10000 else it }
}
