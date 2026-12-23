package com.pixcontrol.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pixcontrol.app.data.local.entity.PixTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PixTransactionDao {

    @Query("SELECT * FROM pix_transactions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<PixTransactionEntity>>

    @Query("SELECT * FROM pix_transactions WHERE timestamp >= :startMillis AND timestamp < :endMillis ORDER BY timestamp DESC")
    fun observeByPeriod(startMillis: Long, endMillis: Long): Flow<List<PixTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoreDuplicate(transaction: PixTransactionEntity): Long

    @Query("UPDATE pix_transactions SET linkedDebtId = :debtId WHERE id = :transactionId")
    suspend fun linkToDebt(transactionId: Long, debtId: Long?)

    @Query("DELETE FROM pix_transactions WHERE id = :transactionId")
    suspend fun deleteById(transactionId: Long)
}
