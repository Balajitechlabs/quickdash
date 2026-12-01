package com.balajitechlabs.quickdash.ui.components.kit

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.balajitechlabs.quickdash.R

/**
 * Reusable "Open QuickDash By" selector for Onboarding:
 * - Single-choice primary mode: Quick Search OR Floating Pills
 * - Separate independent shortcut pills: Quick Tile & Text Menu
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickDashTriggerChipGroup(
    selectedTriggers: Set<String>,
    onToggleTrigger: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val extraOptions = listOf(
        Triple("Tile", stringResource(R.string.onboarding_trigger_tile), Icons.Rounded.GridView),
        Triple("Native", stringResource(R.string.onboarding_trigger_native), Icons.Rounded.TextFields),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        QuickDashPrimaryModeSelector(
            selectedTriggers = selectedTriggers,
            onSelectMode = onToggleTrigger,
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            extraOptions.forEach { (key, label, icon) ->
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
