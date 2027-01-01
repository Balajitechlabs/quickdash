package com.balajitechlabs.quickdash.overlay

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balajitechlabs.quickdash.R
import com.balajitechlabs.quickdash.data.QuickDashPrefs
import com.balajitechlabs.quickdash.ui.components.kit.QuickDashEntryRipple
import com.balajitechlabs.quickdash.ui.theme.QuickDashThemeExtras
import com.balajitechlabs.quickdash.ui.tools.LaunchableApp
import com.balajitechlabs.quickdash.ui.tools.QrScannerActivity
import com.balajitechlabs.quickdash.ui.tools.copyToClipboard
import com.balajitechlabs.quickdash.ui.tools.evaluateQuickMath
import com.balajitechlabs.quickdash.ui.tools.launchPackage
import com.balajitechlabs.quickdash.ui.tools.loadAppIconBitmap
import com.balajitechlabs.quickdash.ui.tools.loadLaunchableApps
import com.balajitechlabs.quickdash.ui.tools.normalizeLikelyUrl
import com.balajitechlabs.quickdash.ui.tools.openQuickChat
import com.balajitechlabs.quickdash.ui.tools.parseQuickPayAmount
import com.balajitechlabs.quickdash.ui.tools.parseShortenCommand
import com.balajitechlabs.quickdash.ui.tools.searchInApp
import com.balajitechlabs.quickdash.ui.tools.shortenUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class SearchResultPill(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val badgeContainer: Color,
    val badgeContent: Color,
    val appPackageName: String? = null,
    val onSwipeSearch: (() -> Unit)? = null,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuickSearchOverlayContent(
    prefs: QuickDashPrefs,
    onOpenQuickPay: (String) -> Unit,
    onOpenQuickChat: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extras = QuickDashThemeExtras.current

    var query by remember { mutableStateOf("") }
    var installedApps by remember { mutableStateOf<List<LaunchableApp>>(emptyList()) }
    var isShortening by remember { mutableStateOf(false) }
    var shortenedUrl by remember { mutableStateOf<String?>(null) }
    val shortenScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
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

    LaunchedEffect(Unit) {
        installedApps = withContext(Dispatchers.IO) { loadLaunchableApps(context) }
        runCatching { focusRequester.requestFocus() }
    }

    val trimmed = query.trim()
    val mathResult = remember(trimmed) { evaluateQuickMath(trimmed) }
    val payAmount = remember(trimmed) { parseQuickPayAmount(trimmed) }
    val likelyUrl = remember(trimmed) { normalizeLikelyUrl(trimmed) }
    val shortenTarget = remember(trimmed, likelyUrl) { parseShortenCommand(trimmed) ?: likelyUrl }

    LaunchedEffect(trimmed) {
        shortenedUrl = null
    }

    val results = buildList {
        if (payAmount != null && prefs.quickPayEnabled) {
            add(
                SearchResultPill(
                    id = "pay_amount",
                    title = context.getString(R.string.search_pay_amount_title, payAmount),
                    subtitle = prefs.quickPayUpiId.ifBlank { context.getString(R.string.home_quick_pay_sub) },
                    icon = Icons.Rounded.QrCode2,
                    badgeContainer = extras.badgeMint.container,
                    badgeContent = extras.badgeMint.content,
                    onClick = { onOpenQuickPay(payAmount) },
                ),
            )
        }

        if (likelyUrl != null) {
            add(
                SearchResultPill(
                    id = "open_url",
                    title = context.getString(R.string.search_open_url_title, trimmed),
                    subtitle = likelyUrl,
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    badgeContainer = extras.badgeLavender.container,
                    badgeContent = extras.badgeLavender.content,
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(likelyUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                },
                            )
                        }
                        onDismiss()
                    },
                ),
            )
        }

        if (shortenTarget != null) {
            add(
                SearchResultPill(
                    id = "shorten_url",
                    title = when {
                        isShortening -> "Shortening URL…"
                        shortenedUrl != null -> "Copied: $shortenedUrl"
                        else -> "Shorten URL"
                    },
                    subtitle = shortenedUrl ?: shortenTarget,
                    icon = Icons.Rounded.Link,
                    badgeContainer = extras.badgeLavender.container,
                    badgeContent = extras.badgeLavender.content,
                    onClick = {
                        val existing = shortenedUrl
                        if (existing != null) {
                            copyToClipboard(context, "Shortened URL", existing)
                            Toast.makeText(context, "Copied $existing", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        } else if (!isShortening) {
                            isShortening = true
                            shortenScope.launch {
                                val res = shortenUrl(shortenTarget)
                                isShortening = false
                                res.onSuccess { short ->
                                    shortenedUrl = short
                                    copyToClipboard(context, "Shortened URL", short)
                                    Toast.makeText(context, "Shortened & copied: $short", Toast.LENGTH_SHORT).show()
                                }.onFailure { err ->
                                    Toast.makeText(context, "Shorten failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                ),
            )
        }

        if (mathResult != null) {
            add(
                SearchResultPill(
                    id = "math",
                    title = context.getString(R.string.search_math_title, mathResult),
                    subtitle = context.getString(R.string.search_math_sub),
                    icon = Icons.Rounded.Calculate,
                    badgeContainer = extras.badgeAmber.container,
                    badgeContent = extras.badgeAmber.content,
                    onClick = {
                        val cm = context.getSystemService(ClipboardManager::class.java)
                        cm?.setPrimaryClip(ClipData.newPlainText("Math", mathResult))
                        Toast.makeText(context, context.getString(R.string.scan_qr_copied), Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                ),
            )
        }

        if (trimmed.isBlank()) {
            if (prefs.quickPayEnabled) {
                add(
                    SearchResultPill(
                        id = "tool_pay",
                        title = context.getString(R.string.home_quick_pay_title),
                        subtitle = prefs.quickPayUpiId.ifBlank { context.getString(R.string.home_quick_pay_sub) },
                        icon = Icons.Rounded.QrCode2,
                        badgeContainer = extras.badgeMint.container,
                        badgeContent = extras.badgeMint.content,
                        onClick = { onOpenQuickPay("") },
                    ),
                )
            }
            if (prefs.quickChatEnabled) {
                add(
                    SearchResultPill(
                        id = "tool_chat",
                        title = context.getString(R.string.home_quick_chat_title),
                        subtitle = "${prefs.quickChatDefaultApp.label} · ${prefs.quickChatCountryCode}",
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        badgeContainer = extras.badgeSky.container,
                        badgeContent = extras.badgeSky.content,
                        onClick = { onOpenQuickChat("") },
                    ),
                )
            }
            add(
                SearchResultPill(
                    id = "tool_scan",
                    title = context.getString(R.string.scan_qr_title),
                    subtitle = context.getString(R.string.scan_qr_subtitle),
                    icon = Icons.Rounded.QrCodeScanner,
                    badgeContainer = extras.badgeLavender.container,
                    badgeContent = extras.badgeLavender.content,
                    onClick = {
                        onDismiss()
                        context.startActivity(
                            Intent(context, QrScannerActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            },
                        )
                    },
                ),
            )
        } else {
            val lower = trimmed.lowercase()
            prefs.quickChatContacts
                .filter { it.name.lowercase().contains(lower) || it.handle.lowercase().contains(lower) }
                .take(3)
                .forEach { contact ->
                    add(
                        SearchResultPill(
                            id = "qc_${contact.id}",
                            title = contact.name.ifBlank { contact.handle },
                            subtitle = "${contact.app.label} · ${contact.handle}",
                            icon = Icons.AutoMirrored.Rounded.Chat,
                            badgeContainer = extras.badgeSky.container,
                            badgeContent = extras.badgeSky.content,
                            onClick = {
                                if (openQuickChat(context, contact.app, contact.handle, prefs.quickChatCountryCode)) {
                                    onDismiss()
                                }
                            },
                        ),
                    )
                }

            if (trimmed.startsWith("@") || trimmed.count { it.isDigit() } >= 7) {
                add(
                    SearchResultPill(
                        id = "qc_direct",
                        title = context.getString(R.string.home_quick_chat_title),
                        subtitle = trimmed,
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        badgeContainer = extras.badgeSky.container,
                        badgeContent = extras.badgeSky.content,
                        onClick = { onOpenQuickChat(trimmed) },
                    ),
                )
            }

            val matchedApps = installedApps.filter { it.label.lowercase().contains(lower) }.take(4)
            val quickSearchApps = if (matchedApps.isEmpty()) {
                installedApps.filter { app ->
                    val pkg = app.packageName.lowercase()
                    pkg.contains("youtube") || pkg.contains("maps") || pkg.contains("spotify")
                }.take(3)
            } else {
                matchedApps
            }

            quickSearchApps.forEach { app ->
                    add(
                        SearchResultPill(
                            id = "app_${app.packageName}",
                            title = app.label,
                            subtitle = if (matchedApps.isEmpty()) {
                                "Swipe to search \"$trimmed\""
                            } else {
                                context.getString(R.string.search_open_app_sub)
                            },
                            icon = Icons.Rounded.Apps,
                            badgeContainer = extras.badgeMint.container,
                            badgeContent = extras.badgeMint.content,
                            appPackageName = app.packageName,
                            onSwipeSearch = {
                                searchInApp(context, app.packageName, trimmed)
                                onDismiss()
                            },
                            onClick = {
                                if (matchedApps.isEmpty()) {
                                    searchInApp(context, app.packageName, trimmed)
                                } else {
                                    launchPackage(context, app.packageName)
                                }
                                onDismiss()
                            },
                        ),
                    )
                }

            add(
                SearchResultPill(
                    id = "web_search",
                    title = context.getString(R.string.search_web_query_title, trimmed),
                    subtitle = context.getString(R.string.search_web_query_sub),
                    icon = Icons.Rounded.Search,
                    badgeContainer = extras.badgeAmber.container,
                    badgeContent = extras.badgeAmber.content,
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://duckduckgo.com/?q=${Uri.encode(trimmed)}"),
                                ).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                },
                            )
                        }
                        onDismiss()
                    },
                ),
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
    ) {
        QuickDashEntryRipple(originFromBottom = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .graphicsLayer {
                    val p = enterProgress.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 72f
                    val s = 0.96f + (0.04f * p)
                    scaleX = s
                    scaleY = s
                },
            verticalArrangement = Arrangement.Bottom,
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                reverseLayout = true,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(results, key = { it.id }) { item ->
                    val appIcon by produceState<ImageBitmap?>(initialValue = null, item.appPackageName) {
                        value = item.appPackageName?.let { pkg ->
                            withContext(Dispatchers.IO) { loadAppIconBitmap(context, pkg) }
                        }
                    }
                    val density = LocalDensity.current
                    val swipeThresholdPx = with(density) { 64.dp.toPx() }
                    val dragX = remember(item.id) { Animatable(0f) }
                    val dragScope = rememberCoroutineScope()
                    val swipeAction = item.onSwipeSearch
                    Surface(
                        modifier = Modifier
                            .animateItem(
                                fadeInSpec = tween(180),
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                                fadeOutSpec = tween(130),
                            )
                            .widthIn(min = 210.dp, max = 300.dp)
                            .graphicsLayer {
                                translationX = dragX.value
                            }
                            .then(
                                if (swipeAction != null) {
                                    Modifier.pointerInput(item.id, swipeAction) {
                                        detectHorizontalDragGestures(
                                            onDragEnd = {
                                                if (kotlin.math.abs(dragX.value) >= swipeThresholdPx) {
                                                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                                                    swipeAction()
                                                } else {
                                                    dragScope.launch {
                                                        dragX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                                    }
                                                }
                                            },
                                            onDragCancel = {
                                                dragScope.launch {
                                                    dragX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                                }
                                            },
                                            onHorizontalDrag = { _, delta ->
                                                dragScope.launch {
                                                    val next = (dragX.value + delta).coerceIn(-swipeThresholdPx * 1.4f, swipeThresholdPx * 1.4f)
                                                    dragX.snapTo(next)
                                                }
                                            },
                                        )
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .clip(CircleShape)
                            .clickable {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                item.onClick()
                            },
                        shape = CircleShape,
                        color = scheme.surfaceContainerHigh,
                        shadowElevation = 8.dp,
                        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (appIcon != null) Color.Transparent else item.badgeContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                val bmp = appIcon
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.badgeContent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = scheme.onSurface,
                                    maxLines = 1,
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                item(key = "header_pill") {
                    val toolCount = (if (prefs.quickPayEnabled) 1 else 0) +
                        (if (prefs.quickChatEnabled) 1 else 0) + 1
                    Surface(
                        shape = CircleShape,
                        color = scheme.surfaceContainerHighest.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.4f)),
                    ) {
                        Text(
                            text = stringResource(R.string.search_header_pill, toolCount, installedApps.size),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = scheme.surfaceContainerHigh,
                shadowElevation = 18.dp,
                border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(scheme.outlineVariant)
                            .align(Alignment.CenterHorizontally),
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint),
                                style = MaterialTheme.typography.titleMedium,
                                color = scheme.onSurfaceVariant.copy(alpha = 0.7f),
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = scheme.onSurface,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            cursorBrush = SolidColor(scheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(
                                onGo = { results.firstOrNull()?.onClick?.invoke() },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SearchDockChip(
                                label = stringResource(R.string.search_chip_pay),
                                onClick = { onOpenQuickPay(payAmount.orEmpty()) },
                            )
                            SearchDockChip(
                                label = stringResource(R.string.search_chip_chat),
                                onClick = { onOpenQuickChat(trimmed) },
                            )
                            SearchDockChip(
                                label = stringResource(R.string.search_chip_scan),
                                onClick = {
                                    onDismiss()
                                    context.startActivity(
                                        Intent(context, QrScannerActivity::class.java).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        },
                                    )
                                },
                            )
                        }
                        Button(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                results.firstOrNull()?.onClick?.invoke()
                            },
                            shapes = ButtonDefaults.shapes(),
                            enabled = results.isNotEmpty(),
                        ) {
                            Text(stringResource(R.string.search_run))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchDockChip(
    label: String,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onClick()
            },
        shape = RoundedCornerShape(12.dp),
        color = scheme.surfaceContainerHighest,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = scheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}
