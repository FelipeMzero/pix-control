package com.pixcontrol.app.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.pixcontrol.app.PixControlApplication
import com.pixcontrol.app.data.local.entity.PixTransactionEntity
import com.pixcontrol.app.domain.parser.PixNotificationParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Único serviço em segundo plano do aplicativo.
 * Acordado sob demanda pelo Android OS apenas quando uma notificação chega.
 */
class PixNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return

        // Ignora resumos agrupados do sistema para não duplicar notificações
        if ((sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val packageName = sbn.packageName ?: return
        val app = applicationContext as? PixControlApplication ?: return
        val db = app.database

        serviceScope.launch {
            val enabledBanks = db.monitoredBankDao().getEnabledBanks()
            val bank = enabledBanks.firstOrNull { it.packageName == packageName } ?: return@launch

            val extras = sbn.notification.extras
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            val text = bigText ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

            val postTime = if (sbn.postTime > 0L) sbn.postTime else System.currentTimeMillis()
            val parsed = PixNotificationParser.parse(
                bankPackage = packageName,
                title = title,
                text = text,
                timestampMillis = postTime
            ) ?: return@launch

            db.pixTransactionDao().insertIgnoreDuplicate(
                PixTransactionEntity(
                    type = parsed.type,
                    amountCents = parsed.amountCents,
                    counterpartyName = parsed.counterpartyName,
                    bankPackage = packageName,
                    bankName = bank.displayName,
                    rawTitle = title,
                    rawText = text,
                    dedupHash = parsed.dedupHash,
                    timestamp = postTime
                )
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
