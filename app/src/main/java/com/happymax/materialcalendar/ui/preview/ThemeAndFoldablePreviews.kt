package com.happymax.materialcalendar.ui.preview

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.AppDestination
import com.happymax.materialcalendar.data.model.ColorThemeMode
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.MaterialAccentPreset
import com.happymax.materialcalendar.ui.adaptive.AdaptiveNavigationShell
import com.happymax.materialcalendar.ui.adaptive.DevicePosture
import com.happymax.materialcalendar.ui.adaptive.FoldableWindowInfo
import com.happymax.materialcalendar.ui.adaptive.LocalFoldableWindowInfo
import com.happymax.materialcalendar.ui.adaptive.WindowWidthClass
import com.happymax.materialcalendar.ui.components.ChineseAlmanacPanel
import com.happymax.materialcalendar.ui.theme.MaterialCalendarTheme
import java.time.LocalDate

@Preview(name = "Phone · Material You Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
fun PreviewMaterialYouLightPhone() {
    PreviewAlmanacShell(
        style = DesignThemeStyle.MATERIAL_YOU,
        colorMode = ColorThemeMode.LIGHT,
        foldable = FoldableWindowInfo(412.dp, 915.dp, WindowWidthClass.COMPACT, DevicePosture.Normal),
    )
}

@Preview(name = "Phone · Samsung One UI 8.5 Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
fun PreviewOneUiLightPhone() {
    PreviewAlmanacShell(
        style = DesignThemeStyle.SAMSUNG_ONE_UI,
        colorMode = ColorThemeMode.LIGHT,
        foldable = FoldableWindowInfo(412.dp, 915.dp, WindowWidthClass.COMPACT, DevicePosture.Normal),
    )
}

@Preview(name = "Phone · Samsung One UI 8.5 AMOLED Dark", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
fun PreviewOneUiDarkPhone() {
    PreviewAlmanacShell(
        style = DesignThemeStyle.SAMSUNG_ONE_UI,
        colorMode = ColorThemeMode.DARK,
        foldable = FoldableWindowInfo(412.dp, 915.dp, WindowWidthClass.COMPACT, DevicePosture.Normal),
    )
}

@Preview(name = "Foldable Unfolded · Material You", widthDp = 850, heightDp = 880, showBackground = true)
@Composable
fun PreviewFoldableUnfoldedMaterialYou() {
    PreviewAlmanacShell(
        style = DesignThemeStyle.MATERIAL_YOU,
        colorMode = ColorThemeMode.LIGHT,
        foldable = FoldableWindowInfo(850.dp, 880.dp, WindowWidthClass.EXPANDED, DevicePosture.Normal),
    )
}

@Preview(name = "Foldable Book Mode · Samsung One UI", widthDp = 850, heightDp = 880, showBackground = true)
@Composable
fun PreviewFoldableBookOneUi() {
    PreviewAlmanacShell(
        style = DesignThemeStyle.SAMSUNG_ONE_UI,
        colorMode = ColorThemeMode.DARK,
        foldable = FoldableWindowInfo(
            widthDp = 850.dp,
            heightDp = 880.dp,
            widthClass = WindowWidthClass.EXPANDED,
            posture = DevicePosture.BookPosture(hingeWidthDp = 24.dp, leftFraction = 0.5f, isSeparating = true),
        ),
    )
}

@Composable
private fun PreviewAlmanacShell(
    style: DesignThemeStyle,
    colorMode: ColorThemeMode,
    foldable: FoldableWindowInfo,
) {
    val sampleAlmanac = LunarAlmanacEngine.getAlmanacInfo(LocalDate.of(2026, 2, 17))
    MaterialCalendarTheme(
        designStyle = style,
        colorMode = colorMode,
        useDynamicColor = false,
        accentPreset = MaterialAccentPreset.OCEAN_BLUE,
    ) {
        CompositionLocalProvider(LocalFoldableWindowInfo provides foldable) {
            AdaptiveNavigationShell(
                currentDestination = AppDestination.CALENDAR,
                onSelectDestination = {},
                onQuickToggleThemeStyle = {},
            ) {
                ChineseAlmanacPanel(
                    almanac = sampleAlmanac,
                    region = HolidayRegion.CHINA,
                    onOpenFullAlmanac = {},
                )
            }
        }
    }
}
