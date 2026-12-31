package com.happymax.materialcalendar.data.holiday

import com.happymax.materialcalendar.data.model.HolidayData
import com.happymax.materialcalendar.data.model.HolidayDay
import com.happymax.materialcalendar.data.model.HolidayRegion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

/**
 * Multi-region holiday sources ported directly from FluentCalendar:
 * - Mainland China: NateScarlet/holiday-cn (multi-CDN jsDelivr/fastly/gcore/raw race)
 * - Hong Kong SAR: Hong Kong Gov 1823 public holiday iCal
 * - Macao SAR: Macao Gov portal public holiday iCal
 * - Taiwan: ruyut/TaiwanCalendar (multi-CDN race)
 */
object HolidaySources {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(18, TimeUnit.SECONDS)
        .build()

    private val trailingNoteRegex = Regex("""\s*[(（][^）)]*[)）]\s*$""")
    private val compactDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    suspend fun fetch(region: HolidayRegion, year: Int, contentLang: String): List<HolidayData>? {
        return when (region) {
            HolidayRegion.CHINA -> fetchChina(year)
            HolidayRegion.TAIWAN -> fetchTaiwan(year)
            HolidayRegion.HONG_KONG -> fetchHongKong(contentLang)
            HolidayRegion.MACAU -> fetchMacau(contentLang)
        }
    }

    private suspend fun fetchChina(year: Int): List<HolidayData>? {
        val urls = githubMirrors("NateScarlet/holiday-cn", "master", "$year.json")
        val data = fetchFirstValid(urls) { body ->
            runCatching {
                val parsed = json.decodeFromString<HolidayData>(body)
                if (parsed.year == year && parsed.days.isNotEmpty()) parsed else null
            }.getOrNull()
        }
        return data?.let { listOf(it) }
    }

    @Serializable
    private data class TaiwanDayDto(
        val date: String = "",
        @SerialName("isHoliday")
        val isHoliday: Boolean = false,
        val description: String = "",
    )

    private suspend fun fetchTaiwan(year: Int): List<HolidayData>? {
        val urls = githubMirrors("ruyut/TaiwanCalendar", "master", "data/$year.json")
        val data = fetchFirstValid(urls) { body ->
            runCatching {
                val items = json.decodeFromString<List<TaiwanDayDto>>(body)
                if (items.isEmpty()) return@runCatching null
                val days = mutableListOf<HolidayDay>()
                for (item in items) {
                    if (item.description.isBlank()) continue
                    val parsedDate = runCatching {
                        LocalDate.parse(item.date, compactDateFormatter)
                    }.getOrNull() ?: continue
                    days.add(
                        HolidayDay(
                            name = item.description.trim(),
                            date = parsedDate.toString(),
                            isOffDay = item.isHoliday,
                        )
                    )
                }
                HolidayData(year = year, days = days)
            }.getOrNull()
        }
        return data?.let { listOf(it) }
    }

    private suspend fun fetchHongKong(contentLang: String): List<HolidayData>? {
        val code = when (contentLang) {
            "en" -> "en"
            "sc" -> "sc"
            else -> "tc"
        }
        val urls = listOf("https://www.1823.gov.hk/common/ical/$code.ics")
        return fetchFirstValid(urls) { body -> icsToHolidayData(body, isMacau = false) }
    }

    private suspend fun fetchMacau(contentLang: String): List<HolidayData>? {
        val code = when (contentLang) {
            "en" -> "en"
            "sc" -> "zh-hans"
            else -> "zh-hant"
        }
        val urls = listOf("https://www.gov.mo/$code/public-holidays/ical/")
        return fetchFirstValid(urls) { body -> icsToHolidayData(body, isMacau = true) }
    }

