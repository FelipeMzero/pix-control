package com.pixcontrol.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixcontrol.app.R
import com.pixcontrol.app.data.local.entity.DebtEntity
import com.pixcontrol.app.data.local.entity.PixTransactionEntity
import com.pixcontrol.app.data.local.entity.PixType
import com.pixcontrol.app.ui.MonthlySummary
import com.pixcontrol.app.util.Formatters

@Composable
fun HomeScreen(
    isListenerEnabled: Boolean,
    onOpenListenerSettings: () -> Unit,
    summary: MonthlySummary,
    transactions: List<PixTransactionEntity>,
    activeDebts: List<DebtEntity>,
    onLinkToDebt: (PixTransactionEntity, DebtEntity) -> Unit,
    onDeleteTransaction: (Long) -> Unit
) {
    var txToLink by remember { mutableStateOf<PixTransactionEntity?>(null) }

    val openDebtsTotal = activeDebts.sumOf { it.remainingAmountCents }
    val monthlyCommitment = activeDebts.sumOf { it.installmentAmountCents }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ListenerStatusBanner(
                isEnabled = isListenerEnabled,
                onOpenSettings = onOpenListenerSettings
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryCard(
                    title = "Pix Recebidos",
                    value = Formatters.formatCents(summary.receivedCents),
                    accentColor = Color(0xFF059669),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Pix Enviados",
                    value = Formatters.formatCents(summary.sentCents),
                    accentColor = Color(0xFFDC2626),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Dívidas em aberto",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${Formatters.formatCents(openDebtsTotal)} restante (${Formatters.formatCents(monthlyCommitment)}/mês)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Text(
                text = "Movimentações Pix (${transactions.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (transactions.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nenhum Pix capturado ainda. Quando seu banco enviar uma notificação de Pix enviado ou recebido, ela aparecerá aqui automaticamente.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                PixTransactionRow(
                    transaction = tx,
                    canLinkDebt = tx.type == PixType.SENT && tx.linkedDebtId == null && activeDebts.isNotEmpty(),
                    onLinkClick = { txToLink = tx },
                    onDeleteClick = { onDeleteTransaction(tx.id) }
                )
            }
        }
    }

    txToLink?.let { tx ->
        AlertDialog(
            onDismissRequest = { txToLink = null },
            title = { Text("Vincular Pix à Dívida") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Escolha qual dívida teve 1 parcela paga por este Pix de ${Formatters.formatCents(tx.amountCents)}:")
                    activeDebts.forEach { debt ->
                        TextButton(
                            onClick = {
                                onLinkToDebt(tx, debt)
                                txToLink = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${debt.name} (${debt.storeName}) - ${Formatters.formatCents(debt.installmentAmountCents)}")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { txToLink = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ListenerStatusBanner(
    isEnabled: Boolean,
    onOpenSettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isEnabled) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val contentColor = if (isEnabled) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onErrorContainer
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    painter = painterResource(
                        if (isEnabled) R.drawable.ic_notifications_on else R.drawable.ic_notifications_off
                    ),
                    contentDescription = null,
                    tint = contentColor
                )
                Column(modifier = Modifier.padding(start = 10.dp)) {
                    Text(
                        text = if (isEnabled) "Monitoramento Pix ativo" else "Permissão de notificações pendente",
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                    Text(
                        text = if (isEnabled) {
                            "Lendo apenas notificações Pix dos bancos selecionados."
                        } else {
                            "Ative o acesso às notificações para capturar Pix em segundo plano."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor
                    )
                }
            }
            if (!isEnabled) {
                Button(onClick = onOpenSettings) {
                    Text("Ativar")
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

@Composable
private fun PixTransactionRow(
    transaction: PixTransactionEntity,
    canLinkDebt: Boolean,
    onLinkClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isReceived = transaction.type == PixType.RECEIVED
    val color = if (isReceived) Color(0xFF059669) else Color(0xFFDC2626)

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(
                    if (isReceived) R.drawable.ic_pix_received else R.drawable.ic_pix_sent
                ),
                contentDescription = null,
                tint = color
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = transaction.counterpartyName ?: if (isReceived) "Pix Recebido" else "Pix Enviado",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${transaction.bankName} • ${Formatters.formatDateTime(transaction.timestamp)}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (transaction.linkedDebtId != null) {
                    Text(
                        text = "Vinculado a uma dívida",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = (if (isReceived) "+ " else "- ") + Formatters.formatCents(transaction.amountCents),
                fontWeight = FontWeight.Bold,
                color = color
            )
            if (canLinkDebt) {
                IconButton(onClick = onLinkClick) {
                    Icon(painterResource(R.drawable.ic_link), contentDescription = "Vincular à dívida")
                }
            }
            IconButton(onClick = onDeleteClick) {
                Icon(painterResource(R.drawable.ic_delete), contentDescription = "Excluir")
            }
        }
    }
}
