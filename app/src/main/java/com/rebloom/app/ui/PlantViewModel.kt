package com.rebloom.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.rebloom.app.data.Plant
import com.rebloom.app.data.PlantDatabase
import com.rebloom.app.data.WateringRecord
import com.rebloom.app.data.WateringSchedule
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlantViewModel(application: Application) : AndroidViewModel(application) {
    private val database = PlantDatabase.get(application)
    private val dao = database.plantDao()

    val plants = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val history = dao.observeHistory().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(plant: Plant) = viewModelScope.launch {
        if (plant.id == 0L) {
            dao.insert(plant)
        } else {
            database.withTransaction {
                val current = dao.findById(plant.id) ?: return@withTransaction
                val nextDate = if (current.lastWatered != plant.lastWatered) {
                    current.lastWatered?.let {
                        WateringSchedule.nextDate(LocalDate.parse(it), plant.intervalDays).toString()
                    } ?: plant.nextWatering
                } else plant.nextWatering
                dao.update(plant.copy(lastWatered = current.lastWatered, nextWatering = nextDate))
            }
        }
    }

    fun water(plant: Plant, today: LocalDate = LocalDate.now()) = viewModelScope.launch {
        database.withTransaction {
            val current = dao.findById(plant.id) ?: return@withTransaction
            val date = today.toString()
            val inserted = dao.insertWatering(WateringRecord(current.id, date))
            if (inserted != -1L) {
                val next = WateringSchedule.nextDate(today, current.intervalDays)
                dao.markWatered(current.id, date, next.toString())
            }
        }
    }

    fun delete(plant: Plant) = viewModelScope.launch { dao.delete(plant.id) }
}
