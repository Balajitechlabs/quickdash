package com.balajitechlabs.quickdash.ui.onboarding

import android.Manifest
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.THEME_SEED_NEUTRAL
import com.balajitechlabs.quickdash.data.THEME_SEED_SYSTEM
import com.balajitechlabs.quickdash.data.ThemeMode
import com.balajitechlabs.quickdash.ui.components.LocalEdgeFeedback
import com.balajitechlabs.quickdash.ui.components.QuickDashAnimatedBackground
import com.balajitechlabs.quickdash.ui.components.SegmentedCardGroup
import com.balajitechlabs.quickdash.ui.components.SegmentedItemCard
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.ui.theme.presetPalettes
import com.balajitechlabs.quickdash.util.PermissionUtils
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
    onSelectSeed: (String) -> Unit,
    onFinished: (triggers: Set<String>, pills: Set<String>) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hazeState = remember { HazeState() }

    var step by remember { mutableIntStateOf(0) }
    var hasPlayedIntro by remember { mutableStateOf(false) }
    BackHandler(enabled = step > 0) {
        step -= 1
    }
    var hasOverlayPermission by remember { mutableStateOf(PermissionUtils.hasOverlayPermission(context)) }
    var hasNotificationPermission by remember { mutableStateOf(PermissionUtils.hasNotificationPermission(context)) }
    var canInstallUpdates by remember { mutableStateOf(PermissionUtils.canInstallUpdates(context)) }
    var hasAccessibility by remember { mutableStateOf(PermissionUtils.isAccessibilityEnabled(context)) }
    val edgeFeedback = LocalEdgeFeedback.current

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotificationPermission = granted
        edgeFeedback(
            if (granted) "Notifications Allowed" else "Notifications Off",
            if (granted) "Status and update alerts enabled" else "You can enable this anytime in Settings",
            "NT",
            granted,
        )
    }

    val selectedTriggers = remember {
        mutableStateListOf<String>().apply { addAll(prefs.selectedTriggers) }
    }
    val selectedPills = remember {
        mutableStateListOf<String>().apply { addAll(prefs.selectedPills) }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val nowOverlay = PermissionUtils.hasOverlayPermission(context)
                val nowNotif = PermissionUtils.hasNotificationPermission(context)
                val nowInstall = PermissionUtils.canInstallUpdates(context)
                val nowAccess = PermissionUtils.isAccessibilityEnabled(context)

                when {
                    !hasOverlayPermission && nowOverlay ->
                        edgeFeedback("Overlay Granted", "QuickDash can float over apps", "OV", true)
                    !hasNotificationPermission && nowNotif ->
                        edgeFeedback("Notifications Allowed", "Status and update alerts enabled", "NT", true)
                    !canInstallUpdates && nowInstall ->
                        edgeFeedback("Updates Enabled", "In-app update installs allowed", "UP", true)
                    !hasAccessibility && nowAccess ->
                        edgeFeedback("Accessibility Enabled", "Gesture triggers ready", "AC", true)
                }

                hasOverlayPermission = nowOverlay
                hasNotificationPermission = nowNotif
                canInstallUpdates = nowInstall
                hasAccessibility = nowAccess
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Drifting & breathing ambient gradient blobs behind frosted glass panels
        QuickDashAnimatedBackground(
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
                    playCenterIntro = !hasPlayedIntro,
                    onIntroFinished = { hasPlayedIntro = true },
                    onSkip = { onFinished(selectedTriggers.toSet(), selectedPills.toSet()) },
                    onNext = { step = 1 },
                )
                1 -> SetupPermissionsStep(
                    hazeState = hazeState,
                    hasOverlay = hasOverlayPermission,
                    hasNotifications = hasNotificationPermission,
                    canInstallUpdates = canInstallUpdates,
                    hasAccessibility = hasAccessibility,
                    onGrantOverlay = { PermissionUtils.openOverlaySettings(context) },
                    onGrantNotifications = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            PermissionUtils.openNotificationSettings(context)
                        }
                    },
                    onGrantInstallUpdates = { PermissionUtils.openInstallUpdatesSettings(context) },
                    onGrantAccessibility = { PermissionUtils.openAccessibilitySettings(context) },
                    onBack = { step = 0 },
                    onNext = { step = 2 },
                )
                else -> SetupLooksAndTriggersStep(
                    hazeState = hazeState,
                    prefs = prefs,
                    selectedTriggers = selectedTriggers,
                    onSelectThemeMode = { mode ->
                        onSelectThemeMode(mode)
                        edgeFeedback("Theme · ${mode.label}", "Updated app appearance", "TH", true)
                    },
                    onToggleAmoled = { enabled ->
                        onToggleAmoled(enabled)
                        edgeFeedback(
                            if (enabled) "AMOLED Black On" else "AMOLED Black Off",
                            if (enabled) "True pitch-black surfaces active" else "Standard dark surfaces active",
                            "AM",
                            enabled,
                        )
                    },
                    onSelectSeed = { seed, label ->
                        onSelectSeed(seed)
                        edgeFeedback("Color · $label", "Updated theme style", "CL", true)
                    },
                    onToggleTrigger = { trigger ->
                        val added = trigger !in selectedTriggers
                        if (added) selectedTriggers.add(trigger) else selectedTriggers.remove(trigger)
                        edgeFeedback(
                            if (added) "$trigger Trigger On" else "$trigger Trigger Off",
                            if (added) "QuickDash will summon with $trigger" else "$trigger gesture disabled",
                            trigger.take(2).uppercase(),
                            added,
                        )
                    },
                    onBack = { step = 1 },
                    onFinish = { onFinished(selectedTriggers.toSet(), selectedPills.toSet()) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SetupStepScaffold(
    stepIndex: Int,
    heroIcon: ImageVector,
    heroDrawableRes: Int? = null,
    heroShapeKind: Int,
    badgeText: String,
    title: String,
    message: String,
    secondaryButtonText: String,
    primaryButtonText: String,
    onSecondaryClick: () -> Unit,
    onPrimaryClick: () -> Unit,
    hazeState: HazeState,
    content: (@Composable () -> Unit)? = null,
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
                if (heroDrawableRes != null) {
                    Icon(
                        painter = painterResource(heroDrawableRes),
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(52.dp),
                    )
                } else {
                    Icon(
                        imageVector = heroIcon,
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp),
                    )
                }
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

            if (content != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = cardReveal.value
                            translationY = (1f - cardReveal.value) * 36f
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(scheme.surfaceContainerLow.copy(alpha = 0.92f))
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow,
                            ),
                        )
                        .border(
                            width = 1.dp,
                            color = scheme.outlineVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(28.dp),
                        )
                        .padding(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        content()
                    }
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
                shapes = ButtonDefaults.shapes(),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
                modifier = Modifier
                    .height(ButtonDefaults.MediumContainerHeight)
                    .graphicsLayer {
                        scaleX = secondaryScale
                        scaleY = secondaryScale
                    },
            ) {
                Text(
                    text = secondaryButtonText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Button(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onPrimaryClick()
                },
                interactionSource = primaryInteraction,
                shapes = ButtonDefaults.shapes(),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
                modifier = Modifier
                    .weight(1f)
                    .height(ButtonDefaults.MediumContainerHeight)
                    .graphicsLayer {
                        scaleX = primaryScale
                        scaleY = primaryScale
                    },
            ) {
                Text(
                    text = primaryButtonText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SetupWelcomeStep(
    hazeState: HazeState,
    playCenterIntro: Boolean,
    onIntroFinished: () -> Unit,
    onSkip: () -> Unit,
    onNext: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    var slotCenter by remember { mutableStateOf(Offset.Zero) }
    val introProgress = remember { Animatable(if (playCenterIntro) 0f else 1f) }
    val contentAlpha = ((introProgress.value - 0.55f) / 0.45f).coerceIn(0f, 1f)

    LaunchedEffect(playCenterIntro, slotCenter, rootSize) {
        if (playCenterIntro && slotCenter != Offset.Zero && rootSize != IntSize.Zero) {
            introProgress.snapTo(0f)
            delay(380)
            introProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = EmphasizedDecelerate),
            )
            onIntroFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { rootSize = it },
    ) {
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = contentAlpha },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(shape = CircleShape, color = scheme.primaryContainer.copy(alpha = 0.85f)) {
                        Text(
                            text = stringResource(R.string.onboarding_step1_badge),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = scheme.onPrimaryContainer,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(3) { dotIndex ->
                            val isActive = dotIndex == 0
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (isActive) 22.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) scheme.primary else scheme.outlineVariant),
                            )
                        }
                    }
                }

                // Target slot for the flying hero icon
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            slotCenter = Offset(pos.x + coords.size.width / 2f, pos.y + coords.size.height / 2f)
                        }
                        .graphicsLayer {
                            alpha = if (introProgress.value >= 0.99f) 1f else 0f
                        }
                        .clip(MaterialShapes.Cookie9Sided.toShape())
                        .background(scheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_launcher_monochrome),
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(52.dp),
                    )
                }

                Column(
                    modifier = Modifier.graphicsLayer {
                        alpha = contentAlpha
                        translationY = (1f - contentAlpha) * 24f
                    },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_step1_title),
                        fontSize = 28.sp,
                        lineHeight = 33.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.onboarding_step1_message),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = contentAlpha
                        translationY = (1f - contentAlpha) * 20f
                    },
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onSkip,
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
                    modifier = Modifier.height(ButtonDefaults.MediumContainerHeight),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_skip),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Button(
                    onClick = onNext,
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
                    modifier = Modifier
                        .weight(1f)
                        .height(ButtonDefaults.MediumContainerHeight),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_get_started),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Flying hero icon overlay: starts centered, lands in the top-left hero slot
        if (introProgress.value < 0.99f && rootSize != IntSize.Zero && slotCenter != Offset.Zero) {
            val rootCenter = Offset(rootSize.width / 2f, rootSize.height / 2f)
            val t = introProgress.value
            val currentCenter = Offset(
                x = lerp(rootCenter.x, slotCenter.x, t),
                y = lerp(rootCenter.y, slotCenter.y, t),
            )
            val currentScale = lerp(2.15f, 1f, t)
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .graphicsLayer {
                        translationX = currentCenter.x - size.width / 2f
                        translationY = currentCenter.y - size.height / 2f
                        scaleX = currentScale
                        scaleY = currentScale
                    }
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(scheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_launcher_monochrome),
                    contentDescription = null,
                    tint = scheme.onPrimaryContainer,
                    modifier = Modifier.size(52.dp),
                )
            }
        }
    }
}

