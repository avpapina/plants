package com.rebloom.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val species: String,
    val room: String,
    val notes: String,
    val intervalDays: Int,
    val nextWatering: String,
    val lastWatered: String? = null,
    val photoUri: String? = null,
)
