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
import com.ballabotond.wearosfinances.presentation.viewmodel.TimePeriod

@Composable
fun HomeScreen(
    viewModel: FinanceViewModel,
    onNavigateToAccounts: () -> Unit,
    onNavigateToTransfer: () -> Unit,
    onNavigateToQuickTransaction: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val stats by viewModel.financeStats.collectAsState()
    val selectedPeriod by viewModel.selectedTimePeriod.collectAsState()
    val mainAccount by viewModel.mainAccount.collectAsState(initial = null)
    val currency by viewModel.currency.collectAsState()
    val listState = rememberScalingLazyListState()
    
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
            // Quick Add Button - First item, no scrolling needed
            item {
                Chip(
                    onClick = onNavigateToQuickTransaction,
                    label = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Quick Add",
                                fontWeight = FontWeight.Bold
                            )
                            if (mainAccount != null) {
                                Text(
                                    text = mainAccount!!.name,
                                    style = MaterialTheme.typography.caption3,
                                    color = MaterialTheme.colors.onPrimary.copy(alpha = 0.8f)
                                )
                            }
                        }
                    },
                    colors = ChipDefaults.primaryChipColors()
                )
            }
            
            // Net Worth
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "Net Worth",
                        style = MaterialTheme.typography.caption2,
                        color = MaterialTheme.colors.onSurfaceVariant
                    )
                    Text(
                        text = "${currency.symbol}${String.format("%.2f", stats.netWorth)}",
                        style = MaterialTheme.typography.title1,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colors.primary
                    )
                }
            }
            
            // Time period selector
            item {
                Chip(
                    onClick = { 
                        viewModel.setTimePeriod(
                            when(selectedPeriod) {
                                TimePeriod.DAY -> TimePeriod.WEEK
                                TimePeriod.WEEK -> TimePeriod.MONTH
                                TimePeriod.MONTH -> TimePeriod.DAY
                            }
                        )
                    },
                    label = {
                        Text(
                            text = when(selectedPeriod) {
                                TimePeriod.DAY -> "Last Day"
                                TimePeriod.WEEK -> "Last Week"
                                TimePeriod.MONTH -> "Last Month"
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors()
                )
            }
            
            // Income
            item {
                Card(
                    onClick = { },
                    enabled = false
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Income",
                            style = MaterialTheme.typography.caption2,
                            color = MaterialTheme.colors.onSurfaceVariant
                        )
                        Text(
                            text = "+${currency.symbol}${String.format("%.2f", stats.income)}",
                            style = MaterialTheme.typography.title3,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            
            // Expenses
            item {
                Card(
                    onClick = { },
                    enabled = false
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Expenses",
                            style = MaterialTheme.typography.caption2,
                            color = MaterialTheme.colors.onSurfaceVariant
                        )
                        Text(
                            text = "-${currency.symbol}${String.format("%.2f", stats.expenses)}",
                            style = MaterialTheme.typography.title3,
                            color = Color(0xFFF44336),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            
            // Actions
            item {
                Chip(
                    onClick = onNavigateToAccounts,
                    label = {
                        Text(
                            text = "Accounts",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors()
                )
            }
            
            item {
                Chip(
                    onClick = onNavigateToTransfer,
                    label = {
                        Text(
                            text = "Transfer",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors()
                )
            }
            
            item {
                Chip(
                    onClick = onNavigateToSettings,
                    label = {
                        Text(
                            text = "Settings",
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
