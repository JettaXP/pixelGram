package com.pixelgram.desktop.ui.theme

import androidx.compose.ui.graphics.luminance

import com.pixelgram.desktop.ui.main.Links
import com.pixelgram.desktop.core.PowerSaving
import com.pixelgram.desktop.core.InstantMotion
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.dynamiccolor.DynamicColor
import com.materialkolor.dynamiccolor.DynamicScheme
import com.materialkolor.dynamiccolor.MaterialDynamicColors
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.SchemeContent
import com.materialkolor.scheme.SchemeExpressive
import com.materialkolor.scheme.SchemeFruitSalad
import com.materialkolor.scheme.SchemeMonochrome
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeRainbow
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.scheme.SchemeVibrant
import com.pixelgram.desktop.core.AppPaths
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.core.ThemeMode

val SeedColors = listOf(
    0xFF6750A4.toInt(),
    0xFF0061A4.toInt(),
    0xFF006A6A.toInt(),
    0xFF386A20.toInt(),
    0xFF8B5000.toInt(),
    0xFFB3261E.toInt(),
    0xFF984061.toInt(),
    0xFF5B5F71.toInt(),
)

@Composable
fun isDarkTheme(settings: AppSettings): Boolean = if (settings.israelLogo.value) false else when (settings.themeMode.value) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

@Composable
fun appColorScheme(settings: AppSettings): ColorScheme {
    if (settings.israelLogo.value) return remember { israelScheme() }
    val dark = isDarkTheme(settings)
    val seed = when {
        settings.activeTheme.isEmpty() -> settings.seedColor.value
        dark -> settings.cloudDark.value
        else -> settings.cloudLight.value
    }
    val style = settings.colorStyle.value
    val seedScheme = remember(seed, dark, style) { schemeFromSeed(seed, dark, style) }
    val matugenScheme = if (AppPaths.isLinux && settings.matugen.value) {
        rememberMatugenScheme()
    } else {
        null
    }
    val systemAccentSeed = if (AppPaths.isWindows && settings.systemAccent.value) {
        rememberSystemAccentSeed()
    } else {
        null
    }
    val systemAccentScheme = systemAccentSeed?.let { accent ->
        remember(accent, dark, style) { schemeFromSeed(accent, dark, style) }
    }
    return systemAccentScheme ?: matugenScheme ?: seedScheme
}

val LocalAppSettings = androidx.compose.runtime.staticCompositionLocalOf<AppSettings?> { null }

@Composable
fun PixelTheme(settings: AppSettings, content: @Composable () -> Unit) {
    PowerSaving.settings = settings
    com.pixelgram.desktop.core.BatterySaver.start()
    com.pixelgram.desktop.core.I18n.settings = settings
    com.pixelgram.desktop.core.WindowTitle.settings = settings
    com.pixelgram.desktop.core.LocalNames.settings = settings
    com.pixelgram.desktop.core.AudioDevices.settings = settings
    val corners = com.pixelgram.desktop.ui.components.cornerSpec(settings)
    val font = messageFont(settings)
    val typography = font.family?.takeIf { font.everywhere }?.let(::typographyWith) ?: PixelTypography
    MaterialExpressiveTheme(
        colorScheme = appColorScheme(settings),
        motionScheme = (if (settings.interfaceAnimations.value && !com.pixelgram.desktop.core.BatterySaver.saving) MotionScheme.expressive() else InstantMotion).also { com.pixelgram.desktop.ui.components.Motion.scheme = it },
        typography = typography,
        shapes = com.pixelgram.desktop.ui.components.cornerShapes(corners),
    ) {
        val base = androidx.compose.ui.platform.LocalDensity.current
        val scale = if (settings.defaultScale.value) recommendedScale(base) else settings.interfaceScale.value.coerceIn(MinScale, MaxScale) / 100f
        val density = remember(base, scale) { androidx.compose.ui.unit.Density(base.density * scale, base.fontScale) }
        CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides density,
            androidx.compose.foundation.LocalIndication provides androidx.compose.material3.ripple(),
            LocalUriHandler provides Links,
            com.pixelgram.desktop.ui.components.LocalCorners provides corners,
            LocalMessageFont provides font,
            LocalAppSettings provides settings,
            androidx.compose.foundation.LocalContextMenuRepresentation provides com.pixelgram.desktop.ui.components.PixelContextMenu,
            androidx.compose.ui.platform.LocalLayoutDirection provides
                if (com.pixelgram.desktop.core.I18n.rtl) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr,
            content = content,
        )
    }
}

