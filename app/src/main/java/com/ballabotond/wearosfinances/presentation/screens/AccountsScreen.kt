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

@Composable
fun AccountsScreen(
    viewModel: FinanceViewModel,
    onNavigateToAddAccount: () -> Unit,
    onNavigateToAccountDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val accounts by viewModel.accounts.collectAsState(initial = emptyList())
    val balances by viewModel.accountBalances.collectAsState()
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
            item {
                Text(
                    text = "Accounts",
                    style = MaterialTheme.typography.title3,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            if (accounts.isEmpty()) {
                item {
                    Text(
                        text = "No accounts yet",
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            } else {
                items(accounts.size) { index ->
                    val account = accounts[index]
                    val balance = balances[account.id] ?: account.initialBalance
                    
                    Chip(
                        onClick = { onNavigateToAccountDetail(account.id) },
                        label = {
                            Column {
                                Text(
                                    text = account.name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${currency.symbol}${String.format("%.2f", balance)}",
                                    style = MaterialTheme.typography.caption2,
                                    color = MaterialTheme.colors.onSurfaceVariant
                                )
                            }
                        },
                        secondaryLabel = {},
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        Color(account.color),
                                        shape = MaterialTheme.shapes.small
                                    )
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
            }
            
            item {
                Chip(
                    onClick = onNavigateToAddAccount,
                    label = {
                        Text(
                            text = "Add Account",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    colors = ChipDefaults.primaryChipColors()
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
        }
    }
}
