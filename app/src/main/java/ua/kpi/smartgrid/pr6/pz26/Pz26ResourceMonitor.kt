package ua.kpi.smartgrid.pr6.pz26

import android.app.ActivityManager
import android.content.Context
import android.graphics.Color as AndroidColor
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.Process
import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.delay
import ua.kpi.smartgrid.pr6.DisplayFor
import ua.kpi.smartgrid.pr6.DisplayModeSelector

private object DeviceResourceReader {
    private var lastCpuTimeMs = Process.getElapsedCpuTime()
    private var lastWallTimeMs = SystemClock.elapsedRealtime()
    private var lastRxBytes = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)

    fun readCpuPercent(): Int {
        val nowCpu = Process.getElapsedCpuTime()
        val nowWall = SystemClock.elapsedRealtime()
        val wallDelta = (nowWall - lastWallTimeMs).coerceAtLeast(1L)
        val cpuDelta = (nowCpu - lastCpuTimeMs).coerceAtLeast(0L)
        lastCpuTimeMs = nowCpu
        lastWallTimeMs = nowWall
        return ((cpuDelta.toFloat() / wallDelta.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }

    fun readMemoryPercent(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val used = memInfo.totalMem - memInfo.availMem
        return ((used.toDouble() / memInfo.totalMem.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    }

    fun readBatteryPercent(context: Context): Int {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
    }

    fun readNetworkActivityPercent(): Int {
        val currentRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        val deltaKb = ((currentRx - lastRxBytes).coerceAtLeast(0L)) / 1024L
        lastRxBytes = currentRx
        return (deltaKb.toInt() * 5).coerceIn(0, 100)
    }
}

@Composable
fun Pz26Screen(
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    var mode by remember { mutableStateOf(DisplayFor.BASIC_LEVEL) }
    val context = LocalContext.current

    var cpu by remember { mutableIntStateOf(0) }
    var memory by remember { mutableIntStateOf(0) }
    var battery by remember { mutableIntStateOf(0) }
    var network by remember { mutableIntStateOf(0) }

    val cpuHistory = remember { mutableStateListOf<Float>() }
    val memHistory = remember { mutableStateListOf<Float>() }
    val batHistory = remember { mutableStateListOf<Float>() }
    val netHistory = remember { mutableStateListOf<Float>() }

    // Фонове оновлення ресурсів щосекунди через корутину
    LaunchedEffect(Unit) {
        while (true) {
            cpu = DeviceResourceReader.readCpuPercent()
            memory = DeviceResourceReader.readMemoryPercent(context)
            battery = DeviceResourceReader.readBatteryPercent(context)
            network = DeviceResourceReader.readNetworkActivityPercent()

            cpuHistory.add(cpu.toFloat()); if (cpuHistory.size > 20) cpuHistory.removeAt(0)
            memHistory.add(memory.toFloat()); if (memHistory.size > 20) memHistory.removeAt(0)
            batHistory.add(battery.toFloat()); if (batHistory.size > 20) batHistory.removeAt(0)
            netHistory.add(network.toFloat()); if (netHistory.size > 20) netHistory.removeAt(0)

            delay(1000L)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        DisplayModeSelector(selected = mode, onSelectedChange = { mode = it })
        HorizontalDivider()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (mode) {
                DisplayFor.BASIC_LEVEL -> {
                    Text("Базовий: Моніторинг ресурсів термінала", style = MaterialTheme.typography.titleMedium)
                    BasicProgressRow("CPU процесу", cpu)
                    BasicProgressRow("Оперативна пам'ять (RAM)", memory)
                    BasicProgressRow("Заряд батареї", battery)
                }

                DisplayFor.MIDDLE_LEVEL -> {
                    ThemeSwitchRow(isDarkTheme, onToggleTheme)
                    ResourceLineChart("CPU (%)", cpuHistory.toList(), AndroidColor.RED, isDarkTheme)
                    ResourceLineChart("RAM (%)", memHistory.toList(), AndroidColor.GREEN, isDarkTheme)
                    ResourceLineChart("Батарея (%)", batHistory.toList(), AndroidColor.BLUE, isDarkTheme)
                }

                DisplayFor.ADVANCED_LEVEL -> {
                    ThemeSwitchRow(isDarkTheme, onToggleTheme)
                    AnimatedResourceRow("CPU", cpu)
                    AnimatedResourceRow("RAM", memory)
                    AnimatedResourceRow("Батарея", battery)
                    AnimatedResourceRow("Мережева активність", network)

                    Button(onClick = {
                        cpuHistory.clear(); memHistory.clear(); batHistory.clear(); netHistory.clear()
                    }) { Text("Очистити історію графіків") }

                    ResourceLineChart("RAM (%)", memHistory.toList(), AndroidColor.rgb(46, 125, 50), isDarkTheme)
                    ResourceLineChart("Мережа (%)", netHistory.toList(), AndroidColor.MAGENTA, isDarkTheme)
                }
            }
        }
    }
}

@Composable
private fun ThemeSwitchRow(isDarkTheme: Boolean, onToggleTheme: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (isDarkTheme) "Темна тема" else "Світла тема", style = MaterialTheme.typography.titleSmall)
        Switch(checked = isDarkTheme, onCheckedChange = onToggleTheme)
    }
}

@Composable
private fun BasicProgressRow(label: String, percent: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("$label: $percent%")
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(10.dp)
        )
    }
}

@Composable
private fun AnimatedResourceRow(label: String, percent: Int) {
    val animProgress by animateFloatAsState(targetValue = (percent / 100f).coerceIn(0f, 1f), label = label)
    val animColor by animateColorAsState(
        targetValue = when {
            percent > 80 -> Color(0xFFD32F2F)
            percent > 50 -> Color(0xFFF9A825)
            else -> Color(0xFF2E7D32)
        },
        label = "${label}_clr"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("$label: $percent%", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { animProgress },
            color = animColor,
            modifier = Modifier.fillMaxWidth().height(12.dp)
        )
    }
}

@Composable
private fun ResourceLineChart(label: String, points: List<Float>, lineColor: Int, isDark: Boolean) {
    val textColor = if (isDark) AndroidColor.WHITE else AndroidColor.BLACK
    AndroidView(
        factory = { ctx ->
            LineChart(ctx).apply {
                description.isEnabled = false
                axisRight.isEnabled = false
                setTouchEnabled(false)
            }
        },
        update = { chart ->
            val entries = points.mapIndexed { idx, v -> Entry(idx.toFloat(), v) }
            val set = LineDataSet(entries, label).apply {
                color = lineColor
                lineWidth = 2f
                setDrawValues(false)
                setDrawFilled(true)
            }
            chart.data = LineData(set)
            chart.xAxis.textColor = textColor
            chart.axisLeft.textColor = textColor
            chart.legend.textColor = textColor
            chart.invalidate()
        },
        modifier = Modifier.fillMaxWidth().height(170.dp)
    )
}