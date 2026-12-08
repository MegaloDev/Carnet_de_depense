
package com.example.carnetdepense.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carnetdepense.data.local.Transaction
import com.example.carnetdepense.ui.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.runtime.saveable.rememberSaveable
import com.example.carnetdepense.ui.components.AddTransactionSheet

private val DarkBlue = Color(0xFF172554)
private val IncomeGreen = Color(0xFF16A34A)
private val ExpenseRed = Color(0xFFDC2626)

@Composable
fun DashboardScreen(
    viewModel: TransactionViewModel
) {
    val transactions by viewModel.transactions.collectAsState()
    val dashboard by viewModel.dashboardState.collectAsState()

    var showAddSheet by rememberSaveable {
        mutableStateOf(false)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    showAddSheet = true
                },
                containerColor = DarkBlue,
                contentColor = Color.White
            ) {
                Text("+", fontSize = 30.sp)
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F6FA))
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "CarnetDepense",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Carte du solde
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = DarkBlue
                )
            ) {
                Column(
                    modifier = Modifier.padding(22.dp)
                ) {
                    Text(
                        text = "Solde disponible",
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${formatAmount(dashboard.balance)} Ar",
                        color = if (dashboard.balance < 0) {
                            Color(0xFFFF7777)
                        } else {
                            Color.White
                        },
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cartes entrées et dépenses
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Entrées",
                    amount = dashboard.totalIncome,
                    color = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Dépenses",
                    amount = dashboard.totalExpenses,
                    color = ExpenseRed,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Transactions récentes",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucune transaction pour l'instant",
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = transactions,
                        key = { it.id }
                    ) { transaction ->
                        TransactionItem(transaction)
                    }
                }
            }
        }
    }
    if (showAddSheet) {
        AddTransactionSheet(
            onDismiss = {
                showAddSheet = false
            },
            onSave = { type, amount, label ->
                viewModel.addTransaction(
                    type = type,
                    amount = amount,
                    label = label
                )
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    amount: Long,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(title, color = Color.Gray)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${formatAmount(amount)} Ar",
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }
    }
}

@Composable
private fun TransactionItem(
    transaction: Transaction
) {
    val isIncome = transaction.type == "INCOME"

    val color = if (isIncome) IncomeGreen else ExpenseRed
    val sign = if (isIncome) "+" else "-"

    val date = remember(transaction.date) {
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).format(Date(transaction.date))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = transaction.label,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = date,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Text(
                text = "$sign${formatAmount(transaction.amount)} Ar",
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatAmount(amount: Long): String {
    return String.format(
        Locale.FRANCE,
        "%,d",
        amount
    ).replace(',', ' ')
}
