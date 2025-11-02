package com.ballabotond.wearosfinances.presentation.screens

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import com.ballabotond.wearosfinances.presentation.viewmodel.FinanceViewModel
import kotlinx.coroutines.launch

@Composable
fun QuickTransactionScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    val mainAccount by viewModel.mainAccount.collectAsState(initial = null)
    val currency by viewModel.currency.collectAsState()
    
    var transactionType by remember { mutableStateOf("Expense") }
    var amount by remember { mutableStateOf(10.0) }
    var showAmountInput by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf("10") }
    val listState = rememberScalingLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    val expenseDescriptions = listOf("Food", "Transport", "Shopping", "Bills", "Coffee", "Other")
    val incomeDescriptions = listOf("Salary", "Gift", "Bonus", "Sale", "Other")
    var selectedDescriptionIndex by remember { mutableStateOf(0) }
    
    val currentDescriptions = if (transactionType == "Expense") expenseDescriptions else incomeDescriptions
    
    if (showAmountInput) {
        // Manual amount input screen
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
                        text = "Enter Amount",
                        style = MaterialTheme.typography.title3,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                
                item {
                    Card(
                        onClick = { }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = currency.symbol,
                                    style = MaterialTheme.typography.body1,
                                    color = MaterialTheme.colors.onSurface,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                                BasicTextField(
                                    value = amountText,
                                    onValueChange = { 
                                        if (it.isEmpty() || it.toDoubleOrNull() != null) {
                                            amountText = it
                                        }
                                    },
                                    textStyle = TextStyle(
                                        color = MaterialTheme.colors.onSurface,
                                        fontSize = 18.sp,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colors.primary),
                                    decorationBox = { innerTextField ->
                                        if (amountText.isEmpty()) {
                                            Text(
                                                text = "0",
                                                style = MaterialTheme.typography.body1,
                                                color = MaterialTheme.colors.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        innerTextField()
                                    },
                                    modifier = Modifier.width(100.dp)
                                )
                            }
                        }
                    }
                }
                
                item {
                    Chip(
                        onClick = { 
                            val value = amountText.toDoubleOrNull()
                            if (value != null && value > 0) {
                                amount = value
                                showAmountInput = false
                            }
                        },
                        label = {
                            Text(
                                text = "Done",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = ChipDefaults.primaryChipColors(),
                        enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0
                    )
                }
                
                item {
                    Chip(
                        onClick = { 
                            showAmountInput = false
                        },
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
    } else {
        // Main quick transaction screen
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
            if (mainAccount == null) {
                item {
                    Text(
                        text = "No Main Account",
                        style = MaterialTheme.typography.title3,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                item {
                    Text(
                        text = "Set a main account first",
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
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
                item {
                    Text(
                        text = "Quick Add",
                        style = MaterialTheme.typography.title3,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                
                item {
                    Text(
                        text = mainAccount!!.name,
                        style = MaterialTheme.typography.caption2,
                        color = MaterialTheme.colors.onSurfaceVariant
                    )
                }
                
                // Type selector
                item {
                    Chip(
                        onClick = {
                            transactionType = if (transactionType == "Income") "Expense" else "Income"
                            selectedDescriptionIndex = 0 // Reset description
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
                
                // Amount selector with rotary scroll
                item {
                    val focusRequester = remember { FocusRequester() }
                    
                    LaunchedEffect(Unit) {
                        focusRequester.requestFocus()
                    }
                    
                    Chip(
                        onClick = {
                            amountText = amount.toString()
                            showAmountInput = true
                        },
                        label = {
                            Column {
                                Text(
                                    text = "Amount",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = "${currency.symbol}${String.format("%.1f", amount)}",
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        },
                        colors = ChipDefaults.secondaryChipColors(),
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            .focusable()
                            .onRotaryScrollEvent {
                                coroutineScope.launch {
                                    val delta = it.verticalScrollPixels
                                    if (delta > 0) {
                                        amount = (amount + 1).coerceAtMost(9999.0)
                                    } else if (delta < 0) {
                                        amount = (amount - 1).coerceAtLeast(1.0)
                                    }
                                }
                                true
                            }
                    )
                }
                
                // Description selector
                item {
                    Chip(
                        onClick = {
                            selectedDescriptionIndex = (selectedDescriptionIndex + 1) % currentDescriptions.size
                        },
                        label = {
                            Column {
                                Text(
                                    text = "Category",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = currentDescriptions[selectedDescriptionIndex],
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
                                val description = currentDescriptions[selectedDescriptionIndex]
                                if (transactionType == "Income") {
                                    viewModel.addIncome(mainAccount!!.id, amount, description)
                                } else {
                                    viewModel.addExpense(mainAccount!!.id, amount, description)
                                }
                                onNavigateBack()
                            }
                        },
                        label = {
                            Text(
                                text = "Add ${if (transactionType == "Expense") "-" else "+"}${currency.symbol}${String.format("%.1f", amount)}",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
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
}
