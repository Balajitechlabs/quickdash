package com.balajitechlabs.quickdash.ui.onboarding

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.ThemeMode
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.round

private val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

@Composable
fun OnboardingFlow(
    prefs: QuickDashPrefs,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleAmoled: (Boolean) -> Unit,
    onFinished: (triggers: Set<String>, pills: Set<String>) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hazeState = remember { HazeState() }

    var step by remember { mutableIntStateOf(0) }
    var hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var shizukuConnected by remember { mutableStateOf(false) }

    val selectedTriggers = remember {
        mutableStateListOf<String>().apply { addAll(prefs.selectedTriggers) }
    }
    val selectedPills = remember {
        mutableStateListOf<String>().apply { addAll(prefs.selectedPills) }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasOverlayPermission = Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Drifting animated gradient blobs behind frosted glass panels
        SetupAnimatedBackground(
            stepIndex = step,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState),
        )

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally(tween(340, easing = EmphasizedDecelerate)) { it / 4 } + fadeIn(tween(260)))
                        .togetherWith(slideOutHorizontally(tween(240)) { -it / 4 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(340, easing = EmphasizedDecelerate)) { -it / 4 } + fadeIn(tween(260)))
                        .togetherWith(slideOutHorizontally(tween(240)) { it / 4 } + fadeOut(tween(180)))
                }
            },
            label = "setup_pager",
        ) { currentStep ->
            when (currentStep) {
                0 -> SetupWelcomeStep(
                    hazeState = hazeState,
                    onSkip = { onFinished(selectedTriggers.toSet(), selectedPills.toSet()) },
                    onNext = { step = 1 },
                )
                1 -> SetupPermissionsStep(
                    hazeState = hazeState,
                    hasOverlay = hasOverlayPermission,
                    shizukuConnected = shizukuConnected,
                    onGrantOverlay = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}"),
                            ),
                        )
                    },
                    onToggleShizuku = { shizukuConnected = !shizukuConnected },
                    onBack = { step = 0 },
                    onNext = { step = 2 },
                )
                else -> SetupLooksAndTriggersStep(
                    hazeState = hazeState,
                    prefs = prefs,
                    selectedTriggers = selectedTriggers,
                    selectedPills = selectedPills,
                    onSelectThemeMode = onSelectThemeMode,
                    onToggleAmoled = onToggleAmoled,
                    onToggleTrigger = { trigger ->
                        if (trigger in selectedTriggers) selectedTriggers.remove(trigger) else selectedTriggers.add(trigger)
                    },
                    onTogglePill = { pill ->
                        if (pill in selectedPills) {
                            if (selectedPills.size > 1) selectedPills.remove(pill)
                        } else if (selectedPills.size < 5) {
                            selectedPills.add(pill)
                        }
                    },
                    onBack = { step = 1 },
                    onFinish = { onFinished(selectedTriggers.toSet(), selectedPills.toSet()) },
                )
            }
        }
    }
}

