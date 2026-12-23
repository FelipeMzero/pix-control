package com.pixcontrol.app.domain.debt

import com.pixcontrol.app.data.local.entity.DebtEntity
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

object DebtCalculator {

    /**
     * Avança 1 parcela paga e atualiza a próxima data de vencimento respeitando o dia escolhido.
     */
    fun markOneInstallmentPaid(debt: DebtEntity, zoneId: ZoneId = ZoneId.systemDefault()): DebtEntity {
        if (debt.isPaidOff) return debt

        val nextPaid = debt.paidInstallmentsSinceStart + 1
        val currentNextDate = Instant.ofEpochMilli(debt.nextDueDateMillis)
            .atZone(zoneId)
            .toLocalDate()

        val followingMonth = YearMonth.from(currentNextDate).plusMonths(1)
        val clampedDay = debt.dueDayOfMonth.coerceIn(1, followingMonth.lengthOfMonth())
        val nextDueMillis = followingMonth.atDay(clampedDay)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        return debt.copy(
            paidInstallmentsSinceStart = nextPaid,
            nextDueDateMillis = nextDueMillis
        )
    }

    fun localDateToMillis(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return date.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun millisToLocalDate(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
    }
}
