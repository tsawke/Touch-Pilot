package com.touchpilot.calendaragent

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.net.Uri
import android.provider.CalendarContract
import android.util.Log
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.TimeZone

class CalendarRepository(private val contentResolver: ContentResolver) {

    private fun getPrimaryCalendarId(): Long? {
        val uri: Uri = CalendarContract.Calendars.CONTENT_URI
        val projection =
                arrayOf(
                        CalendarContract.Calendars._ID,
                        CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
                        CalendarContract.Calendars.IS_PRIMARY
                )
        val selection = "(${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?)"
        val selectionArgs = arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString())

        contentResolver.query(uri, projection, selection, selectionArgs, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idIdx = cursor.getColumnIndex(CalendarContract.Calendars._ID)
                return cursor.getLong(idIdx)
            }
        }
        return null
    }

    fun insertEvents(events: List<AppEvent>): List<Long> {
        val calendarId = getPrimaryCalendarId() ?: return emptyList()
        val createdIds = mutableListOf<Long>()

        for (event in events) {
            try {
                val values =
                        ContentValues().apply {
                            put(CalendarContract.Events.TITLE, event.title)
                            put(CalendarContract.Events.DESCRIPTION, event.description)
                            put(CalendarContract.Events.EVENT_LOCATION, event.location)
                            put(CalendarContract.Events.CALENDAR_ID, calendarId)

                            if (event.all_day) {
                                put(CalendarContract.Events.ALL_DAY, 1)
                                put(CalendarContract.Events.EVENT_TIMEZONE, "UTC")

                                val startMillis = parseTime(event.start)
                                val startLocalDate =
                                        Instant.ofEpochMilli(startMillis)
                                                .atZone(ZoneOffset.UTC)
                                                .toLocalDate()
                                val utcStart =
                                        startLocalDate
                                                .atStartOfDay(ZoneOffset.UTC)
                                                .toInstant()
                                                .toEpochMilli()

                                put(CalendarContract.Events.DTSTART, utcStart)
                                put(CalendarContract.Events.DTEND, utcStart + 86400000) // +24h
                            } else {
                                put(CalendarContract.Events.DTSTART, parseTime(event.start))
                                if (event.end.isNotEmpty()) {
                                    put(CalendarContract.Events.DTEND, parseTime(event.end))
                                }
                                put(
                                        CalendarContract.Events.EVENT_TIMEZONE,
                                        TimeZone.getDefault().id
                                )
                            }

                            if (!event.recurrence.isNullOrEmpty()) {
                                put(CalendarContract.Events.RRULE, event.recurrence)
                            }
                        }

                val uri = contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
                val eventId = uri?.lastPathSegment?.toLongOrNull()

                if (eventId != null) {
                    createdIds.add(eventId)
                    event.reminders?.forEach { reminder ->
                        val reminderValues =
                                ContentValues().apply {
                                    put(CalendarContract.Reminders.MINUTES, reminder.minutes)
                                    put(CalendarContract.Reminders.EVENT_ID, eventId)
                                    put(
                                            CalendarContract.Reminders.METHOD,
                                            CalendarContract.Reminders.METHOD_ALERT
                                    )
                                }
                        contentResolver.insert(
                                CalendarContract.Reminders.CONTENT_URI,
                                reminderValues
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("CalendarRepository", "Error inserting event", e)
            }
        }
        return createdIds
    }

    fun deleteEvents(eventIds: List<Long>): Int {
        var count = 0
        for (id in eventIds) {
            val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, id)
            count += contentResolver.delete(uri, null, null)
        }
        return count
    }

    private fun parseTime(isoString: String): Long {
        return try {
            val normalized = isoString.replace(" ", "T")
            try {
                OffsetDateTime.parse(normalized).toInstant().toEpochMilli()
            } catch (e: Exception) {
                LocalDateTime.parse(normalized)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
            }
        } catch (e: Exception) {
            Log.e("CalendarRepository", "Failed to parse date: $isoString", e)
            System.currentTimeMillis()
        }
    }
}
