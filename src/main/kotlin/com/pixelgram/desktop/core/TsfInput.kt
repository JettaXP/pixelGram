package com.pixelgram.desktop.core

import com.sun.jna.Callback
import com.sun.jna.CallbackReference
import com.sun.jna.Function
import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import com.sun.jna.ptr.IntByReference
import java.awt.Component
import java.awt.KeyboardFocusManager
import java.awt.Rectangle
import java.awt.Robot
import java.awt.Window
import java.awt.event.InputMethodEvent
import java.awt.event.KeyEvent
import java.awt.font.TextHitInfo
import java.awt.im.InputMethodRequests
import java.text.AttributedString
import javax.swing.SwingUtilities

/**
 * Windows Text Services Framework (TSF) support for Compose text fields.
 *
 * Compose Desktop receives text only through raw AWT key events, so the Windows
 * touch keyboard falls back to emulating keystrokes: no shape writing (swipe
 * typing), no word suggestions. Publishing a real TSF document per window
 * (ITextStoreACP backed by the focused Compose field through the AWT
 * InputMethodRequests bridge) switches the touch keyboard to full TSF mode:
 * swiped words and corrections arrive as committed edits into the field.
 */
object TsfInput {

    fun supported(): Boolean = AppPaths.isWindows

    fun attach(window: Window) {
        if (!supported()) return
        SwingUtilities.invokeLater { WindowsTsf.attach(window) }
    }
}

private object WindowsTsf {
    fun attach(window: Window) {
        val bridge = bridge ?: Bridge().takeIf { it.ok }?.also { bridge = it } ?: return
        bridge.associate(window)
    }

    @Volatile
    private var bridge: Bridge? = null

    private interface Ole32 : Library {
        fun CoInitializeEx(reserved: Pointer?, flags: Int): Int
        fun CoCreateInstance(clsid: Pointer, outer: Pointer?, context: Int, iid: Pointer, out: PointerByReference): Int
    }

    private fun interface Hr : Callback { fun callback(self: Pointer): Int }
    private fun interface HrP : Callback { fun callback(self: Pointer, a: Pointer): Int }
    private fun interface HrPP : Callback { fun callback(self: Pointer, a: Pointer, b: Pointer): Int }
    private fun interface HrPPP : Callback { fun callback(self: Pointer, a: Pointer, b: Pointer, c: Pointer): Int }
    private fun interface HrPPPI : Callback { fun callback(self: Pointer, a: Pointer, b: Pointer, c: Int): Int }
    private fun interface HrIP : Callback { fun callback(self: Pointer, a: Int, b: Pointer): Int }
    private fun interface HrIPP : Callback { fun callback(self: Pointer, a: Int, b: Pointer, c: Pointer): Int }
    private fun interface HrIIP : Callback { fun callback(self: Pointer, a: Int, b: Int, c: Pointer): Int }
    private fun interface HrIIPI : Callback { fun callback(self: Pointer, a: Int, b: Int, c: Pointer, d: Int): Int }
    private fun interface HrIIIPP : Callback { fun callback(self: Pointer, a: Int, b: Int, c: Int, d: Pointer, e: Pointer): Int }
    private fun interface HrIIPP : Callback { fun callback(self: Pointer, a: Int, b: Int, c: Pointer, d: Pointer): Int }
    private fun interface HrIPIPP : Callback { fun callback(self: Pointer, a: Int, b: Pointer, c: Int, d: Pointer): Int }
    private fun interface HrIPPPP : Callback { fun callback(self: Pointer, a: Int, b: Pointer, c: Pointer, d: Pointer): Int }
    private fun interface HrIIIPIPPP : Callback { fun callback(self: Pointer, a: Int, b: Int, c: Int, d: Pointer, e: Int, f: Pointer, g: Pointer, h: Pointer): Int }
    private fun interface HrIPIIIIIP : Callback { fun callback(self: Pointer, a: Int, b: Int, c: Pointer?, d: Int, e: Pointer, f: Pointer?, g: Int, h: Pointer, i: Pointer): Int }
    private fun interface HrIIPIPP : Callback { fun callback(self: Pointer, a: Int, b: Int, c: Int, d: Pointer, e: Int, f: Pointer): Int }
    private fun interface HrIPIPPP : Callback { fun callback(self: Pointer, a: Int, b: Pointer?, c: Int, d: Pointer?, e: Pointer?, f: Pointer?): Int }
    private fun interface HrIPPPPP : Callback { fun callback(self: Pointer, a: Int, b: Pointer, c: Pointer, d: Pointer, e: Pointer): Int }