    internal fun icsToHolidayData(text: String, isMacau: Boolean): List<HolidayData>? {
        val events = IcsParser.parse(text)
        if (events.isEmpty()) return null

        val daysByYear = linkedMapOf<Int, MutableList<HolidayDay>>()
        for (ev in events) {
            if (ev.isCancelled || ev.summary.isBlank()) continue
            var name = ev.summary
            if (isMacau) {
                if (!ev.isAllDay) continue
                if (name.contains("豁免") || name.contains("exempt", ignoreCase = true)) continue
                name = trailingNoteRegex.replace(name, "").ifBlank { ev.summary }
            }

            var cursor = ev.start.toLocalDate()
            val endExclusiveDate = ev.endExclusive.toLocalDate()
            var guard = 0
            while (cursor.isBefore(endExclusiveDate) && guard < 31) {
                val list = daysByYear.getOrPut(cursor.year) { mutableListOf() }
                val iso = cursor.toString()
                if (list.none { it.date == iso && it.name == name }) {
                    list.add(HolidayDay(name = name, date = iso, isOffDay = true))
                }
                cursor = cursor.plusDays(1)
                guard++
            }
        }

        if (daysByYear.isEmpty()) return null
        return daysByYear.entries
            .sortedBy { it.key }
            .map { (yr, list) ->
                HolidayData(
                    year = yr,
                    days = list.sortedBy { it.date },
                )
            }
    }

    private fun githubMirrors(repo: String, branch: String, path: String): List<String> = listOf(
        "https://cdn.jsdelivr.net/gh/$repo@$branch/$path",
        "https://fastly.jsdelivr.net/gh/$repo@$branch/$path",
        "https://gcore.jsdelivr.net/gh/$repo@$branch/$path",
        "https://raw.githubusercontent.com/$repo/$branch/$path",
    )

    private suspend fun <T : Any> fetchFirstValid(
        urls: List<String>,
        parser: (String) -> T?,
    ): T? = coroutineScope {
        val jobs = urls.map { url ->
            async(Dispatchers.IO) {
                val text = downloadText(url) ?: return@async null
                parser(text)
            }
        }.toMutableList()

        var winner: T? = null
        while (jobs.isNotEmpty() && winner == null) {
            val (finishedJob, value) = select {
                jobs.forEach { job ->
                    job.onAwait { res -> job to res }
                }
            }
            jobs.remove(finishedJob)
            if (value != null) {
                winner = value
                jobs.forEach { it.cancel() }
            }
        }
        winner
    }

