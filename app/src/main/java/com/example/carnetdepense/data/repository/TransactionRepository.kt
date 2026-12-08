
package com.example.carnetdepense.data.repository

import com.example.carnetdepense.data.local.Transaction
import com.example.carnetdepense.data.local.TransactionDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {

    suspend fun insert(transaction: Transaction) {
        transactionDao.insert(transaction)
    }

    fun getLatestTransactions(): Flow<List<Transaction>> {
        return transactionDao.getLatestTransactions()
    }

    fun getTotalIncome(): Flow<Long> {
        return transactionDao.getTotalByType("INCOME")
    }

    fun getTotalExpenses(): Flow<Long> {
        return transactionDao.getTotalByType("EXPENSE")
    }

    fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions()
    }
}