@Composable
private fun SetupAnimatedBackground(
    stepIndex: Int,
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

    Canvas(modifier = modifier.background(scheme.background)) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(scheme.primary.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * xShift, h * yShift),
                radius = w * 0.75f,
            ),
            radius = w * 0.75f,
            center = Offset(w * xShift, h * yShift),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(scheme.tertiary.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * (1f - xShift), h * (yShift + 0.35f)),
                radius = w * 0.65f,
            ),
            radius = w * 0.65f,
            center = Offset(w * (1f - xShift), h * (yShift + 0.35f)),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SetupStepScaffold(
    stepIndex: Int,
    heroIcon: ImageVector,
    heroShapeKind: Int,
    badgeText: String,
    title: String,
    message: String,
    secondaryButtonText: String,
    primaryButtonText: String,
    onSecondaryClick: () -> Unit,
    onPrimaryClick: () -> Unit,
    hazeState: HazeState,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    val shape = when (heroShapeKind) {
        0 -> MaterialShapes.Cookie9Sided.toShape()
        1 -> MaterialShapes.Gem.toShape()
        else -> MaterialShapes.SoftBurst.toShape()
    }

    val heroScale = remember(stepIndex) { Animatable(0.4f) }
    val heroRotation = remember(stepIndex) { Animatable(-40f) }
    val titleReveal = remember(stepIndex) { Animatable(0f) }
    val cardReveal = remember(stepIndex) { Animatable(0f) }
    val ctaReveal = remember(stepIndex) { Animatable(0f) }
    var heroCenter by remember { mutableStateOf(Offset.Zero) }

    val pulseTransition = rememberInfiniteTransition(label = "heroHalo")
    val haloScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = EmphasizedDecelerate),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloScale",
    )
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = EmphasizedDecelerate),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloAlpha",
    )

    LaunchedEffect(stepIndex) {
        launch { heroScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 360f)) }
        launch { heroRotation.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = 300f)) }
        launch {
            delay(50)
            titleReveal.animateTo(1f, tween(340, easing = EmphasizedDecelerate))
        }
        launch {
            delay(130)
            cardReveal.animateTo(1f, tween(380, easing = EmphasizedDecelerate))
        }
        launch {
            delay(200)
            ctaReveal.animateTo(1f, tween(360, easing = EmphasizedDecelerate))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = scheme.primaryContainer.copy(alpha = 0.85f)) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { index ->
                        val active = index == stepIndex
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 26.dp else 7.dp,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                            label = "dotWidth$index",
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) scheme.primary else scheme.outline.copy(alpha = 0.65f),
                            animationSpec = tween(250),
                            label = "dotColor$index",
                        )
                        Box(
                            modifier = Modifier
                                .width(dotWidth)
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                    }
                }
            }

            // Interactive Material 3 Expressive Hero Orb with ambient halo + drag-to-spin
            Box(
                modifier = Modifier.size(84.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            scaleX = haloScale * heroScale.value
                            scaleY = haloScale * heroScale.value
                            rotationZ = heroRotation.value * 0.4f
                            alpha = haloAlpha
                        }
                        .clip(shape)
                        .background(scheme.primary),
                )
                Box(
                    modifier = Modifier
                        .size(68.dp)
                    .onSizeChanged {
                        heroCenter = Offset(it.width / 2f, it.height / 2f)
                    }
                    .pointerInput(stepIndex) {
                        detectTapGestures(
                            onTap = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                scope.launch {
                                    heroScale.animateTo(
                                        1.14f,
                                        spring(dampingRatio = 0.45f, stiffness = 700f),
                                    )
                                    heroScale.animateTo(
                                        1f,
                                        spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium,
                                        ),
                                    )
                                }
                            },
                        )
                    }
                    .pointerInput(stepIndex) {
                        val majorStep = 45f
                        val minorStep = 6f
                        var currentRotation = 0f
                        var lastMajorNotch = 0
                        var lastMinorNotch = 0

                        detectDragGestures(
                            onDragStart = {
                                scope.launch { heroRotation.stop() }
                                currentRotation = heroRotation.value
                                lastMajorNotch = round(currentRotation / majorStep).toInt()
                                lastMinorNotch = round(currentRotation / minorStep).toInt()
                            },
                            onDrag = { change, _ ->
                                val oldAngle = atan2(
                                    change.previousPosition.y - heroCenter.y,
                                    change.previousPosition.x - heroCenter.x,
                                )
                                val newAngle = atan2(
                                    change.position.y - heroCenter.y,
                                    change.position.x - heroCenter.x,
                                )
                                var delta = (newAngle - oldAngle) * 180f / PI.toFloat()
                                if (delta > 180f) delta -= 360f
                                if (delta < -180f) delta += 360f
                                currentRotation += delta

                                val currentMinorNotch = round(currentRotation / minorStep).toInt()
                                if (currentMinorNotch != lastMinorNotch) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    lastMinorNotch = currentMinorNotch
                                }

                                scope.launch { heroRotation.snapTo(currentRotation) }
                            },
                            onDragEnd = {
                                scope.launch {
                                    heroRotation.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessLow,
                                        ),
                                    ) {
                                        val currentMajorNotch = round(value / majorStep).toInt()
                                        if (currentMajorNotch != lastMajorNotch) {
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                            lastMajorNotch = currentMajorNotch
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    heroRotation.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessLow,
                                        ),
                                    )
                                }
                            },
                        )
                    }
                    .graphicsLayer {
                        scaleX = heroScale.value
                        scaleY = heroScale.value
                        rotationZ = heroRotation.value
                    }
                    .clip(shape)
                    .background(scheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = heroIcon,
                    contentDescription = null,
                    tint = scheme.onPrimaryContainer,
                    modifier = Modifier.size(30.dp),
                )
            }
            }

            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = titleReveal.value
                    translationY = (1f - titleReveal.value) * 28f
                },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    fontSize = 28.sp,
                    lineHeight = 33.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onBackground,
                )
                Text(
                    text = message,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = scheme.onSurfaceVariant,
                )
            }

            // Frosted Glass Content Container with subtle luminous rim border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = cardReveal.value
                        translationY = (1f - cardReveal.value) * 36f
                    }
                    .clip(RoundedCornerShape(28.dp))
                    .hazeBlur(input = HazeInput.Backdrop(hazeState), style = HazeMaterials.ultraThin())
                    .background(scheme.surfaceContainerLow.copy(alpha = 0.72f))
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow,
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                scheme.onSurface.copy(alpha = 0.16f),
                                scheme.primary.copy(alpha = 0.14f),
                                scheme.onSurface.copy(alpha = 0.04f),
                            ),
                        ),
                        shape = RoundedCornerShape(28.dp),
                    )
                    .padding(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    content()
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        val secondaryInteraction = remember { MutableInteractionSource() }
        val primaryInteraction = remember { MutableInteractionSource() }
        val secondaryPressed by secondaryInteraction.collectIsPressedAsState()
        val primaryPressed by primaryInteraction.collectIsPressedAsState()
        val secondaryScale by animateFloatAsState(
            targetValue = if (secondaryPressed) 0.94f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "secondaryBtnScale",
        )
        val primaryScale by animateFloatAsState(
            targetValue = if (primaryPressed) 0.96f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "primaryBtnScale",
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = ctaReveal.value
                    translationY = (1f - ctaReveal.value) * 24f
                },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onSecondaryClick()
                },
                interactionSource = secondaryInteraction,
                modifier = Modifier
                    .height(54.dp)
                    .graphicsLayer {
                        scaleX = secondaryScale
                        scaleY = secondaryScale
                    },
                shape = CircleShape,
            ) {
                Text(secondaryButtonText, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onPrimaryClick()
                },
                interactionSource = primaryInteraction,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .graphicsLayer {
                        scaleX = primaryScale
                        scaleY = primaryScale
                    },
                shape = CircleShape,
            ) {
                Text(primaryButtonText, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SetupWelcomeStep(
    hazeState: HazeState,
    onSkip: () -> Unit,
    onNext: () -> Unit,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current
    var selectedTool by remember { mutableIntStateOf(0) }

    val tools = listOf(
        Triple(stringResource(R.string.onboarding_tool_pw_code), stringResource(R.string.onboarding_tool_pw_label), extras.badgeSky),
        Triple(stringResource(R.string.onboarding_tool_tx_code), stringResource(R.string.onboarding_tool_tx_label), extras.badgeLavender),
        Triple(stringResource(R.string.onboarding_tool_qr_code), stringResource(R.string.onboarding_tool_qr_label), extras.badgeMint),
    )
    val previews = listOf(
        stringResource(R.string.onboarding_tool_pw_cmd) to stringResource(R.string.onboarding_tool_pw_action),
        stringResource(R.string.onboarding_tool_tx_cmd) to stringResource(R.string.onboarding_tool_tx_action),
        stringResource(R.string.onboarding_tool_qr_cmd) to stringResource(R.string.onboarding_tool_qr_action),
    )

    SetupStepScaffold(
        stepIndex = 0,
        heroIcon = Icons.Rounded.Bolt,
        heroShapeKind = 0,
        badgeText = stringResource(R.string.onboarding_step1_badge),
        title = stringResource(R.string.onboarding_step1_title),
        message = stringResource(R.string.onboarding_step1_message),
        secondaryButtonText = stringResource(R.string.onboarding_skip),
        primaryButtonText = stringResource(R.string.onboarding_get_started),
        onSecondaryClick = onSkip,
        onPrimaryClick = onNext,
        hazeState = hazeState,
    ) {
        Text(
            text = stringResource(R.string.onboarding_step1_preview_header),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = scheme.primary,
        )

        tools.forEachIndexed { index, (code, label, badge) ->
            val selected = selectedTool == index
            val rowBg by animateColorAsState(
                targetValue = if (selected) scheme.primaryContainer.copy(alpha = 0.7f) else scheme.surfaceContainerHigh,
                animationSpec = tween(220),
                label = "toolRowBg$index",
            )
            val rowScale by animateFloatAsState(
                targetValue = if (selected) 1.02f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "toolRowScale$index",
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = rowScale
                        scaleY = rowScale
                    }
                    .clip(CircleShape)
                    .clickable {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        selectedTool = index
                    },
                shape = CircleShape,
                color = rowBg,
                border = if (selected) BorderStroke(1.dp, scheme.primary.copy(alpha = 0.45f)) else null,
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(badge.container),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(code, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = badge.content)
                    }
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = scheme.surfaceContainerHighest,
        ) {
            AnimatedContent(
                targetState = selectedTool,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInHorizontally { it / 5 })
                        .togetherWith(fadeOut(tween(150)) + slideOutHorizontally { -it / 5 })
                },
                label = "commandPreview",
            ) { idx ->
                val (cmdText, actionText) = previews[idx]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = cmdText,
                        fontSize = 12.sp,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = CircleShape, color = scheme.primary) {
                        Text(
                            actionText,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupPermissionsStep(
    hazeState: HazeState,
    hasOverlay: Boolean,
    shizukuConnected: Boolean,
    onGrantOverlay: () -> Unit,
    onToggleShizuku: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current

    SetupStepScaffold(
        stepIndex = 1,
        heroIcon = Icons.Rounded.Lock,
        heroShapeKind = 1,
        badgeText = stringResource(R.string.onboarding_step2_badge),
        title = stringResource(R.string.onboarding_step2_title),
        message = stringResource(R.string.onboarding_step2_message),
        secondaryButtonText = stringResource(R.string.onboarding_back),
        primaryButtonText = stringResource(R.string.onboarding_next_looks),
        onSecondaryClick = onBack,
        onPrimaryClick = onNext,
        hazeState = hazeState,
    ) {
        SegmentedCardGroup {
            SegmentedItemCard(
                title = stringResource(R.string.onboarding_perm_overlay_title),
                subtitle = stringResource(R.string.onboarding_perm_overlay_sub),
                badgeLabel = stringResource(R.string.onboarding_perm_overlay_badge),
                badgeColors = extras.badgeMint,
                trailingText = stringResource(if (hasOverlay) R.string.onboarding_perm_allowed else R.string.onboarding_perm_allow),
                isGranted = hasOverlay,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onGrantOverlay()
                },
            )
            SegmentedItemCard(
                title = stringResource(R.string.onboarding_perm_shizuku_title),
                subtitle = stringResource(R.string.onboarding_perm_shizuku_sub),
                badgeLabel = stringResource(R.string.onboarding_perm_shizuku_badge),
                badgeColors = extras.badgeSky,
                trailingText = stringResource(if (shizukuConnected) R.string.onboarding_perm_connected else R.string.onboarding_perm_connect),
                isGranted = shizukuConnected,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onToggleShizuku()
                },
            )
            SegmentedItemCard(
                title = stringResource(R.string.onboarding_perm_text_title),
                subtitle = stringResource(R.string.onboarding_perm_text_sub),
                badgeLabel = stringResource(R.string.onboarding_perm_text_badge),
                badgeColors = extras.badgeLavender,
                trailingText = stringResource(R.string.onboarding_perm_ready),
                isGranted = true,
            )
        }

        Text(
            text = stringResource(R.string.onboarding_perm_shizuku_hint),
            fontSize = 12.sp,
            color = scheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SetupLooksAndTriggersStep(
    hazeState: HazeState,
    prefs: QuickDashPrefs,
    selectedTriggers: List<String>,
    selectedPills: List<String>,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleAmoled: (Boolean) -> Unit,
    onToggleTrigger: (String) -> Unit,
    onTogglePill: (String) -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current

    val triggerOptions = listOf(
        "Bubble" to stringResource(R.string.onboarding_trigger_bubble),
        "Shake" to stringResource(R.string.onboarding_trigger_shake),
        "Tilt" to stringResource(R.string.onboarding_trigger_tilt),
        "Native" to stringResource(R.string.onboarding_trigger_native),
    )
    val pillOptions = listOf(
        Triple("Quick Collect", stringResource(R.string.onboarding_pill_quick_collect), extras.badgeMint),
        Triple("Power Tools", stringResource(R.string.onboarding_pill_power_tools), extras.badgeSky),
        Triple("Freeze Apps", stringResource(R.string.onboarding_pill_freeze_apps), extras.badgeRose),
        Triple("Scan QR", stringResource(R.string.onboarding_pill_scan_qr), extras.badgeAmber),
        Triple("Text Tools", stringResource(R.string.onboarding_pill_text_tools), extras.badgeLavender),
        Triple("Network Check", stringResource(R.string.onboarding_pill_network_check), extras.badgeSky),
    )

    SetupStepScaffold(
        stepIndex = 2,
        heroIcon = Icons.Rounded.Tune,
        heroShapeKind = 2,
        badgeText = stringResource(R.string.onboarding_step3_badge),
        title = stringResource(R.string.onboarding_step3_title),
        message = stringResource(R.string.onboarding_step3_message),
        secondaryButtonText = stringResource(R.string.onboarding_back),
        primaryButtonText = stringResource(R.string.onboarding_finish),
        onSecondaryClick = onBack,
        onPrimaryClick = onFinish,
        hazeState = hazeState,
    ) {
        // Theme mode selector right inside onboarding
        Text(
            text = stringResource(R.string.onboarding_theme_mode_header),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = scheme.primary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ThemeMode.entries.forEach { mode ->
                val active = prefs.themeMode == mode
                val chipColor by animateColorAsState(
                    targetValue = if (active) scheme.primary else scheme.surfaceContainerHigh,
                    animationSpec = tween(220),
                    label = "themeModeBg_${mode.name}",
                )
                val chipScale by animateFloatAsState(
                    targetValue = if (active) 1.03f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "themeModeScale_${mode.name}",
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = chipScale
                            scaleY = chipScale
                        }
                        .clip(CircleShape)
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            onSelectThemeMode(mode)
                        },
                    shape = CircleShape,
                    color = chipColor,
                ) {
                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = mode.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) scheme.onPrimary else scheme.onSurface,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.onboarding_oled_black), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = scheme.onSurface)
            Switch(
                checked = prefs.amoledMode,
                onCheckedChange = {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    onToggleAmoled(it)
                },
            )
        }

        Text(
            text = stringResource(R.string.onboarding_triggers_header),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = scheme.primary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            triggerOptions.forEach { (key, label) ->
                val active = key in selectedTriggers
                val triggerColor by animateColorAsState(
                    targetValue = if (active) scheme.primaryContainer else scheme.surfaceContainerHigh,
                    animationSpec = tween(200),
                    label = "triggerBg_$key",
                )
                val triggerScale by animateFloatAsState(
                    targetValue = if (active) 1.03f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "triggerScale_$key",
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = triggerScale
                            scaleY = triggerScale
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            onToggleTrigger(key)
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = triggerColor,
                    border = BorderStroke(1.dp, if (active) scheme.primary else scheme.outlineVariant),
                ) {
                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.onboarding_pills_header, selectedPills.size),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = scheme.primary,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            pillOptions.forEach { (key, label, badge) ->
                val selected = key in selectedPills
                val pillColor by animateColorAsState(
                    targetValue = if (selected) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
                    animationSpec = tween(200),
                    label = "pillBg_$key",
                )
                val pillScale by animateFloatAsState(
                    targetValue = if (selected) 1.04f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "pillScale_$key",
                )
                Surface(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = pillScale
                            scaleY = pillScale
                        }
                        .clip(CircleShape)
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            onTogglePill(key)
                        },
                    shape = CircleShape,
                    color = pillColor,
                    border = BorderStroke(1.dp, if (selected) badge.container else scheme.outlineVariant),
                ) {
                    Text(
                        text = stringResource(
                            if (selected) R.string.onboarding_pill_selected else R.string.onboarding_pill_unselected,
                            label,
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
