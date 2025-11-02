package com.ballabotond.wearosfinances.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.ballabotond.wearosfinances.presentation.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AccountDetailScreen(
    accountId: Long,
    viewModel: FinanceViewModel,
    onNavigateToAddTransaction: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val account by viewModel.getAccountById(accountId).collectAsState(initial = null)
    val transactions by viewModel.getTransactionsByAccount(accountId).collectAsState(initial = emptyList())
    val balances by viewModel.accountBalances.collectAsState()
    val currency by viewModel.currency.collectAsState()
    val listState = rememberScalingLazyListState()
    
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
    
    account?.let { acc ->
        val balance = balances[acc.id] ?: acc.initialBalance
        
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
                // Account header
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        Color(acc.color),
                                        shape = MaterialTheme.shapes.small
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = acc.name,
                                style = MaterialTheme.typography.title3,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${currency.symbol}${String.format("%.2f", balance)}",
                            style = MaterialTheme.typography.title2,
                            color = MaterialTheme.colors.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                // Add transaction button
                item {
                    Chip(
                        onClick = { onNavigateToAddTransaction(accountId) },
                        label = {
                            Text(
                                text = "Add Transaction",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = ChipDefaults.primaryChipColors()
                    )
                }
                
                // Set as main account button
                item {
                    Chip(
                        onClick = { 
                            viewModel.setMainAccount(accountId)
                        },
                        label = {
                            Text(
                                text = if (acc.isMainAccount) "★ Main Account" else "Set as Main",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = if (acc.isMainAccount) 
                            ChipDefaults.primaryChipColors() 
                        else 
                            ChipDefaults.secondaryChipColors(),
                        enabled = !acc.isMainAccount
                    )
                }
                
                // Transactions header
                if (transactions.isNotEmpty()) {
                    item {
                        Text(
                            text = "Recent",
                            style = MaterialTheme.typography.caption1,
                            color = MaterialTheme.colors.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }
                }
                
                // Transaction list
                items(transactions.take(10).size) { index ->
                    val transaction = transactions[index]
                    val isPositive = when {
                        transaction.type.name == "INCOME" -> true
                        transaction.type.name == "EXPENSE" -> false
                        transaction.type.name == "TRANSFER" && transaction.toAccountId == accountId -> true
                        else -> false
                    }
                    
                    val amountColor = if (isPositive) Color(0xFF4CAF50) else Color(0xFFF44336)
                    val prefix = if (isPositive) "+" else "-"
                    
                    Card(
                        onClick = { },
                        enabled = false
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = transaction.description.ifEmpty { transaction.type.name },
                                    style = MaterialTheme.typography.caption1,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = dateFormat.format(Date(transaction.timestamp)),
                                    style = MaterialTheme.typography.caption3,
                                    color = MaterialTheme.colors.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "$prefix${currency.symbol}${String.format("%.2f", transaction.amount)}",
                                style = MaterialTheme.typography.caption1,
                                color = amountColor,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                // Delete account button
                item {
                    Chip(
                        onClick = {
                            viewModel.deleteAccount(acc)
                            onNavigateBack()
                        },
                        label = {
                            Text(
                                text = "Delete Account",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
                
                // Back button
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
            }
        }
    }
}
