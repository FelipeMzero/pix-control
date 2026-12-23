package com.pixcontrol.app.domain.parser

import com.google.common.truth.Truth.assertThat
import com.pixcontrol.app.data.local.entity.PixType
import org.junit.Test

class PixNotificationParserTest {

    @Test
    fun `parses Nubank received Pix notification`() {
        val result = PixNotificationParser.parse(
            bankPackage = "com.nu.production",
            title = "Transferência recebida",
            text = "Você recebeu um Pix de R$ 1.250,90 de João Pedro.",
            timestampMillis = 1_700_000_000_000L
        )

        assertThat(result).isNotNull()
        assertThat(result!!.type).isEqualTo(PixType.RECEIVED)
        assertThat(result.amountCents).isEqualTo(125090L)
        assertThat(result.counterpartyName).isEqualTo("João Pedro")
    }

    @Test
    fun `parses Inter sent Pix notification`() {
        val result = PixNotificationParser.parse(
            bankPackage = "br.com.bancointer",
            title = "Pix enviado",
            text = "Você enviou um Pix de R$ 49,90 para Mercado Central",
            timestampMillis = 1_700_000_000_000L
        )

        assertThat(result).isNotNull()
        assertThat(result!!.type).isEqualTo(PixType.SENT)
        assertThat(result.amountCents).isEqualTo(4990L)
        assertThat(result.counterpartyName).isEqualTo("Mercado Central")
    }

    @Test
    fun `ignores credit card purchase notifications`() {
        val result = PixNotificationParser.parse(
            bankPackage = "com.nu.production",
            title = "Compra aprovada",
            text = "Compra no crédito de R$ 89,00 em Padaria Pão Quente",
            timestampMillis = 1_700_000_000_000L
        )

        assertThat(result).isNull()
    }

    @Test
    fun `ignores promotional or scheduled Pix notifications`() {
        val promo = PixNotificationParser.parse(
            bankPackage = "com.itau",
            title = "Pix no cartão",
            text = "Parcele seu Pix com limite de R$ 500,00!",
            timestampMillis = 1_700_000_000_000L
        )

        val scheduled = PixNotificationParser.parse(
            bankPackage = "com.nu.production",
            title = "Agendamento Pix",
            text = "Seu Pix de R$ 100,00 foi agendado.",
            timestampMillis = 1_700_000_000_000L
        )

        assertThat(promo).isNull()
        assertThat(scheduled).isNull()
    }
}
