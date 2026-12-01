package com.balajitechlabs.quickdash.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.THEME_SEED_NEUTRAL
import com.balajitechlabs.quickdash.data.THEME_SEED_SYSTEM
import com.balajitechlabs.quickdash.data.ThemeMode

@Immutable
data class PastelBadgeColors(
    val container: Color,
    val content: Color,
)

@Immutable
data class QuickDashExtras(
    val badgeMint: PastelBadgeColors,
    val badgeSky: PastelBadgeColors,
    val badgeLavender: PastelBadgeColors,
    val badgeAmber: PastelBadgeColors,
    val badgeRose: PastelBadgeColors,
    val successContainer: Color,
    val onSuccessContainer: Color,
)

private val DarkExtras = QuickDashExtras(
    badgeMint = PastelBadgeColors(Color(0xFFCEEAD0), Color(0xFF164A25)),
    badgeSky = PastelBadgeColors(Color(0xFFC1DFFC), Color(0xFF144272)),
    badgeLavender = PastelBadgeColors(Color(0xFFD9C7F7), Color(0xFF422774)),
    badgeAmber = PastelBadgeColors(Color(0xFFFCD9B6), Color(0xFF6B3A10)),
    badgeRose = PastelBadgeColors(Color(0xFFFBCFE8), Color(0xFF6B1D45)),
    successContainer = Color(0xFF173325),
    onSuccessContainer = Color(0xFF86EFAC),
)

private val LightExtras = QuickDashExtras(
    badgeMint = PastelBadgeColors(Color(0xFFC8E6C9), Color(0xFF1B5E20)),
    badgeSky = PastelBadgeColors(Color(0xFFBBDEFB), Color(0xFF0D47A1)),
    badgeLavender = PastelBadgeColors(Color(0xFFE1BEE7), Color(0xFF4A148C)),
    badgeAmber = PastelBadgeColors(Color(0xFFFFE0B2), Color(0xFFE65100)),
    badgeRose = PastelBadgeColors(Color(0xFFF8BBD0), Color(0xFF880E4F)),
    successContainer = Color(0xFFD8F3DC),
    onSuccessContainer = Color(0xFF1B4332),
)

val LocalQuickDashExtras = staticCompositionLocalOf { DarkExtras }
val LocalQuickDashPrefs = compositionLocalOf { QuickDashPrefs() }
private val LocalQuickDashDarkTheme = compositionLocalOf<Boolean?> { null }

object QuickDashThemeExtras {
    val current: QuickDashExtras
        @Composable get() = LocalQuickDashExtras.current
}

@Composable
fun isQuickDashDarkTheme(): Boolean {
    LocalQuickDashDarkTheme.current?.let { return it }
    val prefs = LocalQuickDashPrefs.current
    val systemDark = isSystemInDarkTheme()
    return when (prefs.themeMode) {
        ThemeMode.AUTO -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
}

fun platformDynamicColorScheme(context: Context, isDark: Boolean): ColorScheme? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    return if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}

@Composable
fun rememberQuickDashColorScheme(
    prefs: QuickDashPrefs,
    isDark: Boolean,
): ColorScheme {
    val context = LocalContext.current
    val dynamicScheme = remember(context, isDark) {
        platformDynamicColorScheme(context, isDark)
    }
    return remember(dynamicScheme, isDark, prefs.amoledMode, prefs.themeColorSeed) {
        when {
            prefs.themeColorSeed == THEME_SEED_NEUTRAL ->
                neutralColorScheme(isDark, prefs.amoledMode)

            prefs.themeColorSeed != THEME_SEED_SYSTEM -> {
                val seedArgb = prefs.themeColorSeed.toLongOrNull(16)?.toInt() ?: 0xFF4F6DF5.toInt()
                colorSchemeFromSeed(seedArgb, isDark, prefs.amoledMode)
            }

            dynamicScheme != null ->
                dynamicScheme.maybeAmoled(prefs.amoledMode && isDark)

            else ->
                colorSchemeFromSeed(0xFF4F6DF5.toInt(), isDark, prefs.amoledMode)
        }
    }
}

@Composable
fun QuickDashTheme(
    prefs: QuickDashPrefs = QuickDashPrefs(),
    darkThemeOverride: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = darkThemeOverride ?: when (prefs.themeMode) {
        ThemeMode.AUTO -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = rememberQuickDashColorScheme(prefs = prefs, isDark = effectiveDark)
    val extras = if (effectiveDark) DarkExtras else LightExtras

    CompositionLocalProvider(
        LocalQuickDashPrefs provides prefs,
        LocalQuickDashDarkTheme provides effectiveDark,
        LocalQuickDashExtras provides extras,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
