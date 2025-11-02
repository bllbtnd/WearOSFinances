package com.ballabotond.wearosfinances.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.ballabotond.wearosfinances.data.model.Currency
import com.ballabotond.wearosfinances.presentation.viewmodel.FinanceViewModel

@Composable
fun SettingsScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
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
                    text = "Settings",
                    style = MaterialTheme.typography.title3,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            item {
                Text(
                    text = "Currency",
                    style = MaterialTheme.typography.caption1,
                    color = MaterialTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }
            
            // Current currency
            item {
                Card(
                    onClick = { }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${currency.symbol} ${currency.code}",
                            style = MaterialTheme.typography.title3,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currency.name,
                            style = MaterialTheme.typography.caption2,
                            color = MaterialTheme.colors.onSurfaceVariant
                        )
                    }
                }
            }
            
            item {
                Text(
                    text = "Popular",
                    style = MaterialTheme.typography.caption1,
                    color = MaterialTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
            }
            
            // Popular currencies
            val popularCurrencies = listOf("USD", "EUR", "GBP", "HUF", "JPY", "CHF")
            items(popularCurrencies.size) { index ->
                val curr = Currency.findByCode(popularCurrencies[index])
                Chip(
                    onClick = { viewModel.setCurrency(curr.code) },
                    label = {
                        Text(text = "${curr.symbol} ${curr.code}")
                    },
                    secondaryLabel = {
                        Text(
                            text = curr.name,
                            style = MaterialTheme.typography.caption3
                        )
                    },
                    colors = if (curr.code == currency.code) 
                        ChipDefaults.primaryChipColors() 
                    else 
                        ChipDefaults.secondaryChipColors()
                )
            }
            
            item {
                Text(
                    text = "All Currencies",
                    style = MaterialTheme.typography.caption1,
                    color = MaterialTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
            }
            
            // All currencies
            items(Currency.currencies.size) { index ->
                val curr = Currency.currencies[index]
                Chip(
                    onClick = { viewModel.setCurrency(curr.code) },
                    label = {
                        Text(text = "${curr.symbol} ${curr.code}")
                    },
                    secondaryLabel = {
                        Text(
                            text = curr.name,
                            style = MaterialTheme.typography.caption3
                        )
                    },
                    colors = if (curr.code == currency.code) 
                        ChipDefaults.primaryChipColors() 
                    else 
                        ChipDefaults.secondaryChipColors()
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
