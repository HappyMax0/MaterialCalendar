package com.happymax.materialcalendar.wear.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.MaterialAccentPreset

@Immutable
data class WearDesignTokens(
    val style: DesignThemeStyle,
    val cardCornerRadius: Dp,
    val cardContainer: Color,
    val cardContainerHigh: Color,
    val holidayGreen: Color,
    val holidayGreenContainer: Color,
    val workdayRed: Color,
    val workdayRedContainer: Color,
    val weekendText: Color,
    val weekendContainer: Color,
    val lunarAccent: Color,
    val todayFill: Color,
    val onTodayFill: Color,
    val selectedOutline: Color,
    val selectedFill: Color,
) {
    val isOneUi: Boolean get() = style == DesignThemeStyle.SAMSUNG_ONE_UI
}

val LocalWearDesignTokens = staticCompositionLocalOf<WearDesignTokens> {
    error("LocalWearDesignTokens not provided")
}

@Composable
fun WearMaterialCalendarTheme(
    designStyle: DesignThemeStyle,
    accentPreset: MaterialAccentPreset,
    content: @Composable () -> Unit,
) {
    val rawScheme = when (designStyle) {
        DesignThemeStyle.SAMSUNG_ONE_UI -> oneUiWatchColorScheme()
        DesignThemeStyle.MATERIAL_YOU -> materialYouWatchColorScheme(accentPreset)
    }

    val rawTokens = when (designStyle) {
        DesignThemeStyle.SAMSUNG_ONE_UI -> WearDesignTokens(
            style = DesignThemeStyle.SAMSUNG_ONE_UI,
            cardCornerRadius = 22.dp,
            cardContainer = Color(0xFF1A1A1E),
            cardContainerHigh = Color(0xFF26262C),
            holidayGreen = Color(0xFF34D37B),
            holidayGreenContainer = Color(0xFF0E301D),
            workdayRed = Color(0xFFFF666B),
            workdayRedContainer = Color(0xFF3D1618),
            weekendText = Color(0xFFFF6B70),
            weekendContainer = Color(0x28FF5E62),
            lunarAccent = Color(0xFF5FA3FF),
            todayFill = Color(0xFF3E91FF),
            onTodayFill = Color.White,
            selectedOutline = Color(0xFF3E91FF),
            selectedFill = Color(0xFF152C4D),
        )

        DesignThemeStyle.MATERIAL_YOU -> WearDesignTokens(
            style = DesignThemeStyle.MATERIAL_YOU,
            cardCornerRadius = 18.dp,
            cardContainer = rawScheme.surfaceContainerLow,
            cardContainerHigh = rawScheme.surfaceContainerHigh,
            holidayGreen = Color(0xFF7BDC95),
            holidayGreenContainer = Color(0xFF133621),
            workdayRed = Color(0xFFFFB4AB),
            workdayRedContainer = Color(0xFF4D1A18),
            weekendText = Color(0xFFFF7A80),
            weekendContainer = Color(0x26FF6B70),
            lunarAccent = rawScheme.primary,
            todayFill = rawScheme.primary,
            onTodayFill = rawScheme.onPrimary,
            selectedOutline = rawScheme.primary,
            selectedFill = rawScheme.primaryContainer,
        )
    }

    val animScheme = rawScheme.copy(
        primary = animColor(rawScheme.primary),
        primaryDim = animColor(rawScheme.primaryDim),
        primaryContainer = animColor(rawScheme.primaryContainer),
        onPrimary = animColor(rawScheme.onPrimary),
        onPrimaryContainer = animColor(rawScheme.onPrimaryContainer),
        secondary = animColor(rawScheme.secondary),
        secondaryContainer = animColor(rawScheme.secondaryContainer),
        tertiary = animColor(rawScheme.tertiary),
        surfaceContainerLow = animColor(rawScheme.surfaceContainerLow),
        surfaceContainer = animColor(rawScheme.surfaceContainer),
        surfaceContainerHigh = animColor(rawScheme.surfaceContainerHigh),
    )

    val animTokens = rawTokens.copy(
        cardContainer = animColor(rawTokens.cardContainer),
        cardContainerHigh = animColor(rawTokens.cardContainerHigh),
        todayFill = animColor(rawTokens.todayFill),
        selectedFill = animColor(rawTokens.selectedFill),
        selectedOutline = animColor(rawTokens.selectedOutline),
    )

    CompositionLocalProvider(LocalWearDesignTokens provides animTokens) {
        MaterialTheme(
            colorScheme = animScheme,
            content = content,
        )
    }
}

