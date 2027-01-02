package com.happymax.materialcalendar.ui

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.holiday.HolidayRepository
import com.happymax.materialcalendar.data.model.AppDestination
import com.happymax.materialcalendar.data.model.AppLanguage
import com.happymax.materialcalendar.data.model.CalendarEvent
import com.happymax.materialcalendar.data.model.CalendarViewMode
import com.happymax.materialcalendar.data.model.ChineseAlmanacInfo
import com.happymax.materialcalendar.data.model.ColorThemeMode
import com.happymax.materialcalendar.data.model.DayCell
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.FirstDayOfWeekOption
import com.happymax.materialcalendar.data.model.HolidayGroup
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.IcsSubscription
import com.happymax.materialcalendar.data.model.MaterialAccentPreset
import com.happymax.materialcalendar.data.model.SolarTermItem
import com.happymax.materialcalendar.data.model.UserPreferences
import com.happymax.materialcalendar.data.preferences.PreferencesRepository
import com.happymax.materialcalendar.data.sync.CalendarSyncRepository
import com.happymax.materialcalendar.data.sync.CalendarSyncState
import com.happymax.materialcalendar.widget.WidgetUpdater
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.UUID

class MaterialCalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    val holidayRepo = HolidayRepository(application)
    val syncRepo = CalendarSyncRepository(application)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences(),
    )

    val subscriptions: StateFlow<List<IcsSubscription>> = prefsRepo.subscriptionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    val syncState: StateFlow<CalendarSyncState> = syncRepo.syncState
    val holidayStore = holidayRepo.holidayStore
    val loadingHolidayYears = holidayRepo.loadingYears

    private val _currentDestination = MutableStateFlow(AppDestination.CALENDAR)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _displayedMonth = MutableStateFlow(YearMonth.now())
    val displayedMonth: StateFlow<YearMonth> = _displayedMonth.asStateFlow()

    private val _calendarViewMode = MutableStateFlow(CalendarViewMode.MONTH)
    val calendarViewMode: StateFlow<CalendarViewMode> = _calendarViewMode.asStateFlow()

    private val _holidayPageYear = MutableStateFlow(LocalDate.now().year)
    val holidayPageYear: StateFlow<Int> = _holidayPageYear.asStateFlow()

    private val _liveClockText = MutableStateFlow("")
    val liveClockText: StateFlow<String> = _liveClockText.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val timeWithSeconds = DateTimeFormatter.ofPattern("HH:mm:ss")
    private val timeNoSeconds = DateTimeFormatter.ofPattern("HH:mm")

    init {
        // Live clock ticker
        viewModelScope.launch {
            while (isActive) {
                val showSec = preferences.value.showClockSeconds
                val now = LocalTime.now()
                _liveClockText.value = now.format(if (showSec) timeWithSeconds else timeNoSeconds)
                delay(if (showSec) 1000L else 5000L)
            }
        }

        // Prefetch holidays whenever region or displayed year changes
        viewModelScope.launch {
            combine(preferences, _displayedMonth, _holidayPageYear) { prefs, ym, holYear ->
                Triple(prefs.holidayRegion, ym, holYear)
            }.collect { (region, ym, holYear) ->
                prefetchHolidaysAround(region, ym)
                if (holYear != ym.year) {
                    launch { holidayRepo.ensureYearLoaded(region, holYear) }
                }
            }
        }

        // Auto-sync device calendars & ICS subscriptions on start and when config changes
        viewModelScope.launch {
            combine(preferences, subscriptions) { prefs, subs ->
                prefs.systemCalendarSyncEnabled to subs
            }.collect { (sysEnabled, subs) ->
                syncRepo.refreshPermissionState()
                if ((sysEnabled && syncRepo.checkPermission()) || subs.any { it.enabled }) {
                    syncRepo.syncAll(sysEnabled, subs)
                }
            }
        }
    }

    private fun prefetchHolidaysAround(region: HolidayRegion, yearMonth: YearMonth) {
        viewModelScope.launch { holidayRepo.ensureYearLoaded(region, yearMonth.year) }
        if (yearMonth.monthValue == 1) {
            viewModelScope.launch { holidayRepo.ensureYearLoaded(region, yearMonth.year - 1) }
        }
        if (yearMonth.monthValue == 12) {
            viewModelScope.launch { holidayRepo.ensureYearLoaded(region, yearMonth.year + 1) }
        }
    }

    fun buildMonthCells(yearMonth: YearMonth): List<DayCell> {
        val prefs = preferences.value
        val region = prefs.holidayRegion
        return LunarAlmanacEngine.buildMonthGrid(
            yearMonth = yearMonth,
            today = LocalDate.now(),
            firstDayOfWeek = prefs.firstDayOfWeek.dayOfWeek,
            showWeekNumbers = prefs.showWeekNumbers,
            holidayLookup = { d -> holidayRepo.getHolidayDay(region, d) },
            eventsLookup = { d -> syncRepo.getEventsForDate(d) },
        )
    }

    fun getAlmanacInfo(date: LocalDate): ChineseAlmanacInfo {
        val region = preferences.value.holidayRegion
        val holiday = holidayRepo.getHolidayDay(region, date)
        val events = syncRepo.getEventsForDate(date)
        return LunarAlmanacEngine.getAlmanacInfo(
            date = date,
            holidayDay = holiday,
            syncedEvents = events,
        )
    }

    fun getHolidayGroups(year: Int): List<HolidayGroup> {
        return holidayRepo.getHolidayGroups(preferences.value.holidayRegion, year)
    }

    fun getSolarTerms(year: Int): List<SolarTermItem> {
        return LunarAlmanacEngine.getSolarTermsForYear(year)
    }

    fun getEventsForDate(date: LocalDate): List<CalendarEvent> {
        return syncRepo.getEventsForDate(date)
    }

    // Navigation & Selection
    fun navigateTo(destination: AppDestination) {
        _currentDestination.value = destination
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _displayedMonth.value = YearMonth.from(date)
    }

    fun setDisplayedMonth(yearMonth: YearMonth) {
        if (_displayedMonth.value != yearMonth) {
            _displayedMonth.value = yearMonth
            val currentSel = _selectedDate.value
            if (YearMonth.from(currentSel) != yearMonth) {
                val today = LocalDate.now()
                _selectedDate.value = if (YearMonth.from(today) == yearMonth) {
                    today
                } else {
                    yearMonth.atDay(1)
                }
            }
        }
    }

    fun jumpToToday() {
        val today = LocalDate.now()
        _selectedDate.value = today
        _displayedMonth.value = YearMonth.from(today)
    }

    fun setCalendarViewMode(mode: CalendarViewMode) {
        _calendarViewMode.value = mode
    }

    fun stepPrevious() {
        val cur = _selectedDate.value
        when (_calendarViewMode.value) {
            CalendarViewMode.MONTH -> {
                val prevYm = _displayedMonth.value.minusMonths(1)
                setDisplayedMonth(prevYm)
            }
            CalendarViewMode.WEEK -> selectDate(cur.minusWeeks(1))
            CalendarViewMode.DAY -> selectDate(cur.minusDays(1))
        }
    }

    fun stepNext() {
        val cur = _selectedDate.value
        when (_calendarViewMode.value) {
            CalendarViewMode.MONTH -> {
                val nextYm = _displayedMonth.value.plusMonths(1)
                setDisplayedMonth(nextYm)
            }
            CalendarViewMode.WEEK -> selectDate(cur.plusWeeks(1))
            CalendarViewMode.DAY -> selectDate(cur.plusDays(1))
        }
    }

    fun stepAlmanacDay(deltaDays: Long) {
        selectDate(_selectedDate.value.plusDays(deltaDays))
    }

    fun setHolidayPageYear(year: Int) {
        val clamped = year.coerceIn(1901, 2100)
        _holidayPageYear.value = clamped
        viewModelScope.launch {
            holidayRepo.ensureYearLoaded(preferences.value.holidayRegion, clamped)
        }
    }

    fun openDateInCalendar(date: LocalDate) {
        selectDate(date)
        _currentDestination.value = AppDestination.CALENDAR
    }

    fun openDateInAlmanac(date: LocalDate) {
        selectDate(date)
        _currentDestination.value = AppDestination.ALMANAC
    }

    // Settings Actions
    fun setDesignThemeStyle(style: DesignThemeStyle) {
        viewModelScope.launch {
            prefsRepo.setDesignThemeStyle(style)
            WidgetUpdater.refreshAllWidgets(getApplication())
        }
    }

    fun toggleDesignThemeStyle() {
        val next = if (preferences.value.designThemeStyle == DesignThemeStyle.MATERIAL_YOU) {
            DesignThemeStyle.SAMSUNG_ONE_UI
        } else {
            DesignThemeStyle.MATERIAL_YOU
        }
        setDesignThemeStyle(next)
    }

    fun setColorThemeMode(mode: ColorThemeMode) {
        viewModelScope.launch {
            prefsRepo.setColorThemeMode(mode)
            WidgetUpdater.refreshAllWidgets(getApplication())
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setUseDynamicColor(enabled)
            WidgetUpdater.refreshAllWidgets(getApplication())
        }
    }

    fun setAccentPreset(preset: MaterialAccentPreset) {
        viewModelScope.launch {
            prefsRepo.setAccentPreset(preset)
            WidgetUpdater.refreshAllWidgets(getApplication())
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
            val locales = if (language == AppLanguage.AUTO) {
                LocaleListCompat.getEmptyLocaleList()
            } else {
                LocaleListCompat.forLanguageTags(language.tag)
            }
            AppCompatDelegate.setApplicationLocales(locales)
            WidgetUpdater.refreshAllWidgets(getApplication())
        }
    }

    fun setShowClockSeconds(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowClockSeconds(show)
            val now = LocalTime.now()
            _liveClockText.value = now.format(if (show) timeWithSeconds else timeNoSeconds)
        }
    }

    fun setFirstDayOfWeek(option: FirstDayOfWeekOption) {
        viewModelScope.launch {
            prefsRepo.setFirstDayOfWeek(option)
            WidgetUpdater.refreshAllWidgets(getApplication())
        }
    }

    fun setShowWeekNumbers(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowWeekNumbers(show) }
    }

    fun setHolidayRegion(region: HolidayRegion) {
        viewModelScope.launch {
            prefsRepo.setHolidayRegion(region)
            holidayRepo.ensureYearLoaded(region, _displayedMonth.value.year)
            if (_holidayPageYear.value != _displayedMonth.value.year) {
                holidayRepo.ensureYearLoaded(region, _holidayPageYear.value)
            }
            WidgetUpdater.refreshAllWidgets(getApplication())
        }
    }

    fun onCalendarPermissionResult(granted: Boolean) {
        syncRepo.refreshPermissionState()
        viewModelScope.launch {
            prefsRepo.setSystemCalendarSyncEnabled(granted)
            if (granted) {
                syncRepo.syncAll(true, subscriptions.value)
            }
        }
    }

    fun setSystemCalendarSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSystemCalendarSyncEnabled(enabled)
            syncRepo.syncAll(enabled, subscriptions.value)
        }
    }

    fun syncCalendarsNow() {
        viewModelScope.launch {
            syncRepo.syncAll(preferences.value.systemCalendarSyncEnabled, subscriptions.value)
        }
    }

    fun addIcsSubscription(name: String, url: String) {
        val cleanName = name.trim().ifEmpty { "ICS Calendar" }
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) return
        viewModelScope.launch {
            val updated = subscriptions.value + IcsSubscription(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                url = cleanUrl,
                enabled = true,
            )
            prefsRepo.saveSubscriptions(updated)
            syncRepo.syncAll(preferences.value.systemCalendarSyncEnabled, updated)
        }
    }

    fun toggleIcsSubscription(id: String, enabled: Boolean) {
        viewModelScope.launch {
            val updated = subscriptions.value.map {
                if (it.id == id) it.copy(enabled = enabled) else it
            }
            prefsRepo.saveSubscriptions(updated)
            syncRepo.syncAll(preferences.value.systemCalendarSyncEnabled, updated)
        }
    }

    fun removeIcsSubscription(id: String) {
        viewModelScope.launch {
            val updated = subscriptions.value.filterNot { it.id == id }
            prefsRepo.saveSubscriptions(updated)
            syncRepo.syncAll(preferences.value.systemCalendarSyncEnabled, updated)
        }
    }

    fun clearHolidayCache(confirmationMessage: String) {
        viewModelScope.launch {
            holidayRepo.clearAllCacheAndReload(
                region = preferences.value.holidayRegion,
                year = _displayedMonth.value.year,
            )
            WidgetUpdater.refreshAllWidgets(getApplication())
            _statusMessage.value = confirmationMessage
        }
    }

    fun consumeStatusMessage() {
        _statusMessage.value = null
    }
}
