package com.pixcontrol.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pixcontrol.app.PixControlApplication
import com.pixcontrol.app.data.local.entity.DebtEntity
import com.pixcontrol.app.data.local.entity.MonitoredBankEntity
import com.pixcontrol.app.data.local.entity.PixTransactionEntity
import com.pixcontrol.app.data.local.entity.PixType
import com.pixcontrol.app.domain.debt.DebtCalculator
import com.pixcontrol.app.domain.parser.PixNotificationParser
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MonthlySummary(
    val receivedCents: Long = 0L,
    val sentCents: Long = 0L,
    val openDebtsMonthlyCents: Long = 0L,
    val openDebtsTotalRemainingCents: Long = 0L
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as PixControlApplication).database
    private val pixDao = db.pixTransactionDao()
    private val debtDao = db.debtDao()
    private val bankDao = db.monitoredBankDao()

    val transactions: StateFlow<List<PixTransactionEntity>> = pixDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val debts: StateFlow<List<DebtEntity>> = debtDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val banks: StateFlow<List<MonitoredBankEntity>> = bankDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val summary: StateFlow<MonthlySummary> = transactions.map { list ->
        val received = list.filter { it.type == PixType.RECEIVED }.sumOf { it.amountCents }
        val sent = list.filter { it.type == PixType.SENT }.sumOf { it.amountCents }
        MonthlySummary(
            receivedCents = received,
            sentCents = sent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MonthlySummary())

    fun saveDebt(debt: DebtEntity) {
        viewModelScope.launch {
            debtDao.upsert(debt)
        }
    }

    fun markDebtInstallmentPaid(debt: DebtEntity) {
        viewModelScope.launch {
            val updated = DebtCalculator.markOneInstallmentPaid(debt)
            debtDao.update(updated)
        }
    }

    fun deleteDebt(debt: DebtEntity) {
        viewModelScope.launch {
            debtDao.delete(debt)
        }
    }

    fun linkTransactionToDebt(transaction: PixTransactionEntity, debt: DebtEntity) {
        viewModelScope.launch {
            pixDao.linkToDebt(transaction.id, debt.id)
            if (transaction.linkedDebtId != debt.id) {
                val updatedDebt = DebtCalculator.markOneInstallmentPaid(debt)
                debtDao.update(updatedDebt)
            }
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            pixDao.deleteById(id)
        }
    }

    fun toggleBank(packageName: String, enabled: Boolean) {
        viewModelScope.launch {
            bankDao.setEnabled(packageName, enabled)
        }
    }

    fun simulatePixNotification(
        bankPackage: String,
        bankName: String,
        title: String,
        text: String
    ): Boolean {
        val now = System.currentTimeMillis()
        val parsed = PixNotificationParser.parse(bankPackage, title, text, now) ?: return false
        viewModelScope.launch {
            pixDao.insertIgnoreDuplicate(
                PixTransactionEntity(
                    type = parsed.type,
                    amountCents = parsed.amountCents,
                    counterpartyName = parsed.counterpartyName,
                    bankPackage = bankPackage,
                    bankName = bankName,
                    rawTitle = title,
                    rawText = text,
                    dedupHash = parsed.dedupHash,
                    timestamp = now
                )
            )
        }
        return true
    }
}