@Composable
private fun animColor(target: Color): Color {
    val c by animateColorAsState(targetValue = target, animationSpec = tween(220), label = "wearColor")
    return c
}

/**
 * Samsung One UI Watch (Galaxy Watch AMOLED Pure Black + Samsung Blue #3E91FF + Coral Red #FF5E62)
 */
private fun oneUiWatchColorScheme(): ColorScheme = ColorScheme(
    primary = Color(0xFF3E91FF),
    primaryDim = Color(0xFF2B7CEB),
    primaryContainer = Color(0xFF102A4C),
    onPrimary = Color.White,
    onPrimaryContainer = Color(0xFFD6E7FF),
    secondary = Color(0xFF67A8FF),
    secondaryDim = Color(0xFF478CE6),
    secondaryContainer = Color(0xFF172B47),
    onSecondary = Color(0xFF001C3F),
    onSecondaryContainer = Color(0xFFD8E9FF),
    tertiary = Color(0xFFFF5E62),
    tertiaryDim = Color(0xFFE0484C),
    tertiaryContainer = Color(0xFF421618),
    onTertiary = Color.White,
    onTertiaryContainer = Color(0xFFFFD8D9),
    surfaceContainerLow = Color(0xFF17171A),
    surfaceContainer = Color(0xFF1E1E22),
    surfaceContainerHigh = Color(0xFF28282E),
    onSurface = Color(0xFFFAFAFC),
    onSurfaceVariant = Color(0xFFA0A0A8),
    outline = Color(0xFF56565E),
    outlineVariant = Color(0xFF2E2E34),
    background = Color.Black,
    onBackground = Color(0xFFFAFAFC),
)

/**
 * Material You Expressive Watch (Wear OS Material 3 OLED tonal palettes)
 */
