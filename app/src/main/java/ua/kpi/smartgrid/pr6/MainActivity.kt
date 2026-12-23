package ua.kpi.smartgrid.pr6

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import ua.kpi.smartgrid.pr6.pz21.Pz21Screen
import ua.kpi.smartgrid.pr6.pz22.Pz22Screen
import ua.kpi.smartgrid.pr6.pz23.Pz23Screen
import ua.kpi.smartgrid.pr6.pz24.Pz24Screen
import ua.kpi.smartgrid.pr6.pz25.Pz25Screen
import ua.kpi.smartgrid.pr6.pz26.Pz26Screen
import ua.kpi.smartgrid.pr6.pz27.Pz27Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("smartgrid_prefs", Context.MODE_PRIVATE)
        val initialDark = prefs.getBoolean("dark_theme", false)

        setContent {
            var isDarkTheme by remember { mutableStateOf(initialDark) }
            val colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()

            MaterialTheme(colorScheme = colorScheme) {
                var selectedTab by remember { mutableIntStateOf(0) }
                val tabs = listOf("ПЗ 21", "ПЗ 22", "ПЗ 23", "ПЗ 24", "ПЗ 25", "ПЗ 26", "ПЗ 27")

                Scaffold(
                    topBar = {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            ScrollableTabRow(selectedTabIndex = selectedTab) {
                                tabs.forEachIndexed { index, title ->
                                    Tab(
                                        selected = selectedTab == index,
                                        onClick = { selectedTab = index },
                                        text = { Text(title) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (selectedTab) {
                            0 -> Pz21Screen()
                            1 -> Pz22Screen()
                            2 -> Pz23Screen()
                            3 -> Pz24Screen()
                            4 -> Pz25Screen()
                            5 -> Pz26Screen(
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = { dark ->
                                    isDarkTheme = dark
                                    prefs.edit().putBoolean("dark_theme", dark).apply()
                                }
                            )
                            6 -> Pz27Screen()
                        }
                    }
                }
            }
        }
    }
}