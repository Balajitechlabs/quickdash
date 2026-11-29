package com.balajitechlabs.quickdash.ui.onboarding

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
    var heroCenter by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(stepIndex) {
        heroScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 360f))
    }
    LaunchedEffect(stepIndex) {
        heroRotation.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = 300f))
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
                        Box(
                            modifier = Modifier
                                .width(if (active) 24.dp else 6.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(if (active) scheme.primary else scheme.outline),
                        )
                    }
                }
            }

            // Interactive Material 3 Expressive Hero Shape (drag to spin + spring snap-back)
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

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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

            // Frosted Glass Content Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .hazeBlur(input = HazeInput.Backdrop(hazeState), style = HazeMaterials.ultraThin())
                    .background(scheme.surfaceContainerLow.copy(alpha = 0.72f))
                    .padding(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    content()
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onSecondaryClick()
                },
                modifier = Modifier.height(54.dp),
                shape = CircleShape,
            ) {
                Text(secondaryButtonText, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onPrimaryClick()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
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
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current

    SetupStepScaffold(
        stepIndex = 0,
        heroIcon = Icons.Rounded.Bolt,
        heroShapeKind = 0,
        badgeText = "WELCOME TO QUICKDASH",
        title = "One Gesture.\nEvery Useful Tool.",
        message = "Open QuickDash on top of any app to scan QR codes, pay with UPI, clean links, or control phone apps without leaving your screen.",
        secondaryButtonText = "Skip",
        primaryButtonText = "Get Started →",
        onSecondaryClick = onSkip,
        onPrimaryClick = onNext,
        hazeState = hazeState,
    ) {
        Text(
            text = "HOW IT FLOATS OVER ANY APP",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = scheme.primary,
        )

        listOf(
            Triple("PW", "Power Tools · Freeze or stop apps", extras.badgeSky),
            Triple("TX", "Text Helper · Clean links & decode", extras.badgeLavender),
            Triple("QR", "Quick Collect · Show your UPI QR", extras.badgeMint),
        ).forEach { (code, label, badge) ->
            Surface(shape = CircleShape, color = scheme.surfaceContainerHigh) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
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
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = scheme.onSurface)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = scheme.surfaceContainerHighest,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Search any tool or type here...", fontSize = 12.sp, color = scheme.onSurfaceVariant)
                Surface(shape = CircleShape, color = scheme.primary) {
                    Text(
                        "Run",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimary,
                    )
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
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current

    SetupStepScaffold(
        stepIndex = 1,
        heroIcon = Icons.Rounded.Lock,
        heroShapeKind = 1,
        badgeText = "STEP 2 OF 3 · ACCESS",
        title = "Allow Access\nOnce",
        message = "QuickDash only asks for what it needs to float over apps. Everything stays strictly on your phone.",
        secondaryButtonText = "← Back",
        primaryButtonText = "Next: Looks & Triggers →",
        onSecondaryClick = onBack,
        onPrimaryClick = onNext,
        hazeState = hazeState,
    ) {
        SegmentedCardGroup {
            SegmentedItemCard(
                title = "Show Over Other Apps",
                subtitle = "Lets the floating pills and search bar appear anywhere",
                badgeLabel = "OV",
                badgeColors = extras.badgeMint,
                trailingText = if (hasOverlay) "Allowed" else "Allow",
                isGranted = hasOverlay,
                onClick = onGrantOverlay,
            )
            SegmentedItemCard(
                title = "Shizuku (Optional Power Mode)",
                subtitle = "Lets you freeze apps, block tracking, and tweak settings",
                badgeLabel = "SH",
                badgeColors = extras.badgeSky,
                trailingText = if (shizukuConnected) "Connected" else "Connect",
                isGranted = shizukuConnected,
                onClick = onToggleShizuku,
            )
            SegmentedItemCard(
                title = "Text Selection Button",
                subtitle = "Adds QuickDash right inside your Copy | Cut menu",
                badgeLabel = "TX",
                badgeColors = extras.badgeLavender,
                trailingText = "Ready",
                isGranted = true,
            )
        }

        Text(
            text = "Don't have Shizuku? You can skip it now and turn it on anytime in Settings.",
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
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current

    SetupStepScaffold(
        stepIndex = 2,
        heroIcon = Icons.Rounded.Tune,
        heroShapeKind = 2,
        badgeText = "STEP 3 OF 3 · LOOKS & TRIGGERS",
        title = "Pick Style &\nTriggers",
        message = "After setup, tapping the QuickDash app icon opens only Settings. Summon tools anytime using your triggers.",
        secondaryButtonText = "← Back",
        primaryButtonText = "Finish Setup ✓",
        onSecondaryClick = onBack,
        onPrimaryClick = onFinish,
        hazeState = hazeState,
    ) {
        // Theme mode selector right inside onboarding
        Text(
            text = "THEME MODE",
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
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { onSelectThemeMode(mode) },
                    shape = CircleShape,
                    color = if (active) scheme.primary else scheme.surfaceContainerHigh,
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
            Text("OLED Pitch Black", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = scheme.onSurface)
            Switch(checked = prefs.amoledMode, onCheckedChange = onToggleAmoled)
        }

        Text(
            text = "OPEN QUICKDASH BY",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = scheme.primary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Bubble", "Shake", "Tilt", "Native").forEach { label ->
                val active = label in selectedTriggers
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleTrigger(label) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) scheme.primaryContainer else scheme.surfaceContainerHigh,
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
            text = "QUICK PILLS (${selectedPills.size}/5)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = scheme.primary,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "Quick Collect" to extras.badgeMint,
                "Power Tools" to extras.badgeSky,
                "Freeze Apps" to extras.badgeRose,
                "Scan QR" to extras.badgeAmber,
                "Text Tools" to extras.badgeLavender,
                "Network Check" to extras.badgeSky,
            ).forEach { (name, badge) ->
                val selected = name in selectedPills
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onTogglePill(name) },
                    shape = CircleShape,
                    color = if (selected) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, if (selected) badge.container else scheme.outlineVariant),
                ) {
                    Text(
                        text = if (selected) "✓ $name" else "+ $name",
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
