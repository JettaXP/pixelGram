package com.pixelgram.desktop.core

import com.pixelgram.desktop.core.MacObjC.cls
import com.pixelgram.desktop.core.MacObjC.sel
import com.pixelgram.desktop.core.MacObjC.send
import com.pixelgram.desktop.core.MacObjC.sendVoid
import com.pixelgram.desktop.core.MacObjC.string
import com.sun.jna.Callback
import com.sun.jna.Pointer
import java.awt.EventQueue
import java.awt.KeyboardFocusManager
import java.awt.event.InputEvent
import java.awt.event.KeyEvent

internal object MacMenus {
    fun interface Action : Callback {
        fun invoke(receiver: Pointer, selector: Pointer, sender: Pointer?)
    }

    private val commands = mutableMapOf<Pointer, () -> Unit>()
    private var installed: Pointer? = null
    private val delegate by lazy {
        MacObjC.makeObject("Menus", listOf(
            MacObjC.Method("swipeFeedback:", Action { _, _, _ ->
                runCatching { MacObjC.alignmentHaptic() }
            }, "v@:@"),
            MacObjC.Method("installMenus:", Action { _, _, _ ->
                runCatching { register() }.onFailure { AppLog.write("AppKit menu registration failed", it) }
            }, "v@:@"),
            MacObjC.Method("runCommand:", Action { _, _, sender ->
                commands[sender]?.let { action -> EventQueue.invokeLater { action() } }
            }, "v@:@"),
        ))
    }

    fun swipeFeedback() {
        if (AppPaths.isMac) runCatching { MacObjC.onMainThread(delegate, "swipeFeedback:") }
    }

    fun install() {
        runCatching { MacObjC.onMainThread(delegate, "installMenus:") }
            .onFailure { AppLog.write("AppKit menus unavailable", it) }
    }

    private fun register() {
        val app = send(cls("NSApplication"), "sharedApplication")
        val bar = MacObjC.lookup(app, "mainMenu") ?: return
        if (installed == bar) return
        val application = MacObjC.lookup(send(bar, "itemAtIndex:", Pointer.createConstant(0L)), "submenu")
        if (application != null) {
            val check = send(application, "insertItemWithTitle:action:keyEquivalent:atIndex:",
                string(tr("Check for updates") + "…"), sel("runCommand:"), string(""), Pointer.createConstant(1))
            bind(check) { Updater.check() }
        }
        editMenu(submenu(bar, if (I18n.code == "ru") "Правка" else "Edit"))
        val windows = submenu(bar, tr("Window"))
        item(windows, "Minimize", "performMiniaturize:", "m")
        item(windows, "Zoom", "performZoom:")
        item(windows, "Full screen", "toggleFullScreen:", "f", 1L shl 18)
        separator(windows)
        command(windows, "Contacts") { if (!AppLock.locked) MacSystem.contacts?.invoke() }
        command(windows, "New group") { if (!AppLock.locked) MacSystem.newChat?.invoke(false) }
        command(windows, "New channel") { if (!AppLock.locked) MacSystem.newChat?.invoke(true) }
        separator(windows)
        item(windows, "Bring All to Front", "arrangeInFront:")
        sendVoid(app, "setWindowsMenu:", windows)
        installed = bar
    }

    private fun submenu(bar: Pointer, title: String): Pointer {
        val root = send(send(cls("NSMenuItem"), "alloc"), "init")
        val menu = send(send(cls("NSMenu"), "alloc"), "initWithTitle:", string(title))
        sendVoid(root, "setTitle:", string(title))
        sendVoid(root, "setSubmenu:", menu)
        sendVoid(bar, "addItem:", root)
        sendVoid(menu, "release")
        sendVoid(root, "release")
        return menu
    }

    private fun item(menu: Pointer, title: String, action: String, key: String = "", flags: Long = 0): Pointer {
        val result = send(menu, "addItemWithTitle:action:keyEquivalent:", string(tr(title)), sel(action), string(key))
        if (flags != 0L) MacObjC.setInteger(result, "setKeyEquivalentModifierMask:", flags or (1L shl 20))
        return result
    }

    private fun separator(menu: Pointer) = sendVoid(menu, "addItem:", send(cls("NSMenuItem"), "separatorItem"))

    private fun bind(item: Pointer, command: () -> Unit) {
        commands[item] = command
        sendVoid(item, "setTarget:", delegate)
    }

    private fun command(menu: Pointer, title: String, action: () -> Unit) =
        bind(item(menu, title, "runCommand:"), action)

    private fun editMenu(menu: Pointer) {
        fun edit(title: String, key: Char, shift: Boolean = false) {
            val entry = item(menu, title, "runCommand:", key.toString(), if (shift) 1L shl 17 else 0L)
            bind(entry) {
                val focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner ?: return@bind
                val mods = InputEvent.META_DOWN_MASK or (if (shift) InputEvent.SHIFT_DOWN_MASK else 0)
                val code = KeyEvent.getExtendedKeyCodeForChar(key.code)
                for (id in listOf(KeyEvent.KEY_PRESSED, KeyEvent.KEY_RELEASED)) {
                    focus.dispatchEvent(KeyEvent(focus, id, System.currentTimeMillis(), mods, code, key))
                }
            }
        }
        edit("Undo", 'z')
        edit("Redo", 'z', true)
        separator(menu)
        edit("Cut", 'x')
        edit("Copy", 'c')
        edit("Paste", 'v')
        edit("Select All", 'a')
        separator(menu)
        edit("Bold", 'b')
        edit("Italic", 'i')
        edit("Underline", 'u')
        edit("Strikethrough", 'x', true)
        edit("Quote", '.', true)
        edit("Monospace", 'm', true)
    }
}