    suspend fun downloadText(url: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "MaterialCalendar/1.0 (Android; ref FluentCalendar)")
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()
            }
        }.getOrNull()
    }

    /**
     * Built-in offline fallback for Mainland China statutory holidays (2025-2027)
     * so first launch or offline devices still show accurate holiday & makeup workday indicators.
     */
    fun getOfflineFallback(region: HolidayRegion, year: Int): HolidayData? {
        if (region != HolidayRegion.CHINA) return null
        return when (year) {
            2025 -> HolidayData(
                year = 2025,
                days = listOf(
                    HolidayDay("元旦", "2025-01-01", true),
                    HolidayDay("春节", "2025-01-26", false),
                    HolidayDay("春节", "2025-01-28", true),
                    HolidayDay("春节", "2025-01-29", true),
                    HolidayDay("春节", "2025-01-30", true),
                    HolidayDay("春节", "2025-01-31", true),
                    HolidayDay("春节", "2025-02-01", true),
                    HolidayDay("春节", "2025-02-02", true),
                    HolidayDay("春节", "2025-02-03", true),
                    HolidayDay("春节", "2025-02-04", true),
                    HolidayDay("春节", "2025-02-08", false),
                    HolidayDay("清明节", "2025-04-04", true),
                    HolidayDay("清明节", "2025-04-05", true),
                    HolidayDay("清明节", "2025-04-06", true),
                    HolidayDay("劳动节", "2025-04-27", false),
                    HolidayDay("劳动节", "2025-05-01", true),
                    HolidayDay("劳动节", "2025-05-02", true),
                    HolidayDay("劳动节", "2025-05-03", true),
                    HolidayDay("劳动节", "2025-05-04", true),
                    HolidayDay("劳动节", "2025-05-05", true),
                    HolidayDay("端午节", "2025-05-31", true),
                    HolidayDay("端午节", "2025-06-01", true),
                    HolidayDay("端午节", "2025-06-02", true),
                    HolidayDay("国庆节、中秋节", "2025-09-28", false),
                    HolidayDay("国庆节、中秋节", "2025-10-01", true),
                    HolidayDay("国庆节、中秋节", "2025-10-02", true),
                    HolidayDay("国庆节、中秋节", "2025-10-03", true),
                    HolidayDay("国庆节、中秋节", "2025-10-04", true),
                    HolidayDay("国庆节、中秋节", "2025-10-05", true),
                    HolidayDay("国庆节、中秋节", "2025-10-06", true),
                    HolidayDay("国庆节、中秋节", "2025-10-07", true),
                    HolidayDay("国庆节、中秋节", "2025-10-08", true),
                    HolidayDay("国庆节、中秋节", "2025-10-11", false),
                )
            )
            2026 -> HolidayData(
                year = 2026,
                days = listOf(
                    HolidayDay("元旦", "2026-01-01", true),
                    HolidayDay("元旦", "2026-01-02", true),
                    HolidayDay("元旦", "2026-01-03", true),
                    HolidayDay("元旦", "2026-01-04", false),
                    HolidayDay("春节", "2026-02-14", false),
                    HolidayDay("春节", "2026-02-15", true),
                    HolidayDay("春节", "2026-02-16", true),
                    HolidayDay("春节", "2026-02-17", true),
                    HolidayDay("春节", "2026-02-18", true),
                    HolidayDay("春节", "2026-02-19", true),
                    HolidayDay("春节", "2026-02-20", true),
                    HolidayDay("春节", "2026-02-21", true),
                    HolidayDay("春节", "2026-02-22", true),
                    HolidayDay("春节", "2026-02-23", true),
                    HolidayDay("春节", "2026-02-28", false),
                    HolidayDay("清明节", "2026-04-04", true),
                    HolidayDay("清明节", "2026-04-05", true),
                    HolidayDay("清明节", "2026-04-06", true),
                    HolidayDay("劳动节", "2026-05-01", true),
                    HolidayDay("劳动节", "2026-05-02", true),
                    HolidayDay("劳动节", "2026-05-03", true),
                    HolidayDay("劳动节", "2026-05-04", true),
                    HolidayDay("劳动节", "2026-05-05", true),
                    HolidayDay("劳动节", "2026-05-09", false),
                    HolidayDay("端午节", "2026-06-19", true),
                    HolidayDay("端午节", "2026-06-20", true),
                    HolidayDay("端午节", "2026-06-21", true),
                    HolidayDay("中秋节", "2026-09-25", true),
                    HolidayDay("中秋节", "2026-09-26", true),
                    HolidayDay("中秋节", "2026-09-27", true),
                    HolidayDay("国庆节", "2026-09-20", false),
                    HolidayDay("国庆节", "2026-10-01", true),
                    HolidayDay("国庆节", "2026-10-02", true),
                    HolidayDay("国庆节", "2026-10-03", true),
                    HolidayDay("国庆节", "2026-10-04", true),
                    HolidayDay("国庆节", "2026-10-05", true),
                    HolidayDay("国庆节", "2026-10-06", true),
                    HolidayDay("国庆节", "2026-10-07", true),
                    HolidayDay("国庆节", "2026-10-10", false),
                )
            )
            2027 -> HolidayData(
                year = 2027,
                days = listOf(
                    HolidayDay("元旦", "2027-01-01", true),
                    HolidayDay("元旦", "2027-01-02", true),
                    HolidayDay("元旦", "2027-01-03", true),
                    HolidayDay("春节", "2027-02-05", true),
                    HolidayDay("春节", "2027-02-06", true),
                    HolidayDay("春节", "2027-02-07", true),
                    HolidayDay("春节", "2027-02-08", true),
                    HolidayDay("春节", "2027-02-09", true),
                    HolidayDay("春节", "2027-02-10", true),
                    HolidayDay("春节", "2027-02-11", true),
                    HolidayDay("清明节", "2027-04-04", true),
                    HolidayDay("清明节", "2027-04-05", true),
                    HolidayDay("劳动节", "2027-05-01", true),
                    HolidayDay("劳动节", "2027-05-02", true),
                    HolidayDay("劳动节", "2027-05-03", true),
                    HolidayDay("端午节", "2027-06-09", true),
                    HolidayDay("中秋节", "2027-09-15", true),
                    HolidayDay("国庆节", "2027-10-01", true),
                    HolidayDay("国庆节", "2027-10-02", true),
                    HolidayDay("国庆节", "2027-10-03", true),
                    HolidayDay("国庆节", "2027-10-04", true),
                    HolidayDay("国庆节", "2027-10-05", true),
                    HolidayDay("国庆节", "2027-10-06", true),
                    HolidayDay("国庆节", "2027-10-07", true),
                )
            )
            else -> null
        }
    }
}
