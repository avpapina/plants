package com.rebloom.app

import com.rebloom.app.data.CalendarPlan
import com.rebloom.app.data.Plant
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.*
import org.junit.Test

class CalendarPlanTest {
    private val today = LocalDate.of(2026, 12, 10)
    private val plant = Plant(1, "Фикус", "", "", "", 7, "2026-12-12")

    @Test
    fun projectedDatesRepeatAtInterval() {
        assertFalse(CalendarPlan.isPlanned(plant, today, today))
        assertTrue(CalendarPlan.isPlanned(plant, LocalDate.of(2026, 12, 12), today))
        assertTrue(CalendarPlan.isPlanned(plant, LocalDate.of(2026, 12, 19), today))
        assertFalse(CalendarPlan.isPlanned(plant, LocalDate.of(2026, 12, 20), today))
        assertTrue(CalendarPlan.isPlanned(plant, LocalDate.of(2027, 1, 2), today))
    }

    @Test
    fun overdueIsOnlyShownTodayUntilWatered() {
        val overdue = plant.copy(nextWatering = "2026-12-01")
        assertTrue(CalendarPlan.isPlanned(overdue, today, today))
        assertFalse(CalendarPlan.isPlanned(overdue, today.minusDays(1), today))
        assertFalse(CalendarPlan.isPlanned(overdue, today.plusDays(7), today))
    }

    @Test
    fun completedPlantUsesNewDate() {
        val watered = plant.copy(lastWatered = today.toString(), nextWatering = "2026-12-17")
        assertFalse(CalendarPlan.isPlanned(watered, today, today))
        assertTrue(CalendarPlan.isPlanned(watered, today.plusDays(7), today))
    }

    @Test
    fun calendarGridStartsOnMondayAndHandlesLeapDay() {
        val month = YearMonth.of(2028, 2)
        val grid = CalendarPlan.daysOfMonth(month)
        assertEquals(0, grid.size % 7)
        assertNull(grid.first())
        assertEquals(month.atDay(1), grid[1])
        assertEquals(29, grid.filterNotNull().size)
        assertEquals(month.atEndOfMonth(), grid.filterNotNull().last())
    }
}
