package com.balajitechlabs.quickdash.overlay

import android.app.Service
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.balajitechlabs.quickdash.MainActivity
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickChatApp
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.data.ThemeSettingsStore
import com.balajitechlabs.quickdash.ui.components.kit.QuickDashAuroraVeil
import com.balajitechlabs.quickdash.ui.components.kit.QuickDashEntryRipple
import com.balajitechlabs.quickdash.ui.theme.QuickDashTheme
import com.balajitechlabs.quickdash.ui.tools.QrScannerActivity
import com.balajitechlabs.quickdash.ui.tools.buildUpiUri
import com.balajitechlabs.quickdash.ui.tools.filterQuickChatHandleInput
import com.balajitechlabs.quickdash.ui.tools.generateQrBitmap
import com.balajitechlabs.quickdash.ui.tools.isQuickChatAppInstalled
import com.balajitechlabs.quickdash.ui.tools.openQuickChat
import com.balajitechlabs.quickdash.ui.tools.shareQuickPayQr
import com.balajitechlabs.quickdash.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object QuickDashOverlayController {
    private const val ACTION_SHOW = "com.balajitechlabs.quickdash.overlay.SHOW"
    private const val ACTION_TOGGLE = "com.balajitechlabs.quickdash.overlay.TOGGLE"
    private const val ACTION_HIDE = "com.balajitechlabs.quickdash.overlay.HIDE"

    @Volatile
    var isShowing: Boolean = false
        internal set

    fun showFloatingPills(context: Context) {
        if (!Settings.canDrawOverlays(context)) {
            Toast.makeText(context, "Allow Display over other apps to use Float", Toast.LENGTH_SHORT).show()
            PermissionUtils.openOverlaySettings(context)
            return
        }
        context.startService(
            Intent(context, QuickDashOverlayService::class.java).apply {
                action = ACTION_SHOW
            },
        )
    }

    fun showSearch(context: Context) {
        if (!Settings.canDrawOverlays(context)) {
            Toast.makeText(context, "Allow Display over other apps to use Quick Search", Toast.LENGTH_SHORT).show()
            PermissionUtils.openOverlaySettings(context)
            return
        }
        context.startService(
            Intent(context, QuickDashOverlayService::class.java).apply {
                action = ACTION_SHOW
                putExtra(EXTRA_FORCE_SEARCH, true)
            },
        )
    }

    fun showQuickChat(context: Context, prefillText: String) {
        if (!Settings.canDrawOverlays(context)) {
            Toast.makeText(context, "Allow Display over other apps to use Float", Toast.LENGTH_SHORT).show()
            PermissionUtils.openOverlaySettings(context)
            return
        }
        context.startService(
            Intent(context, QuickDashOverlayService::class.java).apply {
                action = ACTION_SHOW
                putExtra(EXTRA_INITIAL_TAB, TAB_QUICK_CHAT)
                putExtra(EXTRA_PREFILL_TEXT, prefillText)
            },
        )
    }

    fun toggleFloatingPills(context: Context) {
        if (!Settings.canDrawOverlays(context)) {
            Toast.makeText(context, "Allow Display over other apps to use Float", Toast.LENGTH_SHORT).show()
            PermissionUtils.openOverlaySettings(context)
            return
        }
        context.startService(
            Intent(context, QuickDashOverlayService::class.java).apply {
                action = ACTION_TOGGLE
            },
        )
    }

    fun hide(context: Context) {
        context.startService(
            Intent(context, QuickDashOverlayService::class.java).apply {
                action = ACTION_HIDE
            },
        )
    }

    internal const val CMD_SHOW = ACTION_SHOW
    internal const val CMD_TOGGLE = ACTION_TOGGLE
    internal const val CMD_HIDE = ACTION_HIDE
    internal const val EXTRA_INITIAL_TAB = "extra_initial_tab"
    internal const val EXTRA_PREFILL_TEXT = "extra_prefill_text"
    internal const val EXTRA_FORCE_SEARCH = "extra_force_search"
    internal const val TAB_QUICK_CHAT = "quick_chat"
}

private class OverlayLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onCreate() {
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }
}

class QuickDashOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var rootView: FrameLayout? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val initialTab = if (intent?.getStringExtra(QuickDashOverlayController.EXTRA_INITIAL_TAB) == QuickDashOverlayController.TAB_QUICK_CHAT) {
            FloatTab.QUICK_CHAT
        } else {
            FloatTab.PILLS
        }
        val prefillText = intent?.getStringExtra(QuickDashOverlayController.EXTRA_PREFILL_TEXT).orEmpty()
        val forceSearch = intent?.getBooleanExtra(QuickDashOverlayController.EXTRA_FORCE_SEARCH, false) == true

        when (intent?.action) {
            QuickDashOverlayController.CMD_HIDE -> dismissOverlay()
            QuickDashOverlayController.CMD_TOGGLE -> {
                if (rootView != null) dismissOverlay() else checkModeAndShowOverlay(initialTab, prefillText, forceSearch)
            }
            else -> {
                if (prefillText.isNotBlank() && rootView != null) {
                    dismissOverlay()
                }
                checkModeAndShowOverlay(initialTab, prefillText, forceSearch)
            }
        }
        return START_NOT_STICKY
    }

    private fun checkModeAndShowOverlay(
        initialTab: FloatTab = FloatTab.PILLS,
        prefillText: String = "",
        forceSearch: Boolean = false,
    ) {
        serviceScope.launch {
            val prefs = withContext(Dispatchers.IO) {
                ThemeSettingsStore(applicationContext).prefsFlow.first()
            }
            val isFloatMode = "Float" in prefs.selectedTriggers && "Search" !in prefs.selectedTriggers
            val useSearchMode = (forceSearch || !isFloatMode) && initialTab == FloatTab.PILLS
            showOverlay(initialTab, prefillText, useSearchMode)
        }
    }

    private fun showOverlay(
        initialTab: FloatTab = FloatTab.PILLS,
        prefillText: String = "",
        useSearchMode: Boolean = false,
    ) {
        if (rootView != null || !Settings.canDrawOverlays(this)) return
        val wm = getSystemService(WindowManager::class.java) ?: return
        windowManager = wm

        val owner = OverlayLifecycleOwner().also { it.onCreate() }
        lifecycleOwner = owner

        val store = ThemeSettingsStore(applicationContext)
        val container = object : FrameLayout(this) {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (event.keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                    dismissOverlay()
                    return true
                }
                return super.dispatchKeyEvent(event)
            }
        }
        container.setViewTreeLifecycleOwner(owner)
        container.setViewTreeViewModelStoreOwner(owner)
        container.setViewTreeSavedStateRegistryOwner(owner)

        val composeView = ComposeView(this).apply {
            setContent {
                val prefs by store.prefsFlow.collectAsStateWithLifecycle(initialValue = QuickDashPrefs())
                val scope = rememberCoroutineScope()
                QuickDashTheme(prefs = prefs) {
                    FloatingPillsOverlayContent(
                        prefs = prefs,
                        initialTab = initialTab,
                        initialChatText = prefillText,
                        useSearchMode = useSearchMode,
                        onSelectProfile = { id ->
                            scope.launch { store.setActiveQuickPayProfile(id) }
                        },
                        onSetMaxBrightness = { max -> setMaxBrightness(max) },
                        onOpenSetup = {
                            dismissOverlay()
                            startActivity(
                                Intent(this@QuickDashOverlayService, MainActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                },
                            )
                        },
                        onDismiss = { dismissOverlay() },
                    )
                }
            }
        }
        container.addView(composeView)

        @Suppress("DEPRECATION")
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.CENTER
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }

        wm.addView(container, params)
        layoutParams = params
        rootView = container
        QuickDashOverlayController.isShowing = true
    }

    private fun setMaxBrightness(enabled: Boolean) {
        val view = rootView ?: return
        val params = layoutParams ?: return
        params.screenBrightness = if (enabled) {
            1.0f
        } else {
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
        runCatching { windowManager?.updateViewLayout(view, params) }
    }

    private fun dismissOverlay() {
        val view = rootView
        if (view != null) {
            runCatching { windowManager?.removeView(view) }
            rootView = null
        }
        layoutParams = null
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
        QuickDashOverlayController.isShowing = false
        stopSelf()
    }

    override fun onDestroy() {
        dismissOverlay()
        serviceScope.cancel()
        super.onDestroy()
    }
}

