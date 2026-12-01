package com.balajitechlabs.quickdash.ui.components.kit

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.balajitechlabs.quickdash.R
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Context-aware QuickDash top-center floating capsule dock:
 * - Top-level pages (Home / Settings): fixed-size 2-tab dock with live swipe-synced sliding pill
 * - Deep pages (e.g. Appearance): smoothly morphs into a compact Back + Title pill
 */
@Composable
fun QuickDashTopTabBar(
    pageOffset: Float,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    isDeepPage: Boolean = false,
    deepTitle: String = "",
    onBack: () -> Unit = {},
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val clamped = pageOffset.coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 8.dp)
            .width(196.dp)
            .height(46.dp)
            .clip(CircleShape)
            .then(
                if (hazeState != null) {
                    Modifier.hazeBlur(
                        input = HazeInput.Backdrop(hazeState),
                        style = HazeMaterials.ultraThin(),
                    )
                } else {
                    Modifier
                },
            ),
        shape = CircleShape,
        color = scheme.surfaceContainerHigh.copy(alpha = if (hazeState != null) 0.72f else 0.95f),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        AnimatedContent(
            targetState = isDeepPage,
            transitionSpec = {
                (fadeIn(tween(200)) + slideInVertically { if (targetState) it / 3 else -it / 3 })
                    .togetherWith(fadeOut(tween(150)) + slideOutVertically { if (targetState) -it / 3 else it / 3 })
            },
            label = "topBarMode",
        ) { deep ->
            if (deep) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onBack()
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(scheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = scheme.onPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = deepTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                        maxLines = 1,
                    )
                }
            } else {
                val travelPx = with(LocalDensity.current) { 92.dp.toPx() }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Surface(
                        modifier = Modifier
                            .offset { IntOffset((clamped * travelPx).roundToInt(), 0) }
                            .width(92.dp)
                            .height(34.dp),
                        shape = CircleShape,
                        color = scheme.primary,
                    ) {}

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val items = listOf("Home", "Settings")
                        items.forEachIndexed { page, label ->
                            val focus = (1f - abs(clamped - page)).coerceIn(0f, 1f)
                            val tint = lerp(
                                scheme.onSurfaceVariant.copy(alpha = 0.72f),
                                scheme.onPrimary,
                                focus,
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Tab,
                                    ) {
                                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                        onSelectPage(page)
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                if (page == 0) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_launcher_monochrome),
                                        contentDescription = "Home",
                                        tint = tint,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Settings",
                                        tint = tint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tint,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
