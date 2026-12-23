package com.pixcontrol.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pixcontrol.app.data.local.entity.MonitoredBankEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MonitoredBankDao {

    @Query("SELECT * FROM monitored_banks ORDER BY displayName ASC")
    fun observeAll(): Flow<List<MonitoredBankEntity>>

    @Query("SELECT * FROM monitored_banks WHERE isEnabled = 1")
    suspend fun getEnabledBanks(): List<MonitoredBankEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(banks: List<MonitoredBankEntity>)

    @Query("UPDATE monitored_banks SET isEnabled = :enabled WHERE packageName = :packageName")
    suspend fun setEnabled(packageName: String, enabled: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(bank: MonitoredBankEntity)
}