private fun materialYouWatchColorScheme(preset: MaterialAccentPreset): ColorScheme = when (preset) {
    MaterialAccentPreset.OCEAN_BLUE -> ColorScheme(
        primary = Color(0xFFAFC6FF),
        primaryDim = Color(0xFF8AA9F5),
        primaryContainer = Color(0xFF1C3A70),
        onPrimary = Color(0xFF002D6F),
        onPrimaryContainer = Color(0xFFDCE6FF),
        secondary = Color(0xFFBEC6DC),
        secondaryDim = Color(0xFFA0AAC2),
        secondaryContainer = Color(0xFF333D52),
        onSecondary = Color(0xFF263042),
        onSecondaryContainer = Color(0xFFDAE2F9),
        tertiary = Color(0xFFFFB2BE),
        tertiaryDim = Color(0xFFE0919E),
        tertiaryContainer = Color(0xFF6B1E32),
        onTertiary = Color(0xFF5E0A22),
        onTertiaryContainer = Color(0xFFFFD9DE),
        surfaceContainerLow = Color(0xFF161922),
        surfaceContainer = Color(0xFF1E222E),
        surfaceContainerHigh = Color(0xFF282D3B),
        onSurface = Color(0xFFE5E7F0),
        onSurfaceVariant = Color(0xFFB5BAC7),
        outline = Color(0xFF696F7D),
        outlineVariant = Color(0xFF3B404D),
        background = Color.Black,
        onBackground = Color(0xFFE5E7F0),
    )

    MaterialAccentPreset.SAGE_TEAL -> ColorScheme(
        primary = Color(0xFF87D6C6),
        primaryDim = Color(0xFF66B9A8),
        primaryContainer = Color(0xFF0B4A41),
        onPrimary = Color(0xFF003730),
        onPrimaryContainer = Color(0xFFB2F5E7),
        secondary = Color(0xFFB1CCC5),
        secondaryDim = Color(0xFF93B0A8),
        secondaryContainer = Color(0xFF2C4540),
        onSecondary = Color(0xFF1A342F),
        onSecondaryContainer = Color(0xFFCCE8E1),
        tertiary = Color(0xFFFFB5A1),
        tertiaryDim = Color(0xFFE09580),
        tertiaryContainer = Color(0xFF6E2514),
        onTertiary = Color(0xFF591404),
        onTertiaryContainer = Color(0xFFFFDBD2),
        surfaceContainerLow = Color(0xFF131B19),
        surfaceContainer = Color(0xFF1A2422),
        surfaceContainerHigh = Color(0xFF23302D),
        onSurface = Color(0xFFE0EAE7),
        onSurfaceVariant = Color(0xFFAEC0BB),
        outline = Color(0xFF62736E),
        outlineVariant = Color(0xFF34423E),
        background = Color.Black,
        onBackground = Color(0xFFE0EAE7),
    )

    MaterialAccentPreset.TERRACOTTA -> ColorScheme(
        primary = Color(0xFFFFB4A3),
        primaryDim = Color(0xFFE59380),
        primaryContainer = Color(0xFF6B200F),
        onPrimary = Color(0xFF5A1102),
        onPrimaryContainer = Color(0xFFFFDAD2),
        secondary = Color(0xFFE7BDB2),
        secondaryDim = Color(0xFFC89F94),
        secondaryContainer = Color(0xFF4F342D),
        onSecondary = Color(0xFF402620),
        onSecondaryContainer = Color(0xFFFFDAD0),
        tertiary = Color(0xFFD8C58D),
        tertiaryDim = Color(0xFFBBA870),
        tertiaryContainer = Color(0xFF4A3F18),
        onTertiary = Color(0xFF382D05),
        onTertiaryContainer = Color(0xFFF5E1A7),
        surfaceContainerLow = Color(0xFF1E1614),
        surfaceContainer = Color(0xFF281E1C),
        surfaceContainerHigh = Color(0xFF342825),
        onSurface = Color(0xFFF2E2DD),
        onSurfaceVariant = Color(0xFFCBB6B0),
        outline = Color(0xFF7D6B66),
        outlineVariant = Color(0xFF473A36),
        background = Color.Black,
        onBackground = Color(0xFFF2E2DD),
    )

    MaterialAccentPreset.IRIS_VIOLET -> ColorScheme(
        primary = Color(0xFFD0BCFF),
        primaryDim = Color(0xFFB29AE8),
        primaryContainer = Color(0xFF442F7E),
        onPrimary = Color(0xFF341E70),
        onPrimaryContainer = Color(0xFFE9DDFF),
        secondary = Color(0xFFCCC2DC),
        secondaryDim = Color(0xFFAEA4BF),
        secondaryContainer = Color(0xFF413B4F),
        onSecondary = Color(0xFF322C40),
        onSecondaryContainer = Color(0xFFE8DEF8),
        tertiary = Color(0xFFFFB0C9),
        tertiaryDim = Color(0xFFE091AA),
        tertiaryContainer = Color(0xFF6B203E),
        onTertiary = Color(0xFF5C0D2F),
        onTertiaryContainer = Color(0xFFFFD9E3),
        surfaceContainerLow = Color(0xFF191620),
        surfaceContainer = Color(0xFF221F2B),
        surfaceContainerHigh = Color(0xFF2C2838),
        onSurface = Color(0xFFE8E2F0),
        onSurfaceVariant = Color(0xFFBEB7C9),
        outline = Color(0xFF726B7D),
        outlineVariant = Color(0xFF3F3A49),
        background = Color.Black,
        onBackground = Color(0xFFE8E2F0),
    )
}
