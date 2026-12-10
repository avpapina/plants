package com.rebloom.app

import com.rebloom.app.data.WateringSchedule
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class WateringScheduleTest {
    private val today = LocalDate.of(2026, 12, 10)

    @Test
    fun overdueAndTodayAreDue() {
        assertTrue(WateringSchedule.isDue("2026-12-09", today))
        assertTrue(WateringSchedule.isDue("2026-12-10", today))
        assertFalse(WateringSchedule.isDue("2026-12-11", today))
    }

    @Test
    fun nextDateIsBasedOnActualWatering() {
        assertEquals(LocalDate.of(2026, 12, 17), WateringSchedule.nextDate(today, 7))
    }

    @Test
    fun nextDateCrossesYearBoundary() {
        assertEquals(LocalDate.of(2027, 1, 2), WateringSchedule.nextDate(LocalDate.of(2026, 12, 31), 2))
    }

    @Test
    fun nextDateCrossesLeapDay() {
        assertEquals(LocalDate.of(2028, 2, 29), WateringSchedule.nextDate(LocalDate.of(2028, 2, 28), 1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroIntervalIsInvalid() {
        WateringSchedule.nextDate(today, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun tooLargeIntervalIsInvalid() {
        WateringSchedule.nextDate(today, 366)
    }
}
