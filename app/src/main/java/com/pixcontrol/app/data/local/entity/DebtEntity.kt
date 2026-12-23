package com.pixcontrol.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val storeName: String,
    val installmentAmountCents: Long,
    val totalInstallments: Int,
    /**
     * Parcela em que a dívida foi cadastrada (1 se for a primeira parcela, ou N se já estiver em andamento).
     */
    val startingInstallment: Int = 1,
    /**
     * Quantas parcelas foram pagas a partir do cadastro no app.
     */
    val paidInstallmentsSinceStart: Int = 0,
    /**
     * Dia do mês em que a parcela vence (1..31).
     */
    val dueDayOfMonth: Int,
    /**
     * Timestamp (UTC millis) da data de vencimento da próxima parcela a pagar.
     */
    val nextDueDateMillis: Long,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Número da parcela atual (ex: 1 de 12). Limitado ao total de parcelas.
     */
    val currentInstallmentNumber: Int
        get() = (startingInstallment + paidInstallmentsSinceStart).coerceAtMost(totalInstallments + 1)

    val totalPaidOverall: Int
        get() = ((startingInstallment - 1) + paidInstallmentsSinceStart).coerceIn(0, totalInstallments)

    val remainingInstallments: Int
        get() = (totalInstallments - totalPaidOverall).coerceAtLeast(0)

    val isPaidOff: Boolean
        get() = remainingInstallments == 0

    val totalAmountCents: Long
        get() = installmentAmountCents * totalInstallments

    val remainingAmountCents: Long
        get() = installmentAmountCents * remainingInstallments
}
