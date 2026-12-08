
package com.example.carnetdepense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.carnetdepense.ui.screens.DashboardScreen
import com.example.carnetdepense.ui.theme.CarnetDepenseTheme
import com.example.carnetdepense.ui.viewmodel.TransactionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: TransactionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            CarnetDepenseTheme {
                DashboardScreen(
                    viewModel = viewModel
                )
            }
        }
    }
}
