package com.happymax.materialcalendar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.ui.adaptive.LocalFoldableWindowInfo
import com.happymax.materialcalendar.ui.theme.LocalDesignTokens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Adaptive Page Header:
 * - Samsung One UI: Extended Viewing Area (generous centered display title + subtitle at top,
 *   followed by thumb-reachable action row) when vertical space allows, collapsing cleanly when scrolled or compact.
 * - Material You: Expressive M3 headline header with crisp start-aligned typography & trailing actions.
 */
@Composable
fun AdaptivePageHeader(
    title: String,
    subtitle: String? = null,
    isCollapsed: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    val foldable = LocalFoldableWindowInfo.current
    val showExpandedOneUi = tokens.useOneUiViewingHeader && !isCollapsed && !foldable.isTabletop && foldable.heightDp >= 640.dp

    if (showExpandedOneUi) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenHorizontalPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 14.dp, start = 8.dp, end = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(
                    horizontal = tokens.screenHorizontalPadding + 4.dp,
                    vertical = if (tokens.isOneUi) 10.dp else 12.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = if (tokens.isOneUi) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.headlineSmall
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                content = actions,
            )
        }
    }
}

/**
 * Primary container card:
 * - Material You: Tonal surfaceContainerLow card with 20.dp rounded corners
 * - Samsung One UI: 26.dp Focus Block card (#FFFFFF light / #17171A dark)
 */
@Composable
fun AdaptiveSurfaceCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    contentPadding: Dp? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalDesignTokens.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    val bgColor = if (elevated) tokens.cardContainerElevated else tokens.cardContainer
    val pad = contentPadding ?: tokens.cardContentPadding

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick)
                else Modifier
            ),
        shape = shape,
        color = bgColor,
        shadowElevation = tokens.cardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad),
            content = content,
        )
    }
}

/**
 * Section Header label styled per design system:
 * - Material You: Primary-tinted labelLarge with breathing room
 * - Samsung One UI: Subtle muted semibold caption indented cleanly above a Focus Block
 */
@Composable
fun AdaptiveSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    Text(
        text = text,
        style = if (tokens.isOneUi) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
        color = if (tokens.isOneUi) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(
            start = if (tokens.isOneUi) 18.dp else 8.dp,
            top = 18.dp,
            bottom = 8.dp,
        ),
    )
}

/**
 * Grouped settings / detail items block:
 * - Samsung One UI: Single unified 26.dp Focus Block with inset hairline dividers between items
 * - Material You (M3 Expressive): Segmented tonal item group with outer 22.dp corners and 4.dp inner corners + 2.dp gap
 */
@Composable
fun AdaptiveGroupedSection(
    items: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    if (items.isEmpty()) return

    if (tokens.isOneUi) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(tokens.groupedOuterCornerRadius),
            color = tokens.cardContainer,
            shadowElevation = tokens.cardElevation,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                items.forEachIndexed { index, itemContent ->
                    itemContent()
                    if (index < items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            thickness = 0.6.dp,
                            color = tokens.dividerColor,
                        )
                    }
                }
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            items.forEachIndexed { index, itemContent ->
                val topRadius = if (index == 0) tokens.groupedOuterCornerRadius else tokens.groupedInnerCornerRadius
                val bottomRadius = if (index == items.lastIndex) tokens.groupedOuterCornerRadius else tokens.groupedInnerCornerRadius
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(
                        topStart = topRadius,
                        topEnd = topRadius,
                        bottomStart = bottomRadius,
                        bottomEnd = bottomRadius,
                    ),
                    color = tokens.cardContainer,
                ) {
                    itemContent()
                }
            }
        }
    }
}

/**
 * Segmented option switcher:
 * - Material You: Tonal M3 pill segmented bar with secondaryContainer active indicator
 * - Samsung One UI: Capsule sliding-pill container with crisp elevated white/dark active thumb
 */
@Composable
fun <T> AdaptiveSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    val outerShape = RoundedCornerShape(if (tokens.isOneUi) 24.dp else 18.dp)
    val trackBg = if (tokens.isOneUi) {
        if (tokens.isDark) Color(0xFF1F1F24) else Color(0xFFE6E6EC)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    Surface(
        modifier = modifier,
        shape = outerShape,
        color = trackBg,
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                val bg by animateColorAsState(
                    targetValue = when {
                        !isSelected -> Color.Transparent
                        tokens.isOneUi -> tokens.cardContainer
                        else -> MaterialTheme.colorScheme.primary
                    },
                    label = "segBg",
                )
                val fg by animateColorAsState(
                    targetValue = when {
                        !isSelected -> MaterialTheme.colorScheme.onSurfaceVariant
                        tokens.isOneUi -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onPrimary
                    },
                    label = "segFg",
                )

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(if (tokens.isOneUi) 20.dp else 14.dp))
                        .clickable { onSelect(value) },
                    shape = RoundedCornerShape(if (tokens.isOneUi) 20.dp else 14.dp),
                    color = bg,
                    shadowElevation = if (isSelected && tokens.isOneUi && !tokens.isDark) 1.dp else 0.dp,
                ) {
                    Text(
                        text = label,
                        color = fg,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun AdaptiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    if (tokens.isOneUi) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = if (tokens.isDark) Color(0xFF45454C) else Color(0xFFC5C5CD),
                uncheckedBorderColor = Color.Transparent,
                checkedBorderColor = Color.Transparent,
            ),
        )
    } else {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedBorderColor = MaterialTheme.colorScheme.primary,
                checkedIconColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                uncheckedIconColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ),
            thumbContent = {
                Icon(
                    imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    modifier = Modifier.size(if (checked) 16.dp else 12.dp),
                )
            },
        )
    }
}

@Composable
fun RocYearBadge(
    rocYearText: String,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (tokens.isOneUi) 14.dp else 10.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    ) {
        Text(
            text = rocYearText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SmallStatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    Surface(
        modifier = modifier,
        shape = if (tokens.isOneUi) RoundedCornerShape(50) else RoundedCornerShape(8.dp),
        color = containerColor,
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveDatePickerModal(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) {
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        onDateSelected(picked)
                    }
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    ) {
        DatePicker(state = state)
    }
}

@Composable
fun ActionIconPill(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    horizontalPadding: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val tokens = LocalDesignTokens.current
    val bg = when {
        highlighted -> MaterialTheme.colorScheme.primaryContainer
        tokens.isOneUi -> tokens.cardContainerElevated
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val shape = if (tokens.isOneUi) CircleShape else RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier
            .height(38.dp)
            .widthIn(min = 38.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = bg,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = horizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}
