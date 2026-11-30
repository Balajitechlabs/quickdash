package com.balajitechlabs.quickdash.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import com.materialkolor.scheme.SchemeTonalSpot

data class ColorPaletteOption(
    val name: String,
    val seedHex: String,
    val seedArgb: Int,
)

val presetPalettes: List<ColorPaletteOption> = listOf(
    ColorPaletteOption("Indigo", "FF4F6DF5", 0xFF4F6DF5.toInt()),
    ColorPaletteOption("Ocean", "FF006D77", 0xFF006D77.toInt()),
    ColorPaletteOption("Mint", "FF1F7A4C", 0xFF1F7A4C.toInt()),
    ColorPaletteOption("Violet", "FF7C4DFF", 0xFF7C4DFF.toInt()),
    ColorPaletteOption("Rose", "FFC2185B", 0xFFC2185B.toInt()),
    ColorPaletteOption("Amber", "FFC97A00", 0xFFC97A00.toInt()),
    ColorPaletteOption("Crimson", "FFB3261E", 0xFFB3261E.toInt()),
    ColorPaletteOption("Teal", "FF00796B", 0xFF00796B.toInt()),
    ColorPaletteOption("Cobalt", "FF247EE0", 0xFF247EE0.toInt()),
    ColorPaletteOption("Plum", "FF8E24AA", 0xFF8E24AA.toInt()),
    ColorPaletteOption("Sage", "FF4E6E58", 0xFF4E6E58.toInt()),
    ColorPaletteOption("Copper", "FFB85C38", 0xFFB85C38.toInt()),
)

internal fun ColorScheme.maybeAmoled(amoled: Boolean): ColorScheme =
    if (amoled) {
        copy(
            surface = Color.Black,
            background = Color.Black,
            inverseSurface = Color.White,
        )
    } else {
        this
    }

private fun buildColorScheme(
    p: TonalPalette,
    s: TonalPalette,
    t: TonalPalette,
    n: TonalPalette,
    nv: TonalPalette,
    e: TonalPalette,
    isDark: Boolean,
    isAmoledMode: Boolean,
): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = Color(p.tone(80)),
            onPrimary = Color(p.tone(20)),
            primaryContainer = Color(p.tone(30)),
            onPrimaryContainer = Color(p.tone(90)),
            inversePrimary = Color(p.tone(40)),
            secondary = Color(s.tone(80)),
            onSecondary = Color(s.tone(20)),
            secondaryContainer = Color(s.tone(30)),
            onSecondaryContainer = Color(s.tone(90)),
            tertiary = Color(t.tone(80)),
            onTertiary = Color(t.tone(20)),
            tertiaryContainer = Color(t.tone(30)),
            onTertiaryContainer = Color(t.tone(90)),
            background = Color(n.tone(6)),
            onBackground = Color(n.tone(90)),
            surface = Color(n.tone(6)),
            onSurface = Color(n.tone(90)),
            surfaceVariant = Color(nv.tone(30)),
            onSurfaceVariant = Color(nv.tone(80)),
            surfaceTint = Color(p.tone(80)),
            inverseSurface = Color(n.tone(90)),
            inverseOnSurface = Color(n.tone(20)),
            error = Color(e.tone(80)),
            onError = Color(e.tone(20)),
            errorContainer = Color(e.tone(30)),
            onErrorContainer = Color(e.tone(90)),
            outline = Color(nv.tone(60)),
            outlineVariant = Color(nv.tone(30)),
            scrim = Color(n.tone(0)),
            surfaceBright = Color(n.tone(24)),
            surfaceDim = Color(n.tone(6)),
            surfaceContainer = Color(n.tone(12)),
            surfaceContainerHigh = Color(n.tone(17)),
            surfaceContainerHighest = Color(n.tone(22)),
            surfaceContainerLow = Color(n.tone(10)),
            surfaceContainerLowest = Color(n.tone(4)),
            primaryFixed = Color(p.tone(90)),
            primaryFixedDim = Color(p.tone(80)),
            onPrimaryFixed = Color(p.tone(10)),
            onPrimaryFixedVariant = Color(p.tone(30)),
            secondaryFixed = Color(s.tone(90)),
            secondaryFixedDim = Color(s.tone(80)),
            onSecondaryFixed = Color(s.tone(10)),
            onSecondaryFixedVariant = Color(s.tone(30)),
            tertiaryFixed = Color(t.tone(90)),
            tertiaryFixedDim = Color(t.tone(80)),
            onTertiaryFixed = Color(t.tone(10)),
            onTertiaryFixedVariant = Color(t.tone(30)),
        )
    } else {
        lightColorScheme(
            primary = Color(p.tone(40)),
            onPrimary = Color(p.tone(100)),
            primaryContainer = Color(p.tone(90)),
            onPrimaryContainer = Color(p.tone(10)),
            inversePrimary = Color(p.tone(80)),
            secondary = Color(s.tone(40)),
            onSecondary = Color(s.tone(100)),
            secondaryContainer = Color(s.tone(90)),
            onSecondaryContainer = Color(s.tone(10)),
            tertiary = Color(t.tone(40)),
            onTertiary = Color(t.tone(100)),
            tertiaryContainer = Color(t.tone(90)),
            onTertiaryContainer = Color(t.tone(10)),
            background = Color(n.tone(99)),
            onBackground = Color(n.tone(10)),
            surface = Color(n.tone(99)),
            onSurface = Color(n.tone(10)),
            surfaceVariant = Color(nv.tone(90)),
            onSurfaceVariant = Color(nv.tone(30)),
            surfaceTint = Color(p.tone(40)),
            inverseSurface = Color(n.tone(20)),
            inverseOnSurface = Color(n.tone(95)),
            error = Color(e.tone(40)),
            onError = Color(e.tone(100)),
            errorContainer = Color(e.tone(90)),
            onErrorContainer = Color(e.tone(10)),
            outline = Color(nv.tone(50)),
            outlineVariant = Color(nv.tone(80)),
            scrim = Color(n.tone(0)),
            surfaceBright = Color(n.tone(98)),
            surfaceDim = Color(n.tone(87)),
            surfaceContainer = Color(n.tone(94)),
            surfaceContainerHigh = Color(n.tone(92)),
            surfaceContainerHighest = Color(n.tone(90)),
            surfaceContainerLow = Color(n.tone(96)),
            surfaceContainerLowest = Color(n.tone(100)),
            primaryFixed = Color(p.tone(90)),
            primaryFixedDim = Color(p.tone(80)),
            onPrimaryFixed = Color(p.tone(10)),
            onPrimaryFixedVariant = Color(p.tone(30)),
            secondaryFixed = Color(s.tone(90)),
            secondaryFixedDim = Color(s.tone(80)),
            onSecondaryFixed = Color(s.tone(10)),
            onSecondaryFixedVariant = Color(s.tone(30)),
            tertiaryFixed = Color(t.tone(90)),
            tertiaryFixedDim = Color(t.tone(80)),
            onTertiaryFixed = Color(t.tone(10)),
            onTertiaryFixedVariant = Color(t.tone(30)),
        )
    }.maybeAmoled(isAmoledMode && isDark)
}

