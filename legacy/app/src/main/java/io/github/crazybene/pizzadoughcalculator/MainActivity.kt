package io.github.crazybene.pizzadoughcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import io.github.crazybene.pizzadoughcalculator.data.CalculatorStateRepository
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorViewModel
import io.github.crazybene.pizzadoughcalculator.presentation.Calculator
import io.github.crazybene.pizzadoughcalculator.ui.theme.PizzaDoughCalculatorTheme

class MainActivity : ComponentActivity() {
    private val repository by lazy { CalculatorStateRepository(this) }
    private val viewModel: CalculatorViewModel by viewModels {
        CalculatorViewModel.provideFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzaDoughCalculatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Calculator(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}
