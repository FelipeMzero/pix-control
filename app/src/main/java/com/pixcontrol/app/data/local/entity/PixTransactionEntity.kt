package com.pixcontrol.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class PixType {
    RECEIVED,
    SENT
}

@Entity(
    tableName = "pix_transactions",
    indices = [
        Index(value = ["dedupHash"], unique = true),
        Index(value = ["timestamp"])
    ]
)
data class PixTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: PixType,
    val amountCents: Long,
    val counterpartyName: String? = null,
    val bankPackage: String,
    val bankName: String,
    val rawTitle: String,
    val rawText: String,
    val dedupHash: String,
    val linkedDebtId: Long? = null,
    val timestamp: Long = System.currentTimeMillis()
)
