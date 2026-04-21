package com.sandeep.agent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandeep.agent.ai.GeminiService
import com.sandeep.agent.data.FinanceManager
import com.sandeep.agent.data.FinanceState
import com.sandeep.agent.logic.VoiceManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    geminiService: GeminiService,
    voiceManager: VoiceManager
) {
    val financeState by FinanceManager.state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var inputText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    // Update voice manager callbacks
    LaunchedEffect(Unit) {
        voiceManager.onResults = { text -> inputText = text }
        voiceManager.onError = { isListening = false }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            SmartInputBar(
                text = inputText,
                onTextChange = { inputText = it },
                onMicClick = {
                    if (isListening) {
                        voiceManager.stopListening()
                        isListening = false
                    } else {
                        voiceManager.startListening()
                        isListening = true
                    }
                },
                onAddClick = {
                    scope.launch {
                        isProcessing = true
                        val textToProcess = inputText
                        val errorMessage = geminiService.analyzeAndAdd(textToProcess)
                        
                        if (errorMessage == null) {
                            inputText = "" // Only clear on success
                            snackbarHostState.showSnackbar("Transaction added!")
                        } else {
                            // Show the specific error message for debugging
                            snackbarHostState.showSnackbar(errorMessage)
                        }
                        isProcessing = false
                        isListening = false
                    }
                },
                isListening = isListening,
                isProcessing = isProcessing
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5F7FA))
        ) {
            DashboardHeader(financeState)
            
            Text(
                text = "Recent Transactions",
                modifier = Modifier.padding(16.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D3436)
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(financeState.transactions) { transaction ->
                    TransactionItem(transaction)
                }
            }
        }
    }
}

@Composable
fun DashboardHeader(state: FinanceState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2D3436)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Total Balance", color = Color.LightGray, fontSize = 14.sp)
            Text(
                "₹${state.balance}",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                FinanceSummaryItem("Income", "₹${state.totalIncome}", Color(0xFF00B894))
                FinanceSummaryItem("Expense", "₹${state.totalExpense}", Color(0xFFD63031))
            }
        }
    }
}

@Composable
fun FinanceSummaryItem(label: String, value: String, color: Color) {
    Column {
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TransactionItem(transaction: com.sandeep.agent.data.Transaction) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (transaction.isExpense) Color(0xFFFF7675).copy(alpha = 0.1f)
                        else Color(0xFF55E6C1).copy(alpha = 0.1f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = transaction.category.take(1).uppercase(),
                    color = if (transaction.isExpense) Color(0xFFD63031) else Color(0xFF00B894),
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.note, fontWeight = FontWeight.SemiBold)
                Text(transaction.category, fontSize = 12.sp, color = Color.Gray)
            }
            
            Text(
                text = "${if (transaction.isExpense) "-" else "+"} ₹${transaction.amount}",
                color = if (transaction.isExpense) Color(0xFFD63031) else Color(0xFF00B894),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onMicClick: () -> Unit,
    onAddClick: () -> Unit,
    isListening: Boolean,
    isProcessing: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 8.dp,
        shadowElevation = 16.dp
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("Add transaction (e.g. 50 for chai)") },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                trailingIcon = {
                    IconButton(onClick = onMicClick) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Mic",
                            tint = if (isListening) Color.Red else Color.Gray
                        )
                    }
                }
            )
            
            if (text.isNotBlank()) {
                FloatingActionButton(
                    onClick = { if (!isProcessing) onAddClick() },
                    modifier = Modifier.size(48.dp),
                    containerColor = Color(0xFF2D3436),
                    contentColor = Color.White
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                }
            }
        }
    }
}
