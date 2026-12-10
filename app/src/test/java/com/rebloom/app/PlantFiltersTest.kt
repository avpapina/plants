package com.rebloom.app

import com.rebloom.app.data.Plant
import com.rebloom.app.data.PlantFilters
import com.rebloom.app.data.PlantStatusFilter
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PlantFiltersTest {
    private val today = LocalDate.of(2026, 12, 10)
    private val ficus = Plant(1, "Фикус", "Бенджамина", "Кухня", "", 7, "2026-12-10")
    private val aloe = Plant(2, "Алоэ", "Суккулент", "Спальня", "", 14, "2026-12-15")
    private val palm = Plant(3, "Пальма", "Арековая", "Кухня", "", 5, "2026-12-07")
    private val plants = listOf(ficus, aloe, palm)

    @Test
    fun searchIgnoresCaseAndSpaces() {
        assertEquals(listOf(ficus), PlantFilters.apply(plants, " ФИКУС ", null, PlantStatusFilter.ALL, today))
        assertEquals(listOf(aloe), PlantFilters.apply(plants, "суккулент", null, PlantStatusFilter.ALL, today))
        assertEquals(listOf(ficus, palm), PlantFilters.apply(plants, "кухня", null, PlantStatusFilter.ALL, today))
    }

    @Test
    fun dueFilterIncludesOverdue() {
        assertEquals(listOf(ficus, palm), PlantFilters.apply(plants, "", null, PlantStatusFilter.DUE, today))
        assertEquals(listOf(aloe), PlantFilters.apply(plants, "", null, PlantStatusFilter.UPCOMING, today))
    }

    @Test
    fun filtersCombine() {
        assertEquals(listOf(palm), PlantFilters.apply(plants, "пальма", "Кухня", PlantStatusFilter.DUE, today))
        assertTrue(PlantFilters.apply(plants, "алоэ", "Кухня", PlantStatusFilter.ALL, today).isEmpty())
    }

    @Test
    fun emptyFiltersReturnAll() {
        assertEquals(plants, PlantFilters.apply(plants, "", null, PlantStatusFilter.ALL, today))
    }
}
