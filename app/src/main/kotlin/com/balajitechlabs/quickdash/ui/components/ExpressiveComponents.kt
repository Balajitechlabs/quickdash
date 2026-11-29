package com.balajitechlabs.quickdash.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.ui.theme.PastelBadgeColors
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials

private val BlobEasing = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)
private val LocalCardGroupFrosted = staticCompositionLocalOf { false }

/**
 * Animated radial gradient blobs used behind frosted glass panels in Onboarding, Settings, and Appearance.
 */
@Composable
fun QuickDashAnimatedBackground(
    stepIndex: Int = 0,
    ambientDrift: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val xShift by animateFloatAsState(
        targetValue = when (stepIndex) {
            0 -> 0.22f
            1 -> 0.78f
            else -> 0.45f
        },
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "blobX",
    )
    val yShift by animateFloatAsState(
        targetValue = when (stepIndex) {
            0 -> 0.18f
            1 -> 0.34f
            else -> 0.24f
        },
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "blobY",
    )

    val driftTransition = rememberInfiniteTransition(label = "bgDrift")
    val driftX by driftTransition.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = BlobEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "driftX",
    )
    val driftY by driftTransition.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5500, easing = BlobEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "driftY",
    )

    val cx = xShift + if (ambientDrift) driftX else 0f
    val cy = yShift + if (ambientDrift) driftY else 0f

    Canvas(modifier = modifier.background(scheme.background)) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(scheme.primary.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * cx, h * cy),
                radius = w * 0.78f,
            ),
            radius = w * 0.78f,
            center = Offset(w * cx, h * cy),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(scheme.tertiary.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * (1f - cx), h * (cy + 0.38f)),
                radius = w * 0.68f,
            ),
            radius = w * 0.68f,
            center = Offset(w * (1f - cx), h * (cy + 0.38f)),
        )
    }
}

/**
 * Material 3 Expressive grouped card container (24.dp outer clip, 3.dp item spacing).
 * When [hazeState] is provided, applies frosted-glass blur over [QuickDashAnimatedBackground].
 */
@Composable
fun SegmentedCardGroup(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val groupModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .then(
            if (hazeState != null) {
                Modifier
                    .hazeBlur(input = HazeInput.Backdrop(hazeState), style = HazeMaterials.ultraThin())
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                scheme.onSurface.copy(alpha = 0.14f),
                                scheme.primary.copy(alpha = 0.12f),
                                scheme.onSurface.copy(alpha = 0.04f),
                            ),
                        ),
                        shape = RoundedCornerShape(24.dp),
                    )
            } else {
                Modifier
            },
        )
    CompositionLocalProvider(LocalCardGroupFrosted provides (hazeState != null)) {
        Column(
            modifier = groupModifier,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            content = content,
        )
    }
}

@Composable
fun SegmentedItemCard(
    title: String,
    subtitle: String,
    badgeLabel: String,
    badgeColors: PastelBadgeColors,
    badgeDrawableRes: Int? = null,
    trailingText: String? = null,
    isGranted: Boolean = false,
    onClick: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val frosted = LocalCardGroupFrosted.current

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        color = if (frosted) scheme.surfaceContainerHigh.copy(alpha = 0.72f) else scheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeColors.container),
                contentAlignment = Alignment.Center,
            ) {
                if (badgeDrawableRes != null) {
                    Icon(
                        painter = painterResource(badgeDrawableRes),
                        contentDescription = null,
                        tint = badgeColors.content,
                        modifier = Modifier.size(30.dp),
                    )
                } else {
                    Text(
                        text = badgeLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColors.content,
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }

            if (trailingText != null) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (isGranted) extras.successContainer else scheme.primaryContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isGranted) extras.onSuccessContainer.copy(alpha = 0.35f) else Color.Transparent,
                    ),
                ) {
                    Text(
                        text = trailingText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isGranted) extras.onSuccessContainer else scheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}
