package com.balajitechlabs.quickdash.ui.settings

import android.content.Intent
import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.components.liquidTapGlow
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

private const val GITHUB_PROFILE_URL = "https://github.com/Balajitechlabs"
private const val GITHUB_QUICKDASH_URL = "https://github.com/Balajitechlabs/quickdash"
private const val DEV_EMAIL_URI = "mailto:balajitechlabs.github@gmail.com"

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutMeSettingsFooter(
    onOpenAboutMe: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val edgeFeedback = LocalEdgeFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val pullThresholdPx = with(density) { 42.dp.toPx() }

    val pullOffset = remember { Animatable(0f) }
    var ripplePulse by remember { mutableLongStateOf(0L) }

    val spinTransition = rememberInfiniteTransition(label = "recordSpin")
    val recordRotation by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "recordAngle",
    )

    val triggerOpen = {
        ripplePulse = System.nanoTime()
        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        edgeFeedback(
            context.getString(R.string.about_me_dev_name),
            context.getString(R.string.about_me_label),
            context.getString(R.string.about_me_monogram),
            true,
        )
        onOpenAboutMe()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (pullOffset.value <= -pullThresholdPx) {
                            triggerOpen()
                        }
                        scope.launch {
                            pullOffset.animateTo(
                                0f,
                                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                            )
                        }
                    },
                    onDragCancel = {
                        scope.launch { pullOffset.animateTo(0f, spring()) }
                    },
                    onVerticalDrag = { _, dragAmount ->
                        scope.launch {
                            val next = (pullOffset.value + dragAmount).coerceIn(-pullThresholdPx * 1.5f, 16f)
                            pullOffset.snapTo(next)
                        }
                    },
                )
            }
            .graphicsLayer {
                translationY = pullOffset.value * 0.45f
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
        ) {
            val path = Path().apply {
                moveTo(0f, 6.dp.toPx())
                quadraticTo(
                    size.width / 2f,
                    size.height * 1.15f,
                    size.width,
                    6.dp.toPx(),
                )
            }
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        scheme.primary.copy(alpha = 0.65f),
                        scheme.primary,
                        scheme.primary.copy(alpha = 0.65f),
                        Color.Transparent,
                    ),
                ),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.about_me_label),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
            color = scheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(14.dp))

        val cookieShape = MaterialShapes.Cookie12Sided.toShape()
        Box(
            modifier = Modifier
                .size(92.dp)
                .liquidTapGlow(pulseTrigger = ripplePulse, shape = cookieShape, glowColor = scheme.primary)
                .clip(cookieShape)
                .clickable(onClick = triggerOpen),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = recordRotation + (pullOffset.value * -0.9f)
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                scheme.primaryContainer,
                                scheme.primary,
                            ),
                        ),
                    ),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = scheme.onPrimary.copy(alpha = 0.16f),
                        radius = size.minDimension * 0.36f,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                    drawCircle(
                        color = scheme.onPrimary.copy(alpha = 0.12f),
                        radius = size.minDimension * 0.25f,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = scheme.surfaceContainerHigh,
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.about_me_monogram),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.primary,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.about_me_hint),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant.copy(alpha = 0.72f),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutMeSheet(
    hazeState: HazeState,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cookieShape = MaterialShapes.Cookie12Sided.toShape()

    val spinTransition = rememberInfiniteTransition(label = "sheetRecordSpin")
    val recordRotation by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sheetRecordAngle",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(cookieShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationZ = recordRotation }
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(scheme.primaryContainer, scheme.primary),
                                ),
                            ),
                    )
                    Surface(
                        shape = CircleShape,
                        color = scheme.surfaceContainerHigh,
                        modifier = Modifier.size(30.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.about_me_monogram),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.primary,
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.about_me_dev_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.about_me_dev_handle),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.primary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.about_me_dev_bio),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            SegmentedCardGroup(hazeState = hazeState) {
                SegmentedItemCard(
                    title = stringResource(R.string.about_me_github_title),
                    subtitle = stringResource(R.string.about_me_github_sub),
                    badgeLabel = "GH",
                    badgeIcon = Icons.Rounded.Person,
                    badgeColors = extras.badgeSky,
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_PROFILE_URL)))
                        }
                    },
                )
                SegmentedItemCard(
                    title = stringResource(R.string.about_me_repo_title),
                    subtitle = stringResource(R.string.about_me_repo_sub),
                    badgeLabel = "QD",
                    badgeIcon = Icons.Rounded.Code,
                    badgeColors = extras.badgeMint,
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_QUICKDASH_URL)))
                        }
                    },
                )
                SegmentedItemCard(
                    title = stringResource(R.string.about_me_email_title),
                    subtitle = stringResource(R.string.about_me_email_sub),
                    badgeLabel = "EM",
                    badgeIcon = Icons.Rounded.Email,
                    badgeColors = extras.badgeAmber,
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse(DEV_EMAIL_URI)))
                        }
                    },
                )
            }
        }
    }
}
