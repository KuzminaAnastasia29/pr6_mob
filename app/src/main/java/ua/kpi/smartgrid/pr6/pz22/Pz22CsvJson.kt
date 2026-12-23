package ua.kpi.smartgrid.pr6.pz22

import android.graphics.Color as AndroidColor
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ua.kpi.smartgrid.pr6.DisplayFor
import ua.kpi.smartgrid.pr6.DisplayModeSelector
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

data class EnergyRecord(
    val date: String,
    val power: Double,
    val status: String = "Активна"
)

@Composable
fun Pz22Screen() {
    var mode by remember { mutableStateOf(DisplayFor.BASIC_LEVEL) }
    Column(modifier = Modifier.fillMaxSize()) {
        DisplayModeSelector(selected = mode, onSelectedChange = { mode = it })
        HorizontalDivider()
        when (mode) {
            DisplayFor.BASIC_LEVEL -> Pz22BasicCsv()
            DisplayFor.MIDDLE_LEVEL -> Pz22MediumJson()
            DisplayFor.ADVANCED_LEVEL -> Pz22AdvancedAnalytics()
        }
    }
}

@Composable
private fun Pz22BasicCsv() {
    val context = LocalContext.current
    val file = remember { File(context.filesDir, "smartgrid_data.csv") }
    var date by remember { mutableStateOf("2026-12-23") }
    var power by remember { mutableStateOf("") }
    var records by remember { mutableStateOf(emptyList<EnergyRecord>()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Базовий: CSV-сховище Smart Grid", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Дата (yyyy-MM-dd)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = power,
            onValueChange = { power = it },
            label = { Text("Потужність розподілу (кВт)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val parsed = power.toDoubleOrNull()
                    if (date.isBlank() || parsed == null) {
                        Toast.makeText(context, "Перевірте дату та потужність", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    runCatching { file.appendText("$date,$parsed\n") }
                        .onSuccess {
                            power = ""
                            records = loadCsvRecords(file)
                        }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Зберегти CSV") }

            Button(
                onClick = { records = loadCsvRecords(file) },
                modifier = Modifier.weight(1f)
            ) { Text("Завантажити") }
        }
        Spacer(Modifier.height(6.dp))
        Button(
            onClick = {
                if (file.exists()) file.delete()
                records = emptyList()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Видалити файл CSV") }

        Spacer(Modifier.height(12.dp))
        Text("Записи з CSV (${records.size}):", style = MaterialTheme.typography.titleSmall)
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(records) { rec ->
                Text("Дата: ${rec.date} | Потужність: ${rec.power} кВт", modifier = Modifier.padding(vertical = 6.dp))
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun Pz22MediumJson() {
    val context = LocalContext.current
    val gson = remember { Gson() }
    val file = remember { File(context.filesDir, "smartgrid_data.json") }
    var date by remember { mutableStateOf("2026-12-23") }
    var power by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Активна") }
    var records by remember { mutableStateOf(emptyList<EnergyRecord>()) }

    fun loadJson(): List<EnergyRecord> = runCatching {
        if (!file.exists()) return emptyList()
        val text = file.readText()
        if (text.isBlank()) return emptyList()
        val type = object : TypeToken<List<EnergyRecord>>() {}.type
        gson.fromJson<List<EnergyRecord>>(text, type) ?: emptyList()
    }.getOrDefault(emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Середній: JSON-серіалізація Smart Grid", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Дата (yyyy-MM-dd)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(value = power, onValueChange = { power = it }, label = { Text("Потужність (кВт)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Статус (Активна / Перевантаження / Резерв)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val p = power.toDoubleOrNull()
                    if (date.isBlank() || p == null) {
                        Toast.makeText(context, "Некоректні дані", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val updated = loadJson() + EnergyRecord(date, p, status.ifBlank { "Активна" })
                    file.writeText(gson.toJson(updated))
                    records = updated
                    power = ""
                },
                modifier = Modifier.weight(1f)
            ) { Text("Зберегти JSON") }

            Button(
                onClick = { records = loadJson() },
                modifier = Modifier.weight(1f)
            ) { Text("Завантажити") }
        }
        Spacer(Modifier.height(6.dp))
        Button(
            onClick = {
                if (file.exists()) file.delete()
                records = emptyList()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Видалити файл JSON") }

        Spacer(Modifier.height(10.dp))
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(records) { rec ->
                Text("${rec.date} | ${rec.power} кВт | Статус: ${rec.status}", modifier = Modifier.padding(vertical = 6.dp))
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun Pz22AdvancedAnalytics() {
    val context = LocalContext.current
    val csvFile = remember { File(context.filesDir, "smartgrid_data.csv") }
    var records by remember { mutableStateOf(loadCsvRecords(csvFile)) }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var sortByPower by remember { mutableStateOf(false) }

    val filteredRecords by remember(records, startDate, endDate, sortByPower) {
        derivedStateOf {
            filterAndSortRecords(records, startDate, endDate, if (sortByPower) "power" else "date")
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Просунутий: Аналітика CSV на графіку", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = startDate,
                onValueChange = { startDate = it },
                label = { Text("Дата від") },
                placeholder = { Text("2026-12-01") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = endDate,
                onValueChange = { endDate = it },
                label = { Text("Дата до") },
                placeholder = { Text("2026-12-31") },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (!csvFile.exists() || csvFile.readText().isBlank()) {
                        // Заповнюємо демо-даними, якщо файл порожній
                        csvFile.writeText(
                            "2026-12-19,145.0\n2026-12-20,178.5\n2026-12-21,162.0\n2026-12-22,210.0\n2026-12-23,194.0\n"
                        )
                    }
                    records = loadCsvRecords(csvFile)
                },
                modifier = Modifier.weight(1f)
            ) { Text("Завантажити CSV") }

            OutlinedButton(
                onClick = { sortByPower = !sortByPower },
                modifier = Modifier.weight(1f)
            ) { Text(if (sortByPower) "Сорт: Потужн." else "Сорт: Дата") }
        }
        Spacer(Modifier.height(12.dp))

        AndroidView(
            factory = { ctx ->
                LineChart(ctx).apply {
                    description.isEnabled = false
                    xAxis.position = XAxis.XAxisPosition.BOTTOM
                    xAxis.granularity = 1f
                    axisRight.isEnabled = false
                }
            },
            update = { chart ->
                if (filteredRecords.isNotEmpty()) {
                    val entries = filteredRecords.mapIndexed { idx, rec -> Entry(idx.toFloat(), rec.power.toFloat()) }
                    val dataSet = LineDataSet(entries, "Потужність Smart Grid (кВт)").apply {
                        color = AndroidColor.BLUE
                        setCircleColor(AndroidColor.RED)
                        lineWidth = 2.5f
                        valueTextSize = 10f
                    }
                    chart.data = LineData(dataSet)
                    chart.xAxis.valueFormatter = IndexAxisValueFormatter(filteredRecords.map { it.date })
                    chart.invalidate()
                } else {
                    chart.clear()
                    chart.invalidate()
                }
            },
            modifier = Modifier.fillMaxWidth().height(300.dp)
        )
    }
}

private fun loadCsvRecords(file: File): List<EnergyRecord> {
    if (!file.exists()) return emptyList()
    return runCatching {
        file.readLines().mapNotNull { line ->
            val parts = line.split(",")
            if (parts.size >= 2) {
                val power = parts[1].trim().toDoubleOrNull() ?: return@mapNotNull null
                EnergyRecord(parts[0].trim(), power)
            } else null
        }
    }.getOrDefault(emptyList())
}

private fun filterAndSortRecords(
    records: List<EnergyRecord>,
    startDate: String,
    endDate: String,
    sortBy: String
): List<EnergyRecord> {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val start = startDate.takeIf { it.isNotBlank() }?.let { runCatching { sdf.parse(it) }.getOrNull() }
    val end = endDate.takeIf { it.isNotBlank() }?.let { runCatching { sdf.parse(it) }.getOrNull() }

    val filtered = records.filter { rec ->
        val d = runCatching { sdf.parse(rec.date) }.getOrNull() ?: return@filter true
        val afterStart = start?.let { !d.before(it) } ?: true
        val beforeEnd = end?.let { !d.after(it) } ?: true
        afterStart && beforeEnd
    }
    return if (sortBy == "power") filtered.sortedBy { it.power } else filtered.sortedBy { it.date }
}