    private class Bridge {
        val ok: Boolean
        private var threadMgr: Pointer? = null
        private var documentMgr: Pointer? = null
        private val store = Store()

        init {
            ok = runCatching { init() }.getOrElse {
                AppLog.write("TSF init failed", it)
                false
            }
        }

        private fun init(): Boolean {
            val ole32 = Native.load("ole32", Ole32::class.java)
            ole32.CoInitializeEx(null, COINIT_APARTMENTTHREADED)
            val mgr = PointerByReference()
            if (ole32.CoCreateInstance(CLSID_TF_ThreadMgr, null, CLSCTX_INPROC_SERVER, IID_ITfThreadMgr, mgr) != S_OK) return false
            threadMgr = mgr.value
            val client = IntByReference()
            if (call(mgr.value, ThreadMgrActivate, client) != S_OK) return false
            val doc = PointerByReference()
            if (call(mgr.value, ThreadMgrCreateDocumentMgr, doc) != S_OK) return false
            documentMgr = doc.value
            val context = PointerByReference()
            val cookie = IntByReference()
            if (call(doc.value, DocumentMgrCreateContext, client.value, 0, store.self, context, cookie) != S_OK) return false
            return call(doc.value, DocumentMgrPush, context.value) == S_OK
        }

        fun associate(window: Window) {
            val mgr = threadMgr ?: return
            val doc = documentMgr ?: return
            val hwnd = Pointer(Native.getComponentID(window))
            call(mgr, ThreadMgrAssociateFocus, hwnd, doc, PointerByReference())
        }
    }

    /**
     * ITextStoreACP published to TSF. Text mirrors the focused Compose field
     * through AWT's InputMethodRequests; edits from TSF (shape-written words,
     * autocorrect) are delivered back as committed InputMethodEvents, the same
     * route the AWT IME already uses for Compose text fields.
     */
    private class Store {
        val self = Memory(2L * Native.POINTER_SIZE.toLong())
        private val anchors = mutableListOf<Any>()
        private var sink: Pointer? = null
        private var text = StringBuilder()
        private var caret = 0

