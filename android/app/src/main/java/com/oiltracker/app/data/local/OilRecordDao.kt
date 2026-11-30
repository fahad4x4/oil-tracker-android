package com.oiltracker.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OilRecordDao {

    @Query("SELECT * FROM oil_records ORDER BY change_date ASC, mileage ASC")
    fun observeAll(): Flow<List<OilRecordEntity>>

    @Query("SELECT * FROM oil_records ORDER BY change_date ASC, mileage ASC")
    suspend fun getAllOnce(): List<OilRecordEntity>

    @Query("SELECT * FROM oil_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): OilRecordEntity?

    @Query("SELECT COUNT(*) FROM oil_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: OilRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<OilRecordEntity>)

    @Query("DELETE FROM oil_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM oil_records")
    suspend fun clear()
}
