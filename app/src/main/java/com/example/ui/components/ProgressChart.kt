package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.DailyChartPoint

@Composable
fun WeeklyProgressChart(
  points: List<DailyChartPoint>,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val accent = MaterialTheme.colorScheme.secondary
  val track = MaterialTheme.colorScheme.surfaceVariant
  val baseline = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

  val maxSets = (points.maxOfOrNull { it.totalSets } ?: 0).coerceAtLeast(6)

  Column(modifier = modifier.fillMaxWidth()) {
    Canvas(modifier = Modifier.fillMaxWidth().height(150.dp).padding(vertical = 8.dp)) {
      if (points.isEmpty()) return@Canvas
      val count = points.size
      val slotWidth = size.width / count
      val barWidth = (slotWidth * 0.44f).coerceAtMost(48f)
      val chartBottom = size.height - 6f

      drawLine(
        color = baseline,
        start = Offset(0f, chartBottom),
        end = Offset(size.width, chartBottom),
        strokeWidth = 2f,
      )

      points.forEachIndexed { idx, point ->
        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
        // Background track bar
        drawRoundRect(
          color = track,
          topLeft = Offset(left, 6f),
          size = Size(barWidth, chartBottom - 6f),
          cornerRadius = CornerRadius(12f, 12f),
        )
        if (point.totalSets > 0) {
          val ratio = (point.totalSets.toFloat() / maxSets.toFloat()).coerceIn(0.12f, 1f)
          val barHeight = (chartBottom - 6f) * ratio
          val barColor = if (idx == count - 1) accent else primary
          drawRoundRect(
            color = barColor,
            topLeft = Offset(left, chartBottom - barHeight),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(12f, 12f),
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      points.forEach { point ->
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = if (point.totalSets > 0) "${point.totalSets}" else "-",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color =
              if (point.totalSets > 0) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = point.dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}
