package com.oiltracker.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "oil_records",
    indices = [
        Index(value = ["change_date"]),
        Index(value = ["mileage"])
    ]
)
data class OilRecordEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "car_name")
    val carName: String,
    val mileage: Int,
    @ColumnInfo(name = "oil_type")
    val oilType: String,
    @ColumnInfo(name = "oil_brand")
    val oilBrand: String,
    @ColumnInfo(name = "change_date")
    val changeDate: String,
    @ColumnInfo(name = "next_change_date")
    val nextChangeDate: String?,
    val cost: Double,
    @ColumnInfo(name = "service_location")
    val serviceLocation: String,
    val notes: String,
    @ColumnInfo(name = "distance_from_last")
    val distanceFromLast: Int,
    @ColumnInfo(name = "filter_changed")
    val filterChanged: Boolean,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
