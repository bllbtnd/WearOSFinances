package com.ballabotond.wearosfinances.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.ballabotond.wearosfinances.presentation.viewmodel.FinanceViewModel

@Composable
fun TransferScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    val accounts by viewModel.accounts.collectAsState(initial = emptyList())
    val balances by viewModel.accountBalances.collectAsState()
    
    var fromAccountIndex by remember { mutableStateOf(0) }
    var toAccountIndex by remember { mutableStateOf(0) }
    var amount by remember { mutableStateOf("10") }
    var description by remember { mutableStateOf("Transfer") }
    val listState = rememberScalingLazyListState()
    
    // Ensure toAccount is different from fromAccount
    LaunchedEffect(fromAccountIndex) {
        if (accounts.isNotEmpty() && fromAccountIndex == toAccountIndex) {
            toAccountIndex = (fromAccountIndex + 1) % accounts.size
        }
    }
    
    Scaffold(
        timeText = { TimeText() },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                top = 32.dp,
                start = 8.dp,
                end = 8.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = "Transfer Money",
                    style = MaterialTheme.typography.title3,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            if (accounts.size < 2) {
                item {
                    Text(
                        text = "Need at least 2 accounts",
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
                item {
                    Chip(
                        onClick = onNavigateBack,
                        label = {
                            Text(
                                text = "Back",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
            } else {
                // From account selector
                item {
                    Chip(
                        onClick = {
                            fromAccountIndex = (fromAccountIndex + 1) % accounts.size
                        },
                        label = {
                            Column {
                                Text(
                                    text = "From",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = accounts[fromAccountIndex].name,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "$${String.format("%.2f", balances[accounts[fromAccountIndex].id] ?: 0.0)}",
                                    style = MaterialTheme.typography.caption3,
                                    color = MaterialTheme.colors.onSurfaceVariant
                                )
                            }
                        },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        Color(accounts[fromAccountIndex].color),
                                        shape = MaterialTheme.shapes.small
                                    )
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
                
                // Amount selector
                item {
                    Chip(
                        onClick = {
                            val current = amount.toDoubleOrNull() ?: 10.0
                            val amounts = listOf(5.0, 10.0, 20.0, 50.0, 100.0, 200.0, 500.0)
                            val currentIndex = amounts.indexOfFirst { it >= current }
                            val nextIndex = if (currentIndex == -1 || currentIndex == amounts.size - 1) 0 else currentIndex + 1
                            amount = amounts[nextIndex].toString()
                        },
                        label = {
                            Column {
                                Text(
                                    text = "Amount",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = "$$amount",
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
                
                // To account selector
                item {
                    Chip(
                        onClick = {
                            do {
                                toAccountIndex = (toAccountIndex + 1) % accounts.size
                            } while (toAccountIndex == fromAccountIndex && accounts.size > 1)
                        },
                        label = {
                            Column {
                                Text(
                                    text = "To",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = accounts[toAccountIndex].name,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "$${String.format("%.2f", balances[accounts[toAccountIndex].id] ?: 0.0)}",
                                    style = MaterialTheme.typography.caption3,
                                    color = MaterialTheme.colors.onSurfaceVariant
                                )
                            }
                        },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        Color(accounts[toAccountIndex].color),
                                        shape = MaterialTheme.shapes.small
                                    )
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
                
                // Transfer button
                item {
                    Chip(
                        onClick = {
                            val amountValue = amount.toDoubleOrNull() ?: 0.0
                            if (amountValue > 0 && fromAccountIndex != toAccountIndex) {
                                viewModel.transferMoney(
                                    fromAccountId = accounts[fromAccountIndex].id,
                                    toAccountId = accounts[toAccountIndex].id,
                                    amount = amountValue,
                                    description = description
                                )
                                onNavigateBack()
                            }
                        },
                        label = {
                            Text(
                                text = "Transfer",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = ChipDefaults.primaryChipColors(),
                        enabled = (amount.toDoubleOrNull() ?: 0.0) > 0 && fromAccountIndex != toAccountIndex
                    )
                }
                
                item {
                    Chip(
                        onClick = onNavigateBack,
                        label = {
                            Text(
                                text = "Cancel",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
            }
        }
    }
}
