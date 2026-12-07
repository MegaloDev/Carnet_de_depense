
package com.example.carnetdepense.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert
    suspend fun insert(transaction: Transaction)

    @Query("""
        SELECT * FROM transactions
        ORDER BY date DESC
        LIMIT 20
    """)
    fun getLatestTransactions(): Flow<List<Transaction>>

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE type = :type
    """)
    fun getTotalByType(type: String): Flow<Long>

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<Transaction>>
}
