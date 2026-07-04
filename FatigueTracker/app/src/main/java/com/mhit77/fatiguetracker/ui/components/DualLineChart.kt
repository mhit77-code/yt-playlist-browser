package com.mhit77.fatiguetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp

/**
 * A minimal hand-drawn dual line chart (no external charting library) plotting
 * two 0-100 series (morning fatigue / evening performance) against a shared
 * horizontal axis of chronologically ordered days.
 */
@Composable
fun DualLineChart(
    seriesA: List<Int?>,
    seriesB: List<Int?>,
    colorA: Color,
    colorB: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)

    Canvas(modifier = modifier) {
        val n = maxOf(seriesA.size, seriesB.size)
        if (n == 0) return@Canvas

        val horizontalPad = 6.dp.toPx()
        val topPad = 10.dp.toPx()
        val bottomPad = 10.dp.toPx()
        val chartWidth = size.width - horizontalPad * 2
        val chartHeight = size.height - topPad - bottomPad
        val strokeWidth = 3.dp.toPx()
        val dotRadius = 4.dp.toPx()

        // Reference gridlines at 0cm / 5cm / 10cm.
        listOf(0f, 50f, 100f).forEach { v ->
            val y = topPad + chartHeight * (1 - v / 100f)
            drawLine(
                color = gridColor,
                start = Offset(horizontalPad, y),
                end = Offset(size.width - horizontalPad, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        fun toPoints(values: List<Int?>): List<Offset?> =
            values.mapIndexed { index, v ->
                v?.let {
                    val x = if (n == 1) horizontalPad
                    else horizontalPad + chartWidth * index / (n - 1).toFloat()
                    val y = topPad + chartHeight * (1 - it.coerceIn(0, 100) / 100f)
                    Offset(x, y)
                }
            }

        fun drawSeries(points: List<Offset?>, color: Color) {
            var previous: Offset? = null
            for (point in points) {
                if (point != null && previous != null) {
                    drawLine(
                        color = color,
                        start = previous,
                        end = point,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
                if (point != null) {
                    drawCircle(color = color, radius = dotRadius, center = point)
                }
                previous = point
            }
        }

        drawSeries(toPoints(seriesA), colorA)
        drawSeries(toPoints(seriesB), colorB)
    }
}
