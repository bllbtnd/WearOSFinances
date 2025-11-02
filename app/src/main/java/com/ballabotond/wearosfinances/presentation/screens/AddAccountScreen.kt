package com.ballabotond.wearosfinances.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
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
fun AddAccountScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    val currency by viewModel.currency.collectAsState()
    var name by remember { mutableStateOf("") }
    var balance by remember { mutableStateOf(0.0) }
    var selectedColorIndex by remember { mutableStateOf(0) }
    var showNameInput by remember { mutableStateOf(false) }
    val listState = rememberScalingLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    var lastScrollTime by remember { mutableStateOf(0L) }
    var scrollVelocity by remember { mutableStateOf(1.0) }
    
    val colors = listOf(
        0xFF4CAF50 to "Green",
        0xFF2196F3 to "Blue",
        0xFFF44336 to "Red",
        0xFFFF9800 to "Orange",
        0xFF9C27B0 to "Purple",
        0xFFFFEB3B to "Yellow",
        0xFF00BCD4 to "Cyan",
        0xFFE91E63 to "Pink"
    )
    
    val presetNames = listOf("Cash", "Bank", "Savings", "Credit", "Wallet", "Custom...")
    
    if (showNameInput) {
        // Custom name input screen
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
                        text = "Account Name",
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
                            BasicTextField(
                                value = name,
                                onValueChange = { 
                                    if (it.length <= 15) name = it 
                                },
                                textStyle = TextStyle(
                                    color = MaterialTheme.colors.onSurface,
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Center
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colors.primary),
                                decorationBox = { innerTextField ->
                                    if (name.isEmpty()) {
                                        Text(
                                            text = "Type name...",
                                            style = MaterialTheme.typography.body2,
                                            color = MaterialTheme.colors.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    innerTextField()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                
                item {
                    Chip(
                        onClick = { 
                            if (name.isNotEmpty()) {
                                showNameInput = false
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
                        enabled = name.isNotEmpty()
                    )
                }
                
                item {
                    Chip(
                        onClick = { 
                            name = ""
                            showNameInput = false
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
        // Main add account screen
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
                                balance = (balance + increment).coerceAtMost(999999.0)
                            } else if (delta < 0) {
                                balance = (balance - increment).coerceAtLeast(0.0)
                            }
                            listState.scrollToItem(2) // Keep balance visible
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
                    LaunchedEffect(Unit) {
                        focusRequester.requestFocus()
                    }
                    
                    Text(
                        text = "Add Account",
                        style = MaterialTheme.typography.title3,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                
                // Name selector
                item {
                    Chip(
                        onClick = {
                            val currentIndex = presetNames.indexOf(name)
                            val nextIndex = (currentIndex + 1) % presetNames.size
                            val nextName = presetNames[nextIndex]
                            if (nextName == "Custom...") {
                                name = ""
                                showNameInput = true
                            } else {
                                name = nextName
                            }
                        },
                        label = {
                            Column {
                                Text(
                                    text = "Name",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = if (name.isEmpty()) "Tap to set" else name,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
                
                // Initial balance with rotary scroll
                item {
                    Chip(
                        onClick = { },
                        label = {
                            Column {
                                Text(
                                    text = "Initial Balance",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = "${currency.symbol}${String.format("%.0f", balance)}",
                                    fontWeight = FontWeight.Medium,
                                    style = MaterialTheme.typography.title2
                                )
                            }
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
                
                // Color selector
                item {
                    Chip(
                        onClick = {
                            selectedColorIndex = (selectedColorIndex + 1) % colors.size
                        },
                        label = {
                            Column {
                                Text(
                                    text = "Color",
                                    style = MaterialTheme.typography.caption2
                                )
                                Text(
                                    text = colors[selectedColorIndex].second,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(
                                        Color(colors[selectedColorIndex].first),
                                        shape = MaterialTheme.shapes.small
                                    )
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors()
                    )
                }
                
                // Save button
                item {
                    Chip(
                        onClick = {
                            if (name.isNotEmpty()) {
                                viewModel.addAccount(
                                    name = name,
                                    initialBalance = balance,
                                    color = colors[selectedColorIndex].first
                                )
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
                        enabled = name.isNotEmpty()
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
