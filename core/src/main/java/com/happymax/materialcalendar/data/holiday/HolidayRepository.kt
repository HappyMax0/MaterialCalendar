package com.happymax.materialcalendar.data.holiday

import android.content.Context
import com.happymax.materialcalendar.data.model.HolidayData
import com.happymax.materialcalendar.data.model.HolidayDay
import com.happymax.materialcalendar.data.model.HolidayGroup
import com.happymax.materialcalendar.data.model.HolidayRegion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class HolidayRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val cacheDir: File
        get() = File(context.filesDir, "holidays").apply { mkdirs() }

    private val cacheLifetimeMillis = TimeUnit.DAYS.toMillis(7)
    private val retryCooldownMillis = TimeUnit.MINUTES.toMillis(2)

    private val mutex = Mutex()
    private val inflightKeys = ConcurrentHashMap.newKeySet<String>()
    private val failedAtMillis = ConcurrentHashMap<String, Long>()

    // Map of "REGION:YEAR" -> HolidayData
    private val _holidayStore = MutableStateFlow<Map<String, HolidayData>>(emptyMap())
    val holidayStore: StateFlow<Map<String, HolidayData>> = _holidayStore.asStateFlow()

    private val _loadingYears = MutableStateFlow<Set<String>>(emptySet())
    val loadingYears: StateFlow<Set<String>> = _loadingYears.asStateFlow()

    fun getHolidayDay(region: HolidayRegion, date: LocalDate): HolidayDay? {
        val data = getCachedOrFallback(region, date.year) ?: return null
        val iso = date.toString()
        return data.days.firstOrNull { it.date == iso }
    }

    fun getHolidayGroups(region: HolidayRegion, year: Int): List<HolidayGroup> {
        val data = getCachedOrFallback(region, year) ?: return emptyList()
        val grouped = linkedMapOf<String, Pair<MutableList<LocalDate>, MutableList<LocalDate>>>()
        for (item in data.days) {
            val localDate = item.toLocalDate() ?: continue
            val pair = grouped.getOrPut(item.name) { mutableListOf<LocalDate>() to mutableListOf() }
            if (item.isOffDay) {
                pair.first.add(localDate)
            } else {
                pair.second.add(localDate)
            }
        }
        return grouped.map { (name, pair) ->
            val offs = pair.first.sorted()
            val works = pair.second.sorted()
            HolidayGroup(
                name = name,
                offDays = offs,
                workDays = works,
                firstOffDay = offs.firstOrNull(),
            )
        }
    }

    private fun getCachedOrFallback(region: HolidayRegion, year: Int): HolidayData? {
        val key = storeKey(region, year)
        return _holidayStore.value[key] ?: HolidaySources.getOfflineFallback(region, year)
    }

    suspend fun ensureYearLoaded(region: HolidayRegion, year: Int, forceRefresh: Boolean = false) {
        val key = storeKey(region, year)
        if (!forceRefresh && _holidayStore.value.containsKey(key)) return

        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            val failedAt = failedAtMillis[key]
            if (failedAt != null && now - failedAt < retryCooldownMillis) return
        }

        if (!inflightKeys.add(key)) return
        _loadingYears.value = _loadingYears.value + key

        try {
            val lang = resolveContentLanguage()
            val cacheFile = getCacheFile(region, lang, year)
            var result: HolidayData? = null
            var stale: HolidayData? = null

            if (!forceRefresh) {
                val disk = readCache(cacheFile)
                if (disk != null) {
                    val isFresh = year < LocalDate.now().year ||
                        (System.currentTimeMillis() - cacheFile.lastModified() < cacheLifetimeMillis)
                    if (isFresh) result = disk else stale = disk
                }
            }

            if (result == null) {
                val fetched = HolidaySources.fetch(region, year, lang)
                if (!fetched.isNullOrEmpty()) {
                    for (entry in fetched) {
                        writeCache(getCacheFile(region, lang, entry.year), entry)
                    }
                    mutex.withLock {
                        val updated = _holidayStore.value.toMutableMap()
                        for (entry in fetched) {
                            updated[storeKey(region, entry.year)] = entry
                        }
                        _holidayStore.value = updated
                    }
                    result = fetched.firstOrNull { it.year == year }
                    if (result == null) {
                        failedAtMillis[key] = System.currentTimeMillis()
                    }
                    return
                }
                result = stale ?: HolidaySources.getOfflineFallback(region, year)
                if (result == null) {
                    failedAtMillis[key] = System.currentTimeMillis()
                }
            }

            if (result != null) {
                mutex.withLock {
                    _holidayStore.value = _holidayStore.value + (key to result)
                }
            }
        } finally {
            inflightKeys.remove(key)
            _loadingYears.value = _loadingYears.value - key
        }
    }

    suspend fun clearAllCacheAndReload(region: HolidayRegion, year: Int) {
        withContext(Dispatchers.IO) {
            cacheDir.listFiles()?.forEach { runCatching { it.delete() } }
        }
        mutex.withLock {
            _holidayStore.value = emptyMap()
        }
        failedAtMillis.clear()
        ensureYearLoaded(region, year, forceRefresh = true)
    }

    private fun storeKey(region: HolidayRegion, year: Int): String = "${region.code}:$year"

    private fun getCacheFile(region: HolidayRegion, lang: String, year: Int): File {
        val langPart = if (region == HolidayRegion.HONG_KONG || region == HolidayRegion.MACAU) lang else "-"
        return File(cacheDir, "${region.code}_${langPart}_$year.json")
    }

    private suspend fun readCache(file: File): HolidayData? = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null
        runCatching {
            json.decodeFromString<HolidayData>(file.readText())
        }.getOrNull()
    }

    private suspend fun writeCache(file: File, data: HolidayData) = withContext(Dispatchers.IO) {
        runCatching {
            file.writeText(json.encodeToString(data))
        }
    }

    private fun resolveContentLanguage(): String {
        val locale = context.resources.configuration.locales[0] ?: Locale.getDefault()
        val tag = locale.toLanguageTag().lowercase(Locale.ROOT)
        return when {
            tag.startsWith("en") -> "en"
            tag.startsWith("zh-cn") || tag.startsWith("zh-sg") || tag.contains("hans") -> "sc"
            else -> "tc"
        }
    }
}
