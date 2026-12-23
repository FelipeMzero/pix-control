package com.pixcontrol.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monitored_banks")
data class MonitoredBankEntity(
    @PrimaryKey val packageName: String,
    val displayName: String,
    val isEnabled: Boolean = true
)

object DefaultBanks {
    val list = listOf(
        MonitoredBankEntity("com.nu.production", "Nubank", true),
        MonitoredBankEntity("br.com.bancointer", "Banco Inter", true),
        MonitoredBankEntity("com.itau", "Itaú", true),
        MonitoredBankEntity("com.bradesco", "Bradesco", true),
        MonitoredBankEntity("com.santander.app", "Santander", true),
        MonitoredBankEntity("br.com.bb.android", "Banco do Brasil", true),
        MonitoredBankEntity("br.com.gabba.Caixa", "Caixa", true),
        MonitoredBankEntity("com.c6bank.app", "C6 Bank", true),
        MonitoredBankEntity("com.picpay", "PicPay", true),
        MonitoredBankEntity("com.mercadopago.wallet", "Mercado Pago", true),
        MonitoredBankEntity("br.com.neon", "Neon", true),
        MonitoredBankEntity("com.btg.pactual.banking", "BTG Banking", true)
    )
}
