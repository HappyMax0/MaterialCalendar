package com.happymax.materialcalendar.data.sync

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.happymax.materialcalendar.data.holiday.HolidaySources
import com.happymax.materialcalendar.data.holiday.IcsParser
import com.happymax.materialcalendar.data.model.CalendarEvent
import com.happymax.materialcalendar.data.model.IcsSubscription
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class CalendarSyncState(
    val hasCalendarPermission: Boolean = false,
    val isSyncing: Boolean = false,
    val lastSyncedAt: LocalDateTime? = null,
    val syncedEventCount: Int = 0,
    val eventsByDate: Map<LocalDate, List<CalendarEvent>> = emptyMap(),
    val errorMessage: String? = null,
)

class CalendarSyncRepository(private val context: Context) {

    private val _syncState = MutableStateFlow(
        CalendarSyncState(hasCalendarPermission = checkPermission())
    )
    val syncState: StateFlow<CalendarSyncState> = _syncState.asStateFlow()

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun checkPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun refreshPermissionState() {
        _syncState.value = _syncState.value.copy(hasCalendarPermission = checkPermission())
    }

    fun getEventsForDate(date: LocalDate): List<CalendarEvent> {
        return _syncState.value.eventsByDate[date].orEmpty()
    }

    suspend fun syncAll(
        includeDeviceCalendars: Boolean,
        subscriptions: List<IcsSubscription>,
    ) {
        val hasPerm = checkPermission()
        _syncState.value = _syncState.value.copy(
            hasCalendarPermission = hasPerm,
            isSyncing = true,
            errorMessage = null,
        )

        val collected = mutableListOf<CalendarEvent>()
        val errors = mutableListOf<String>()

        if (includeDeviceCalendars && hasPerm) {
            runCatching {
                collected.addAll(queryDeviceCalendarEvents())
            }.onFailure {
                errors.add(it.message ?: "Device calendar sync error")
            }
        }

        for (sub in subscriptions.filter { it.enabled && it.url.isNotBlank() }) {
            runCatching {
                val icsText = HolidaySources.downloadText(sub.url)
                if (icsText != null) {
                    val parsed = IcsParser.parse(icsText)
                    for (ev in parsed) {
                        if (ev.isCancelled) continue
                        collected.add(
                            CalendarEvent(
                                id = "ics_${sub.id}_${ev.uid}",
                                title = ev.summary,
                                description = ev.description,
                                location = ev.location,
                                start = ev.start,
                                end = ev.endExclusive,
                                isAllDay = ev.isAllDay,
                                source = "ICS",
                                calendarName = sub.name,
                            )
                        )
                    }
                }
            }.onFailure {
                errors.add("${sub.name}: ${it.message}")
            }
        }

        val indexed = buildDateIndex(collected)
        _syncState.value = _syncState.value.copy(
            hasCalendarPermission = hasPerm,
            isSyncing = false,
            lastSyncedAt = LocalDateTime.now(),
            syncedEventCount = collected.size,
            eventsByDate = indexed,
            errorMessage = errors.firstOrNull(),
        )
    }

    private suspend fun queryDeviceCalendarEvents(): List<CalendarEvent> = withContext(Dispatchers.IO) {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val fromMillis = today.withDayOfYear(1).minusYears(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val toMillis = today.withDayOfYear(1).plusYears(2).atStartOfDay(zone).toInstant().toEpochMilli()

        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, fromMillis)
        ContentUris.appendId(uriBuilder, toMillis)

        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.DESCRIPTION,
            CalendarContract.Instances.EVENT_LOCATION,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_TYPE,
            CalendarContract.Instances.DISPLAY_COLOR,
        )

        val events = mutableListOf<CalendarEvent>()
        context.contentResolver.query(
            uriBuilder.build(),
            projection,
            "${CalendarContract.Instances.VISIBLE} = 1",
            null,
            "${CalendarContract.Instances.BEGIN} ASC",
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0).toString()
                val title = cursor.getString(1).orEmpty()
                val description = cursor.getString(2).orEmpty()
                val location = cursor.getString(3).orEmpty()
                val beginMs = cursor.getLong(4)
                val endMs = cursor.getLong(5)
                val allDay = cursor.getInt(6) == 1
                val calName = cursor.getString(7).orEmpty()
                val accountType = cursor.getString(8).orEmpty()
                val color = if (!cursor.isNull(9)) cursor.getInt(9).toLong() and 0xFFFFFFFFL else null

                val targetZone = if (allDay) ZoneId.of("UTC") else zone
                val startDt = Instant.ofEpochMilli(beginMs).atZone(targetZone).toLocalDateTime()
                val endDt = Instant.ofEpochMilli(endMs).atZone(targetZone).toLocalDateTime()

                val sourceLabel = when {
                    accountType.contains("google", ignoreCase = true) -> "Google"
                    accountType.contains("samsung", ignoreCase = true) -> "Samsung"
                    accountType.contains("microsoft", ignoreCase = true) ||
                        accountType.contains("exchange", ignoreCase = true) ||
                        accountType.contains("outlook", ignoreCase = true) -> "Microsoft"
                    else -> "Local"
                }

                events.add(
                    CalendarEvent(
                        id = "sys_${id}_$beginMs",
                        title = title,
                        description = description,
                        location = location,
                        start = startDt,
                        end = endDt,
                        isAllDay = allDay,
                        source = sourceLabel,
                        calendarName = calName,
                        colorArgb = color,
                    )
                )
            }
        }
        events
    }

    private fun buildDateIndex(events: List<CalendarEvent>): Map<LocalDate, List<CalendarEvent>> {
        val index = hashMapOf<LocalDate, MutableList<CalendarEvent>>()
        for (ev in events) {
            val startDate = ev.start.toLocalDate()
            val lastDate = if (!ev.end.isAfter(ev.start)) {
                startDate
            } else if (ev.end.hour == 0 && ev.end.minute == 0 && ev.end.second == 0) {
                ev.end.toLocalDate().minusDays(1)
            } else {
                ev.end.toLocalDate()
            }

            var cursor = startDate
            var guard = 0
            while (!cursor.isAfter(lastDate) && guard < 90) {
                index.getOrPut(cursor) { mutableListOf() }.add(ev)
                cursor = cursor.plusDays(1)
                guard++
            }
        }
        index.values.forEach { list ->
            list.sortWith(compareByDescending<CalendarEvent> { it.isAllDay }.thenBy { it.start })
        }
        return index
    }

    fun formatEventTimeSummary(event: CalendarEvent, allDayLabel: String): String {
        val base = if (event.isAllDay) {
            allDayLabel
        } else {
            "${event.start.format(timeFormatter)} – ${event.end.format(timeFormatter)}"
        }
        return if (event.location.isNotBlank()) "$base · ${event.location}" else base
    }
}
