package com.rebloom.app.data

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

object CalendarPlan {
    fun isPlanned(plant: Plant, day: LocalDate, today: LocalDate): Boolean {
        if (day.isBefore(today)) return false
        val next = LocalDate.parse(plant.nextWatering)
        if (next.isBefore(today)) return day == today
        if (day.isBefore(next)) return false
        return ChronoUnit.DAYS.between(next, day) % plant.intervalDays == 0L
    }

    fun daysOfMonth(month: YearMonth): List<LocalDate?> {
        val leading = month.atDay(1).dayOfWeek.value - 1
        val days = List<LocalDate?>(leading) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
        return days + List<LocalDate?>((7 - days.size % 7) % 7) { null }
    }
}