private val IsraelBlue = Color(0xFF0038B8)
const val MinScale = 75
const val MaxScale = 200

private const val ReferenceWidth = 1920

fun recommendedScale(base: androidx.compose.ui.unit.Density): Float {
    if (base.density > 1.01f) return 1f
    val width = runCatching {
        java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
            .defaultScreenDevice.defaultConfiguration.bounds.width
    }.getOrDefault(0)
    if (width <= ReferenceWidth) return 1f
    val raw = width / ReferenceWidth.toFloat()
    val stepped = kotlin.math.ceil(raw * 4f) / 4f
    return stepped.coerceIn(1f, MaxScale / 100f)
}
private val IsraelPaper = Color(0xFFF7F9FF)

fun israelScheme(): ColorScheme = schemeFromSeed(IsraelBlue.toArgb(), false).copy(
    primary = IsraelBlue,
    onPrimary = Color.White,
    surfaceTint = IsraelBlue,
    background = Color.White,
    surface = Color.White,
    surfaceBright = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = IsraelPaper,
)

enum class ColorStyle(val title: String) {
    TonalSpot("Tonal spot"),
    Expressive("Expressive"),
    Vibrant("Vibrant"),
    FruitSalad("Fruit salad"),
    Rainbow("Rainbow"),
    Content("Content"),
    Neutral("Neutral"),
    Monochrome("Monochrome");

    fun scheme(seed: Int, dark: Boolean): DynamicScheme {
        val hct = Hct.fromInt(seed)
        val platform = DynamicScheme.Platform.PHONE
        val modern = ColorSpec.SpecVersion.SPEC_2025
        return when (this) {
            TonalSpot -> SchemeTonalSpot(hct, dark, 0.0, modern, platform)
            Expressive -> SchemeExpressive(hct, dark, 0.0, modern, platform)
            Vibrant -> SchemeVibrant(hct, dark, 0.0, modern, platform)
            FruitSalad -> SchemeFruitSalad(hct, dark, 0.0, modern, platform)
            Rainbow -> SchemeRainbow(hct, dark, 0.0, modern, platform)
            Content -> SchemeContent(hct, dark, 0.0, modern, platform)
            Neutral -> SchemeNeutral(hct, dark, 0.0, modern, platform)
            Monochrome -> SchemeMonochrome(hct, dark, 0.0, modern, platform)
        }
    }
}

fun schemeFromSeed(seed: Int, dark: Boolean, style: ColorStyle = ColorStyle.TonalSpot): ColorScheme {
    val scheme = style.scheme(seed, dark)
    val colors = MaterialDynamicColors()
    fun DynamicColor.color() = Color(getArgb(scheme))

    val roles = mapOf(
        "primary" to colors.primary.color(),
        "onPrimary" to colors.onPrimary.color(),
        "primaryContainer" to colors.primaryContainer.color(),
        "onPrimaryContainer" to colors.onPrimaryContainer.color(),
        "inversePrimary" to colors.inversePrimary.color(),
        "secondary" to colors.secondary.color(),
        "onSecondary" to colors.onSecondary.color(),
        "secondaryContainer" to colors.secondaryContainer.color(),
        "onSecondaryContainer" to colors.onSecondaryContainer.color(),
        "tertiary" to colors.tertiary.color(),
        "onTertiary" to colors.onTertiary.color(),
        "tertiaryContainer" to colors.tertiaryContainer.color(),
        "onTertiaryContainer" to colors.onTertiaryContainer.color(),
        "background" to colors.background.color(),
        "onBackground" to colors.onBackground.color(),
        "surface" to colors.surface.color(),
        "onSurface" to colors.onSurface.color(),
        "surfaceVariant" to colors.surfaceVariant.color(),
        "onSurfaceVariant" to colors.onSurfaceVariant.color(),
        "surfaceTint" to colors.surfaceTint.color(),
        "inverseSurface" to colors.inverseSurface.color(),
        "inverseOnSurface" to colors.inverseOnSurface.color(),
        "error" to colors.error.color(),
        "onError" to colors.onError.color(),
        "errorContainer" to colors.errorContainer.color(),
        "onErrorContainer" to colors.onErrorContainer.color(),
        "outline" to colors.outline.color(),
        "outlineVariant" to colors.outlineVariant.color(),
        "scrim" to colors.scrim.color(),
        "surfaceBright" to colors.surfaceBright.color(),
        "surfaceDim" to colors.surfaceDim.color(),
        "surfaceContainer" to colors.surfaceContainer.color(),
        "surfaceContainerHigh" to colors.surfaceContainerHigh.color(),
        "surfaceContainerHighest" to colors.surfaceContainerHighest.color(),
        "surfaceContainerLow" to colors.surfaceContainerLow.color(),
        "surfaceContainerLowest" to colors.surfaceContainerLowest.color(),
    )
    return colorSchemeOf(roles, dark)
}