fun colorSchemeFromSeed(
    seedArgb: Int,
    isDark: Boolean,
    isAmoledMode: Boolean = false,
): ColorScheme {
    val hct = Hct.fromInt(seedArgb)
    val scheme = SchemeTonalSpot(hct, isDark, 0.0)
    return buildColorScheme(
        p = scheme.primaryPalette,
        s = scheme.secondaryPalette,
        t = scheme.tertiaryPalette,
        n = scheme.neutralPalette,
        nv = scheme.neutralVariantPalette,
        e = scheme.errorPalette,
        isDark = isDark,
        isAmoledMode = isAmoledMode,
    )
}

fun neutralColorScheme(
    isDark: Boolean,
    isAmoledMode: Boolean = false,
): ColorScheme {
    val hct = Hct.fromInt(0xFF1A1A1A.toInt())
    val scheme = SchemeTonalSpot(hct, isDark, 0.0)
    val monoPalette = TonalPalette.fromHueAndChroma(0.0, 0.0)
    val base = buildColorScheme(
        p = monoPalette,
        s = monoPalette,
        t = monoPalette,
        n = monoPalette,
        nv = monoPalette,
        e = scheme.errorPalette,
        isDark = isDark,
        isAmoledMode = isAmoledMode,
    )
    return if (isDark) {
        base.copy(
            primary = Color(0xFFFFFFFF),
            onPrimary = Color(0xFF000000),
            primaryContainer = Color(0xFF262626),
            onPrimaryContainer = Color(0xFFFFFFFF),
            secondary = Color(0xFFD4D4D4),
            onSecondary = Color(0xFF121212),
            secondaryContainer = Color(0xFF2C2C2C),
            onSecondaryContainer = Color(0xFFF2F2F2),
            tertiary = Color(0xFFBDBDBD),
            onTertiary = Color(0xFF121212),
        )
    } else {
        base.copy(
            primary = Color(0xFF000000),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE8E8E8),
            onPrimaryContainer = Color(0xFF000000),
            secondary = Color(0xFF3D3D3D),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE0E0E0),
            onSecondaryContainer = Color(0xFF141414),
            tertiary = Color(0xFF525252),
            onTertiary = Color(0xFFFFFFFF),
        )
    }
}
