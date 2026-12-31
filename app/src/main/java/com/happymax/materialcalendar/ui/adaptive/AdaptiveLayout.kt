package com.happymax.materialcalendar.ui.adaptive

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.model.AppDestination
import com.happymax.materialcalendar.ui.theme.LocalDesignTokens

data class NavItemSpec(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

val AppNavItems = listOf(
    NavItemSpec(AppDestination.CALENDAR, R.string.nav_calendar, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavItemSpec(AppDestination.ALMANAC, R.string.nav_almanac, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavItemSpec(AppDestination.HOLIDAYS, R.string.nav_holidays, Icons.Filled.Celebration, Icons.Outlined.Celebration),
    NavItemSpec(AppDestination.TOOLBOX, R.string.nav_toolbox, Icons.Filled.Build, Icons.Outlined.Build),
    NavItemSpec(AppDestination.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings),
)

/**
 * Adaptive navigation shell supporting:
 * - Material You: Material 3 NavigationBar (compact) / NavigationRail (unfolded / book / tablet)
 * - Samsung One UI 8.5: Floating Frosted Capsule Pill Bar (compact) / Floating Rounded Side Rail (unfolded / book)
 */
@Composable
fun AdaptiveNavigationShell(
    currentDestination: AppDestination,
    onSelectDestination: (AppDestination) -> Unit,
    onQuickToggleThemeStyle: () -> Unit,
    content: @Composable (contentBottomPadding: PaddingValues) -> Unit,
) {
    val tokens = LocalDesignTokens.current
    val foldable = LocalFoldableWindowInfo.current

    if (foldable.useNavigationRail) {
        // Large screen / Unfolded Foldable / Book Mode
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(tokens.pageBackground)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            if (tokens.isOneUi) {
                OneUiSideRail(
                    currentDestination = currentDestination,
                    onSelectDestination = onSelectDestination,
                    onQuickToggleThemeStyle = onQuickToggleThemeStyle,
                )
            } else {
                MaterialYouSideRail(
                    currentDestination = currentDestination,
                    onSelectDestination = onSelectDestination,
                    onQuickToggleThemeStyle = onQuickToggleThemeStyle,
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                content(PaddingValues(bottom = 16.dp))
            }
        }
    } else if (tokens.useFloatingPillNav) {
        // Samsung One UI 8.5 Floating Pill Navigation Bar (Compact / Cover Screen / Tabletop)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(tokens.pageBackground)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                content(PaddingValues(bottom = 96.dp))
            }

            OneUiFloatingPillNavBar(
                currentDestination = currentDestination,
                onSelectDestination = onSelectDestination,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    } else {
        // Material You (M3) Bottom Navigation Bar
        Scaffold(
            containerColor = tokens.pageBackground,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 0.dp,
                ) {
                    AppNavItems.forEach { item ->
                        val selected = item.destination == currentDestination
                        val label = stringResource(item.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onSelectDestination(item.destination) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = label,
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                content(PaddingValues(bottom = innerPadding.calculateBottomPadding()))
            }
        }
    }
}

@Composable
private fun OneUiFloatingPillNavBar(
    currentDestination: AppDestination,
    onSelectDestination: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalDesignTokens.current
    val shape = RoundedCornerShape(tokens.pillCornerRadius)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (tokens.isDark) 10.dp else 14.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.22f),
                spotColor = Color.Black.copy(alpha = 0.18f),
            ),
        shape = shape,
        color = tokens.floatingBarContainer,
        border = BorderStroke(1.dp, tokens.floatingBarBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppNavItems.forEach { item ->
                val selected = item.destination == currentDestination
                val label = stringResource(item.labelRes)
                val pillBg by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = if (tokens.isDark) 0.24f else 0.13f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "oneUiPillBg",
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "oneUiPillFg",
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(pillBg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelectDestination(item.destination) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = label,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        color = contentColor,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun MaterialYouSideRail(
    currentDestination: AppDestination,
    onSelectDestination: (AppDestination) -> Unit,
    onQuickToggleThemeStyle: () -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        header = {
            Spacer(modifier = Modifier.height(8.dp))
            IconButton(onClick = onQuickToggleThemeStyle) {
                Icon(
                    imageVector = Icons.Outlined.Palette,
                    contentDescription = stringResource(R.string.settings_design_style),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
    ) {
        Spacer(modifier = Modifier.weight(1f))
        AppNavItems.forEach { item ->
            val selected = item.destination == currentDestination
            val label = stringResource(item.labelRes)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectDestination(item.destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = label,
                    )
                },
                label = {
                    Text(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun OneUiSideRail(
    currentDestination: AppDestination,
    onSelectDestination: (AppDestination) -> Unit,
    onQuickToggleThemeStyle: () -> Unit,
) {
    val tokens = LocalDesignTokens.current
    Surface(
        modifier = Modifier
            .padding(start = 10.dp, top = 12.dp, bottom = 12.dp, end = 6.dp)
            .width(78.dp)
            .fillMaxHeight(),
        shape = RoundedCornerShape(28.dp),
        color = tokens.cardContainer,
        border = BorderStroke(1.dp, tokens.floatingBarBorder),
        shadowElevation = if (tokens.isDark) 0.dp else 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    .clickable(onClick = onQuickToggleThemeStyle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Palette,
                    contentDescription = stringResource(R.string.settings_design_style),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            AppNavItems.forEach { item ->
                val selected = item.destination == currentDestination
                val label = stringResource(item.labelRes)
                val bg by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = if (tokens.isDark) 0.24f else 0.14f)
                    } else {
                        Color.Transparent
                    },
                    label = "oneUiRailBg",
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "oneUiRailFg",
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(bg)
                        .clickable { onSelectDestination(item.destination) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = label,
                        tint = fg,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = label,
                        color = fg,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/**
 * Hinge-aware adaptive two-pane container for foldables:
 * - BookPosture / Unfolded Large Screen: side-by-side panes avoiding vertical hinge
 * - TabletopPosture (Flex Mode): top viewing pane + bottom interaction pane avoiding horizontal hinge
 * - Compact: single-pane fallback
 */
@Composable
fun FoldableTwoPaneLayout(
    modifier: Modifier = Modifier,
    primaryPane: @Composable (Modifier) -> Unit,
    secondaryPane: @Composable (Modifier) -> Unit,
    compactContent: @Composable (Modifier) -> Unit,
) {
    val foldable = LocalFoldableWindowInfo.current

    when {
        foldable.isTabletop -> {
            val topWeight = foldable.topPaneWeight
            val bottomWeight = (1f - topWeight).coerceAtLeast(0.35f)
            Column(modifier = modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(topWeight)
                ) {
                    primaryPane(Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.height(foldable.hingeVerticalGap))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(bottomWeight)
                ) {
                    secondaryPane(Modifier.fillMaxSize())
                }
            }
        }

        foldable.useTwoPaneSideBySide -> {
            val leftWeight = foldable.leftPaneWeight
            val rightWeight = (1f - leftWeight).coerceAtLeast(0.35f)
            Row(modifier = modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(leftWeight)
                ) {
                    primaryPane(Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.width(foldable.hingeHorizontalGap))
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(rightWeight)
                ) {
                    secondaryPane(Modifier.fillMaxSize())
                }
            }
        }

        else -> {
            compactContent(modifier.fillMaxSize())
        }
    }
}
