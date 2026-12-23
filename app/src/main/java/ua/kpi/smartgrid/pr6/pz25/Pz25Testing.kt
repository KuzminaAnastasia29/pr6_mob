package ua.kpi.smartgrid.pr6.pz25

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ua.kpi.smartgrid.pr6.DisplayFor
import ua.kpi.smartgrid.pr6.DisplayModeSelector

// Бізнес-логіка для Unit-тестів та мокування (Smart Grid)
open class SmartGridCalculator {
    /**
     * Розраховує ефективну потужність розподілу (кВт) з урахуванням втрат у лінії:
     * P_eff = (voltage * current / 1000) * (1 - lossPercent / 100)
     */
    open fun calculateEffectivePower(voltageV: Double, currentA: Double, lossPercent: Double): Double {
        if (voltageV < 0 || currentA < 0) return 0.0
        val clampedLoss = lossPercent.coerceIn(0.0, 100.0)
        val rawKw = (voltageV * currentA) / 1000.0
        return rawKw * (1.0 - clampedLoss / 100.0)
    }

    open suspend fun calculateAsyncForecast(
        voltageV: Double,
        currentA: Double,
        lossPercent: Double,
        delayMs: Long = 400L
    ): Double {
        delay(delayMs)
        return calculateEffectivePower(voltageV, currentA, lossPercent)
    }
}

@Composable
fun Pz25Screen(calculator: SmartGridCalculator = remember { SmartGridCalculator() }) {
    var mode by remember { mutableStateOf(DisplayFor.BASIC_LEVEL) }
    Column(modifier = Modifier.fillMaxSize()) {
        DisplayModeSelector(selected = mode, onSelectedChange = { mode = it })
        HorizontalDivider()
        when (mode) {
            DisplayFor.BASIC_LEVEL -> Pz25CalculatorUi("Базовий: Розрахунок потужності", calculator, isAsync = false)
            DisplayFor.MIDDLE_LEVEL -> Pz25CalculatorUi("Середній: UI-тестування з моками", calculator, isAsync = false)
            DisplayFor.ADVANCED_LEVEL -> Pz25CalculatorUi("Просунутий: Асинхронний прогноз", calculator, isAsync = true)
        }
    }
}

@Composable
fun Pz25CalculatorUi(
    title: String,
    calculator: SmartGridCalculator,
    isAsync: Boolean
) {
    val scope = rememberCoroutineScope()
    var voltage by remember { mutableStateOf("") }
    var current by remember { mutableStateOf("") }
    var loss by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = voltage,
            onValueChange = { voltage = it },
            label = { Text("Напруга (В)") },
            modifier = Modifier.fillMaxWidth().testTag("voltage_input")
        )
        OutlinedTextField(
            value = current,
            onValueChange = { current = it },
            label = { Text("Струм (А)") },
            modifier = Modifier.fillMaxWidth().testTag("current_input")
        )
        OutlinedTextField(
            value = loss,
            onValueChange = { loss = it },
            label = { Text("Втрати в лінії (%)") },
            modifier = Modifier.fillMaxWidth().testTag("loss_input")
        )

        Button(
            onClick = {
                val v = voltage.toDoubleOrNull() ?: return@Button
                val a = current.toDoubleOrNull() ?: return@Button
                val l = loss.toDoubleOrNull() ?: 0.0

                if (isAsync) {
                    scope.launch {
                        isLoading = true
                        val res = calculator.calculateAsyncForecast(v, a, l)
                        resultText = "Ефективна потужність: ${"%.2f".format(res)} кВт"
                        isLoading = false
                    }
                } else {
                    val res = calculator.calculateEffectivePower(v, a, l)
                    resultText = "Ефективна потужність: ${"%.2f".format(res)} кВт"
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("calc_button")
        ) {
            Text(if (isAsync) "Отримати прогноз" else "Розрахувати")
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.testTag("loading_indicator"))
        }

        resultText?.let { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.testTag("result_text")
            )
        }
    }
}