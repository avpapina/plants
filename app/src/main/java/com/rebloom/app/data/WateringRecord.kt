package com.rebloom.app.data

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "watering_history",
    primaryKeys = ["plantId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = Plant::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
)
data class WateringRecord(val plantId: Long, val date: String)
