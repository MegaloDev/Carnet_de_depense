
package com.example.carnetdepense.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val type: String,

    val amount: Long,

    val label: String,

    val date: Long = System.currentTimeMillis()
)
