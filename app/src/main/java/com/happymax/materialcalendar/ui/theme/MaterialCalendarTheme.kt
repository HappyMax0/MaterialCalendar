package com.happymax.materialcalendar.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.happymax.materialcalendar.data.model.ColorThemeMode
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.MaterialAccentPreset

@Composable
fun MaterialCalendarTheme(
    designStyle: DesignThemeStyle,
    colorMode: ColorThemeMode,
    useDynamicColor: Boolean,
    accentPreset: MaterialAccentPreset,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val darkTheme = when (colorMode) {
        ColorThemeMode.SYSTEM -> isSystemInDarkTheme()
        ColorThemeMode.LIGHT -> false
        ColorThemeMode.DARK -> true
    }

    val rawColorScheme = when (designStyle) {
        DesignThemeStyle.MATERIAL_YOU -> MaterialYouThemeSpec.colorScheme(
            context = context,
            darkTheme = darkTheme,
            useDynamicColor = useDynamicColor,
            preset = accentPreset,
        )
        DesignThemeStyle.SAMSUNG_ONE_UI -> OneUiThemeSpec.colorScheme(darkTheme = darkTheme)
    }

    val rawTokens = when (designStyle) {
        DesignThemeStyle.MATERIAL_YOU -> MaterialYouThemeSpec.designTokens(rawColorScheme, darkTheme)
        DesignThemeStyle.SAMSUNG_ONE_UI -> OneUiThemeSpec.designTokens(darkTheme)
    }

    val animatedColorScheme = animateColorScheme(rawColorScheme)
    val animatedTokens = animateDesignTokens(rawTokens)

    val typography = when (designStyle) {
        DesignThemeStyle.MATERIAL_YOU -> MaterialYouThemeSpec.typography
        DesignThemeStyle.SAMSUNG_ONE_UI -> OneUiThemeSpec.typography
    }

    val shapes = when (designStyle) {
        DesignThemeStyle.MATERIAL_YOU -> Shapes(
            extraSmall = RoundedCornerShape(6.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(28.dp),
        )
        DesignThemeStyle.SAMSUNG_ONE_UI -> Shapes(
            extraSmall = RoundedCornerShape(10.dp),
            small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(22.dp),
            large = RoundedCornerShape(26.dp),
            extraLarge = RoundedCornerShape(32.dp),
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalDesignTokens provides animatedTokens) {
        MaterialTheme(
            colorScheme = animatedColorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}

@Composable
private fun animColor(target: Color): Color {
    val value by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 260),
        label = "themeColor",
    )
    return value
}

@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme {
    return target.copy(
        primary = animColor(target.primary),
        onPrimary = animColor(target.onPrimary),
        primaryContainer = animColor(target.primaryContainer),
        onPrimaryContainer = animColor(target.onPrimaryContainer),
        secondary = animColor(target.secondary),
        onSecondary = animColor(target.onSecondary),
        secondaryContainer = animColor(target.secondaryContainer),
        onSecondaryContainer = animColor(target.onSecondaryContainer),
        tertiary = animColor(target.tertiary),
        onTertiary = animColor(target.onTertiary),
        tertiaryContainer = animColor(target.tertiaryContainer),
        onTertiaryContainer = animColor(target.onTertiaryContainer),
        background = animColor(target.background),
        onBackground = animColor(target.onBackground),
        surface = animColor(target.surface),
        onSurface = animColor(target.onSurface),
        surfaceVariant = animColor(target.surfaceVariant),
        onSurfaceVariant = animColor(target.onSurfaceVariant),
        surfaceContainerLowest = animColor(target.surfaceContainerLowest),
        surfaceContainerLow = animColor(target.surfaceContainerLow),
        surfaceContainer = animColor(target.surfaceContainer),
        surfaceContainerHigh = animColor(target.surfaceContainerHigh),
        surfaceContainerHighest = animColor(target.surfaceContainerHighest),
    )
}

@Composable
private fun animateDesignTokens(target: DesignTokens): DesignTokens {
    return target.copy(
        pageBackground = animColor(target.pageBackground),
        cardContainer = animColor(target.cardContainer),
        cardContainerElevated = animColor(target.cardContainerElevated),
        floatingBarContainer = animColor(target.floatingBarContainer),
        floatingBarBorder = animColor(target.floatingBarBorder),
        dividerColor = animColor(target.dividerColor),
        todayContainer = animColor(target.todayContainer),
        selectedDayContainer = animColor(target.selectedDayContainer),
        selectedDayBorder = animColor(target.selectedDayBorder),
    )
}
