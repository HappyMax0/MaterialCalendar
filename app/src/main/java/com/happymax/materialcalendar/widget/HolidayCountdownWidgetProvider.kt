package com.happymax.materialcalendar.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.view.View
import android.widget.RemoteViews
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.holiday.HolidayRepository
import com.happymax.materialcalendar.data.model.AppDestination
import com.happymax.materialcalendar.data.preferences.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Home screen Next Holiday Countdown Widget ("下个假期倒计时").
 * Uses native API 31+ multi-size RemoteViews mapping (4×1 single-row bar, 2×2 compact card,
 * and 4×2 standard card) with clean API 26–30 fallback so the launcher always picks the exact
 * non-clipped layout during resize and foldable posture switches.
 */
class HolidayCountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        scope.launch {
            try {
                updateWidgets(context.applicationContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        val pendingResult = goAsync()
        scope.launch {
            try {
                updateWidgets(context.applicationContext, appWidgetManager, intArrayOf(appWidgetId))
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == ACTION_FORCE_REFRESH
        ) {
            val manager = AppWidgetManager.getInstance(context.applicationContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(context.applicationContext, HolidayCountdownWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            val pendingResult = goAsync()
            scope.launch {
                try {
                    updateWidgets(context.applicationContext, manager, ids)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private suspend fun updateWidgets(
        appContext: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val prefs = PreferencesRepository(appContext).preferencesFlow.first()
        val localizedCtx = WidgetThemeSupport.localizedContext(appContext, prefs.language)
        val palette = WidgetThemeSupport.resolvePalette(localizedCtx, prefs)
        val holidayRepo = HolidayRepository(localizedCtx)
        val today = LocalDate.now()

        runCatching {
            holidayRepo.ensureYearLoaded(prefs.holidayRegion, today.year)
            holidayRepo.ensureYearLoaded(prefs.holidayRegion, today.year + 1)
        }

        val snapshot = WidgetDataHelper.computeHolidayCountdown(
            today = today,
            currentYearGroups = holidayRepo.getHolidayGroups(prefs.holidayRegion, today.year),
            nextYearGroups = holidayRepo.getHolidayGroups(prefs.holidayRegion, today.year + 1),
        )

        val regionLabel = WidgetThemeSupport.regionShortLabel(localizedCtx, prefs.holidayRegion)
        val isLandscape = appContext.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        for (widgetId in appWidgetIds) {
            val rv = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Provide all 3 size variants directly to the launcher (Samsung One UI / Pixel / foldables)
                val barView = buildRemoteViewsForMode(
                    appContext = appContext,
                    localizedCtx = localizedCtx,
                    palette = palette,
                    snapshot = snapshot,
                    regionLabel = regionLabel,
                    widgetId = widgetId,
                    mode = CountdownWidgetMode.BAR_4X1,
                    isWide = true,
                )
                val compactView = buildRemoteViewsForMode(
                    appContext = appContext,
                    localizedCtx = localizedCtx,
                    palette = palette,
                    snapshot = snapshot,
                    regionLabel = regionLabel,
                    widgetId = widgetId,
                    mode = CountdownWidgetMode.COMPACT_2X2,
                    isWide = false,
                )
                val standardView = buildRemoteViewsForMode(
                    appContext = appContext,
                    localizedCtx = localizedCtx,
                    palette = palette,
                    snapshot = snapshot,
                    regionLabel = regionLabel,
                    widgetId = widgetId,
                    mode = CountdownWidgetMode.STANDARD_4X2,
                    isWide = true,
                )
                RemoteViews(
                    mapOf(
                        SizeF(110f, 40f) to barView,
                        SizeF(110f, 130f) to compactView,
                        SizeF(220f, 130f) to standardView,
                    ),
                )
            } else {
                val options = appWidgetManager.getAppWidgetOptions(widgetId)
                val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
                val maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, minW)
                val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 64)
                val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, minH)

                val activeWidthDp = if (isLandscape && maxW > 0) maxW else minW
                val activeHeightDp = if (isLandscape) minH else if (maxH > 0) maxH else minH
                val mode = WidgetDataHelper.resolveCountdownMode(activeWidthDp, activeHeightDp)
                buildRemoteViewsForMode(
                    appContext = appContext,
                    localizedCtx = localizedCtx,
                    palette = palette,
                    snapshot = snapshot,
                    regionLabel = regionLabel,
                    widgetId = widgetId,
                    mode = mode,
                    isWide = activeWidthDp >= 240,
                )
            }

            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }

    private fun buildRemoteViewsForMode(
        appContext: Context,
        localizedCtx: Context,
        palette: WidgetPalette,
        snapshot: HolidayCountdownSnapshot,
        regionLabel: String,
        widgetId: Int,
        mode: CountdownWidgetMode,
        isWide: Boolean,
    ): RemoteViews {
        val layoutRes = when (mode) {
            CountdownWidgetMode.BAR_4X1 -> R.layout.widget_holiday_countdown_bar
            CountdownWidgetMode.COMPACT_2X2 -> R.layout.widget_holiday_countdown_compact
            CountdownWidgetMode.STANDARD_4X2 -> R.layout.widget_holiday_countdown
        }
        val rv = RemoteViews(appContext.packageName, layoutRes)

        // Outer card & theme styling
        rv.setImageViewResource(R.id.widget_countdown_bg, palette.cardBackgroundDrawable)
        rv.setInt(R.id.widget_countdown_bg, "setColorFilter", palette.cardBgColor)

        // Region pill
        rv.setInt(R.id.widget_countdown_region_bg, "setColorFilter", palette.primaryContainerColor)
        rv.setTextViewText(R.id.widget_countdown_region, regionLabel)
        rv.setTextColor(R.id.widget_countdown_region, palette.onPrimaryContainerColor)

        // Active holiday status badge when today is already inside a holiday
        val activeHoliday = snapshot.currentHoliday
        if (activeHoliday != null) {
            val activeText = localizedCtx.getString(
                R.string.widget_countdown_in_holiday,
                activeHoliday.name,
                snapshot.currentHolidayRemainingDays,
            )
            rv.setViewVisibility(R.id.widget_countdown_active_badge, View.VISIBLE)
            rv.setTextViewText(R.id.widget_countdown_active_badge, activeText)
            when (mode) {
                CountdownWidgetMode.BAR_4X1 -> {
                    rv.setViewVisibility(R.id.widget_countdown_region_container, View.GONE)
                }
                CountdownWidgetMode.COMPACT_2X2 -> {
                    rv.setViewVisibility(R.id.widget_countdown_kicker, View.GONE)
                }
                CountdownWidgetMode.STANDARD_4X2 -> {
                    rv.setViewVisibility(R.id.widget_countdown_kicker, View.VISIBLE)
                    rv.setTextViewText(
                        R.id.widget_countdown_kicker,
                        if (isWide) localizedCtx.getString(R.string.widget_countdown_kicker) else "",
                    )
                }
            }
        } else {
            rv.setViewVisibility(R.id.widget_countdown_active_badge, View.GONE)
            if (mode == CountdownWidgetMode.BAR_4X1) {
                rv.setViewVisibility(R.id.widget_countdown_region_container, View.VISIBLE)
            } else {
                rv.setViewVisibility(R.id.widget_countdown_kicker, View.VISIBLE)
                rv.setTextViewText(
                    R.id.widget_countdown_kicker,
                    localizedCtx.getString(R.string.widget_countdown_kicker),
                )
            }
        }
        if (mode != CountdownWidgetMode.BAR_4X1) {
            rv.setTextColor(R.id.widget_countdown_kicker, palette.textSecondaryColor)
        }

        // Hero countdown target (prefer next upcoming holiday; fallback to current active holiday if none after)
        val targetHoliday = snapshot.nextHoliday ?: activeHoliday
        val daysUntil = if (snapshot.nextHoliday != null) snapshot.daysUntilNext else 0L
        val hasNumberBg = mode != CountdownWidgetMode.COMPACT_2X2

        if (targetHoliday != null) {
            rv.setTextViewText(R.id.widget_countdown_holiday_name, targetHoliday.name)
            rv.setTextColor(R.id.widget_countdown_holiday_name, palette.textPrimaryColor)

            val rangeStr = WidgetDataHelper.formatDateRange(targetHoliday.offDays)
            val offDaysStr = localizedCtx.getString(R.string.holidays_off_days_label, targetHoliday.offDays.size)
            val dateSummary = if (rangeStr.isNotBlank()) "$rangeStr · $offDaysStr" else offDaysStr
            rv.setTextViewText(R.id.widget_countdown_date_range, dateSummary)
            rv.setTextColor(R.id.widget_countdown_date_range, palette.textSecondaryColor)

            // Makeup workday reminder row
            if (targetHoliday.workDays.isNotEmpty()) {
                rv.setViewVisibility(R.id.widget_countdown_workday_row, View.VISIBLE)
                rv.setTextViewText(
                    R.id.widget_countdown_workday_badge,
                    localizedCtx.getString(R.string.widget_badge_workday),
                )
                val workSummary = localizedCtx.getString(
                    R.string.widget_countdown_makeup_summary,
                    WidgetDataHelper.formatShortDates(targetHoliday.workDays),
                )
                rv.setTextViewText(R.id.widget_countdown_workday_text, workSummary)
                rv.setTextColor(R.id.widget_countdown_workday_text, palette.workdayAccentColor)
            } else {
                rv.setViewVisibility(R.id.widget_countdown_workday_row, View.GONE)
            }

            // Number pill background (present on 4×1 bar and 4×2 standard layouts)
            if (hasNumberBg) {
                rv.setImageViewResource(R.id.widget_countdown_number_bg, palette.innerCardDrawable)
                rv.setInt(R.id.widget_countdown_number_bg, "setColorFilter", palette.innerCardBgColor)
            }

            if (daysUntil == 0L) {
                rv.setViewVisibility(R.id.widget_countdown_prefix, View.GONE)
                rv.setTextViewText(
                    R.id.widget_countdown_days_value,
                    localizedCtx.getString(R.string.widget_countdown_today_value),
                )
                rv.setViewVisibility(R.id.widget_countdown_days_unit, View.GONE)
            } else {
                rv.setViewVisibility(R.id.widget_countdown_prefix, View.VISIBLE)
                rv.setTextViewText(
                    R.id.widget_countdown_prefix,
                    localizedCtx.getString(R.string.widget_countdown_in_prefix),
                )
                rv.setTextColor(R.id.widget_countdown_prefix, palette.textSecondaryColor)
                rv.setTextViewText(R.id.widget_countdown_days_value, daysUntil.toString())
                rv.setViewVisibility(R.id.widget_countdown_days_unit, View.VISIBLE)
                rv.setTextViewText(
                    R.id.widget_countdown_days_unit,
                    localizedCtx.getString(R.string.widget_countdown_days_unit),
                )
            }
            rv.setTextColor(R.id.widget_countdown_days_value, palette.holidayAccentColor)
            rv.setTextColor(R.id.widget_countdown_days_unit, palette.holidayAccentColor)
        } else {
            rv.setTextViewText(
                R.id.widget_countdown_holiday_name,
                localizedCtx.getString(R.string.widget_countdown_empty),
            )
            rv.setTextColor(R.id.widget_countdown_holiday_name, palette.textPrimaryColor)
            rv.setTextViewText(R.id.widget_countdown_date_range, "")
            rv.setViewVisibility(R.id.widget_countdown_workday_row, View.GONE)
            if (hasNumberBg) {
                rv.setImageViewResource(R.id.widget_countdown_number_bg, palette.innerCardDrawable)
                rv.setInt(R.id.widget_countdown_number_bg, "setColorFilter", palette.innerCardBgColor)
            }
            rv.setViewVisibility(R.id.widget_countdown_prefix, View.GONE)
            rv.setTextViewText(R.id.widget_countdown_days_value, "—")
            rv.setTextColor(R.id.widget_countdown_days_value, palette.textSecondaryColor)
            rv.setViewVisibility(R.id.widget_countdown_days_unit, View.GONE)
        }

        // Footer divider, solar term & following holiday (present on 2×2 and 4×2 layouts)
        if (mode != CountdownWidgetMode.BAR_4X1) {
            rv.setInt(R.id.widget_countdown_divider, "setColorFilter", palette.dividerColor)

            val term = snapshot.nextSolarTerm
            val termLine = if (term != null) {
                localizedCtx.getString(
                    R.string.widget_countdown_next_term,
                    term.name,
                    "${term.date.monthValue}/${term.date.dayOfMonth}",
                )
            } else {
                ""
            }
            rv.setTextViewText(R.id.widget_countdown_solar_term, termLine)
            rv.setTextColor(R.id.widget_countdown_solar_term, palette.textSecondaryColor)

            val following = snapshot.followingHoliday
            if (mode == CountdownWidgetMode.STANDARD_4X2) {
                if (isWide && following != null && following.firstOffDay != null) {
                    val followText = localizedCtx.getString(
                        R.string.widget_countdown_following,
                        following.name,
                        "${following.firstOffDay!!.monthValue}/${following.firstOffDay!!.dayOfMonth}",
                    )
                    rv.setViewVisibility(R.id.widget_countdown_following, View.VISIBLE)
                    rv.setTextViewText(R.id.widget_countdown_following, followText)
                    rv.setTextColor(R.id.widget_countdown_following, palette.primaryColor)
                } else {
                    rv.setViewVisibility(R.id.widget_countdown_following, View.GONE)
                }
            }
        }

        // Tap anywhere on the widget to open the Holidays screen
        rv.setOnClickPendingIntent(
            R.id.widget_countdown_root,
            WidgetThemeSupport.openAppPendingIntent(
                context = appContext,
                requestCode = widgetId * 100 + 90,
                destination = AppDestination.HOLIDAYS,
            ),
        )

        return rv
    }

    companion object {
        const val ACTION_FORCE_REFRESH = "com.happymax.materialcalendar.widget.ACTION_COUNTDOWN_REFRESH"

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun requestUpdateAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, HolidayCountdownWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            val intent = Intent(appContext, HolidayCountdownWidgetProvider::class.java).apply {
                action = ACTION_FORCE_REFRESH
            }
            appContext.sendBroadcast(intent)
        }
    }
}
