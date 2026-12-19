package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DepositWithdrawalRequest
import com.example.data.PaymentMethodConfig
import com.example.ui.MiniSocialViewModel
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MiniStatTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.formatUsd
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WalletScreen(
    viewModel: MiniSocialViewModel,
    initialAction: String? = null,
    onClearInitialAction: () -> Unit = {}
) {
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val deposits by viewModel.deposits.collectAsStateWithLifecycle()
    val withdrawals by viewModel.withdrawals.collectAsStateWithLifecycle()
    val paymentMethods by viewModel.paymentMethods.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Ledger, 1 = Deposits, 2 = Withdrawals
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    LaunchedEffect(initialAction) {
        when (initialAction) {
            "deposit" -> { showDepositDialog = true; onClearInitialAction() }
            "withdraw" -> { showWithdrawDialog = true; onClearInitialAction() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Wallet & Ledger", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                        Text("Immutable cloud ledger • Verified payout reviews", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            // Main Wallet Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(Color(0xFF2B131B), CardSurface)))
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("AVAILABLE BALANCE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(formatUsd(wallet.availableBalance), style = MaterialTheme.typography.displayLarge, color = TextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                MiniStatTile("Pending", formatUsd(wallet.pendingBalance), AmberPending, Modifier.weight(1f))
                                MiniStatTile("Earned", formatUsd(wallet.totalEarnings), EmeraldSuccess, Modifier.weight(1f))
                                MiniStatTile("Withdrawn", formatUsd(wallet.totalWithdrawn), TextPrimary, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { showDepositDialog = true },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("wallet_deposit_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                                ) {
                                    Icon(Icons.Rounded.SouthWest, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Deposit")
                                }
                                Surface(
                                    onClick = { showWithdrawDialog = true },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("wallet_withdraw_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = CardElevated,
                                    border = BorderStroke(1.dp, SurfaceStroke)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                        Icon(Icons.Rounded.NorthEast, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Withdraw", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Supported Payment Methods
            item { SectionHeader("Payment Gateways") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(paymentMethods.filter { it.enabled }, key = { it.id }) { method ->
                        Surface(
                            modifier = Modifier.width(164.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = CardSurface,
                            border = BorderStroke(1.dp, SurfaceStroke)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(method.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text(method.networkLabel, style = MaterialTheme.typography.labelSmall, color = CrimsonPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Min withdraw: ${formatUsd(method.minWithdraw)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("Min deposit: ${formatUsd(method.minDeposit)}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                    }
                }
            }

            // History Tabs
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ObsidianBg,
                    contentColor = CrimsonPrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = CrimsonPrimary
                        )
                    },
                    divider = { HorizontalDivider(color = SurfaceStroke) }
                ) {
                    Tab(selectedTab == 0, { selectedTab = 0 }, text = { Text("Ledger", color = if (selectedTab == 0) TextPrimary else TextSecondary) })
                    Tab(selectedTab == 1, { selectedTab = 1 }, text = { Text("Deposits", color = if (selectedTab == 1) TextPrimary else TextSecondary) })
                    Tab(selectedTab == 2, { selectedTab = 2 }, text = { Text("Withdrawals", color = if (selectedTab == 2) TextPrimary else TextSecondary) })
                }
            }

            when (selectedTab) {
                0 -> {
                    if (transactions.isEmpty()) {
                        item {
                            EmptyStateView(Icons.Rounded.AccountBalanceWallet, "Empty Ledger", "All earnings, deposits, and withdrawals will be permanently recorded here.")
                        }
                    } else {
                        items(transactions, key = { it.id }) { tx -> TransactionRow(tx) }
                    }
                }
                1 -> {
                    if (deposits.isEmpty()) {
                        item { EmptyStateView(Icons.Rounded.SouthWest, "No Deposits", "Submit a bKash, Nagad, PayPal, or USDT BEP20 deposit request above.") }
                    } else {
                        items(deposits, key = { it.id }) { req -> RequestRow(req, isDeposit = true) }
                    }
                }
                2 -> {
                    if (withdrawals.isEmpty()) {
                        item { EmptyStateView(Icons.Rounded.NorthEast, "No Withdrawals", "Once your balance meets the gateway minimum, request a payout anytime.") }
                    } else {
                        items(withdrawals, key = { it.id }) { req -> RequestRow(req, isDeposit = false) }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    if (showDepositDialog) {
        DepositWithdrawDialog(
            title = "Request Deposit",
            isDeposit = true,
            methods = paymentMethods.filter { it.enabled },
            availableBalance = wallet.availableBalance,
            onDismiss = { showDepositDialog = false },
            onSubmit = { method, acct, amt, txRef, note ->
                viewModel.requestDeposit(method, acct, amt, txRef, note) { showDepositDialog = false }
            }
        )
    }

    if (showWithdrawDialog) {
        DepositWithdrawDialog(
            title = "Request Withdrawal",
            isDeposit = false,
            methods = paymentMethods.filter { it.enabled },
            availableBalance = wallet.availableBalance,
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { method, acct, amt, _, note ->
                viewModel.requestWithdrawal(method, acct, amt, note) { showWithdrawDialog = false }
            }
        )
    }
}

@Composable
private fun RequestRow(req: DepositWithdrawalRequest, isDeposit: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SurfaceStroke)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("${if (isDeposit) "Deposit" else "Withdraw"} • ${req.method}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(req.accountRef, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily), color = TextSecondary)
                if (!req.txReference.isNullOrBlank()) {
                    Text("Ref: ${req.txReference}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = TextMuted)
                }
                Text(formatRelativeTime(req.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(formatUsd(req.amount), style = MaterialTheme.typography.titleMedium, color = if (isDeposit) EmeraldSuccess else CrimsonPrimary, fontWeight = FontWeight.Bold)
                StatusBadge(req.status)
            }
        }
    }
}

@Composable
private fun DepositWithdrawDialog(
    title: String,
    isDeposit: Boolean,
    methods: List<PaymentMethodConfig>,
    availableBalance: Double,
    onDismiss: () -> Unit,
    onSubmit: (method: String, accountRef: String, amount: Double, txRef: String, note: String) -> Unit
) {
    var selected by remember { mutableStateOf(methods.firstOrNull()) }
    var amountStr by remember { mutableStateOf("") }
    var accountRef by remember { mutableStateOf("") }
    var txRef by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(methods, key = { it.id }) { m ->
                        val isSel = selected?.id == m.id
                        Surface(
                            onClick = { selected = m; localError = null },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) CrimsonPrimary else CardElevated,
                            border = BorderStroke(1.dp, if (isSel) CrimsonPrimary else SurfaceStroke)
                        ) {
                            Text(m.name, style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                }
                selected?.let { m ->
                    Text(m.instructions, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(
                        if (isDeposit) "Limits: ${formatUsd(m.minDeposit)} – ${formatUsd(m.maxDeposit)}"
                        else "Limits: ${formatUsd(m.minWithdraw)} – ${formatUsd(m.maxWithdraw)} • Available: ${formatUsd(availableBalance)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberPending
                    )
                }
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it; localError = null },
                    label = { Text("Amount (USD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = outlinedFieldColors()
                )
                OutlinedTextField(
                    value = accountRef,
                    onValueChange = { accountRef = it; localError = null },
                    label = { Text(selected?.accountHint ?: "Account / Wallet Address") },
                    singleLine = true,
                    colors = outlinedFieldColors()
                )
                if (isDeposit) {
                    OutlinedTextField(
                        value = txRef,
                        onValueChange = { txRef = it; localError = null },
                        label = { Text("TrxID / USDT BEP20 TxHash") },
                        singleLine = true,
                        colors = outlinedFieldColors()
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Optional Note") },
                    singleLine = true,
                    colors = outlinedFieldColors()
                )
                localError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = CrimsonPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val m = selected ?: return@Button
                    val amt = amountStr.toDoubleOrNull()
                    val min = if (isDeposit) m.minDeposit else m.minWithdraw
                    val max = if (isDeposit) m.maxDeposit else m.maxWithdraw
                    when {
                        amt == null || amt <= 0 -> localError = "Enter a valid amount."
                        amt < min || amt > max -> localError = "Amount must be between ${formatUsd(min)} and ${formatUsd(max)}."
                        !isDeposit && amt > availableBalance -> localError = "Insufficient available balance."
                        accountRef.trim().length < 3 -> localError = "Enter a valid destination/sender account."
                        isDeposit && txRef.trim().length < 3 -> localError = "Transaction evidence ID is required."
                        else -> onSubmit(m.name, accountRef.trim(), amt, txRef.trim(), note.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) { Text("Submit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}
