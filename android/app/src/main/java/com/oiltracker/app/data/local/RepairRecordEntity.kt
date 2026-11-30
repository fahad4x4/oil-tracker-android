package com.oiltracker.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "repair_records",
    indices = [
        Index(value = ["repair_date"])
    ]
)
data class RepairRecordEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "car_name")
    val carName: String,
    @ColumnInfo(name = "repair_type")
    val repairType: String,
    @ColumnInfo(name = "parts_cost")
    val partsCost: Double,
    @ColumnInfo(name = "labor_cost")
    val laborCost: Double,
    @ColumnInfo(name = "repair_date")
    val repairDate: String,
    val mileage: Int?,
    val location: String,
    val notes: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
