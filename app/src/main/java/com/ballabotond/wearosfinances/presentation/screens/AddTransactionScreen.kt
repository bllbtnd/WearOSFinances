package com.ballabotond.wearosfinances.presentation.screens

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.ballabotond.wearosfinances.presentation.viewmodel.FinanceViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AddTransactionScreen(
    accountId: Long?,
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    // If no accountId provided, use main account
    val mainAccount by viewModel.mainAccount.collectAsState(initial = null)
    val effectiveAccountId = accountId ?: mainAccount?.id
    
    val currency by viewModel.currency.collectAsState()
    var transactionType by remember { mutableStateOf("Expense") }
    var amount by remember { mutableStateOf(10.0) }
    var description by remember { mutableStateOf("") }
    val listState = rememberScalingLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    var lastScrollTime by remember { mutableStateOf(0L) }
    var scrollVelocity by remember { mutableStateOf(1.0) }
    
    val account = if (effectiveAccountId != null) {
        viewModel.getAccountById(effectiveAccountId).collectAsState(initial = null).value
    } else null
    
    val descriptions = mapOf(
        "Income" to listOf("Salary", "Gift", "Bonus", "Sale", "Other"),
        "Expense" to listOf("Food", "Transport", "Shopping", "Bills", "Coffee", "Other")
    )
    
    Scaffold(
        timeText = { TimeText() },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        ScalingLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .onRotaryScrollEvent {
                    coroutineScope.launch {
                        val currentTime = System.currentTimeMillis()
                        val timeDiff = currentTime - lastScrollTime
                        
                        // Increase velocity if scrolling continuously (within 150ms)
                        scrollVelocity = if (timeDiff < 150) {
                            (scrollVelocity * 1.3).coerceAtMost(1000.0)
                        } else {
                            1.0
                        }
                        
                        lastScrollTime = currentTime
                        val delta = it.verticalScrollPixels
                        val increment = scrollVelocity.toInt().coerceAtLeast(1)
                        
                        if (delta > 0) {
                            amount = (amount + increment).coerceAtMost(999999.0)
                        } else if (delta < 0) {
                            amount = (amount - increment).coerceAtLeast(0.0)
                        }
                        listState.scrollToItem(4) // Keep amount visible
                    }
                    true
                }
                .focusRequester(focusRequester)
                .focusable(),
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
            if (account == null) {
                item {
                    Text(
                        text = "No Account",
                        style = MaterialTheme.typography.title3,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    Text(
                        text = "Set a main account first",
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                item {
                    Chip(
                        onClick = onNavigateBack,
                        label = { Text("Back") },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
            } else {
                item {
                    LaunchedEffect(Unit) {
                        focusRequester.requestFocus()
                    }
                    
                    Text(
                        text = "Add Transaction",
                        style = MaterialTheme.typography.title3,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                
                item {
                    Text(
                        text = account.name,
                        style = MaterialTheme.typography.caption2,
                        color = MaterialTheme.colors.onSurfaceVariant
                    )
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
                                    color = if (transactionType == "Income") Color(0xFF00C853) else Color(0xFFFF5252)
                                )
                            }
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
                
                // Amount with rotary scroll
                item {
                    Chip(
                        onClick = { },
                        label = {
                            Column {
                                Text(
                                    text = "Amount (${currency.code})",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = "${currency.symbol}${String.format("%.0f", amount)}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.title2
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
                            if (amount > 0) {
                                if (transactionType == "Income") {
                                    viewModel.addIncome(account.id, amount, description)
                                } else {
                                    viewModel.addExpense(account.id, amount, description)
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
                        enabled = amount > 0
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
