package com.happymax.materialcalendar.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.happymax.materialcalendar.data.model.AppLanguage
import com.happymax.materialcalendar.data.model.ColorThemeMode
import com.happymax.materialcalendar.data.model.DesignThemeStyle
import com.happymax.materialcalendar.data.model.FirstDayOfWeekOption
import com.happymax.materialcalendar.data.model.HolidayRegion
import com.happymax.materialcalendar.data.model.IcsSubscription
import com.happymax.materialcalendar.data.model.MaterialAccentPreset
import com.happymax.materialcalendar.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "material_calendar_prefs")

class PreferencesRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val DESIGN_THEME_STYLE = stringPreferencesKey("design_theme_style")
        val COLOR_THEME_MODE = stringPreferencesKey("color_theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val LANGUAGE = stringPreferencesKey("app_language")
        val SHOW_CLOCK_SECONDS = booleanPreferencesKey("show_clock_seconds")
        val FIRST_DAY_OF_WEEK = stringPreferencesKey("first_day_of_week")
        val SHOW_WEEK_NUMBERS = booleanPreferencesKey("show_week_numbers")
        val HOLIDAY_REGION = stringPreferencesKey("holiday_region")
        val SYSTEM_CALENDAR_SYNC = booleanPreferencesKey("system_calendar_sync")
        val ICS_SUBSCRIPTIONS = stringPreferencesKey("ics_subscriptions")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            designThemeStyle = DesignThemeStyle.fromId(prefs[Keys.DESIGN_THEME_STYLE]),
            colorThemeMode = ColorThemeMode.fromId(prefs[Keys.COLOR_THEME_MODE]),
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: true,
            accentPreset = MaterialAccentPreset.fromId(prefs[Keys.ACCENT_PRESET]),
            language = AppLanguage.fromTag(prefs[Keys.LANGUAGE]),
            showClockSeconds = prefs[Keys.SHOW_CLOCK_SECONDS] ?: true,
            firstDayOfWeek = FirstDayOfWeekOption.fromId(prefs[Keys.FIRST_DAY_OF_WEEK]),
            showWeekNumbers = prefs[Keys.SHOW_WEEK_NUMBERS] ?: false,
            holidayRegion = HolidayRegion.fromCode(prefs[Keys.HOLIDAY_REGION]),
            systemCalendarSyncEnabled = prefs[Keys.SYSTEM_CALENDAR_SYNC] ?: false,
        )
    }

    val subscriptionsFlow: Flow<List<IcsSubscription>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.ICS_SUBSCRIPTIONS] ?: return@map emptyList()
        runCatching { json.decodeFromString<List<IcsSubscription>>(raw) }.getOrDefault(emptyList())
    }

    suspend fun setDesignThemeStyle(style: DesignThemeStyle) {
        context.dataStore.edit { it[Keys.DESIGN_THEME_STYLE] = style.id }
    }

    suspend fun setColorThemeMode(mode: ColorThemeMode) {
        context.dataStore.edit { it[Keys.COLOR_THEME_MODE] = mode.id }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAccentPreset(preset: MaterialAccentPreset) {
        context.dataStore.edit { it[Keys.ACCENT_PRESET] = preset.id }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.tag }
    }

    suspend fun setShowClockSeconds(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_CLOCK_SECONDS] = show }
    }

    suspend fun setFirstDayOfWeek(option: FirstDayOfWeekOption) {
        context.dataStore.edit { it[Keys.FIRST_DAY_OF_WEEK] = option.id }
    }

    suspend fun setShowWeekNumbers(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_WEEK_NUMBERS] = show }
    }

    suspend fun setHolidayRegion(region: HolidayRegion) {
        context.dataStore.edit { it[Keys.HOLIDAY_REGION] = region.code }
    }

    suspend fun setSystemCalendarSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SYSTEM_CALENDAR_SYNC] = enabled }
    }

    suspend fun saveSubscriptions(subscriptions: List<IcsSubscription>) {
        context.dataStore.edit { it[Keys.ICS_SUBSCRIPTIONS] = json.encodeToString(subscriptions) }
    }
}
