package com.pixcontrol.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pixcontrol.app.R
import com.pixcontrol.app.data.local.entity.DebtEntity
import com.pixcontrol.app.domain.debt.DebtCalculator
import com.pixcontrol.app.util.Formatters
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DebtsScreen(
    debts: List<DebtEntity>,
    onSaveDebt: (DebtEntity) -> Unit,
    onMarkInstallmentPaid: (DebtEntity) -> Unit,
    onDeleteDebt: (DebtEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingDebt by remember { mutableStateOf<DebtEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Minhas Dívidas e Parcelas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (debts.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Nenhuma dívida cadastrada. Toque em + para cadastrar uma compra parcelada com loja, valor, parcelas e vencimento.",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(debts, key = { it.id }) { debt ->
                    DebtCard(
                        debt = debt,
                        onPayInstallment = { onMarkInstallmentPaid(debt) },
                        onEdit = {
                            editingDebt = debt
                            showAddDialog = true
                        },
                        onDelete = { onDeleteDebt(debt) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingDebt = null
                showAddDialog = true
            },
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(painterResource(R.drawable.ic_add), contentDescription = "Cadastrar Dívida")
        }
    }

    if (showAddDialog) {
        AddEditDebtDialog(
            initialDebt = editingDebt,
            onDismiss = { showAddDialog = false },
            onSave = { debt ->
                onSaveDebt(debt)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun DebtCard(
    debt: DebtEntity,
    onPayInstallment: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (debt.totalInstallments > 0) {
        debt.totalPaidOverall.toFloat() / debt.totalInstallments.toFloat()
    } else 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        onClick = onEdit
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painterResource(R.drawable.ic_store),
                            contentDescription = null,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text(
                            text = debt.storeName,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(painterResource(R.drawable.ic_delete), contentDescription = "Excluir dívida")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (debt.isPaidOff) {
                    "Quitada (${debt.totalInstallments}/${debt.totalInstallments})"
                } else {
                    "Parcela ${debt.currentInstallmentNumber} de ${debt.totalInstallments} • ${Formatters.formatCents(debt.installmentAmountCents)}/mês"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    if (!debt.isPaidOff) {
                        Text(
                            text = "Próxima parcela: ${Formatters.formatDate(debt.nextDueDateMillis)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Restante: ${Formatters.formatCents(debt.remainingAmountCents)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (!debt.isPaidOff) {
                    OutlinedButton(onClick = onPayInstallment) {
                        Icon(painterResource(R.drawable.ic_check), contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("Pagar parcela")
                    }
                }
            }
        }
    }
}

@Composable
private fun AddEditDebtDialog(
    initialDebt: DebtEntity?,
    onDismiss: () -> Unit,
    onSave: (DebtEntity) -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    var name by remember { mutableStateOf(initialDebt?.name ?: "") }
    var storeName by remember { mutableStateOf(initialDebt?.storeName ?: "") }
    var amountInput by remember {
        mutableStateOf(
            initialDebt?.let { "%.2f".format(it.installmentAmountCents / 100.0).replace(".", ",") } ?: ""
        )
    }
    var isTotalAmount by remember { mutableStateOf(false) }
    var totalInstallmentsInput by remember {
        mutableStateOf(initialDebt?.totalInstallments?.toString() ?: "1")
    }
    var isFirstInstallment by remember {
        mutableStateOf((initialDebt?.startingInstallment ?: 1) == 1)
    }
    var startingInstallmentInput by remember {
        mutableStateOf(initialDebt?.startingInstallment?.toString() ?: "1")
    }
    var dueDateInput by remember {
        mutableStateOf(
            initialDebt?.let { dateFormatter.format(DebtCalculator.millisToLocalDate(it.nextDueDateMillis)) }
                ?: dateFormatter.format(LocalDate.now())
        )
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialDebt == null) "Nova Dívida" else "Editar Dívida") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome da dívida") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Loja onde foi comprada") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isTotalAmount,
                        onClick = { isTotalAmount = false },
                        label = { Text("Valor da parcela") }
                    )
                    FilterChip(
                        selected = isTotalAmount,
                        onClick = { isTotalAmount = true },
                        label = { Text("Valor total") }
                    )
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text(if (isTotalAmount) "Valor total (R$)" else "Valor da parcela (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = totalInstallmentsInput,
                    onValueChange = { totalInstallmentsInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Quantas vezes (parcelas)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "É a 1ª parcela?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = isFirstInstallment,
                        onCheckedChange = {
                            isFirstInstallment = it
                            if (it) startingInstallmentInput = "1"
                        }
                    )
                }

                if (!isFirstInstallment) {
                    OutlinedTextField(
                        value = startingInstallmentInput,
                        onValueChange = { startingInstallmentInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Qual parcela está agora?") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = dueDateInput,
                    onValueChange = { dueDateInput = it },
                    label = { Text("Data da parcela (dd/MM/aaaa)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedTotalInstallments = totalInstallmentsInput.toIntOrNull()?.coerceAtLeast(1)
                    val parsedStarting = if (isFirstInstallment) 1 else startingInstallmentInput.toIntOrNull()
                    val parsedAmountCents = Formatters.parseBrlInputToCents(amountInput)
                    val parsedDate = runCatching { LocalDate.parse(dueDateInput.trim(), dateFormatter) }.getOrNull()

                    when {
                        name.isBlank() -> errorMessage = "Informe o nome da dívida."
                        storeName.isBlank() -> errorMessage = "Informe a loja."
                        parsedAmountCents == null || parsedAmountCents <= 0L -> errorMessage = "Informe um valor válido."
                        parsedTotalInstallments == null || parsedTotalInstallments < 1 -> errorMessage = "Informe a quantidade de parcelas."
                        parsedStarting == null || parsedStarting !in 1..parsedTotalInstallments ->
                            errorMessage = "Parcela atual deve estar entre 1 e $parsedTotalInstallments."
                        parsedDate == null -> errorMessage = "Data inválida. Use o formato dd/MM/aaaa."
                        else -> {
                            val installmentCents = if (isTotalAmount) {
                                parsedAmountCents / parsedTotalInstallments
                            } else {
                                parsedAmountCents
                            }
                            onSave(
                                DebtEntity(
                                    id = initialDebt?.id ?: 0L,
                                    name = name.trim(),
                                    storeName = storeName.trim(),
                                    installmentAmountCents = installmentCents,
                                    totalInstallments = parsedTotalInstallments,
                                    startingInstallment = parsedStarting,
                                    paidInstallmentsSinceStart = initialDebt?.paidInstallmentsSinceStart ?: 0,
                                    dueDayOfMonth = parsedDate.dayOfMonth,
                                    nextDueDateMillis = DebtCalculator.localDateToMillis(parsedDate),
                                    createdAt = initialDebt?.createdAt ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
