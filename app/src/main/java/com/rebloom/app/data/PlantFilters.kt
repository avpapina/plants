package com.rebloom.app.data

import java.time.LocalDate

enum class PlantStatusFilter(val label: String) {
    ALL("Все"),
    DUE("Нужен полив"),
    UPCOMING("По графику"),
}

object PlantFilters {
    fun apply(
        plants: List<Plant>,
        query: String,
        room: String?,
        status: PlantStatusFilter,
        today: LocalDate,
    ): List<Plant> {
        val search = query.trim()
        return plants.filter { plant ->
            val matchesSearch = search.isEmpty() ||
                listOf(plant.name, plant.species, plant.room).any { it.contains(search, ignoreCase = true) }
            val matchesRoom = room == null || plant.room == room
            val due = WateringSchedule.isDue(plant.nextWatering, today)
            val matchesStatus = when (status) {
                PlantStatusFilter.ALL -> true
                PlantStatusFilter.DUE -> due
                PlantStatusFilter.UPCOMING -> !due
            }
            matchesSearch && matchesRoom && matchesStatus
        }
    }
}
