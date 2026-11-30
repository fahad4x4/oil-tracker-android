package com.oiltracker.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RepairRecordDao {

    @Query("SELECT * FROM repair_records ORDER BY repair_date ASC")
    fun observeAll(): Flow<List<RepairRecordEntity>>

    @Query("SELECT * FROM repair_records ORDER BY repair_date ASC")
    suspend fun getAllOnce(): List<RepairRecordEntity>

    @Query("SELECT * FROM repair_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): RepairRecordEntity?

    @Query("SELECT COUNT(*) FROM repair_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: RepairRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<RepairRecordEntity>)

    @Query("DELETE FROM repair_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM repair_records")
    suspend fun clear()
}
