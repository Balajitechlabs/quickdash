package com.balajitechlabs.quickdash.ui.settings

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.THEME_SEED_NEUTRAL
import com.balajitechlabs.quickdash.data.THEME_SEED_SYSTEM
import com.balajitechlabs.quickdash.data.ThemeMode
import com.balajitechlabs.quickdash.ui.components.AppRipple
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashAnimatedBackground
import com.balajitechlabs.quickdash.ui.components.rememberRippleOrigin
import com.balajitechlabs.quickdash.ui.components.kit.staggeredRiseIn
import com.balajitechlabs.quickdash.ui.theme.QuickDashTheme
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.ui.theme.colorSchemeFromSeed
import com.balajitechlabs.quickdash.ui.theme.isQuickDashDarkTheme
import com.balajitechlabs.quickdash.ui.theme.neutralColorScheme
import com.balajitechlabs.quickdash.ui.theme.presetPalettes
import com.balajitechlabs.quickdash.ui.theme.rememberQuickDashColorScheme
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.hazeSource

@Composable
fun AppearanceScreen(
    prefs: QuickDashPrefs,
    hazeState: HazeState,
    onBack: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleAmoled: (Boolean) -> Unit,
    onSelectSeed: (String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val effectiveDark = isQuickDashDarkTheme()
    val edgeFeedback = LocalEdgeFeedback.current

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = statusTop + 68.dp,
            bottom = navBottom + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
                // Live Theme Preview Card
                item {
                    Box(modifier = Modifier.staggeredRiseIn(index = 0)) {
                        LiveThemePreviewCard(prefs = prefs)
                    }
                }

                // Light / Auto / Dark Circular Picker
                item {
                    Box(modifier = Modifier.staggeredRiseIn(index = 1)) {
                        ThemeModePickerCard(
                            prefs = prefs,
                            onSelectMode = { mode ->
                                onSelectThemeMode(mode)
                            },
                        )
                    }
                }

                // OLED Pitch-Black Toggle
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredRiseIn(index = 2)
                            .clip(RoundedCornerShape(24.dp))
                            .hazeBlur(input = HazeInput.Backdrop(hazeState), style = HazeMaterials.ultraThin()),
                        shape = RoundedCornerShape(24.dp),
                        color = scheme.surfaceContainer.copy(alpha = 0.72f),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = effectiveDark) {
                                    val next = !prefs.amoledMode
                                    onToggleAmoled(next)
                                    edgeFeedback(
                                        if (next) "AMOLED Black On" else "AMOLED Black Off",
                                        if (next) "True pitch-black surfaces active" else "Standard dark surfaces active",
                                        "AM",
                                        next,
                                    )
                                }
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "OLED Pitch Black",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (effectiveDark) scheme.onSurface else scheme.onSurfaceVariant,
                                )
                                Text(
                                    text = if (effectiveDark) {
                                        "Pure #000000 background for AMOLED screens"
                                    } else {
                                        "Switch to Dark or Auto (at night) to use OLED black"
                                    },
                                    fontSize = 12.sp,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Switch(
                                checked = prefs.amoledMode && effectiveDark,
                                enabled = effectiveDark,
                                onCheckedChange = { next ->
                                    onToggleAmoled(next)
                                    edgeFeedback(
                                        if (next) "AMOLED Black On" else "AMOLED Black Off",
                                        if (next) "True pitch-black surfaces active" else "Standard dark surfaces active",
                                        "AM",
                                        next,
                                    )
                                },
                            )
                        }
                    }
                }

                // Color Palette Quadrant Swatches (System + Neutral + 12 Presets)
                item {
                    Box(modifier = Modifier.staggeredRiseIn(index = 3)) {
                        ColorPaletteSwatchesCard(
                            prefs = prefs,
                            isDark = effectiveDark,
                            onSelectSeed = { seed ->
                                onSelectSeed(seed)
                            },
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
}

@Composable
private fun LiveThemePreviewCard(prefs: QuickDashPrefs) {
    val outerScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = outerScheme.surfaceContainer,
        border = BorderStroke(1.dp, outerScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "LIVE PREVIEW",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = outerScheme.primary,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            )
            QuickDashTheme(prefs = prefs) {
                val previewScheme = MaterialTheme.colorScheme
                val extras = QuickDashThemeExtras.current
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = previewScheme.background,
                    border = BorderStroke(1.dp, previewScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(com.balajitechlabs.quickdash.R.drawable.ic_launcher_monochrome),
                                    contentDescription = null,
                                    tint = previewScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    "QuickDash",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = previewScheme.onBackground,
                                )
                            }
                            Surface(shape = CircleShape, color = previewScheme.primaryContainer) {
                                Text(
                                    prefs.themeMode.label,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = previewScheme.onPrimaryContainer,
                                )
                            }
                        }

                        // Mini left-aligned pills preview
                        listOf(
                            Triple("QR", "Quick Collect", extras.badgeMint),
                            Triple("PW", "Power Tools", extras.badgeSky),
                        ).forEach { (code, name, badge) ->
                            Surface(
                                shape = CircleShape,
                                color = previewScheme.surfaceContainerHigh,
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(badge.container),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(code, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = badge.content)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(name, fontSize = 11.sp, color = previewScheme.onSurface)
                                }
                            }
                        }

                        // Mini docked input row
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = previewScheme.surfaceContainerHighest,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Search tools...", fontSize = 11.sp, color = previewScheme.onSurfaceVariant)
                                Surface(shape = CircleShape, color = previewScheme.primary) {
                                    Text(
                                        "Run",
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = previewScheme.onPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ThemeModePickerCard(
    prefs: QuickDashPrefs,
    onSelectMode: (ThemeMode) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val lightScheme = rememberQuickDashColorScheme(prefs = prefs.copy(themeMode = ThemeMode.LIGHT), isDark = false)
    val darkScheme = rememberQuickDashColorScheme(prefs = prefs.copy(themeMode = ThemeMode.DARK), isDark = true)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Theme Mode",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ThemeModeCircle(
                    label = "Light",
                    selected = prefs.themeMode == ThemeMode.LIGHT,
                    onClick = { onSelectMode(ThemeMode.LIGHT) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(lightScheme.surface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.LightMode,
                            contentDescription = "Light",
                            tint = lightScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                ThemeModeCircle(
                    label = "Auto",
                    selected = prefs.themeMode == ThemeMode.AUTO,
                    onClick = { onSelectMode(ThemeMode.AUTO) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    0.0f to lightScheme.surface,
                                    0.49f to lightScheme.surface,
                                    0.51f to darkScheme.surface,
                                    1.0f to darkScheme.surface,
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(scheme.primaryContainer),
                        )
                    }
                }

                ThemeModeCircle(
                    label = "Dark",
                    selected = prefs.themeMode == ThemeMode.DARK,
                    onClick = { onSelectMode(ThemeMode.DARK) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(darkScheme.surface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.DarkMode,
                            contentDescription = "Dark",
                            tint = darkScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeModeCircle(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    swatchContent: @Composable () -> Unit,
) {
    val view = LocalView.current
    val (getOrigin, trackOrigin) = rememberRippleOrigin()
    val scheme = MaterialTheme.colorScheme
    val ringWidth by animateDpAsState(if (selected) 3.dp else 1.dp, label = "ring")
    val ringColor by animateColorAsState(
        if (selected) scheme.primary else scheme.outlineVariant,
        label = "ringColor",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .then(trackOrigin)
                    .clip(CircleShape)
                    .border(ringWidth, ringColor, CircleShape)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .clickable {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    AppRipple.fire(getOrigin())
                    onClick()
                },
            ) {
                swatchContent()
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(scheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) scheme.primary else scheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun ColorPaletteSwatchesCard(
    prefs: QuickDashPrefs,
    isDark: Boolean,
    onSelectSeed: (String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Color Palette",
                modifier = Modifier.padding(horizontal = 18.dp),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Neutral Monochrome (Default)
                item {
                    val neutral = neutralColorScheme(isDark = isDark, isAmoledMode = prefs.amoledMode)
                    QuadrantColorSwatch(
                        label = "Neutral",
                        schemeForSwatch = neutral,
                        selected = prefs.themeColorSeed == THEME_SEED_NEUTRAL,
                        onClick = { onSelectSeed(THEME_SEED_NEUTRAL) },
                    )
                }

                // System Wallpaper Dynamic
                item {
                    val sysScheme = rememberQuickDashColorScheme(
                        prefs = prefs.copy(themeColorSeed = THEME_SEED_SYSTEM),
                        isDark = isDark,
                    )
                    QuadrantColorSwatch(
                        label = "Dynamic",
                        schemeForSwatch = sysScheme,
                        selected = prefs.themeColorSeed == THEME_SEED_SYSTEM,
                        isSystemIcon = true,
                        onClick = { onSelectSeed(THEME_SEED_SYSTEM) },
                    )
                }

                // 14 HCT Tonal Spot Preset Palettes
                items(presetPalettes) { option ->
                    val swatchScheme = colorSchemeFromSeed(
                        seedArgb = option.seedArgb,
                        isDark = isDark,
                        isAmoledMode = prefs.amoledMode,
                    )
                    QuadrantColorSwatch(
                        label = option.name,
                        schemeForSwatch = swatchScheme,
                        selected = prefs.themeColorSeed.equals(option.seedHex, ignoreCase = true),
                        onClick = { onSelectSeed(option.seedHex) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuadrantColorSwatch(
    label: String,
    schemeForSwatch: ColorScheme,
    selected: Boolean,
    isSystemIcon: Boolean = false,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val (getOrigin, trackOrigin) = rememberRippleOrigin()
    val activeScheme = MaterialTheme.colorScheme
    val ringWidth by animateDpAsState(if (selected) 3.dp else 1.dp, label = "swatchRing")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .then(trackOrigin)
                .clip(CircleShape)
                .border(
                    width = ringWidth,
                    color = if (selected) activeScheme.primary else activeScheme.outlineVariant,
                    shape = CircleShape,
                )
                .padding(4.dp)
                .clip(CircleShape)
                .clickable {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    AppRipple.fire(getOrigin())
                    onClick()
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val halfW = size.width / 2f
                val halfH = size.height / 2f
                drawRect(schemeForSwatch.primary, Offset(0f, 0f), Size(halfW, halfH))
                drawRect(schemeForSwatch.secondary, Offset(halfW, 0f), Size(halfW, halfH))
                drawRect(schemeForSwatch.tertiary, Offset(0f, halfH), Size(halfW, halfH))
                drawRect(schemeForSwatch.primaryContainer, Offset(halfW, halfH), Size(halfW, halfH))
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(activeScheme.surface.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = activeScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            } else if (isSystemIcon) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(activeScheme.surface.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = activeScheme.onSurface,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) activeScheme.primary else activeScheme.onSurfaceVariant,
        )
    }
}