@Composable
private fun SetupPermissionsStep(
    hazeState: HazeState,
    hasOverlay: Boolean,
    hasNotifications: Boolean,
    canInstallUpdates: Boolean,
    hasAccessibility: Boolean,
    onGrantOverlay: () -> Unit,
    onGrantNotifications: () -> Unit,
    onGrantInstallUpdates: () -> Unit,
    onGrantAccessibility: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val view = LocalView.current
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
                title = stringResource(R.string.onboarding_perm_notif_title),
                subtitle = stringResource(R.string.onboarding_perm_notif_sub),
                badgeLabel = stringResource(R.string.onboarding_perm_notif_badge),
                badgeColors = extras.badgeSky,
                trailingText = stringResource(if (hasNotifications) R.string.onboarding_perm_allowed else R.string.onboarding_perm_allow),
                isGranted = hasNotifications,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onGrantNotifications()
                },
            )
            SegmentedItemCard(
                title = stringResource(R.string.onboarding_perm_install_title),
                subtitle = stringResource(R.string.onboarding_perm_install_sub),
                badgeLabel = stringResource(R.string.onboarding_perm_install_badge),
                badgeColors = extras.badgeAmber,
                trailingText = stringResource(if (canInstallUpdates) R.string.onboarding_perm_allowed else R.string.onboarding_perm_allow),
                isGranted = canInstallUpdates,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onGrantInstallUpdates()
                },
            )
            SegmentedItemCard(
                title = stringResource(R.string.onboarding_perm_access_title),
                subtitle = stringResource(R.string.onboarding_perm_access_sub),
                badgeLabel = stringResource(R.string.onboarding_perm_access_badge),
                badgeColors = extras.badgeLavender,
                trailingText = stringResource(if (hasAccessibility) R.string.onboarding_perm_enabled else R.string.onboarding_perm_enable),
                isGranted = hasAccessibility,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onGrantAccessibility()
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SetupLooksAndTriggersStep(
    hazeState: HazeState,
    prefs: QuickDashPrefs,
    selectedTriggers: List<String>,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleAmoled: (Boolean) -> Unit,
    onSelectSeed: (String, String) -> Unit,
    onToggleTrigger: (String) -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme

    val triggerOptions = listOf(
        Triple("Search", stringResource(R.string.onboarding_trigger_search), Icons.Rounded.Search),
        Triple("Float", stringResource(R.string.onboarding_trigger_float), Icons.Rounded.Layers),
        Triple("Tilt", stringResource(R.string.onboarding_trigger_tilt), Icons.Rounded.ScreenRotation),
        Triple("Native", stringResource(R.string.onboarding_trigger_native), Icons.Rounded.ContentCut),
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
            text = "THEME STYLE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = scheme.primary,
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                val active = prefs.themeColorSeed == THEME_SEED_NEUTRAL
                FilterChip(
                    selected = active,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onSelectSeed(THEME_SEED_NEUTRAL, "Neutral")
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = scheme.primary,
                        selectedLabelColor = scheme.onPrimary,
                        selectedLeadingIconColor = scheme.onPrimary,
                    ),
                    label = { Text("Neutral", style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = if (active) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                )
            }
            item {
                val active = prefs.themeColorSeed == THEME_SEED_SYSTEM
                FilterChip(
                    selected = active,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onSelectSeed(THEME_SEED_SYSTEM, "Dynamic")
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = scheme.primary,
                        selectedLabelColor = scheme.onPrimary,
                        selectedLeadingIconColor = scheme.onPrimary,
                    ),
                    label = { Text("Dynamic", style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = if (active) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                )
            }
            items(presetPalettes) { option ->
                val active = prefs.themeColorSeed.equals(option.seedHex, ignoreCase = true)
                FilterChip(
                    selected = active,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onSelectSeed(option.seedHex, option.name)
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = scheme.primary,
                        selectedLabelColor = scheme.onPrimary,
                        selectedLeadingIconColor = scheme.onPrimary,
                    ),
                    label = { Text(option.name, style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(option.seedArgb)),
                        )
                    },
                )
            }
        }

        Text(
            text = stringResource(R.string.onboarding_triggers_header),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = scheme.primary,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            triggerOptions.forEach { (key, label, icon) ->
                val active = key in selectedTriggers
                FilterChip(
                    selected = active,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onToggleTrigger(key)
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = scheme.primary,
                        selectedLabelColor = scheme.onPrimary,
                        selectedLeadingIconColor = scheme.onPrimary,
                    ),
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (active) Icons.Rounded.Check else icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
            }
        }
    }
}
