package com.balajitechlabs.quickdash.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.sheetLiquidRipple
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.components.kit.QuickDashEntryRipple
import com.balajitechlabs.quickdash.ui.components.liquidTapGlow
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val GITHUB_PROFILE_URL = "https://github.com/Balajitechlabs"
private const val GITHUB_QUICKDASH_URL = "https://github.com/Balajitechlabs/quickdash"
private const val DEV_EMAIL = "quickdash@balajitechlabs.com"
private const val DONATE_UPI_URI = "upi://pay?pa=balaji07@kotakbank&pn=Balajitechlabs&tn=Support%20QuickDash"
private const val RAZORPAY_URL = "https://razorpay.me/@balajitechlabs"
private const val TELEGRAM_COMMUNITY_URL = "https://t.me/+FYlt5cBA29Q0ZWJl"
private const val REDDIT_COMMUNITY_URL = "https://www.reddit.com/r/balajitechlabs"

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutMeSettingsFooter(
    revealed: Boolean,
    externalPullPx: Float,
    onReveal: () -> Unit,
    onOpenAboutMe: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val edgeFeedback = LocalEdgeFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val pullThresholdPx = with(density) { 36.dp.toPx() }

    val pullOffset = remember { Animatable(0f) }
    var ripplePulse by remember { mutableLongStateOf(0L) }
    val combinedPull = (pullOffset.value + externalPullPx).coerceIn(-pullThresholdPx * 1.6f, 16f)

    LaunchedEffect(revealed) {
        ripplePulse = System.nanoTime()
    }

    val spinTransition = rememberInfiniteTransition(label = "recordSpin")
    val recordRotation by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "recordAngle",
    )
    val curveShimmer by spinTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "curveShimmer",
    )
    val curveWave by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "curveWave",
    )

    val triggerRevealOrOpen: () -> Unit = {
        ripplePulse = System.nanoTime()
        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        if (!revealed) {
            onReveal()
            edgeFeedback(
                context.getString(R.string.about_me_dev_name),
                context.getString(R.string.about_me_label),
                context.getString(R.string.about_me_monogram),
                true,
            )
            scope.launch {
                delay(420)
                onOpenAboutMe()
            }
        } else {
            onOpenAboutMe()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(revealed) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (pullOffset.value <= -pullThresholdPx) {
                            triggerRevealOrOpen()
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
                translationY = combinedPull * 0.45f
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
        ) {
            val dynamicSag = size.height * (1.05f + 0.16f * curveWave) + (-combinedPull * 0.25f)
            val path = Path().apply {
                moveTo(0f, 6.dp.toPx())
                quadraticTo(
                    size.width / 2f,
                    dynamicSag,
                    size.width,
                    6.dp.toPx(),
                )
            }
            val shimmerX = size.width * curveShimmer
            val shimmerWidth = size.width * 0.32f
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        scheme.primary.copy(alpha = 0.28f),
                        scheme.tertiary.copy(alpha = 0.85f),
                        scheme.primary,
                        scheme.primary.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                    startX = shimmerX - shimmerWidth,
                    endX = shimmerX + shimmerWidth,
                ),
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (revealed) Arrangement.spacedBy(14.dp) else Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .liquidTapGlow(pulseTrigger = ripplePulse, shape = cookieShape, glowColor = scheme.primary)
                    .clickable(onClick = triggerRevealOrOpen),
                contentAlignment = Alignment.Center,
            ) {
                // Rotating scalloped Cookie12Sided seal behind upright portrait
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = recordRotation * 0.45f + (combinedPull * -0.6f)
                        }
                        .clip(cookieShape)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(
                                    scheme.primary,
                                    scheme.tertiary,
                                    scheme.primaryContainer,
                                    scheme.primary,
                                ),
                            ),
                        ),
                )
                Image(
                    painter = painterResource(R.drawable.dev_avatar),
                    contentDescription = stringResource(R.string.about_me_dev_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .clip(CircleShape),
                )
            }

            AnimatedVisibility(
                visible = revealed,
                enter = slideInHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) { it / 2 } + fadeIn(tween(220)),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            ripplePulse = System.nanoTime()
                            onOpenAboutMe()
                        },
                    shape = CircleShape,
                    color = scheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.about_me_dev_name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimaryContainer,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp),
                        )
                    }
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
    val sheetEnter = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        sheetEnter.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
                .sheetLiquidRipple(),
        ) {
            QuickDashEntryRipple(originFromBottom = false)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = sheetEnter.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * 48f
                    }
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(cookieShape)
                            .background(scheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.dev_avatar),
                            contentDescription = stringResource(R.string.about_me_dev_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(5.dp)
                                .clip(cookieShape),
                        )
                    }
                    Text(
                        text = stringResource(R.string.about_me_dev_name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = scheme.primaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.about_me_dev_handle),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = extras.badgeMint.container,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = extras.badgeMint.content,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = stringResource(R.string.about_me_privacy_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extras.badgeMint.content,
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.about_me_dev_bio),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.about_me_support_header),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = scheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    SegmentedCardGroup(hazeState = hazeState) {
                        SegmentedItemCard(
                            title = stringResource(R.string.about_me_upi_title),
                            subtitle = stringResource(R.string.about_me_upi_sub),
                            badgeLabel = "₹",
                            badgeIcon = Icons.Rounded.Payments,
                            badgeColors = extras.badgeMint,
                            onClick = {
                                val chooser = Intent.createChooser(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(DONATE_UPI_URI)),
                                    context.getString(R.string.scan_qr_pay_upi),
                                )
                                runCatching { context.startActivity(chooser) }
                            },
                        )
                        SegmentedItemCard(
                            title = stringResource(R.string.about_me_razorpay_title),
                            subtitle = stringResource(R.string.about_me_razorpay_sub),
                            badgeLabel = "RP",
                            badgeIcon = Icons.Rounded.CreditCard,
                            badgeColors = extras.badgeSky,
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(RAZORPAY_URL)))
                                }
                            },
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.about_me_community_header),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = scheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    SegmentedCardGroup(hazeState = hazeState) {
                        SegmentedItemCard(
                            title = stringResource(R.string.about_me_telegram_title),
                            subtitle = stringResource(R.string.about_me_telegram_sub),
                            badgeLabel = "TG",
                            badgeIcon = Icons.AutoMirrored.Rounded.Send,
                            badgeColors = extras.badgeSky,
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_COMMUNITY_URL)))
                                }
                            },
                        )
                        SegmentedItemCard(
                            title = stringResource(R.string.about_me_reddit_title),
                            subtitle = stringResource(R.string.about_me_reddit_sub),
                            badgeLabel = "RD",
                            badgeIcon = Icons.Rounded.Forum,
                            badgeColors = extras.badgeAmber,
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(REDDIT_COMMUNITY_URL)))
                                }
                            },
                        )
                    }
                }

                SegmentedCardGroup(hazeState = hazeState) {
                    SegmentedItemCard(
                        title = stringResource(R.string.about_me_github_title),
                        subtitle = stringResource(R.string.about_me_github_sub),
                        badgeLabel = "GH",
                        badgeIcon = Icons.Rounded.Person,
                        badgeColors = extras.badgeLavender,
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
                            val cm = context.getSystemService(ClipboardManager::class.java)
                            cm?.setPrimaryClip(ClipData.newPlainText("QuickDash Email", DEV_EMAIL))
                            Toast.makeText(
                                context,
                                context.getString(R.string.scan_qr_copied),
                                Toast.LENGTH_SHORT,
                            ).show()
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$DEV_EMAIL")))
                            }
                        },
                    )
                }

                Spacer(Modifier.weight(1f))

                Button(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Close")
                }
            }
        }
    }
}
