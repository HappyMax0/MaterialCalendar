package com.happymax.materialcalendar.wear.tiles

import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.material3.ColorScheme
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.types.LayoutColor
import androidx.wear.protolayout.types.argb
import androidx.wear.tiles.TileService
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.HolidayGroup
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.MaterialAccentPreset
import com.happymax.materialcalendar.data.model.SolarTermItem
import com.happymax.materialcalendar.wear.R
import com.happymax.materialcalendar.wear.WearMainActivity
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class TileSemanticPalette(
    val colorScheme: ColorScheme,
    val allowDynamicTheme: Boolean,
    val heroCardBg: LayoutColor,
    val secondaryCardBg: LayoutColor,
    val yiCardBg: LayoutColor,
    val jiCardBg: LayoutColor,
    val holidayAccent: LayoutColor,
    val workdayAccent: LayoutColor,
    val lunarAccent: LayoutColor,
)

data class UpcomingHolidaySnapshot(
    val group: HolidayGroup,
    val daysUntil: Long,
)

object WearTileThemeSupport {

    fun paletteFor(
        style: DesignThemeStyle,
        accentPreset: MaterialAccentPreset,
    ): TileSemanticPalette {
        return when (style) {
            DesignThemeStyle.SAMSUNG_ONE_UI -> {
                val scheme = ColorScheme(
                    primary = 0xFF3E91FF.toInt().argb,
                    primaryDim = 0xFF2B7CEB.toInt().argb,
                    primaryContainer = 0xFF102A4C.toInt().argb,
                    onPrimary = 0xFFFFFFFF.toInt().argb,
                    onPrimaryContainer = 0xFFD6E7FF.toInt().argb,
                    secondary = 0xFF67A8FF.toInt().argb,
                    secondaryDim = 0xFF478CE6.toInt().argb,
                    secondaryContainer = 0xFF172B47.toInt().argb,
                    onSecondary = 0xFF001C3F.toInt().argb,
                    onSecondaryContainer = 0xFFD8E9FF.toInt().argb,
                    tertiary = 0xFFFF5E62.toInt().argb,
                    tertiaryDim = 0xFFE0484C.toInt().argb,
                    tertiaryContainer = 0xFF421618.toInt().argb,
                    onTertiary = 0xFFFFFFFF.toInt().argb,
                    onTertiaryContainer = 0xFFFFD8D9.toInt().argb,
                    surfaceContainerLow = 0xFF17171A.toInt().argb,
                    surfaceContainer = 0xFF1D1D22.toInt().argb,
                    surfaceContainerHigh = 0xFF28282E.toInt().argb,
                    onSurface = 0xFFFAFAFC.toInt().argb,
                    onSurfaceVariant = 0xFFA0A0A8.toInt().argb,
                    outline = 0xFF56565E.toInt().argb,
                    outlineVariant = 0xFF2E2E34.toInt().argb,
                    background = 0xFF000000.toInt().argb,
                    onBackground = 0xFFFAFAFC.toInt().argb,
                )
                TileSemanticPalette(
                    colorScheme = scheme,
                    allowDynamicTheme = false,
                    heroCardBg = 0xFF1A1A1F.toInt().argb,
                    secondaryCardBg = 0xFF222228.toInt().argb,
                    yiCardBg = 0xFF0E301D.toInt().argb,
                    jiCardBg = 0xFF3D1618.toInt().argb,
                    holidayAccent = 0xFF34D37B.toInt().argb,
                    workdayAccent = 0xFFFF666B.toInt().argb,
                    lunarAccent = 0xFFFF5E62.toInt().argb,
                )
            }

            DesignThemeStyle.MATERIAL_YOU -> {
                val (primary, primaryContainer, onPrimary, onPrimaryContainer, surface, surfaceHigh) = when (accentPreset) {
                    MaterialAccentPreset.SAGE_TEAL -> HexTuple(
                        0xFF87D6C6.toInt(), 0xFF0B4A41.toInt(), 0xFF003730.toInt(), 0xFFB2F5E7.toInt(),
                        0xFF16201E.toInt(), 0xFF21302D.toInt(),
                    )
                    MaterialAccentPreset.TERRACOTTA -> HexTuple(
                        0xFFFFB4A3.toInt(), 0xFF6B200F.toInt(), 0xFF5A1102.toInt(), 0xFFFFDAD2.toInt(),
                        0xFF241B19.toInt(), 0xFF332623.toInt(),
                    )
                    MaterialAccentPreset.IRIS_VIOLET -> HexTuple(
                        0xFFD0BCFF.toInt(), 0xFF442F7E.toInt(), 0xFF341E70.toInt(), 0xFFE9DDFF.toInt(),
                        0xFF1F1C27.toInt(), 0xFF2B2736.toInt(),
                    )
                    MaterialAccentPreset.OCEAN_BLUE -> HexTuple(
                        0xFFAFC6FF.toInt(), 0xFF1C3A70.toInt(), 0xFF002D6F.toInt(), 0xFFDCE6FF.toInt(),
                        0xFF1A1E29.toInt(), 0xFF262B3A.toInt(),
                    )
                }

                val scheme = ColorScheme(
                    primary = primary.argb,
                    primaryDim = primary.argb,
                    primaryContainer = primaryContainer.argb,
                    onPrimary = onPrimary.argb,
                    onPrimaryContainer = onPrimaryContainer.argb,
                    secondary = 0xFFBEC6DC.toInt().argb,
                    secondaryDim = 0xFFA0AAC2.toInt().argb,
                    secondaryContainer = surfaceHigh.argb,
                    onSecondary = 0xFF242E40.toInt().argb,
                    onSecondaryContainer = 0xFFE6EAF5.toInt().argb,
                    tertiary = 0xFFFFB2BE.toInt().argb,
                    tertiaryDim = 0xFFE0919E.toInt().argb,
                    tertiaryContainer = 0xFF5B1B2C.toInt().argb,
                    onTertiary = 0xFF5E0A22.toInt().argb,
                    onTertiaryContainer = 0xFFFFD9DE.toInt().argb,
                    surfaceContainerLow = surface.argb,
                    surfaceContainer = surface.argb,
                    surfaceContainerHigh = surfaceHigh.argb,
                    onSurface = 0xFFEAECEF.toInt().argb,
                    onSurfaceVariant = 0xFFB8BDC9.toInt().argb,
                    outline = 0xFF6B7180.toInt().argb,
                    outlineVariant = 0xFF3B404E.toInt().argb,
                    background = 0xFF000000.toInt().argb,
                    onBackground = 0xFFEAECEF.toInt().argb,
                )

                TileSemanticPalette(
                    colorScheme = scheme,
                    allowDynamicTheme = false,
                    heroCardBg = surface.argb,
                    secondaryCardBg = surfaceHigh.argb,
                    yiCardBg = 0xFF133621.toInt().argb,
                    jiCardBg = 0xFF4D1A18.toInt().argb,
                    holidayAccent = 0xFF7BDC95.toInt().argb,
                    workdayAccent = 0xFFFFB4AB.toInt().argb,
                    lunarAccent = primary.argb,
                )
            }
        }
    }