        init {
            val vtable = Memory(29L * Native.POINTER_SIZE.toLong())
            anchors.add(vtable)
            fun slot(index: Int, callback: Callback) {
                vtable.setPointer((index * Native.POINTER_SIZE).toLong(), CallbackReference.getFunctionPointer(callback))
                anchors.add(callback)
            }
            slot(0, HrPP { _, riid, out -> queryInterface(riid, out) })
            slot(1, Hr { 1 })
            slot(2, Hr { 1 })
            slot(3, HrPPPI { _, riid, sinkObject, mask ->
                if (sameGuid(riid, IID_ITextStoreACPSink) && sinkObject != null) {
                    sink = sinkObject
                    call(sinkObject, SinkAddRef)
                    S_OK
                } else {
                    E_NOINTERFACE
                }
            })
            slot(4, HrP { _, sinkObject ->
                if (sinkObject != null && sink != null && Pointer.nativeValue(sinkObject) == Pointer.nativeValue(sink)) {
                    sink?.let { call(it, SinkRelease) }
                    sink = null
                }
                S_OK
            })
            slot(5, HrIP { _, flags, session ->
                val current = sink ?: return@HrIP E_FAIL
                if (flags and TS_LF_SYNC != 0) {
                    session.setInt(0, call(current, SinkOnLockGranted, flags))
                    S_OK
                } else {
                    session.setInt(0, TS_S_ASYNC)
                    SwingUtilities.invokeLater { if (sink == current) call(current, SinkOnLockGranted, flags) }
                    S_OK
                }
            })
            slot(6, HrP { _, status ->
                status.setInt(0, if (fieldRequests() != null) 0 else TS_SD_READONLY)
                status.setInt(4, TS_SD_TKBAUTOCORRECTENABLE or TS_SD_TKBPREDICTIONENABLE or TS_SD_UIINTEGRATIONENABLE)
                S_OK
            })
            slot(7, HrIIIPP { _, start, end, count, resultStart, resultEnd ->
                refresh()
                val s = start.coerceIn(0, text.length)
                val e = end.coerceIn(s, text.length)
                resultStart.setInt(0, s)
                resultEnd.setInt(0, s + count)
                S_OK
            })
            slot(8, HrIIPP { _, _, capacity, out, fetched ->
                refresh()
                if (capacity < 1) return@HrIIPP E_INVALIDARG
                out.setInt(0, caret)
                out.setInt(4, caret)
                out.setInt(8, TS_AE_END)
                out.setInt(12, 0)
                fetched.setInt(0, 1)
                S_OK
            })
            slot(9, HrIP { _, count, selection ->
                refresh()
                if (count != 1) return@HrIP E_INVALIDARG
                caret = selection.getInt(0).coerceIn(0, text.length)
                S_OK
            })
            slot(10, HrIPIIIIIP { _, start, end, plain, plainRequest, plainReturned, runs, runRequest, runReturned, next ->
                refresh()
                val s = start.coerceIn(0, text.length)
                val e = if (end > s) end.coerceIn(s, text.length) else text.length
                if (plainRequest == 0) {
                    plainReturned.setInt(0, e - s)
                    runReturned.setInt(0, 0)
                    next.setInt(0, s)
                    return@HrIPIIIIIP S_OK
                }
                val copy = minOf(plainRequest, e - s)
                if (plain != null && copy > 0) {
                    for (i in 0 until copy) plain.setChar((i * 2).toLong(), text[s + i])
                }
                plainReturned.setInt(0, copy)
                if (runRequest > 0 && runs != null) {
                    runs.setInt(0, copy)
                    runs.setInt(4, TS_RT_PLAIN)
                    runReturned.setInt(0, 1)
                } else {
                    runReturned.setInt(0, 0)
                }
                next.setInt(0, s + copy)
                S_OK
            })
            slot(11, HrIIPIPP { _, _, start, end, chars, count, change ->
                refresh()
                if (fieldRequests() == null) return@HrIIPIPP TS_E_READONLY
                val s = start.coerceIn(0, text.length)
                val e = end.coerceIn(s, text.length)
                val inserted = readChars(chars, count)
                text.replace(s, e, inserted)
                caret = s + inserted.length
                change.setInt(0, s)
                change.setInt(4, e)
                change.setInt(8, s + inserted.length)
                commit(e - s, inserted)
                S_OK
            })
            slot(12, HrIIP { _, _, _, _ -> E_NOTIMPL })
            slot(13, HrIPPPP { _, _, _, _, _ -> E_NOTIMPL })
            slot(14, HrPPP { _, _, _, insertable ->
                insertable.setInt(0, 0)
                S_OK
            })
            slot(15, HrIIIPP { _, _, _, _, _, _ -> E_NOTIMPL })
            slot(16, HrIPIPPP { _, flags, chars, count, resultStart, resultEnd, change ->
                refresh()
                if (fieldRequests() == null) return@HrIPIPPP TS_E_READONLY
                if (flags and TS_IAS_QUERYONLY != 0) {
                    resultStart?.setInt(0, caret)
                    resultEnd?.setInt(0, caret)
                    return@HrIPIPPP S_OK
                }
                val inserted = readChars(chars, count)
                val s = caret
                text.insert(s, inserted)
                caret = s + inserted.length
                if (flags and TS_IAS_NOQUERY == 0) {
                    resultStart?.setInt(0, s)
                    resultEnd?.setInt(0, s + inserted.length)
                }
                change?.setInt(0, s)
                change?.setInt(4, s)
                change?.setInt(8, s + inserted.length)
                commit(0, inserted)
                S_OK
            })
            slot(17, HrIPPPPP { _, _, _, _, _, _ -> E_NOTIMPL })
            slot(18, HrIIP { _, _, _, _ -> S_OK })
            slot(19, HrIIPI { _, _, _, _, _ -> S_OK })
            slot(20, HrIIPI { _, _, _, _, _ -> S_OK })
            slot(21, HrIIIPIPPP { _, _, _, _, _, _, _, _, _ -> E_NOTIMPL })
            slot(22, HrIPP { _, _, _, fetched ->
                fetched.setInt(0, 0)
                S_OK
            })
            slot(23, HrP { _, end ->
                refresh()
                end.setInt(0, text.length)
                S_OK
            })
            slot(24, HrP { _, view ->
                view.setInt(0, 1)
                S_OK
            })
            slot(25, HrIPIPP { _, _, _, _, _ -> E_NOTIMPL })
            slot(26, HrIIIPP { _, _, _, _, rect, clipped ->
                val requests = fieldRequests() ?: return@HrIIIPP E_NOTIMPL
                val location = runCatching {
                    requests.getTextLocation(TextHitInfo.trailing(0))
                }.getOrNull() ?: return@HrIIIPP E_NOTIMPL
                rect.setInt(0, location.x)
                rect.setInt(4, location.y)
                rect.setInt(8, location.x + location.width)
                rect.setInt(12, location.y + location.height)
                clipped.setInt(0, 0)
                S_OK
            })
            slot(27, HrIP { _, _, rect ->
                val window = windowOfFocus()
                if (window == null) {
                    rect.setInt(0, 0)
                    rect.setInt(4, 0)
                    rect.setInt(8, 0)
                    rect.setInt(12, 0)
                } else {
                    val bounds = window.boundsOnScreen()
                    rect.setInt(0, bounds.x)
                    rect.setInt(4, bounds.y)
                    rect.setInt(8, bounds.x + bounds.width)
                    rect.setInt(12, bounds.y + bounds.height)
                }
                S_OK
            })
            slot(28, HrIP { _, _, hwnd ->
                val window = windowOfFocus()
                hwnd.setPointer(0, window?.let { Pointer(Native.getComponentID(it)) })
                S_OK
            })
            self.setPointer(0, vtable)
        }

