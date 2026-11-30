package com.oiltracker.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [OilRecordEntity::class, RepairRecordEntity::class],
    version = 2,
    exportSchema = true
)
abstract class OilDatabase : RoomDatabase() {

    abstract fun oilRecordDao(): OilRecordDao

    abstract fun repairRecordDao(): RepairRecordDao

    companion object {
        @Volatile
        private var instance: OilDatabase? = null

        fun get(context: Context): OilDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    OilDatabase::class.java,
                    "oil_tracker.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
