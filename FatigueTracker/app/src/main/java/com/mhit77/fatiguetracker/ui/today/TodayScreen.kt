package com.mhit77.fatiguetracker.ui.today

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mhit77.fatiguetracker.ui.components.VasSlider
import com.mhit77.fatiguetracker.ui.theme.EveningAccent
import com.mhit77.fatiguetracker.ui.theme.MorningAccent
import com.mhit77.fatiguetracker.ui.util.formatDateJp

@Composable
fun TodayScreen(viewModel: TodayViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.saveEvents.collect {
            Toast.makeText(context, "記録しました", Toast.LENGTH_SHORT).show()
        }
    }

    if (state.isLoading) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = formatDateJp(state.date),
            style = MaterialTheme.typography.titleMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("① 朝の疲労感", style = MaterialTheme.typography.titleSmall)
                VasSlider(
                    value = state.morning,
                    onValueChange = viewModel::onMorningChange,
                    leftLabel = "全く疲れていない",
                    rightLabel = "何もできないほど疲れきっている",
                    thumbColor = MorningAccent
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("② 前日のオフの過ごし方", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = state.off,
                    onValueChange = viewModel::onOffChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("例: 23時就寝、9時間睡眠") },
                    minLines = 3
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("③ 今日のパフォーマンス", style = MaterialTheme.typography.titleSmall)
                VasSlider(
                    value = state.evening,
                    onValueChange = viewModel::onEveningChange,
                    leftLabel = "全く発揮できなかった",
                    rightLabel = "最高のパフォーマンス",
                    thumbColor = EveningAccent
                )
                OutlinedTextField(
                    value = state.note,
                    onValueChange = viewModel::onNoteChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("一言メモ") },
                    singleLine = true
                )
            }
        }

        Button(
            onClick = { viewModel.saveNow() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("保存する")
        }
    }
}