        private fun queryInterface(riid: Pointer, out: Pointer): Int =
            if (sameGuid(riid, IID_IUnknown) || sameGuid(riid, IID_ITextStoreACP)) {
                out.setPointer(0, self)
                S_OK
            } else {
                E_NOINTERFACE
            }

        private fun refresh() {
            val requests = fieldRequests() ?: return
            runCatching {
                val length = requests.committedTextLength
                val position = requests.insertPositionOffset
                if (length >= 0) {
                    val builder = StringBuilder(length)
                    val method = committedTextMethod ?: return@runCatching
                    if (length > 0) {
                        val iterator = method.invoke(requests, 0, length) as? java.text.AttributedCharacterIterator
                        if (iterator != null) {
                            var character = iterator.first()
                            while (character != java.text.CharacterIterator.DONE) {
                                builder.append(character)
                                character = iterator.next()
                            }
                        }
                    }
                    text = builder
                    caret = position.coerceIn(0, builder.length)
                }
            }
        }

        private fun commit(deletions: Int, inserted: String) {
            SwingUtilities.invokeLater {
                if (fieldRequests() == null) return@invokeLater
                if (deletions > 0) {
                    val robot = lazyRobot
                    repeat(deletions) {
                        robot.keyPress(KeyEvent.VK_BACK_SPACE)
                        robot.keyRelease(KeyEvent.VK_BACK_SPACE)
                        Thread.sleep(2)
                    }
                }
                if (inserted.isNotEmpty()) {
                    SwingUtilities.invokeLater {
                        val target = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner ?: return@invokeLater
                        val hit = TextHitInfo.leading(inserted.length)
                        val event = InputMethodEvent(
                            target,
                            InputMethodEvent.INPUT_METHOD_TEXT_CHANGED,
                            AttributedString(inserted).getIterator(),
                            inserted.length,
                            hit,
                            hit,
                        )
                        target.dispatchEvent(event)
                    }
                }
            }
        }

        private fun readChars(chars: Pointer?, count: Int): String {
            if (chars == null || count <= 0) return ""
            val builder = StringBuilder(count)
            for (i in 0 until count) builder.append(chars.getChar((i * 2).toLong()))
            return builder.toString()
        }
    }

    private val lazyRobot: Robot by lazy { Robot() }

    private fun windowOfFocus(): Window? =
        KeyboardFocusManager.getCurrentKeyboardFocusManager().focusedWindow

    private fun Window.boundsOnScreen(): Rectangle {
        val location = runCatching { locationOnScreen }.getOrDefault(java.awt.Point())
        return Rectangle(location.x, location.y, width, height)
    }

