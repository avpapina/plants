package com.rebloom.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object WateringSchedule {
    fun nextDate(wateredOn: LocalDate, intervalDays: Int): LocalDate {
        require(intervalDays in 1..365)
        return wateredOn.plusDays(intervalDays.toLong())
    }

    fun daysUntil(dueDate: String, today: LocalDate): Long = ChronoUnit.DAYS.between(today, LocalDate.parse(dueDate))

    fun isDue(dueDate: String, today: LocalDate): Boolean = daysUntil(dueDate, today) <= 0
}
