package com.oiltracker.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the repair log table without touching existing oil records.
 * The generated SQL matches Room's schema for [RepairRecordEntity] exactly,
 * so Room's post-migration validation passes.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `repair_records` (" +
                "`id` TEXT NOT NULL, " +
                "`car_name` TEXT NOT NULL, " +
                "`repair_type` TEXT NOT NULL, " +
                "`parts_cost` REAL NOT NULL, " +
                "`labor_cost` REAL NOT NULL, " +
                "`repair_date` TEXT NOT NULL, " +
                "`mileage` INTEGER, " +
                "`location` TEXT NOT NULL, " +
                "`notes` TEXT NOT NULL, " +
                "`created_at` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_repair_records_repair_date` " +
                "ON `repair_records` (`repair_date`)"
        )
    }
}
