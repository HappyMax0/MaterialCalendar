package com.happymax.materialcalendar.wear

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.happymax.materialcalendar.data.almanac.LunarAlmanacEngine
import com.happymax.materialcalendar.data.holiday.HolidayRepository
import com.happymax.materialcalendar.data.model.ChineseAlmanacInfo
import com.happymax.materialcalendar.data.model.DayCell
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.FirstDayOfWeekOption
import com.happymax.materialcalendar.data.model.HolidayGroup
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.MaterialAccentPreset
import com.happymax.materialcalendar.data.model.SolarTermItem
import com.happymax.materialcalendar.data.model.UserPreferences
import com.happymax.materialcalendar.data.preferences.PreferencesRepository
import com.happymax.materialcalendar.wear.tiles.WearTileUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class WearCalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val holidayRepo = HolidayRepository(application)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences(),
    )

    val holidayStore = holidayRepo.holidayStore
    val loadingYears = holidayRepo.loadingYears

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _displayedMonth = MutableStateFlow(YearMonth.now())
    val displayedMonth: StateFlow<YearMonth> = _displayedMonth.asStateFlow()

    private val _holidayYear = MutableStateFlow(LocalDate.now().year)
    val holidayYear: StateFlow<Int> = _holidayYear.asStateFlow()

    init {
        viewModelScope.launch {
            combine(preferences, _displayedMonth, _holidayYear) { prefs, ym, holYr ->
                Triple(prefs.holidayRegion, ym, holYr)
            }.collect { (region, ym, holYr) ->
                launch { holidayRepo.ensureYearLoaded(region, ym.year) }
                if (ym.monthValue == 1) launch { holidayRepo.ensureYearLoaded(region, ym.year - 1) }
                if (ym.monthValue == 12) launch { holidayRepo.ensureYearLoaded(region, ym.year + 1) }
                if (holYr != ym.year) launch { holidayRepo.ensureYearLoaded(region, holYr) }
            }
        }
    }

    fun buildMonthCells(yearMonth: YearMonth): List<DayCell> {
        val prefs = preferences.value
        val region = prefs.holidayRegion
        return LunarAlmanacEngine.buildMonthGrid(
            yearMonth = yearMonth,
            today = LocalDate.now(),
            firstDayOfWeek = prefs.firstDayOfWeek.dayOfWeek,
            showWeekNumbers = false,
            holidayLookup = { d -> holidayRepo.getHolidayDay(region, d) },
            eventsLookup = { emptyList() },
        )
    }

    fun getAlmanacInfo(date: LocalDate): ChineseAlmanacInfo {
        val region = preferences.value.holidayRegion
        val holiday = holidayRepo.getHolidayDay(region, date)
        return LunarAlmanacEngine.getAlmanacInfo(date = date, holidayDay = holiday)
    }

    fun getHolidayGroups(year: Int): List<HolidayGroup> =
        holidayRepo.getHolidayGroups(preferences.value.holidayRegion, year)

    fun getSolarTerms(year: Int): List<SolarTermItem> =
        LunarAlmanacEngine.getSolarTermsForYear(year)

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _displayedMonth.value = YearMonth.from(date)
    }

    fun jumpToToday() {
        val today = LocalDate.now()
        _selectedDate.value = today
        _displayedMonth.value = YearMonth.from(today)
    }

    fun stepMonth(delta: Long) {
        val next = _displayedMonth.value.plusMonths(delta)
        _displayedMonth.value = next
        val today = LocalDate.now()
        _selectedDate.value = if (YearMonth.from(today) == next) today else next.atDay(1)
    }

    fun stepDay(delta: Long) {
        selectDate(_selectedDate.value.plusDays(delta))
    }

    fun stepHolidayYear(delta: Int) {
        val next = (_holidayYear.value + delta).coerceIn(1901, 2100)
        _holidayYear.value = next
        viewModelScope.launch {
            holidayRepo.ensureYearLoaded(preferences.value.holidayRegion, next)
        }
    }

    fun toggleThemeStyle() {
        val next = if (preferences.value.designThemeStyle == DesignThemeStyle.MATERIAL_YOU) {
            DesignThemeStyle.SAMSUNG_ONE_UI
        } else {
            DesignThemeStyle.MATERIAL_YOU
        }
        viewModelScope.launch {
            prefsRepo.setDesignThemeStyle(next)
            WearTileUpdater.requestAllUpdates(getApplication())
        }
    }

    fun cycleAccentPreset() {
        val all = MaterialAccentPreset.entries
        val nextIdx = (all.indexOf(preferences.value.accentPreset) + 1) % all.size
        viewModelScope.launch {
            prefsRepo.setAccentPreset(all[nextIdx])
            WearTileUpdater.requestAllUpdates(getApplication())
        }
    }

    fun cycleHolidayRegion() {
        val all = HolidayRegion.entries
        val nextIdx = (all.indexOf(preferences.value.holidayRegion) + 1) % all.size
        val nextRegion = all[nextIdx]
        viewModelScope.launch {
            prefsRepo.setHolidayRegion(nextRegion)
            holidayRepo.ensureYearLoaded(nextRegion, _displayedMonth.value.year)
            WearTileUpdater.requestAllUpdates(getApplication())
        }
    }

    fun setStartMonday(monday: Boolean) {
        val option = if (monday) FirstDayOfWeekOption.MONDAY else FirstDayOfWeekOption.SUNDAY
        viewModelScope.launch { prefsRepo.setFirstDayOfWeek(option) }
    }

    fun refreshHolidayCache() {
        viewModelScope.launch {
            holidayRepo.clearAllCacheAndReload(
                region = preferences.value.holidayRegion,
                year = _displayedMonth.value.year,
            )
            WearTileUpdater.requestAllUpdates(getApplication())
        }
    }
}
