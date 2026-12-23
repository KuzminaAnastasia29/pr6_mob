package ua.kpi.smartgrid.pr6.pz21

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ua.kpi.smartgrid.pr6.DisplayFor
import ua.kpi.smartgrid.pr6.DisplayModeSelector
import kotlin.random.Random

@Composable
fun Pz21Screen() {
    var mode by remember { mutableStateOf(DisplayFor.BASIC_LEVEL) }
    Column(modifier = Modifier.fillMaxSize()) {
        DisplayModeSelector(selected = mode, onSelectedChange = { mode = it })
        HorizontalDivider()
        when (mode) {
            DisplayFor.BASIC_LEVEL -> Pz21Basic()
            DisplayFor.MIDDLE_LEVEL -> Pz21Medium()
            DisplayFor.ADVANCED_LEVEL -> Pz21Advanced()
        }
    }
}

@Composable
private fun Pz21Basic() {
    var loadPercent by remember { mutableFloatStateOf(45f) }
    val animatedLoad by animateFloatAsState(
        targetValue = loadPercent,
        animationSpec = tween(durationMillis = 350),
        label = "basicLoad"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Базовий: Потужність вузла Smart Grid", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
        ) {
            Box(
                modifier = Modifier
                    .width(maxWidth * (animatedLoad / 100f).coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(Color(0xFF1976D2), RoundedCornerShape(10.dp))
            )
        }

        Spacer(Modifier.height(16.dp))
        Slider(
            value = loadPercent,
            onValueChange = { loadPercent = it },
            valueRange = 0f..100f
        )
        Text("${loadPercent.toInt()} кВт", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun Pz21Medium() {
    var power by remember { mutableFloatStateOf(60f) }
    var temp by remember { mutableFloatStateOf(35f) }
    var efficiency by remember { mutableFloatStateOf(82f) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Середній: Динамічний монітор підстанції", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))

        AnimatedMetricBar("Потужність мережі (кВт)", power)
        AnimatedMetricBar("Температура трансформатора (°C)", temp)
        AnimatedMetricBar("ККД розподілу (%)", efficiency)

        Spacer(Modifier.height(20.dp))
        Button(onClick = {
            power = Random.nextFloat() * 100f
            temp = Random.nextFloat() * 100f
            efficiency = Random.nextFloat() * 100f
        }) {
            Text("Оновити показники")
        }
    }
}

@Composable
private fun Pz21Advanced() {
    var power by remember { mutableFloatStateOf(50f) }
    var temp by remember { mutableFloatStateOf(30f) }
    var efficiency by remember { mutableFloatStateOf(78f) }

    // Реактивний взаємозв'язок: зміна потужності автоматично впливає на ККД та температуру
    LaunchedEffect(power) {
        temp = (20f + power * 0.65f).coerceIn(0f, 100f)
        efficiency = (95f - (power - 55f).let { kotlin.math.abs(it) } * 0.5f).coerceIn(10f, 100f)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Просунутий: Інтерактивний дашборд Smart Grid", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        InteractiveMetricBar("Потужність (кВт)", power) { power = it }
        InteractiveMetricBar("Температура (°C)", temp) { temp = it }
        InteractiveMetricBar("Ефективність (%)", efficiency) { efficiency = it }

        Spacer(Modifier.height(12.dp))
        Text(
            text = "Натисніть на шкалу (+10, після 100 — скидання на 10), щоб перевірити зв'язок параметрів",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun AnimatedMetricBar(label: String, value: Float) {
    val animatedValue by animateFloatAsState(targetValue = value, animationSpec = tween(400), label = label)
    val animatedColor by animateColorAsState(
        targetValue = when {
            value > 75f -> Color(0xFF2E7D32)
            value > 40f -> Color(0xFFF9A825)
            else -> Color(0xFFC62828)
        },
        label = "${label}_color"
    )

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text("$label: ${animatedValue.toInt()}")
        Spacer(Modifier.height(4.dp))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        ) {
            Box(
                modifier = Modifier
                    .width(maxWidth * (animatedValue / 100f).coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(animatedColor, RoundedCornerShape(8.dp))
            )
        }
    }
}

@Composable
private fun InteractiveMetricBar(label: String, value: Float, onChange: (Float) -> Unit) {
    val animatedValue by animateFloatAsState(targetValue = value, animationSpec = tween(350), label = label)
    val animatedColor by animateColorAsState(
        targetValue = when {
            value > 75f -> Color(0xFF2E7D32)
            value > 40f -> Color(0xFFF9A825)
            else -> Color(0xFFC62828)
        },
        label = "${label}_intColor"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable {
                val next = if (value >= 95f) 10f else (value + 10f).coerceIn(0f, 100f)
                onChange(next)
            }
    ) {
        Text("$label: ${animatedValue.toInt()}")
        Spacer(Modifier.height(4.dp))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        ) {
            Box(
                modifier = Modifier
                    .width(maxWidth * (animatedValue / 100f).coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(animatedColor, RoundedCornerShape(12.dp))
            )
        }
    }
}