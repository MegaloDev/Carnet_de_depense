
package com.example.carnetdepense.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carnetdepense.data.local.Transaction
import com.example.carnetdepense.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val totalIncome: Long = 0L,
    val totalExpenses: Long = 0L
) {
    val balance: Long
        get() = totalIncome - totalExpenses
}

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    val transactions: StateFlow<List<Transaction>> =
        repository.getLatestTransactions()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val dashboardState: StateFlow<DashboardUiState> =
        combine(
            repository.getTotalIncome(),
            repository.getTotalExpenses()
        ) { income, expenses ->
            DashboardUiState(
                totalIncome = income,
                totalExpenses = expenses
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DashboardUiState()
        )

    fun addTransaction(
        type: String,
        amount: Long,
        label: String
    ) {
        if (amount <= 0L || label.isBlank()) return

        viewModelScope.launch {
            repository.insert(
                Transaction(
                    type = type,
                    amount = amount,
                    label = label.trim()
                )
            )
        }
    }
}
