package ua.kpi.smartgrid.pr6.pz24

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.view.View
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ua.kpi.smartgrid.pr6.DisplayFor
import ua.kpi.smartgrid.pr6.DisplayModeSelector
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Pz24Screen() {
    var mode by remember { mutableStateOf(DisplayFor.BASIC_LEVEL) }
    Column(modifier = Modifier.fillMaxSize()) {
        DisplayModeSelector(selected = mode, onSelectedChange = { mode = it })
        HorizontalDivider()
        when (mode) {
            DisplayFor.BASIC_LEVEL -> Pz24Basic()
            DisplayFor.MIDDLE_LEVEL -> Pz24Medium()
            DisplayFor.ADVANCED_LEVEL -> Pz24Advanced()
        }
    }
}

@Composable
private fun Pz24Basic() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Натисніть кнопку для створення PDF") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Базовий: PDF з текстом і таблицею Smart Grid", style = MaterialTheme.typography.titleMedium)
        Button(onClick = {
            scope.launch {
                val path = withContext(Dispatchers.IO) { generateBasicSmartGridPdf(context) }
                status = "PDF збережено:\n$path"
            }
        }) { Text("Згенерувати базовий PDF") }
        Text(status, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Pz24Medium() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Готово до генерації PDF із графіком") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Середній: PDF зі стилями, таблицею та графіком", style = MaterialTheme.typography.titleMedium)
        Button(onClick = {
            scope.launch {
                val path = generateMediumSmartGridPdf(context)
                status = "PDF із графіком збережено:\n$path"
            }
        }) { Text("Згенерувати PDF з графіком") }
        Text(status, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Pz24Advanced() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pointsCount by remember { mutableStateOf("10") }
    var maxPower by remember { mutableStateOf("220") }
    var minTemp by remember { mutableStateOf("25") }
    var status by remember { mutableStateOf("Введіть параметри та згенеруйте 3-сторінковий звіт") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Просунутий: Багатосторінковий PDF-звіт", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = pointsCount, onValueChange = { pointsCount = it }, label = { Text("Кількість точок") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = maxPower, onValueChange = { maxPower = it }, label = { Text("Макс. навантаження (кВт)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = minTemp, onValueChange = { minTemp = it }, label = { Text("Мін. температура трансформатора (°C)") }, modifier = Modifier.fillMaxWidth())

        Button(onClick = {
            scope.launch {
                val path = generateAdvancedSmartGridPdf(
                    context = context,
                    points = (pointsCount.toIntOrNull() ?: 10).coerceIn(3, 24),
                    maxPowerVal = (maxPower.toIntOrNull() ?: 220).coerceAtLeast(50),
                    minTempVal = minTemp.toIntOrNull() ?: 25
                )
                status = "Багатосторінковий PDF (3 стор.) збережено:\n$path"
            }
        }) { Text("Згенерувати багатосторінковий PDF") }

        Text(status, style = MaterialTheme.typography.bodySmall)
    }
}

private fun pdfOutputDir(context: Context): File =
    context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir

private fun renderChartBitmap(context: Context, entries: List<Entry>): Bitmap {
    val width = 500
    val height = 320
    val chart = LineChart(context).apply {
        val dataSet = LineDataSet(entries, "Навантаження Smart Grid (кВт)").apply {
            color = AndroidColor.BLUE
            lineWidth = 2f
            valueTextColor = AndroidColor.BLACK
            setCircleColor(AndroidColor.RED)
        }
        data = LineData(dataSet)
        description.text = "Часові інтервали"
        axisRight.isEnabled = false
        measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
        )
        layout(0, 0, width, height)
    }
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(AndroidColor.WHITE)
    chart.draw(canvas)
    return bitmap
}

private fun generateBasicSmartGridPdf(context: Context): String {
    val pdf = PdfDocument()
    val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
    val canvas = page.canvas

    val titlePaint = Paint().apply { textSize = 18f; typeface = Typeface.DEFAULT_BOLD; color = AndroidColor.BLACK }
    val textPaint = Paint().apply { textSize = 12f; color = AndroidColor.DKGRAY }
    val borderPaint = Paint().apply { style = Paint.Style.STROKE; color = AndroidColor.GRAY; strokeWidth = 1f }

    canvas.drawText("Звіт системи розподілу електроенергії (Smart Grid)", 40f, 50f, titlePaint)
    canvas.drawText("Базовий рівень: зведені показники підстанцій за добу.", 40f, 75f, textPaint)

    val headers = listOf("Час", "Потужність (кВт)", "Температура (°C)")
    val colX = listOf(40f, 200f, 380f)
    var y = 110f
    headers.forEachIndexed { i, h -> canvas.drawText(h, colX[i] + 5f, y, titlePaint.apply { textSize = 12f }) }
    canvas.drawRect(40f, y - 16f, 540f, y + 8f, borderPaint)

    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    repeat(6) { idx ->
        y += 26f
        canvas.drawText("${sdf.format(Date())} (+${idx}г)", colX[0] + 5f, y, textPaint)
        canvas.drawText("${(90..210).random()}", colX[1] + 5f, y, textPaint)
        canvas.drawText("${(22..45).random()}", colX[2] + 5f, y, textPaint)
        canvas.drawRect(40f, y - 16f, 540f, y + 8f, borderPaint)
    }

    pdf.finishPage(page)
    val file = File(pdfOutputDir(context), "Basic_SmartGrid_Report.pdf")
    FileOutputStream(file).use { pdf.writeTo(it) }
    pdf.close()
    return file.absolutePath
}