private enum class FloatTab {
    PILLS,
    QUICK_PAY,
    QUICK_CHAT,
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FloatingPillsOverlayContent(
    prefs: QuickDashPrefs,
    initialTab: FloatTab = FloatTab.PILLS,
    initialChatText: String = "",
    useSearchMode: Boolean = false,
    onSelectProfile: (String) -> Unit,
    onSetMaxBrightness: (Boolean) -> Unit,
    onOpenSetup: () -> Unit,
    onDismiss: () -> Unit,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    var currentTab by remember(initialTab) { mutableStateOf(initialTab) }
    var activeChatPrefill by remember(initialChatText) { mutableStateOf(initialChatText) }
    var activePayPrefill by remember { mutableStateOf("") }

    if (useSearchMode && currentTab == FloatTab.PILLS) {
        QuickSearchOverlayContent(
            prefs = prefs,
            onOpenQuickPay = { amt ->
                activePayPrefill = amt
                currentTab = FloatTab.QUICK_PAY
            },
            onOpenQuickChat = { text ->
                activeChatPrefill = text
                currentTab = FloatTab.QUICK_CHAT
            },
            onDismiss = onDismiss,
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.36f))
            .imePadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        QuickDashEntryRipple(originFromBottom = false)
        val enterProgress = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            enterProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
                .graphicsLayer {
                    val p = enterProgress.value
                    alpha = p.coerceIn(0f, 1f)
                    val s = 0.90f + (0.10f * p)
                    scaleX = s
                    scaleY = s
                    translationY = (1f - p) * 44f
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    if (targetState != FloatTab.PILLS) {
                        (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally(tween(200)) { -it / 4 } + fadeOut(tween(150)))
                    } else {
                        (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally(tween(200)) { it / 4 } + fadeOut(tween(150)))
                    }
                },
                label = "floatTab",
            ) { tab ->
                when (tab) {
                    FloatTab.PILLS -> Surface(
                        modifier = Modifier.widthIn(min = 284.dp, max = 364.dp),
                        shape = RoundedCornerShape(34.dp),
                        color = scheme.surfaceContainerLowest.copy(alpha = 0.74f),
                        shadowElevation = 16.dp,
                        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.35f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                        if (prefs.quickPayEnabled) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(28.dp))
                                    .clickable {
                                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                        currentTab = FloatTab.QUICK_PAY
                                    },
                                shape = RoundedCornerShape(28.dp),
                                color = scheme.surfaceContainerHigh,
                                shadowElevation = 12.dp,
                                border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(scheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.QrCode2,
                                            contentDescription = null,
                                            tint = scheme.onPrimary,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Quick Pay",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = scheme.onSurface,
                                        )
                                        Text(
                                            text = prefs.quickPayUpiId.ifBlank { "Tap to set up UPI QR" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        if (prefs.quickChatEnabled) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(28.dp))
                                    .clickable {
                                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                        currentTab = FloatTab.QUICK_CHAT
                                    },
                                shape = RoundedCornerShape(28.dp),
                                color = scheme.surfaceContainerHigh,
                                shadowElevation = 12.dp,
                                border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(scheme.secondary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                                            contentDescription = null,
                                            tint = scheme.onSecondary,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.quick_chat_float_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = scheme.onSurface,
                                        )
                                        Text(
                                            text = "${prefs.quickChatDefaultApp.label} · ${prefs.quickChatCountryCode}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        val context = LocalContext.current
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(28.dp))
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                    onDismiss()
                                    context.startActivity(
                                        Intent(context, QrScannerActivity::class.java).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        },
                                    )
                                },
                            shape = RoundedCornerShape(28.dp),
                            color = scheme.surfaceContainerHigh,
                            shadowElevation = 12.dp,
                            border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(scheme.tertiary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCodeScanner,
                                        contentDescription = null,
                                        tint = scheme.onTertiary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.scan_qr_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.onSurface,
                                    )
                                    Text(
                                        text = stringResource(R.string.scan_qr_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        if (!prefs.quickPayEnabled && !prefs.quickChatEnabled) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = scheme.surfaceContainerHigh,
                                shadowElevation = 10.dp,
                            ) {
                                Text(
                                    text = "No Float tools enabled yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = scheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    onDismiss()
                                },
                            shape = CircleShape,
                            color = scheme.surfaceContainerHighest,
                            shadowElevation = 6.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = scheme.onSurface,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Close",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = scheme.onSurface,
                                )
                            }
                        }
                    }
                    }

                    FloatTab.QUICK_PAY -> QuickPayFloatCard(
                        prefs = prefs,
                        initialAmount = activePayPrefill,
                        onSelectProfile = onSelectProfile,
                        onSetMaxBrightness = onSetMaxBrightness,
                        onBack = {
                            onSetMaxBrightness(false)
                            currentTab = FloatTab.PILLS
                        },
                        onOpenSetup = onOpenSetup,
                        onDismiss = onDismiss,
                    )

                    FloatTab.QUICK_CHAT -> QuickChatFloatCard(
                        prefs = prefs,
                        initialHandle = activeChatPrefill,
                        onBack = { currentTab = FloatTab.PILLS },
                        onDismiss = onDismiss,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuickChatFloatCard(
    prefs: QuickDashPrefs,
    initialHandle: String = "",
    onBack: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme

    val inferredApp = remember(initialHandle, prefs.quickChatDefaultApp) {
        val trimmed = initialHandle.trim()
        when {
            trimmed.isBlank() -> prefs.quickChatDefaultApp
            trimmed.startsWith("@") || trimmed.any { it.isLetter() } -> QuickChatApp.TELEGRAM
            prefs.quickChatDefaultApp == QuickChatApp.TELEGRAM -> QuickChatApp.WHATSAPP
            else -> prefs.quickChatDefaultApp
        }
    }
    var selectedApp by remember(inferredApp) { mutableStateOf(inferredApp) }
    var handleText by remember(initialHandle, inferredApp) {
        mutableStateOf(filterQuickChatHandleInput(inferredApp, initialHandle))
    }
    var messageText by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.widthIn(min = 276.dp, max = 356.dp),
        shape = RoundedCornerShape(28.dp),
        color = scheme.surfaceContainerHigh,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                    Text(
                        text = stringResource(R.string.quick_chat_float_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickChatApp.entries.forEach { app ->
                    FilterChip(
                        selected = selectedApp == app,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            selectedApp = app
                            handleText = filterQuickChatHandleInput(app, handleText)
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = scheme.primary,
                            selectedLabelColor = scheme.onPrimary,
                        ),
                        label = { Text(app.label) },
                    )
                }
            }

            val appContacts = remember(prefs.quickChatContacts, selectedApp) {
                prefs.quickChatContacts.filter { it.app == selectedApp }
            }
            if (appContacts.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    appContacts.forEach { contact ->
                        FilterChip(
                            selected = handleText == contact.handle,
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                handleText = contact.handle
                            },
                            shape = CircleShape,
                            label = { Text(contact.name.ifBlank { contact.handle }) },
                        )
                    }
                }
            }

            val appInstalled = remember(selectedApp) {
                isQuickChatAppInstalled(context, selectedApp)
            }
            if (!appInstalled) {
                Text(
                    text = stringResource(R.string.quick_chat_not_installed, selectedApp.label),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.error,
                )
            }

            val handleLabel = when (selectedApp) {
                QuickChatApp.WHATSAPP, QuickChatApp.SIGNAL -> stringResource(R.string.quick_chat_float_hint_phone)
                QuickChatApp.TELEGRAM -> stringResource(R.string.quick_chat_float_hint_telegram)
                QuickChatApp.MESSAGES -> stringResource(R.string.quick_chat_float_hint_messages)
            }
            val isPhoneApp = selectedApp == QuickChatApp.WHATSAPP ||
                selectedApp == QuickChatApp.SIGNAL ||
                selectedApp == QuickChatApp.MESSAGES
            val showCountryPrefix = isPhoneApp && !handleText.trimStart().startsWith("+")
            OutlinedTextField(
                value = handleText,
                onValueChange = { handleText = filterQuickChatHandleInput(selectedApp, it) },
                label = { Text(handleLabel) },
                prefix = if (showCountryPrefix) {
                    { Text("${prefs.quickChatCountryCode} ") }
                } else {
                    null
                },
                trailingIcon = {
                    if (handleText.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                handleText = ""
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        TextButton(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                val clip = context.getSystemService(ClipboardManager::class.java)
                                    ?.primaryClip
                                    ?.takeIf { it.itemCount > 0 }
                                    ?.getItemAt(0)
                                    ?.coerceToText(context)
                                    ?.toString()
                                    ?.trim()
                                if (!clip.isNullOrBlank()) {
                                    handleText = filterQuickChatHandleInput(selectedApp, clip)
                                }
                            },
                        ) {
                            Text(stringResource(R.string.quick_chat_paste))
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isPhoneApp) KeyboardType.Phone else KeyboardType.Ascii,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            if (selectedApp == QuickChatApp.WHATSAPP || selectedApp == QuickChatApp.TELEGRAM || selectedApp == QuickChatApp.MESSAGES) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    label = { Text(stringResource(R.string.quick_chat_float_message_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Button(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    val opened = openQuickChat(
                        context = context,
                        app = selectedApp,
                        handle = handleText,
                        defaultCountryCode = prefs.quickChatCountryCode,
                        message = messageText,
                    )
                    if (opened) {
                        onDismiss()
                    }
                },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.quick_chat_float_open, selectedApp.label))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuickPayFloatCard(
    prefs: QuickDashPrefs,
    initialAmount: String = "",
    onSelectProfile: (String) -> Unit,
    onSetMaxBrightness: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenSetup: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val activeProfile = prefs.activeQuickPayProfile
    var amountText by remember(activeProfile?.id, initialAmount) {
        mutableStateOf(initialAmount.ifBlank { activeProfile?.defaultAmount.orEmpty() })
    }
    var qrRevealed by remember { mutableStateOf(false) }
    var needsAmountWarning by remember { mutableStateOf(false) }
    val amountFocusRequester = remember { FocusRequester() }
    val presetAmounts = prefs.presetAmountList
    val hasValidAmount = (amountText.trim().toDoubleOrNull() ?: 0.0) > 0.0
    val canReveal = !prefs.quickPayRequireAmount || hasValidAmount
    val effectiveRevealed = qrRevealed && canReveal

    AnimatedContent(
        targetState = effectiveRevealed,
        transitionSpec = {
            (fadeIn(tween(240)) + scaleIn(tween(260), initialScale = 0.94f))
                .togetherWith(fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.96f))
        },
        label = "quickPayFullscreenReveal",
    ) { isFullWidthQr ->
        if (isFullWidthQr && prefs.quickPayUpiId.isNotBlank()) {
            val upiUri = remember(prefs.quickPayUpiId, prefs.quickPayName, prefs.quickPayNote, amountText) {
                buildUpiUri(
                    upiId = prefs.quickPayUpiId,
                    name = prefs.quickPayName,
                    note = prefs.quickPayNote,
                    amount = amountText,
                )
            }
            val qrBitmap = remember(upiUri) { generateQrBitmap(upiUri, sizePx = 840) }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = scheme.surfaceContainerHigh,
                shadowElevation = 18.dp,
                border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            IconButton(
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    qrRevealed = false
                                    onSetMaxBrightness(false)
                                },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Edit Amount",
                                    tint = scheme.onSurface,
                                )
                            }
                            Text(
                                text = if (hasValidAmount) "Pay ₹${amountText.trim()}" else "Quick Pay",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                            )
                        }
                        if (prefs.quickPayAutoBrightness) {
                            Surface(
                                shape = CircleShape,
                                color = scheme.primaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BrightnessHigh,
                                        contentDescription = null,
                                        tint = scheme.onPrimaryContainer,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "100%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = scheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }

                    if (qrBitmap != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(26.dp))
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    qrRevealed = false
                                    onSetMaxBrightness(false)
                                },
                            shape = RoundedCornerShape(26.dp),
                            color = Color.White,
                            shadowElevation = 4.dp,
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "UPI QR Code",
                                filterQuality = FilterQuality.None,
                                modifier = Modifier
                                    .padding(18.dp)
                                    .fillMaxSize(),
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (prefs.quickPayName.isNotBlank()) {
                            Text(
                                text = prefs.quickPayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onSurface,
                            )
                        }
                        Text(
                            text = prefs.quickPayUpiId,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                qrRevealed = false
                                onSetMaxBrightness(false)
                            },
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Edit Amount")
                        }
                        Button(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                onSetMaxBrightness(false)
                                onDismiss()
                                shareQuickPayQr(
                                    context = context,
                                    upiId = prefs.quickPayUpiId,
                                    name = prefs.quickPayName,
                                    amount = amountText,
                                    note = prefs.quickPayNote,
                                )
                            },
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Share QR")
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.widthIn(min = 276.dp, max = 356.dp),
                shape = RoundedCornerShape(28.dp),
                color = scheme.surfaceContainerHigh,
                shadowElevation = 14.dp,
                border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            IconButton(
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    onBack()
                                },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = scheme.onSurface,
                                )
                            }
                            Text(
                                text = "Quick Pay",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                onDismiss()
                            },
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = scheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (prefs.quickPayProfiles.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            prefs.quickPayProfiles.forEach { profile ->
                                val selected = profile.id == prefs.activeQuickPayId
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        onSelectProfile(profile.id)
                                    },
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = scheme.primary,
                                        selectedLabelColor = scheme.onPrimary,
                                    ),
                                    label = {
                                        val chipLabel = profile.name.ifBlank { profile.upiId }
                                        if (selected) {
                                            Text("$chipLabel · Default")
                                        } else {
                                            Text(chipLabel)
                                        }
                                    },
                                )
                            }
                        }
                    }

                    if (prefs.quickPayUpiId.isBlank()) {
                        Text(
                            text = "Add your UPI ID in QuickDash first to generate instant payment QR codes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                onOpenSetup()
                            },
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Open Quick Pay Setup")
                        }
                    } else {
                        val upiUri = remember(prefs.quickPayUpiId, prefs.quickPayName, prefs.quickPayNote, amountText) {
                            buildUpiUri(
                                upiId = prefs.quickPayUpiId,
                                name = prefs.quickPayName,
                                note = prefs.quickPayNote,
                                amount = amountText,
                            )
                        }
                        val qrBitmap = remember(upiUri) {
                            generateQrBitmap(upiUri, sizePx = 560)
                        }

                        Surface(
                            modifier = Modifier
                                .size(196.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                    if (!canReveal) {
                                        needsAmountWarning = true
                                        runCatching { amountFocusRequester.requestFocus() }
                                    } else {
                                        needsAmountWarning = false
                                        qrRevealed = true
                                        if (prefs.quickPayAutoBrightness) {
                                            onSetMaxBrightness(true)
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (qrBitmap != null) {
                                    Image(
                                        bitmap = qrBitmap.asImageBitmap(),
                                        contentDescription = "UPI QR Code",
                                        filterQuality = FilterQuality.None,
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .fillMaxSize()
                                            .blur(22.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle),
                                    )
                                }
                                QuickDashAuroraVeil(modifier = Modifier.fillMaxSize())
                                Surface(
                                    shape = CircleShape,
                                    color = if (canReveal) scheme.primary else scheme.surfaceContainerHigh.copy(alpha = 0.90f),
                                    shadowElevation = if (canReveal) 6.dp else 4.dp,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.QrCode2,
                                            contentDescription = null,
                                            tint = if (canReveal) scheme.onPrimary else scheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = when {
                                                hasValidAmount -> "Tap to view QR · ₹${amountText.trim()}"
                                                !prefs.quickPayRequireAmount -> "Tap to view QR code"
                                                else -> "Enter amount first"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (canReveal) scheme.onPrimary else scheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isDigit() || it == '.' }
                                if (filtered.count { it == '.' } <= 1) {
                                    amountText = filtered
                                    if ((filtered.toDoubleOrNull() ?: 0.0) > 0.0) {
                                        needsAmountWarning = false
                                    }
                                }
                            },
                            label = { Text("Custom Amount") },
                            isError = needsAmountWarning && !canReveal,
                            supportingText = if (needsAmountWarning && !canReveal) {
                                { Text("Enter an amount above ₹0 to reveal QR") }
                            } else {
                                null
                            },
                            prefix = { Text("₹ ") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(amountFocusRequester),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            presetAmounts.forEach { amt ->
                                val selected = amountText == amt
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        amountText = if (selected) "" else amt
                                        needsAmountWarning = false
                                    },
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = scheme.primary,
                                        selectedLabelColor = scheme.onPrimary,
                                    ),
                                    label = { Text("₹$amt") },
                                )
                            }
                        }

                        Button(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                if (canReveal) {
                                    needsAmountWarning = false
                                    qrRevealed = true
                                    onSetMaxBrightness(prefs.quickPayAutoBrightness)
                                } else {
                                    needsAmountWarning = true
                                    amountFocusRequester.requestFocus()
                                }
                            },
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text(
                                if (hasValidAmount) {
                                    "Generate QR · ₹${amountText.trim()}"
                                } else {
                                    "Generate QR"
                                },
                            )
                        }

                        Button(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                onDismiss()
                                shareQuickPayQr(
                                    context = context,
                                    upiId = prefs.quickPayUpiId,
                                    name = prefs.quickPayName,
                                    amount = amountText,
                                    note = prefs.quickPayNote,
                                )
                            },
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Share QR & Pay Link")
                        }
                    }
                }
            }
        }
    }
}
