package com.sandeep.agent.data

import java.util.Date

data class Transaction(
    val id: String = java.util.UUID.randomUUID().toString(),
    val amount: Double,
    val category: String,
    val note: String,
    val date: Date = Date(),
    val isExpense: Boolean = true
)

data class FinanceState(
    val balance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val transactions: List<Transaction> = emptyList()
)
