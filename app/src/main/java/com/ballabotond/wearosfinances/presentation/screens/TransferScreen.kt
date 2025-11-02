package com.ballabotond.wearosfinances.presentation.screens

import androidx.compose.foundation.background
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

@Composable
fun TransferScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    val accounts by viewModel.accounts.collectAsState(initial = emptyList())
    val balances by viewModel.accountBalances.collectAsState()
    val currency by viewModel.currency.collectAsState()
    
    var fromAccountIndex by remember { mutableStateOf(0) }
    var toAccountIndex by remember { mutableStateOf(0) }
    var amount by remember { mutableStateOf(10.0) }
    var description by remember { mutableStateOf("Transfer") }
    val listState = rememberScalingLazyListState()
    val focusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    var lastScrollTime by remember { mutableStateOf(0L) }
    var scrollVelocity by remember { mutableStateOf(1.0) }
    
    // Ensure toAccount is different from fromAccount
    LaunchedEffect(fromAccountIndex) {
        if (accounts.isNotEmpty() && fromAccountIndex == toAccountIndex) {
            toAccountIndex = (fromAccountIndex + 1) % accounts.size
        }
    }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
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
                        val increment = scrollVelocity.toInt().coerceAtLeast(1)
                        
                        amount = (amount + if (it.verticalScrollPixels > 0) increment else -increment)
                            .coerceIn(0.0, 999999.0)
                        listState.scrollToItem(2) // Keep amount selector visible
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
                                    text = "${currency.symbol}${String.format("%.2f", balances[accounts[fromAccountIndex].id] ?: 0.0)}",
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
                        onClick = { },
                        label = {
                            Column {
                                Text(
                                    text = "Amount",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = "${currency.symbol}${String.format("%.0f", amount)}",
                                    fontWeight = FontWeight.Medium,
                                    style = MaterialTheme.typography.title2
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
                                    text = "${currency.symbol}${String.format("%.2f", balances[accounts[toAccountIndex].id] ?: 0.0)}",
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
                            if (amount > 0 && fromAccountIndex != toAccountIndex) {
                                viewModel.transferMoney(
                                    fromAccountId = accounts[fromAccountIndex].id,
                                    toAccountId = accounts[toAccountIndex].id,
                                    amount = amount,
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
                        enabled = amount > 0 && fromAccountIndex != toAccountIndex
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
