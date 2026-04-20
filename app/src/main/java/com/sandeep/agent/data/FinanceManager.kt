package com.sandeep.agent.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object FinanceManager {
    // Starting with a mock balance of 5000 for visibility
    private val _state = MutableStateFlow(FinanceState(balance = 5000.0)) 
    val state: StateFlow<FinanceState> = _state.asStateFlow()

    fun addTransaction(amount: Double, category: String, note: String, isExpense: Boolean) {
        val transaction = Transaction(
            amount = amount,
            category = category,
            note = note,
            isExpense = isExpense
        )
        
        _state.update { currentState ->
            val newIncome = if (!isExpense) currentState.totalIncome + amount else currentState.totalIncome
            val newExpense = if (isExpense) currentState.totalExpense + amount else currentState.totalExpense
            val newBalance = if (isExpense) currentState.balance - amount else currentState.balance + amount
            
            currentState.copy(
                balance = newBalance,
                totalIncome = newIncome,
                totalExpense = newExpense,
                transactions = listOf(transaction) + currentState.transactions
            )
        }
    }

    fun getBalanceSummary(): String {
        val s = _state.value
        return "Balance: ${s.balance}, Income: ${s.totalIncome}, Expense: ${s.totalExpense}. Recent transactions check: ${s.transactions.take(3)}"
    }
}