    private val requestsMethod by lazy {
        Component::class.java.getDeclaredMethod("getInputMethodRequests").apply { isAccessible = true }
    }

    private val committedTextMethod by lazy {
        InputMethodRequests::class.java.methods.firstOrNull {
            it.name == "getCommittedText" && it.parameterCount == 2
        }?.apply { isAccessible = true }
    }

    private fun fieldRequests(): InputMethodRequests? = runCatching {
        val owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner ?: return null
        requestsMethod.invoke(owner) as? InputMethodRequests
    }.getOrNull()

    private fun call(target: Pointer, index: Int, vararg arguments: Any): Int {
        val vtable = target.getPointer(0)
        val function = Function.getFunction(vtable.getPointer(index.toLong() * Native.POINTER_SIZE))
        return function.invokeInt(arrayOf(target, *arguments))
    }

    private fun sameGuid(a: Pointer, b: Pointer): Boolean =
        a.getLong(0) == b.getLong(0) && a.getLong(8) == b.getLong(8)

    private fun guid(data1: Long, data2: Short, data3: Short, data4: ByteArray): Memory {
        val memory = Memory(16)
        memory.setInt(0, data1.toInt())
        memory.setShort(4, data2)
        memory.setShort(6, data3)
        for (i in data4.indices) memory.setByte(8L + i, data4[i])
        return memory
    }

    private val IID_IUnknown = guid(0x00000000, 0x0000, 0x0000, byteArrayOf(0xC0.toByte(), 0, 0, 0, 0, 0, 0, 0x46))
    private val IID_ITextStoreACP = guid(0x28888FE3, 0xC2A0.toShort(), 0x483A.toShort(), byteArrayOf(0xA3.toByte(), 0xEA.toByte(), 0x8C.toByte(), 0xB1.toByte(), 0xCE.toByte(), 0x51, 0xFF.toByte(), 0x3D.toByte()))
    private val IID_ITextStoreACPSink = guid(0x22D44C94, 0xA419.toShort(), 0x4542.toShort(), byteArrayOf(0xA2.toByte(), 0x72, 0xAE.toByte(), 0x26, 0x09, 0x3E.toByte(), 0xCE.toByte(), 0xCF.toByte()))
    private val IID_ITfThreadMgr = guid(0xAA80E801, 0x2021.toShort(), 0x11D2.toShort(), byteArrayOf(0x93.toByte(), 0xE0.toByte(), 0x00, 0x60, 0xB0.toByte(), 0x67, 0xB8.toByte(), 0x6E.toByte()))
    private val CLSID_TF_ThreadMgr = guid(0x529A9E6B, 0x6587.toShort(), 0x4F23.toShort(), byteArrayOf(0xAB.toByte(), 0x9E.toByte(), 0x9C.toByte(), 0x7D.toByte(), 0x68, 0x3E.toByte(), 0x3C.toByte(), 0x50))

    private const val S_OK = 0
    private const val E_FAIL = 0x80004005.toInt()
    private const val E_INVALIDARG = 0x80070057.toInt()
    private const val E_NOTIMPL = 0x80004001.toInt()
    private const val E_NOINTERFACE = 0x80004002.toInt()
    private const val TS_E_READONLY = 0x80040209.toInt()
    private const val TS_S_ASYNC = 0x00040300
    private const val TS_LF_SYNC = 0x1
    private const val TS_SD_READONLY = 0x1
    private const val TS_SD_TKBAUTOCORRECTENABLE = 0x8
    private const val TS_SD_TKBPREDICTIONENABLE = 0x10
    private const val TS_SD_UIINTEGRATIONENABLE = 0x20
    private const val TS_AE_END = 2
    private const val TS_RT_PLAIN = 0
    private const val TS_IAS_NOQUERY = 0x1
    private const val TS_IAS_QUERYONLY = 0x2
    private const val COINIT_APARTMENTTHREADED = 0x2
    private const val CLSCTX_INPROC_SERVER = 0x1

    private const val ThreadMgrActivate = 3
    private const val ThreadMgrCreateDocumentMgr = 5
    private const val ThreadMgrAssociateFocus = 9
    private const val DocumentMgrCreateContext = 3
    private const val DocumentMgrPush = 4
    private const val SinkAddRef = 1
    private const val SinkRelease = 2
    private const val SinkOnLockGranted = 8
}
