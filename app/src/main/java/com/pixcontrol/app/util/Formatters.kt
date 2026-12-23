package com.pixcontrol.app.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.pixcontrol.app.service.PixNotificationListenerService
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatters {
    private val ptBr = Locale("pt", "BR")
    private val currencyFormat = NumberFormat.getCurrencyInstance(ptBr)
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", ptBr)
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM HH:mm", ptBr)

    fun formatCents(cents: Long): String = currencyFormat.format(cents / 100.0)

    fun formatDate(millis: Long): String {
        val localDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return dateFormatter.format(localDate)
    }

    fun formatDateTime(millis: Long): String {
        val localDateTime = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDateTime()
        return dateTimeFormatter.format(localDateTime)
    }

    fun parseBrlInputToCents(input: String): Long? {
        val digitsOnly = input.replace(Regex("[^0-9,.]"), "").trim()
        if (digitsOnly.isEmpty()) return null
        val normalized = if (digitsOnly.contains(",")) {
            digitsOnly.replace(".", "").replace(",", ".")
        } else {
            digitsOnly
        }
        val value = normalized.toDoubleOrNull() ?: return null
        return Math.round(value * 100.0)
    }
}

object NotificationPermissionHelper {
    fun isListenerEnabled(context: Context): Boolean {
        val cn = ComponentName(context, PixNotificationListenerService::class.java)
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?: return false
        return flat.split(":").any { ComponentName.unflattenFromString(it) == cn }
    }

    fun openListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
