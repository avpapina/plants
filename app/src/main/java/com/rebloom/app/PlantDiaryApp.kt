package com.rebloom.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class PlantDiaryApp : Application() {
    override fun onCreate() {
        super.onCreate()
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(
                NotificationChannel(
                    WateringReminder.CHANNEL_ID,
                    "Полив растений",
                    NotificationManager.IMPORTANCE_DEFAULT,
                )
            )
        val work = PeriodicWorkRequestBuilder<WateringReminder>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork("daily_watering_check", ExistingPeriodicWorkPolicy.KEEP, work)
    }
}