    private data class HexTuple(
        val primary: Int,
        val primaryContainer: Int,
        val onPrimary: Int,
        val onPrimaryContainer: Int,
        val surface: Int,
        val surfaceHigh: Int,
    )

    fun launchWatchActivityClickable(
        context: Context,
        clickableId: String,
        targetPage: Int,
    ): ModifiersBuilders.Clickable {
        val launchAction = ActionBuilders.LaunchAction.Builder()
            .setAndroidActivity(
                ActionBuilders.AndroidActivity.Builder()
                    .setPackageName(context.packageName)
                    .setClassName(WearMainActivity::class.java.name)
                    .addKeyToExtraMapping(
                        WearMainActivity.EXTRA_INITIAL_PAGE,
                        ActionBuilders.intExtra(targetPage),
                    )
                    .build()
            )
            .build()
        return clickable(action = launchAction, id = clickableId)
    }

    fun regionLabel(context: Context, region: HolidayRegion): String = when (region) {
        HolidayRegion.CHINA -> context.getString(R.string.wear_region_china)
        HolidayRegion.HONG_KONG -> context.getString(R.string.wear_region_hk)
        HolidayRegion.MACAU -> context.getString(R.string.wear_region_mo)
        HolidayRegion.TAIWAN -> context.getString(R.string.wear_region_tw)
    }

    fun weekdayLabel(context: Context, dow: DayOfWeek): String = when (dow) {
        DayOfWeek.SUNDAY -> context.getString(R.string.wear_week_sun)
        DayOfWeek.MONDAY -> context.getString(R.string.wear_week_mon)
        DayOfWeek.TUESDAY -> context.getString(R.string.wear_week_tue)
        DayOfWeek.WEDNESDAY -> context.getString(R.string.wear_week_wed)
        DayOfWeek.THURSDAY -> context.getString(R.string.wear_week_thu)
        DayOfWeek.FRIDAY -> context.getString(R.string.wear_week_fri)
        DayOfWeek.SATURDAY -> context.getString(R.string.wear_week_sat)
    }
}

object WearTileDataHelper {

    fun millisUntilNextMidnight(now: LocalDateTime = LocalDateTime.now()): Long {
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay().plusMinutes(1)
        val millis = Duration.between(now, nextMidnight).toMillis()
        return millis.coerceAtLeast(60_000L)
    }

    fun findNextUpcomingHoliday(
        today: LocalDate,
        currentYearGroups: List<HolidayGroup>,
        nextYearGroups: List<HolidayGroup>,
    ): UpcomingHolidaySnapshot? {
        val allGroups = currentYearGroups + nextYearGroups
        val candidate = allGroups
            .filter { group ->
                val lastOff = group.offDays.lastOrNull() ?: group.firstOffDay
                lastOff != null && !lastOff.isBefore(today)
            }
            .minByOrNull { it.firstOffDay ?: LocalDate.MAX }
            ?: return null

        val firstOff = candidate.firstOffDay ?: return null
        val daysUntil = ChronoUnit.DAYS.between(today, firstOff).coerceAtLeast(0L)
        return UpcomingHolidaySnapshot(group = candidate, daysUntil = daysUntil)
    }

    fun findNextSolarTerm(today: LocalDate): SolarTermItem? {
        val terms = LunarAlmanacEngine.getSolarTermsForYear(today.year) +
            LunarAlmanacEngine.getSolarTermsForYear(today.year + 1)
        return terms.firstOrNull { !it.date.isBefore(today) }
    }
}

object WearTileUpdater {
    fun requestAllUpdates(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            TileService.getUpdater(appContext).requestUpdate(TodayAlmanacTileService::class.java)
            TileService.getUpdater(appContext).requestUpdate(HolidayCountdownTileService::class.java)
        }
    }
}
