package com.mhit77.fatiguetracker.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mhit77.fatiguetracker.ui.util.formatCm
import kotlin.math.roundToInt

/**
 * A 0-100 (mm) Visual Analogue Scale slider, displayed to the user as 0.0-10.0cm,
 * mirroring the paper VAS ruler used by the Japanese Society of Fatigue Science.
 */
@Composable
fun VasSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    leftLabel: String,
    rightLabel: String,
    thumbColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = formatCm(value.roundToInt()),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = thumbColor,
                activeTrackColor = thumbColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )

        Column(Modifier.fillMaxWidth()) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.Start)
            )
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}
