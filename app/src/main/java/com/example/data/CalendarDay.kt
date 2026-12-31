package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * API 24-safe local calendar date representation (YYYY-MM-DD).
 * Avoids java.time so the app runs cleanly on Android 7.0+ without desugaring.
 */
data class CalendarDay(
    val year: Int,
    val month: Int, // 1..12
    val dayOfMonth: Int // 1..31
) : Comparable<CalendarDay> {

    fun toIsoString(): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, dayOfMonth)

    fun toCalendar(timeZone: TimeZone = TimeZone.getDefault()): Calendar =
        Calendar.getInstance(timeZone).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 12) // Midday avoids DST transition edge cases
        }

    fun minusDays(days: Int, timeZone: TimeZone = TimeZone.getDefault()): CalendarDay {
        val cal = toCalendar(timeZone)
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return CalendarDay(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun shortWeekdayLabel(
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val formatter = SimpleDateFormat("EEE", locale).apply {
            this.timeZone = timeZone
        }
        return formatter.format(toCalendar(timeZone).time)
    }

    fun fullDisplayDate(
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val formatter = SimpleDateFormat("EEEE, MMM d", locale).apply {
            this.timeZone = timeZone
        }
        return formatter.format(toCalendar(timeZone).time)
    }

    fun dayNumberLabel(): String = dayOfMonth.toString()

    override fun compareTo(other: CalendarDay): Int =
        compareValuesBy(this, other, CalendarDay::year, CalendarDay::month, CalendarDay::dayOfMonth)

    companion object {
        fun fromEpochMillis(
            epochMillis: Long,
            timeZone: TimeZone = TimeZone.getDefault()
        ): CalendarDay {
            val cal = Calendar.getInstance(timeZone).apply {
                timeInMillis = epochMillis
            }
            return CalendarDay(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun parseIso(iso: String): CalendarDay? {
            val parts = iso.split("-")
            if (parts.size != 3) return null
            val year = parts[0].toIntOrNull() ?: return null
            val month = parts[1].toIntOrNull() ?: return null
            val day = parts[2].toIntOrNull() ?: return null
            if (year !in 1970..9999 || month !in 1..12 || day !in 1..31) return null
            val candidate = CalendarDay(year, month, day)
            // Verify calendar did not silently roll over (e.g., Feb 30 -> Mar 2)
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                isLenient = false
                clear()
                set(year, month - 1, day, 12, 0, 0)
            }
            return try {
                cal.time
                candidate
            } catch (_: IllegalArgumentException) {
                null
            }
        }

        fun lastSevenDays(
            today: CalendarDay,
            timeZone: TimeZone = TimeZone.getDefault()
        ): List<CalendarDay> = (6 downTo 0).map { offset ->
            today.minusDays(offset, timeZone)
        }

        /**
         * Milliseconds until the start of the next local calendar day (+100ms cushion).
         */
        fun millisUntilNextMidnight(
            nowMillis: Long,
            timeZone: TimeZone = TimeZone.getDefault()
        ): Long {
            val cal = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, 1)
            }
            return (cal.timeInMillis - nowMillis + 100L).coerceAtLeast(1_000L)
        }
    }
}
