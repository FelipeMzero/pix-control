package com.pixcontrol.app.domain.debt

import com.google.common.truth.Truth.assertThat
import com.pixcontrol.app.data.local.entity.DebtEntity
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class DebtCalculatorTest {

    @Test
    fun `marks first installment paid and advances due date by one month`() {
        val zone = ZoneOffset.UTC
        val firstDue = DebtCalculator.localDateToMillis(LocalDate.of(2026, 1, 31), zone)

        val debt = DebtEntity(
            id = 1L,
            name = "Notebook",
            storeName = "Mercado Livre",
            installmentAmountCents = 30000L,
            totalInstallments = 10,
            startingInstallment = 1,
            paidInstallmentsSinceStart = 0,
            dueDayOfMonth = 31,
            nextDueDateMillis = firstDue
        )

        val updated = DebtCalculator.markOneInstallmentPaid(debt, zone)

        assertThat(updated.currentInstallmentNumber).isEqualTo(2)
        assertThat(updated.remainingInstallments).isEqualTo(9)
        assertThat(updated.remainingAmountCents).isEqualTo(270000L)
        assertThat(updated.isPaidOff).isFalse()

        val nextDate = DebtCalculator.millisToLocalDate(updated.nextDueDateMillis, zone)
        assertThat(nextDate).isEqualTo(LocalDate.of(2026, 2, 28))
    }

    @Test
    fun `marks last installment paid and sets isPaidOff true`() {
        val zone = ZoneOffset.UTC
        val due = DebtCalculator.localDateToMillis(LocalDate.of(2026, 5, 10), zone)

        val debt = DebtEntity(
            id = 2L,
            name = "Fone",
            storeName = "Amazon",
            installmentAmountCents = 10000L,
            totalInstallments = 3,
            startingInstallment = 3,
            paidInstallmentsSinceStart = 0,
            dueDayOfMonth = 10,
            nextDueDateMillis = due
        )

        val updated = DebtCalculator.markOneInstallmentPaid(debt, zone)

        assertThat(updated.remainingInstallments).isEqualTo(0)
        assertThat(updated.remainingAmountCents).isEqualTo(0L)
        assertThat(updated.isPaidOff).isTrue()
    }
}
