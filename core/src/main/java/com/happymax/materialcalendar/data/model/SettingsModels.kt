package com.happymax.materialcalendar.data.model

import java.time.DayOfWeek

enum class DesignThemeStyle(val id: String) {
    MATERIAL_YOU("material_you"),
    SAMSUNG_ONE_UI("samsung_one_ui");

    companion object {
        fun fromId(id: String?): DesignThemeStyle =
            entries.firstOrNull { it.id == id } ?: MATERIAL_YOU
    }
}

enum class ColorThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromId(id: String?): ColorThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class MaterialAccentPreset(val id: String, val labelZh: String, val labelEn: String, val seedArgb: Long) {
    OCEAN_BLUE("ocean_blue", "晴空蓝", "Ocean Blue", 0xFF1B6EF3),
    SAGE_TEAL("sage_teal", "竹青绿", "Sage Teal", 0xFF1D7A6E),
    TERRACOTTA("terracotta", "朱砂红", "Terracotta", 0xFFC84B31),
    IRIS_VIOLET("iris_violet", "鸢尾紫", "Iris Violet", 0xFF6750A4);

    companion object {
        fun fromId(id: String?): MaterialAccentPreset =
            entries.firstOrNull { it.id == id } ?: OCEAN_BLUE
    }
}

enum class HolidayRegion(val code: String) {
    CHINA("CN"),
    HONG_KONG("HK"),
    MACAU("MO"),
    TAIWAN("TW");

    val showRocYear: Boolean
        get() = this == TAIWAN

    companion object {
        fun fromCode(code: String?): HolidayRegion =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: CHINA
    }
}

enum class FirstDayOfWeekOption(val id: String, val dayOfWeek: DayOfWeek) {
    SUNDAY("sunday", DayOfWeek.SUNDAY),
    MONDAY("monday", DayOfWeek.MONDAY);

    companion object {
        fun fromId(id: String?): FirstDayOfWeekOption =
            entries.firstOrNull { it.id == id } ?: SUNDAY
    }
}

enum class AppLanguage(val tag: String, val displayName: String) {
    AUTO("auto", ""),
    ZH_CN("zh-CN", "简体中文"),
    ZH_TW("zh-TW", "繁體中文"),
    EN("en", "English");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag.equals(tag, ignoreCase = true) } ?: AUTO
    }
}

data class UserPreferences(
    val designThemeStyle: DesignThemeStyle = DesignThemeStyle.MATERIAL_YOU,
    val colorThemeMode: ColorThemeMode = ColorThemeMode.SYSTEM,
    val useDynamicColor: Boolean = true,
    val accentPreset: MaterialAccentPreset = MaterialAccentPreset.OCEAN_BLUE,
    val language: AppLanguage = AppLanguage.AUTO,
    val showClockSeconds: Boolean = true,
    val firstDayOfWeek: FirstDayOfWeekOption = FirstDayOfWeekOption.SUNDAY,
    val showWeekNumbers: Boolean = false,
    val holidayRegion: HolidayRegion = HolidayRegion.CHINA,
    val systemCalendarSyncEnabled: Boolean = false,
)
