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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixcontrol.app.data.local.entity.MonitoredBankEntity

@Composable
fun SettingsScreen(
    isListenerEnabled: Boolean,
    onOpenListenerSettings: () -> Unit,
    banks: List<MonitoredBankEntity>,
    onToggleBank: (String, Boolean) -> Unit,
    onSimulatePix: (packageName: String, bankName: String, title: String, text: String) -> Boolean
) {
    var simText by remember { mutableStateOf("Você recebeu um Pix de R$ 125,50 de Maria Silva") }
    var simStatus by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Bancos Monitorados",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "O app usa apenas 1 serviço nativo de leitura de notificações e ignora qualquer app fora desta lista.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenListenerSettings) {
                Text(if (isListenerEnabled) "Gerenciar permissão no Android" else "Ativar permissão de notificações")
            }
        }

        items(banks, key = { it.packageName }) { bank ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = bank.displayName, fontWeight = FontWeight.SemiBold)
                        Text(text = bank.packageName, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = bank.isEnabled,
                        onCheckedChange = { onToggleBank(bank.packageName, it) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Testar Parser de Notificação Pix",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = simText,
                        onValueChange = { simText = it },
                        label = { Text("Texto simulado da notificação") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val ok = onSimulatePix(
                                "com.nu.production",
                                "Nubank",
                                "Transferência recebida",
                                simText
                            )
                            simStatus = if (ok) {
                                "Pix reconhecido e salvo na aba Resumo!"
                            } else {
                                "Texto não reconhecido como envio/recebimento de Pix."
                            }
                        }
                    ) {
                        Text("Simular Notificação Nubank")
                    }
                    simStatus?.let {
                        Text(text = it, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
