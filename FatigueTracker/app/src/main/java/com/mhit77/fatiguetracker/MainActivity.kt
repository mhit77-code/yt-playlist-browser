package com.mhit77.fatiguetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mhit77.fatiguetracker.data.EntryRepository
import com.mhit77.fatiguetracker.ui.ViewModelFactory
import com.mhit77.fatiguetracker.ui.history.HistoryScreen
import com.mhit77.fatiguetracker.ui.history.HistoryViewModel
import com.mhit77.fatiguetracker.ui.theme.FatigueTrackerTheme
import com.mhit77.fatiguetracker.ui.theme.timeOfDayBrush
import com.mhit77.fatiguetracker.ui.today.TodayScreen
import com.mhit77.fatiguetracker.ui.today.TodayViewModel
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as FatigueApplication).repository

        setContent {
            FatigueTrackerTheme {
                FatigueTrackerApp(repository)
            }
        }
    }
}

@Composable
fun FatigueTrackerApp(repository: EntryRepository) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val titles = listOf("今日の記録", "履歴")
    val factory = remember(repository) { ViewModelFactory(repository) }
    val hour = remember { LocalTime.now().hour }
    val backgroundBrush = remember(hour) { timeOfDayBrush(hour) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Column {
                TopAppBar(title = { Text("疲労とパフォーマンス記録") })
                TabRow(selectedTabIndex = selectedTab) {
                    titles.forEachIndexed { index, title ->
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
        Box(
            Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> {
                    val viewModel: TodayViewModel = viewModel(factory = factory)
                    TodayScreen(viewModel, modifier = Modifier.fillMaxSize())
                }
                else -> {
                    val viewModel: HistoryViewModel = viewModel(factory = factory)
                    HistoryScreen(viewModel, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}
