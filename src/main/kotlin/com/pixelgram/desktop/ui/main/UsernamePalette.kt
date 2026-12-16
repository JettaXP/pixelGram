package com.pixelgram.desktop.ui.main

import androidx.compose.ui.graphics.Color
import java.util.Locale

internal data class UsernamePalette(
    val name: String,
    val center: Color,
    val edge: Color,
    val pattern: Color,
    val label: Color,
)

private val usernamePalettes = listOf(
    UsernamePalette("Light Olive", Color(0xFFC2AF64), Color(0xFF887E45), Color(0xFF594C04), Color(0xFFF5EBBC)),
    UsernamePalette("Amber", Color(0xFFDAB345), Color(0xFFB1802A), Color(0xFF7A3100), Color(0xFFFFEDC7)),
    UsernamePalette("Malachite", Color(0xFF95B457), Color(0xFF3D9755), Color(0xFF046B06), Color(0xFFC2EFBE)),
    UsernamePalette("Emerald", Color(0xFF78C585), Color(0xFF42A171), Color(0xFF006532), Color(0xFFB9F9D9)),
    UsernamePalette("Pacific Cyan", Color(0xFF5ABEA6), Color(0xFF3D95BA), Color(0xFF02648D), Color(0xFFB6EFFF)),
    UsernamePalette("Navy Blue", Color(0xFF6C9EDD), Color(0xFF5C6EC9), Color(0xFF1239A2), Color(0xFFD3E1FF)),
    UsernamePalette("Electric Indigo", Color(0xFFA980F3), Color(0xFF5B62D8), Color(0xFF3722AB), Color(0xFFD8D8FF)),
    UsernamePalette("Electric Purple", Color(0xFFCA70C6), Color(0xFF9662D4), Color(0xFF620FB4), Color(0xFFEBCEFF)),
    UsernamePalette("Mexican Pink", Color(0xFFE36692), Color(0xFFC9497C), Color(0xFF750230), Color(0xFFFFD6E6)),
    UsernamePalette("Fire Engine", Color(0xFFF05F4F), Color(0xFFC43949), Color(0xFF690009), Color(0xFFFFB7A6)),
    UsernamePalette("Burgundy", Color(0xFFA35E66), Color(0xFF6D414A), Color(0xFF340307), Color(0xFFE7BCC0)),
    UsernamePalette("Coral Red", Color(0xFFDA896B), Color(0xFFC4654F), Color(0xFF891200), Color(0xFFFFD9D2)),
    UsernamePalette("Steel Grey", Color(0xFF97A2AC), Color(0xFF63727C), Color(0xFF334552), Color(0xFFDFE4E8)),
    UsernamePalette("Pine Green", Color(0xFF6BA97C), Color(0xFF3E7970), Color(0xFF0B4833), Color(0xFFD8F5E5)),
    UsernamePalette("Chocolate", Color(0xFFA46E58), Color(0xFF74443B), Color(0xFF3E0A02), Color(0xFFE4B6AC)),
    UsernamePalette("Black", Color(0xFF363738), Color(0xFF0E0F0F), Color(0xFF6C6868), Color(0xFF8C8F91)),
    UsernamePalette("Indigo Dye", Color(0xFF537991), Color(0xFF416479), Color(0xFF031B29), Color(0xFFC2DCEE)),
    UsernamePalette("Neon Blue", Color(0xFF7596F9), Color(0xFF6862E4), Color(0xFF2828BC), Color(0xFFCFDDFF)),
    UsernamePalette("Grape", Color(0xFF9D74C1), Color(0xFF794DA0), Color(0xFF3E0A6B), Color(0xFFE0BDFE)),
)

private val usernamePaletteFallback = UsernamePalette(
    "Fallback",
    Color(0xFFB9B8F4),
    Color(0xFF5253C8),
    Color(0xFF36377E),
    Color(0xFFEBEBFF),
)

internal fun usernamePaletteIndex(username: String): Int =
    Math.floorMod(username.removePrefix("@").lowercase(Locale.ROOT).hashCode(), 19)

internal fun usernamePaletteAt(index: Int): UsernamePalette =
    usernamePalettes.getOrNull(index) ?: usernamePaletteFallback

internal fun usernamePalette(username: String): UsernamePalette =
    usernamePaletteAt(usernamePaletteIndex(username))