fun colorSchemeOf(roles: Map<String, Color>, dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = roles["primary"] ?: base.primary,
        onPrimary = roles["onPrimary"] ?: base.onPrimary,
        primaryContainer = roles["primaryContainer"] ?: base.primaryContainer,
        onPrimaryContainer = roles["onPrimaryContainer"] ?: base.onPrimaryContainer,
        inversePrimary = roles["inversePrimary"] ?: base.inversePrimary,
        secondary = roles["secondary"] ?: base.secondary,
        onSecondary = roles["onSecondary"] ?: base.onSecondary,
        secondaryContainer = roles["secondaryContainer"] ?: base.secondaryContainer,
        onSecondaryContainer = roles["onSecondaryContainer"] ?: base.onSecondaryContainer,
        tertiary = roles["tertiary"] ?: base.tertiary,
        onTertiary = roles["onTertiary"] ?: base.onTertiary,
        tertiaryContainer = roles["tertiaryContainer"] ?: base.tertiaryContainer,
        onTertiaryContainer = roles["onTertiaryContainer"] ?: base.onTertiaryContainer,
        background = roles["background"] ?: base.background,
        onBackground = roles["onBackground"] ?: base.onBackground,
        surface = roles["surface"] ?: base.surface,
        onSurface = roles["onSurface"] ?: base.onSurface,
        surfaceVariant = roles["surfaceVariant"] ?: base.surfaceVariant,
        onSurfaceVariant = roles["onSurfaceVariant"] ?: base.onSurfaceVariant,
        surfaceTint = roles["surfaceTint"] ?: base.surfaceTint,
        inverseSurface = roles["inverseSurface"] ?: base.inverseSurface,
        inverseOnSurface = roles["inverseOnSurface"] ?: base.inverseOnSurface,
        error = roles["error"] ?: base.error,
        onError = roles["onError"] ?: base.onError,
        errorContainer = roles["errorContainer"] ?: base.errorContainer,
        onErrorContainer = roles["onErrorContainer"] ?: base.onErrorContainer,
        outline = roles["outline"] ?: base.outline,
        outlineVariant = roles["outlineVariant"] ?: base.outlineVariant,
        scrim = roles["scrim"] ?: base.scrim,
        surfaceBright = roles["surfaceBright"] ?: base.surfaceBright,
        surfaceContainer = roles["surfaceContainer"] ?: base.surfaceContainer,
        surfaceContainerHigh = roles["surfaceContainerHigh"] ?: base.surfaceContainerHigh,
        surfaceContainerHighest = roles["surfaceContainerHighest"] ?: base.surfaceContainerHighest,
        surfaceContainerLow = roles["surfaceContainerLow"] ?: base.surfaceContainerLow,
        surfaceContainerLowest = roles["surfaceContainerLowest"] ?: base.surfaceContainerLowest,
        surfaceDim = roles["surfaceDim"] ?: base.surfaceDim,
    )
}

val ColorScheme.outgoingAccent: Color
    get() = if (contrast(primary, primaryContainer) >= MinAccentContrast) primary else onPrimaryContainer

private fun contrast(a: Color, b: Color): Float {
    val first = a.luminance() + 0.05f
    val second = b.luminance() + 0.05f
    return maxOf(first, second) / minOf(first, second)
}

private const val MinAccentContrast = 3f
