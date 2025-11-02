package com.ballabotond.wearosfinances.presentation.screens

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
fun AddTransactionScreen(
    accountId: Long,
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    var transactionType by remember { mutableStateOf("Income") }
    var amount by remember { mutableStateOf("10") }
    var description by remember { mutableStateOf("") }
    val listState = rememberScalingLazyListState()
    
    val account by viewModel.getAccountById(accountId).collectAsState(initial = null)
    
    val descriptions = mapOf(
        "Income" to listOf("Salary", "Gift", "Bonus", "Sale", "Other"),
        "Expense" to listOf("Food", "Transport", "Shopping", "Bills", "Other")
    )
    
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
                    text = "Add Transaction",
                    style = MaterialTheme.typography.title3,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            
            account?.let { acc ->
                item {
                    Text(
                        text = acc.name,
                        style = MaterialTheme.typography.caption2,
                        color = MaterialTheme.colors.onSurfaceVariant
                    )
                }
            }
            
            // Type selector
            item {
                Chip(
                    onClick = {
                        transactionType = if (transactionType == "Income") "Expense" else "Income"
                        description = "" // Reset description
                    },
                    label = {
                        Column {
                            Text(
                                text = "Type",
                                style = MaterialTheme.typography.caption2
                            )
                            Text(
                                text = transactionType,
                                fontWeight = FontWeight.Medium,
                                color = if (transactionType == "Income") Color(0xFF4CAF50) else Color(0xFFF44336)
                            )
                        }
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
            
            // Description selector
            item {
                Chip(
                    onClick = {
                        val currentDescriptions = descriptions[transactionType] ?: emptyList()
                        val currentIndex = currentDescriptions.indexOf(description)
                        val nextIndex = (currentIndex + 1) % currentDescriptions.size
                        description = currentDescriptions[nextIndex]
                    },
                    label = {
                        Column {
                            Text(
                                text = "Description",
                                style = MaterialTheme.typography.caption2
                            )
                            Text(
                                text = description.ifEmpty { "Tap to set" },
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    colors = ChipDefaults.secondaryChipColors()
                )
            }
            
            // Save button
            item {
                Chip(
                    onClick = {
                        val amountValue = amount.toDoubleOrNull() ?: 0.0
                        if (amountValue > 0) {
                            if (transactionType == "Income") {
                                viewModel.addIncome(accountId, amountValue, description)
                            } else {
                                viewModel.addExpense(accountId, amountValue, description)
                            }
                            onNavigateBack()
                        }
                    },
                    label = {
                        Text(
                            text = "Save",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    colors = ChipDefaults.primaryChipColors(),
                    enabled = (amount.toDoubleOrNull() ?: 0.0) > 0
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
