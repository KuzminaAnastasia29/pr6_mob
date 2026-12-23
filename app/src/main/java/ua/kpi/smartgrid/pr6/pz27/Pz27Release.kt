package ua.kpi.smartgrid.pr6.pz27

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.random.Random

private data class GridForecastItem(val time: String, val powerKw: Int)

@Composable
fun Pz27Screen() {
    val context = LocalContext.current
    var section by remember { mutableIntStateOf(0) }
    val sections = listOf("Прогноз", "Історія", "Аналітика", "Реліз")

    var forecast by remember {
        mutableStateOf(
            listOf("06:00", "08:00", "10:00", "12:00", "14:00", "16:00", "18:00").map {
                GridForecastItem(it, Random.nextInt(1100, 1650))
            }
        )
    }

    val history = remember {
        listOf(
            GridForecastItem("22/12 06:00", 1320),
            GridForecastItem("22/12 12:00", 1580),
            GridForecastItem("22/12 18:00", 1740),
            GridForecastItem("21/12 06:00", 1210),
            GridForecastItem("21/12 12:00", 1490),
            GridForecastItem("21/12 18:00", 1630)
        )
    }

    val versionInfo = remember {
        runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            "${info.versionName} (${context.packageName})"
        }.getOrDefault("1.0")
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            sections.forEachIndexed { idx, title ->
                Button(
                    onClick = { section = idx },
                    enabled = section != idx,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(4.dp)
                ) { Text(title, style = MaterialTheme.typography.labelSmall) }
            }
        }
        Spacer(Modifier.height(12.dp))

        when (section) {
            0 -> {
                Text("Прогноз навантаження Smart Grid на сьогодні", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(forecast) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.time)
                                Text("${item.powerKw} кВт", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        forecast = forecast.map { it.copy(powerKw = Random.nextInt(1100, 1700)) }
                        Toast.makeText(context, "Прогноз Smart Grid оновлено", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Оновити прогноз") }
            }

            1 -> {
                Text("Історія розподілу електроенергії", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(history) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.time)
                                Text("${item.powerKw} кВт")
                            }
                        }
                    }
                }
            }

            2 -> {
                Text("Аналітика навантаження", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                val maxVal = forecast.maxOf { it.powerKw }.coerceAtLeast(1)
                forecast.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.time, modifier = Modifier.width(52.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp)
                                .padding(horizontal = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(item.powerKw.toFloat() / maxVal.toFloat())
                                    .fillMaxHeight()
                                    .background(Color(0xFFFFB300), RoundedCornerShape(6.dp))
                            )
                        }
                        Text("${item.powerKw} кВт", modifier = Modifier.width(72.dp))
                    }
                }
            }

            3 -> {
                Text("Налаштування релізу та експорт", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Збірка: $versionInfo")
                        Text("Варіант: №8 — Smart Grid")
                        Text("Оптимізація: R8/ProGuard + Build Flavors (demo / full)")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val exportFile = File(context.filesDir, "smartgrid_release_export.csv")
                        val csv = buildString {
                            appendLine("Time,Power_kW")
                            forecast.forEach { appendLine("${it.time},${it.powerKw}") }
                        }
                        exportFile.writeText(csv)
                        Toast.makeText(context, "Експортовано: ${exportFile.name}", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Експорт прогнозів у CSV") }
            }
        }
    }
}