private suspend fun generateMediumSmartGridPdf(context: Context): String {
    val entries = (0..5).map { i -> Entry(i.toFloat(), (80..220).random().toFloat()) }
    // LineChart створюємо у Main-потоці, запис PDF — у IO
    val chartBitmap = withContext(Dispatchers.Main) { renderChartBitmap(context, entries) }

    return withContext(Dispatchers.IO) {
        val pdf = PdfDocument()
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val canvas = page.canvas

        val titlePaint = Paint().apply { textSize = 18f; typeface = Typeface.DEFAULT_BOLD; color = AndroidColor.rgb(25, 118, 210) }
        val textPaint = Paint().apply { textSize = 12f; color = AndroidColor.BLACK }
        val borderPaint = Paint().apply { style = Paint.Style.STROKE; color = AndroidColor.GRAY }

        canvas.drawText("Звіт Smart Grid (Середній рівень)", 40f, 48f, titlePaint)
        canvas.drawText("Динамічна таблиця навантаження та вбудований графік:", 40f, 72f, textPaint)

        var y = 105f
        entries.forEachIndexed { idx, entry ->
            canvas.drawText("Інтервал #${idx + 1}", 48f, y, textPaint)
            canvas.drawText("${entry.y.toInt()} кВт", 220f, y, textPaint)
            canvas.drawText("${(24..42).random()} °C", 390f, y, textPaint)
            canvas.drawRect(40f, y - 16f, 540f, y + 8f, borderPaint)
            y += 26f
        }

        canvas.drawBitmap(chartBitmap, 45f, y + 24f, null)
        pdf.finishPage(page)

        val file = File(pdfOutputDir(context), "Medium_SmartGrid_Report.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        file.absolutePath
    }
}

private suspend fun generateAdvancedSmartGridPdf(
    context: Context,
    points: Int,
    maxPowerVal: Int,
    minTempVal: Int
): String {
    val rows = (0 until points).map { idx ->
        Triple("Точка #${idx + 1}", (30..maxPowerVal).random().toFloat(), (minTempVal..(minTempVal + 20)).random())
    }
    val entries = rows.mapIndexed { idx, row -> Entry(idx.toFloat(), row.second) }
    val chartBitmap = withContext(Dispatchers.Main) { renderChartBitmap(context, entries) }

    return withContext(Dispatchers.IO) {
        val pdf = PdfDocument()
        val titlePaint = Paint().apply { textSize = 18f; typeface = Typeface.DEFAULT_BOLD; color = AndroidColor.BLACK }
        val textPaint = Paint().apply { textSize = 12f; color = AndroidColor.DKGRAY }
        val borderPaint = Paint().apply { style = Paint.Style.STROKE; color = AndroidColor.GRAY }

        // Сторінка 1: Таблиця показників
        val p1 = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        p1.canvas.drawText("Звіт Smart Grid — Стор. 1/3 (Таблиця)", 40f, 48f, titlePaint)
        var y = 85f
        rows.forEach { (label, power, temp) ->
            p1.canvas.drawText(label, 48f, y, textPaint)
            p1.canvas.drawText("${power.toInt()} кВт", 220f, y, textPaint)
            p1.canvas.drawText("$temp °C", 390f, y, textPaint)
            p1.canvas.drawRect(40f, y - 15f, 540f, y + 7f, borderPaint)
            y += 24f
        }
        pdf.finishPage(p1)

        // Сторінка 2: Графік навантаження
        val p2 = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 2).create())
        p2.canvas.drawText("Звіт Smart Grid — Стор. 2/3 (Графік)", 40f, 48f, titlePaint)
        p2.canvas.drawBitmap(chartBitmap, 45f, 90f, null)
        pdf.finishPage(p2)

        // Сторінка 3: Аналітичні висновки
        val avgPower = rows.map { it.second }.average()
        val peakPower = rows.maxOf { it.second }
        val p3 = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 3).create())
        p3.canvas.drawText("Звіт Smart Grid — Стор. 3/3 (Висновки)", 40f, 48f, titlePaint)
        p3.canvas.drawText("• Кількість вимірів: $points", 40f, 95f, textPaint)
        p3.canvas.drawText("• Середнє навантаження: ${"%.1f".format(avgPower)} кВт", 40f, 120f, textPaint)
        p3.canvas.drawText("• Пікове навантаження: ${"%.1f".format(peakPower)} кВт", 40f, 145f, textPaint)
        p3.canvas.drawText("• Мінімальна задана температура: $minTempVal °C", 40f, 170f, textPaint)
        p3.canvas.drawText("Рекомендація: перерозподіліть пікове навантаження на резервну лінію.", 40f, 210f, textPaint)
        pdf.finishPage(p3)

        val file = File(pdfOutputDir(context), "Advanced_SmartGrid_Report.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        file.absolutePath
    }
}