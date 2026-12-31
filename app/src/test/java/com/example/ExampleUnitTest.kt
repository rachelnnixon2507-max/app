package com.example

import com.example.data.CalendarDay
import com.example.data.MinuteInputError
import com.example.data.MinuteValidationResult
import com.example.data.validateWholeMinutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ExampleUnitTest {

    @Test
    fun `validateWholeMinutes accepts valid whole numbers from 1 to 1440`() {
        assertEquals(MinuteValidationResult.Valid(1), validateWholeMinutes("1"))
        assertEquals(MinuteValidationResult.Valid(18), validateWholeMinutes(" 18 "))
        assertEquals(MinuteValidationResult.Valid(1440), validateWholeMinutes("1440"))
    }

    @Test
    fun `validateWholeMinutes rejects blank decimals letters and out of range`() {
        assertEquals(
            MinuteValidationResult.Invalid(MinuteInputError.REQUIRED),
            validateWholeMinutes("")
        )
        assertEquals(
            MinuteValidationResult.Invalid(MinuteInputError.REQUIRED),
            validateWholeMinutes("   ")
        )
        assertEquals(
            MinuteValidationResult.Invalid(MinuteInputError.NOT_WHOLE_NUMBER),
            validateWholeMinutes("12.5")
        )
        assertEquals(
            MinuteValidationResult.Invalid(MinuteInputError.NOT_WHOLE_NUMBER),
            validateWholeMinutes("1,000")
        )
        assertEquals(
            MinuteValidationResult.Invalid(MinuteInputError.NOT_WHOLE_NUMBER),
            validateWholeMinutes("abc")
        )
        assertEquals(
            MinuteValidationResult.Invalid(MinuteInputError.OUT_OF_RANGE),
            validateWholeMinutes("0")
        )
        assertEquals(
            MinuteValidationResult.Invalid(MinuteInputError.OUT_OF_RANGE),
            validateWholeMinutes("-10")
        )
        assertEquals(
            MinuteValidationResult.Invalid(MinuteInputError.OUT_OF_RANGE),
            validateWholeMinutes("1441")
        )
        assertEquals(
            MinuteValidationResult.Invalid(MinuteInputError.OUT_OF_RANGE),
            validateWholeMinutes("9999999999999")
        )
    }

    @Test
    fun `calendar day parses valid iso and rejects impossible dates`() {
        assertNotNull(CalendarDay.parseIso("2026-12-31"))
        assertNull(CalendarDay.parseIso("2026-02-30"))
        assertNull(CalendarDay.parseIso("invalid"))
    }

    @Test
    fun `lastSevenDays returns oldest to newest ending on today`() {
        val tz = TimeZone.getTimeZone("UTC")
        val today = CalendarDay(2026, 12, 31)
        val days = CalendarDay.lastSevenDays(today, tz)
        assertEquals(7, days.size)
        assertEquals("2026-12-25", days.first().toIsoString())
        assertEquals("2026-12-31", days.last().toIsoString())
    }

    @Test
    fun `millisUntilNextMidnight computes positive delay to next day`() {
        val tz = TimeZone.getTimeZone("UTC")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 31, 23, 55, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val delay = CalendarDay.millisUntilNextMidnight(cal.timeInMillis, tz)
        assertTrue(delay >= 300_000L)
        assertTrue(delay <= 301_000L)
    }
}
