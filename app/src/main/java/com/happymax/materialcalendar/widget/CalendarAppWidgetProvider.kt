package com.happymax.materialcalendar.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.happymax.materialcalendar.R
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.holiday.HolidayRepository
import com.happymax.materialcalendar.data.model.AppDestination
import com.happymax.materialcalendar.data.model.DayCell
import com.happymax.materialcalendar.data.preferences.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Home screen Monthly Calendar Widget with Lunar labels and Statutory Holiday ("休") /
 * Makeup Workday ("班") badges, interactive month paging, and Material You / Samsung One UI theming.
 */
class CalendarAppWidgetProvider : AppWidgetProvider() {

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

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val sp = statePrefs(context)
        sp.edit().apply {
            for (id in appWidgetIds) {
                remove(keyYearMonth(id))
                remove(keyLastDay(id))
            }
        }.apply()
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        when (action) {
            ACTION_PREV_MONTH, ACTION_NEXT_MONTH, ACTION_JUMP_TODAY -> {
                val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
                val today = LocalDate.now()
                val currentYm = readDisplayedMonth(context, widgetId, today)
                val targetYm = when (action) {
                    ACTION_PREV_MONTH -> currentYm.minusMonths(1)
                    ACTION_NEXT_MONTH -> currentYm.plusMonths(1)
                    else -> YearMonth.from(today)
                }
                writeDisplayedMonth(context, widgetId, targetYm, today)
                val pendingResult = goAsync()
                scope.launch {
                    try {
                        val manager = AppWidgetManager.getInstance(context.applicationContext)
                        updateWidgets(context.applicationContext, manager, intArrayOf(widgetId))
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            ACTION_FORCE_REFRESH -> {
                val manager = AppWidgetManager.getInstance(context.applicationContext)
                val ids = manager.getAppWidgetIds(ComponentName(context.applicationContext, CalendarAppWidgetProvider::class.java))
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
        val todayAlmanac = LunarAlmanacEngine.getAlmanacInfo(today)

        val weekRowIds = intArrayOf(
            R.id.widget_week_row_0,
            R.id.widget_week_row_1,
            R.id.widget_week_row_2,
            R.id.widget_week_row_3,
            R.id.widget_week_row_4,
            R.id.widget_week_row_5,
        )

        for (widgetId in appWidgetIds) {
            val displayedMonth = readDisplayedMonth(appContext, widgetId, today)

            // Ensure holiday data is available for displayed month (and adjacent years on Jan/Dec edges)
            runCatching {
                holidayRepo.ensureYearLoaded(prefs.holidayRegion, displayedMonth.year)
                if (displayedMonth.monthValue == 1) {
                    holidayRepo.ensureYearLoaded(prefs.holidayRegion, displayedMonth.year - 1)
                } else if (displayedMonth.monthValue == 12) {
                    holidayRepo.ensureYearLoaded(prefs.holidayRegion, displayedMonth.year + 1)
                }
            }

            val cells = LunarAlmanacEngine.buildMonthGrid(
                yearMonth = displayedMonth,
                today = today,
                firstDayOfWeek = prefs.firstDayOfWeek.dayOfWeek,
                showWeekNumbers = false,
                holidayLookup = { d -> holidayRepo.getHolidayDay(prefs.holidayRegion, d) },
                eventsLookup = { emptyList() },
            )

            val rv = RemoteViews(appContext.packageName, R.layout.widget_calendar)

            // Card background & theme corner geometry
            rv.setImageViewResource(R.id.widget_calendar_bg, palette.cardBackgroundDrawable)
            rv.setInt(R.id.widget_calendar_bg, "setColorFilter", palette.cardBgColor)

            // Header title & ROC year badge
            val locale = localizedCtx.resources.configuration.locales[0] ?: Locale.getDefault()
            val monthTitle = formatMonthTitle(displayedMonth, locale)
            rv.setTextViewText(R.id.widget_calendar_month_title, monthTitle)
            rv.setTextColor(R.id.widget_calendar_month_title, palette.textPrimaryColor)

            if (prefs.holidayRegion.showRocYear) {
                val rocYear = displayedMonth.year - 1911
                val rocText = if (rocYear >= 1) {
                    localizedCtx.getString(R.string.roc_year, rocYear)
                } else {
                    localizedCtx.getString(R.string.before_roc_year, 1 - rocYear)
                }
                rv.setViewVisibility(R.id.widget_calendar_roc_badge, View.VISIBLE)
                rv.setTextViewText(R.id.widget_calendar_roc_badge, rocText)
                rv.setTextColor(R.id.widget_calendar_roc_badge, palette.primaryColor)
            } else {
                rv.setViewVisibility(R.id.widget_calendar_roc_badge, View.GONE)
            }

            val subtitleText = localizedCtx.getString(
                R.string.widget_calendar_today_sub,
                todayAlmanac.lunarMonthName + todayAlmanac.lunarDayName,
                todayAlmanac.sixtyCycleYear,
            )
            rv.setTextViewText(R.id.widget_calendar_subtitle, subtitleText)
            rv.setTextColor(R.id.widget_calendar_subtitle, palette.textSecondaryColor)

            // Header tap opens Calendar screen
            rv.setOnClickPendingIntent(
                R.id.widget_calendar_title_area,
                WidgetThemeSupport.openAppPendingIntent(
                    context = appContext,
                    requestCode = widgetId * 100 + 1,
                    destination = AppDestination.CALENDAR,
                    date = if (displayedMonth == YearMonth.from(today)) today else displayedMonth.atDay(1),
                ),
            )

            // Prev / Today / Next buttons styling & click intents
            rv.setInt(R.id.widget_btn_prev_bg, "setColorFilter", palette.innerCardBgColor)
            rv.setInt(R.id.widget_btn_prev_icon, "setColorFilter", palette.textPrimaryColor)
            rv.setOnClickPendingIntent(R.id.widget_btn_prev, navPendingIntent(appContext, widgetId, ACTION_PREV_MONTH, 2))

            val isCurrentMonth = displayedMonth == YearMonth.from(today)
            rv.setInt(
                R.id.widget_btn_today_bg,
                "setColorFilter",
                if (isCurrentMonth) palette.innerCardBgColor else palette.primaryContainerColor,
            )
            rv.setTextColor(
                R.id.widget_btn_today_text,
                if (isCurrentMonth) palette.primaryColor else palette.onPrimaryContainerColor,
            )
            rv.setTextViewText(R.id.widget_btn_today_text, localizedCtx.getString(R.string.widget_today_short))
            rv.setOnClickPendingIntent(R.id.widget_btn_today, navPendingIntent(appContext, widgetId, ACTION_JUMP_TODAY, 3))

            rv.setInt(R.id.widget_btn_next_bg, "setColorFilter", palette.innerCardBgColor)
            rv.setInt(R.id.widget_btn_next_icon, "setColorFilter", palette.textPrimaryColor)
            rv.setOnClickPendingIntent(R.id.widget_btn_next, navPendingIntent(appContext, widgetId, ACTION_NEXT_MONTH, 4))

            // Weekday header row
            rv.removeAllViews(R.id.widget_weekday_row)
            val weekdays = orderedWeekdays(prefs.firstDayOfWeek.dayOfWeek)
            for (dow in weekdays) {
                val dowRv = RemoteViews(appContext.packageName, R.layout.widget_calendar_weekday_item)
                val isWeekend = dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY
                dowRv.setTextViewText(R.id.widget_weekday_label, WidgetThemeSupport.weekdayLabel(localizedCtx, dow))
                dowRv.setTextColor(
                    R.id.widget_weekday_label,
                    if (isWeekend) palette.weekendTextColor else palette.textSecondaryColor,
                )
                rv.addView(R.id.widget_weekday_row, dowRv)
            }

            // 6x7 day cells
            val holidayBadgeStr = localizedCtx.getString(R.string.widget_badge_holiday)
            val workdayBadgeStr = localizedCtx.getString(R.string.widget_badge_workday)

            for (rowIndex in 0 until 6) {
                val rowViewId = weekRowIds[rowIndex]
                rv.removeAllViews(rowViewId)
                for (colIndex in 0 until 7) {
                    val cell = cells.getOrNull(rowIndex * 7 + colIndex) ?: continue
                    val cellRv = buildDayCellView(
                        appContext = appContext,
                        widgetId = widgetId,
                        cellIndex = rowIndex * 7 + colIndex,
                        cell = cell,
                        palette = palette,
                        holidayBadgeStr = holidayBadgeStr,
                        workdayBadgeStr = workdayBadgeStr,
                    )
                    rv.addView(rowViewId, cellRv)
                }
            }

            // Footer legend
            rv.setTextViewText(R.id.widget_legend_holiday_badge, holidayBadgeStr)
            rv.setTextViewText(R.id.widget_legend_holiday_label, localizedCtx.getString(R.string.holiday_day_off))
            rv.setTextColor(R.id.widget_legend_holiday_label, palette.textSecondaryColor)

            rv.setTextViewText(R.id.widget_legend_workday_badge, workdayBadgeStr)
            rv.setTextViewText(R.id.widget_legend_workday_label, localizedCtx.getString(R.string.widget_legend_workday))
            rv.setTextColor(R.id.widget_legend_workday_label, palette.textSecondaryColor)

            rv.setTextViewText(R.id.widget_legend_region, WidgetThemeSupport.regionShortLabel(localizedCtx, prefs.holidayRegion))
            rv.setTextColor(R.id.widget_legend_region, palette.primaryColor)
            rv.setOnClickPendingIntent(
                R.id.widget_calendar_footer,
                WidgetThemeSupport.openAppPendingIntent(
                    context = appContext,
                    requestCode = widgetId * 100 + 5,
                    destination = AppDestination.HOLIDAYS,
                ),
            )

            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }

    private fun buildDayCellView(
        appContext: Context,
        widgetId: Int,
        cellIndex: Int,
        cell: DayCell,
        palette: WidgetPalette,
        holidayBadgeStr: String,
        workdayBadgeStr: String,
    ): RemoteViews {
        val cellRv = RemoteViews(appContext.packageName, R.layout.widget_calendar_cell)

        if (cell.isToday) {
            cellRv.setViewVisibility(R.id.cell_today_bg, View.VISIBLE)
            cellRv.setImageViewResource(R.id.cell_today_bg, palette.todayPillDrawable)
            cellRv.setInt(R.id.cell_today_bg, "setColorFilter", palette.todayBgColor)
        } else {
            cellRv.setViewVisibility(R.id.cell_today_bg, View.GONE)
        }

        // Solar day number
        cellRv.setTextViewText(R.id.cell_day_num, cell.date.dayOfMonth.toString())
        val dayColor = when {
            cell.isToday -> palette.todayTextColor
            !cell.isCurrentMonth -> palette.textMutedColor
            cell.isWeekend -> palette.weekendTextColor
            else -> palette.textPrimaryColor
        }
        cellRv.setTextColor(R.id.cell_day_num, dayColor)

        // Lunar / Festival / Solar term label
        val lunarText = cell.holidayName?.takeIf { cell.isHoliday && it.length <= 3 } ?: cell.lunarLabel
        cellRv.setTextViewText(R.id.cell_lunar, lunarText)
        val lunarColor = when {
            cell.isToday -> palette.todayTextColor
            !cell.isCurrentMonth -> palette.textMutedColor
            cell.isHoliday -> palette.holidayAccentColor
            cell.isWorkdayOverride -> palette.workdayAccentColor
            cell.isSpecialLunarLabel -> palette.lunarSpecialTextColor
            cell.isWeekend -> palette.weekendTextColor
            else -> palette.textSecondaryColor
        }
        cellRv.setTextColor(R.id.cell_lunar, lunarColor)

        // Holiday ("休") / Makeup Workday ("班") corner badge
        when {
            cell.isHoliday -> {
                cellRv.setViewVisibility(R.id.cell_badge, View.VISIBLE)
                cellRv.setTextViewText(R.id.cell_badge, holidayBadgeStr)
                cellRv.setInt(R.id.cell_badge, "setBackgroundResource", R.drawable.widget_badge_holiday_bg)
            }
            cell.isWorkdayOverride -> {
                cellRv.setViewVisibility(R.id.cell_badge, View.VISIBLE)
                cellRv.setTextViewText(R.id.cell_badge, workdayBadgeStr)
                cellRv.setInt(R.id.cell_badge, "setBackgroundResource", R.drawable.widget_badge_workday_bg)
            }
            else -> {
                cellRv.setViewVisibility(R.id.cell_badge, View.GONE)
            }
        }

        // Tap day cell to open Calendar on that specific date
        cellRv.setOnClickPendingIntent(
            R.id.cell_root,
            WidgetThemeSupport.openAppPendingIntent(
                context = appContext,
                requestCode = widgetId * 100 + 20 + cellIndex,
                destination = AppDestination.CALENDAR,
                date = cell.date,
            ),
        )
        return cellRv
    }

    private fun navPendingIntent(
        context: Context,
        widgetId: Int,
        action: String,
        offset: Int,
    ): PendingIntent {
        val intent = Intent(context, CalendarAppWidgetProvider::class.java).apply {
            this.action = action
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        }
        return PendingIntent.getBroadcast(
            context,
            widgetId * 100 + offset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun orderedWeekdays(firstDay: DayOfWeek): List<DayOfWeek> {
        return if (firstDay == DayOfWeek.MONDAY) {
            listOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY,
            )
        } else {
            listOf(
                DayOfWeek.SUNDAY,
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
            )
        }
    }

    private fun formatMonthTitle(yearMonth: YearMonth, locale: Locale): String {
        return if (locale.language.equals("zh", ignoreCase = true)) {
            "${yearMonth.year}年${yearMonth.monthValue}月"
        } else {
            yearMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", locale))
        }
    }

    private fun statePrefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun keyYearMonth(widgetId: Int) = "ym_$widgetId"
    private fun keyLastDay(widgetId: Int) = "day_$widgetId"

    private fun readDisplayedMonth(context: Context, widgetId: Int, today: LocalDate): YearMonth {
        val sp = statePrefs(context)
        val savedDay = sp.getString(keyLastDay(widgetId), null)
        if (savedDay != today.toString()) {
            return YearMonth.from(today)
        }
        val raw = sp.getString(keyYearMonth(widgetId), null)
        return raw?.let { runCatching { YearMonth.parse(it) }.getOrNull() } ?: YearMonth.from(today)
    }

    private fun writeDisplayedMonth(context: Context, widgetId: Int, ym: YearMonth, today: LocalDate) {
        statePrefs(context).edit()
            .putString(keyYearMonth(widgetId), ym.toString())
            .putString(keyLastDay(widgetId), today.toString())
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "calendar_widget_state"
        const val ACTION_PREV_MONTH = "com.happymax.materialcalendar.widget.ACTION_PREV_MONTH"
        const val ACTION_NEXT_MONTH = "com.happymax.materialcalendar.widget.ACTION_NEXT_MONTH"
        const val ACTION_JUMP_TODAY = "com.happymax.materialcalendar.widget.ACTION_JUMP_TODAY"
        const val ACTION_FORCE_REFRESH = "com.happymax.materialcalendar.widget.ACTION_CALENDAR_REFRESH"

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun requestUpdateAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(ComponentName(appContext, CalendarAppWidgetProvider::class.java))
            if (ids.isEmpty()) return
            val intent = Intent(appContext, CalendarAppWidgetProvider::class.java).apply {
                action = ACTION_FORCE_REFRESH
            }
            appContext.sendBroadcast(intent)
        }
    }
}
