package com.rebloom.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants ORDER BY nextWatering, name") fun observeAll(): Flow<List<Plant>>

    @Query("SELECT * FROM plants WHERE id = :id LIMIT 1") suspend fun findById(id: Long): Plant?

    @Query("SELECT COUNT(*) FROM plants WHERE nextWatering <= :date") suspend fun countDue(date: String): Int

    @Insert suspend fun insert(plant: Plant)

    @Update suspend fun update(plant: Plant)

    @Query("DELETE FROM plants WHERE id = :id") suspend fun delete(id: Long)

    @Query("UPDATE plants SET lastWatered = :today, nextWatering = :next WHERE id = :id")
    suspend fun markWatered(id: Long, today: String, next: String)

    @Query("SELECT * FROM watering_history ORDER BY date DESC, plantId")
    fun observeHistory(): Flow<List<WateringRecord>>

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertWatering(record: WateringRecord): Long
}

@Database(entities = [Plant::class, WateringRecord::class], version = 2, exportSchema = false)
abstract class PlantDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao

    companion object {
        @Volatile private var instance: PlantDatabase? = null

        val MIGRATION_1_2 =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                            CREATE TABLE IF NOT EXISTS watering_history (
                                plantId INTEGER NOT NULL,
                                date TEXT NOT NULL,
                                PRIMARY KEY(plantId, date),
                                FOREIGN KEY(plantId) REFERENCES plants(id) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                        """
                            .trimIndent()
                    )
                    db.execSQL(
                        """
                            INSERT INTO watering_history (plantId, date)
                            SELECT id, lastWatered FROM plants WHERE lastWatered IS NOT NULL
                        """
                            .trimIndent()
                    )
                }
            }

        fun get(context: Context): PlantDatabase = instance
            ?: synchronized(this) {
                instance
                    ?: Room.databaseBuilder(context.applicationContext, PlantDatabase::class.java, "plants.db")
                        .addMigrations(MIGRATION_1_2)
                        .build()
                        .also { instance = it }
            }
    }
}
