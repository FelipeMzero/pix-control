package com.pixcontrol.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pixcontrol.app.ui.MainViewModel
import com.pixcontrol.app.ui.screens.DebtsScreen
import com.pixcontrol.app.ui.screens.HomeScreen
import com.pixcontrol.app.ui.screens.SettingsScreen
import com.pixcontrol.app.ui.theme.PixControlTheme
import com.pixcontrol.app.util.NotificationPermissionHelper

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PixControlTheme {
                PixControlApp(viewModel)
            }
        }
    }
}

@Composable
private fun PixControlApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var isListenerEnabled by remember {
        mutableStateOf(NotificationPermissionHelper.isListenerEnabled(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isListenerEnabled = NotificationPermissionHelper.isListenerEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val transactions by viewModel.transactions.collectAsState()
    val debts by viewModel.debts.collectAsState()
    val banks by viewModel.banks.collectAsState()
    val summary by viewModel.summary.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Resumo") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null) },
                    label = { Text("Dívidas") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                    label = { Text("Bancos") }
                )
            }
        }
    ) { innerPadding ->
        androidx.compose.foundation.layout.Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> HomeScreen(
                    isListenerEnabled = isListenerEnabled,
                    onOpenListenerSettings = { NotificationPermissionHelper.openListenerSettings(context) },
                    summary = summary,
                    transactions = transactions,
                    activeDebts = debts.filter { !it.isPaidOff },
                    onLinkToDebt = viewModel::linkTransactionToDebt,
                    onDeleteTransaction = viewModel::deleteTransaction
                )
                1 -> DebtsScreen(
                    debts = debts,
                    onSaveDebt = viewModel::saveDebt,
                    onMarkInstallmentPaid = viewModel::markDebtInstallmentPaid,
                    onDeleteDebt = viewModel::deleteDebt
                )
                2 -> SettingsScreen(
                    isListenerEnabled = isListenerEnabled,
                    onOpenListenerSettings = { NotificationPermissionHelper.openListenerSettings(context) },
                    banks = banks,
                    onToggleBank = viewModel::toggleBank,
                    onSimulatePix = viewModel::simulatePixNotification
                )
            }
        }
    }
}
