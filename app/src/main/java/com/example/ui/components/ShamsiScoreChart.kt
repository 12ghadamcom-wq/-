package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyLetterEntity
import com.example.ui.theme.VazirmatnFontFamily
import com.example.ui.theme.scoreColorFor
import com.example.util.toPersianDigits
import kotlin.math.abs

@Composable
fun ShamsiScoreChart(
  letters: List<DailyLetterEntity>,
  selectedIndex: Int?,
  onSelectIndex: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (letters.isEmpty()) return

  val textMeasurer = rememberTextMeasurer()
  val primaryColor = MaterialTheme.colorScheme.primary
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val axisTextColor = MaterialTheme.colorScheme.onSurfaceVariant
  val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLowest

  val axisTextStyle =
    TextStyle(
      fontFamily = VazirmatnFontFamily,
      fontSize = 11.sp,
      color = axisTextColor,
    )

  // Use LTR layout direction strictly for chronological X-axis geometry inside the Canvas box
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Box(modifier = modifier.fillMaxWidth().height(236.dp)) {
      Canvas(
        modifier =
          Modifier.fillMaxSize().pointerInput(letters) {
            detectTapGestures { tapOffset ->
              val leftPad = 38.dp.toPx()
              val rightPad = 18.dp.toPx()
              val chartWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
              val count = letters.size
              if (count == 1) {
                onSelectIndex(0)
                return@detectTapGestures
              }
              val stepX = chartWidth / (count - 1).coerceAtLeast(1)
              var nearestIndex = 0
              var minDist = Float.MAX_VALUE
              for (i in letters.indices) {
                val x = leftPad + i * stepX
                val dist = abs(tapOffset.x - x)
                if (dist < minDist) {
                  minDist = dist
                  nearestIndex = i
                }
              }
              onSelectIndex(nearestIndex)
            }
          }
      ) {
        val leftPad = 38.dp.toPx()
        val rightPad = 18.dp.toPx()
        val topPad = 16.dp.toPx()
        val bottomPad = 34.dp.toPx()

        val chartWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
        val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        val yLevels = listOf(0, 25, 50, 75, 100)

        // Draw horizontal 0..100 reference lines and Persian numeric labels
        yLevels.forEach { value ->
          val fraction = 1f - (value / 100f)
          val y = topPad + fraction * chartHeight
          drawLine(
            color = gridColor,
            start = Offset(leftPad, y),
            end = Offset(size.width - rightPad, y),
            strokeWidth = if (value == 0 || value == 100) 1.4.dp.toPx() else 1.dp.toPx(),
            pathEffect = if (value == 0) null else dashEffect,
          )
          val labelResult = textMeasurer.measure(value.toPersianDigits(), style = axisTextStyle)
          drawText(
            textLayoutResult = labelResult,
            topLeft =
              Offset(
                x = (leftPad - labelResult.size.width - 8.dp.toPx()).coerceAtLeast(0f),
                y = y - labelResult.size.height / 2f,
              ),
          )
        }

        // Compute point coordinates (chronological left-to-right)
        val points =
          if (letters.size == 1) {
            val y = topPad + (1f - letters[0].score / 100f) * chartHeight
            listOf(Offset(leftPad + chartWidth / 2f, y))
          } else {
            val stepX = chartWidth / (letters.size - 1)
            letters.mapIndexed { index, item ->
              val x = leftPad + index * stepX
              val y = topPad + (1f - item.score.coerceIn(0, 100) / 100f) * chartHeight
              Offset(x, y)
            }
          }

        // Draw smooth cubic Bezier curve & gradient area when >= 2 points
        if (points.size >= 2) {
          val linePath = Path().apply { moveTo(points.first().x, points.first().y) }
          for (i in 0 until points.size - 1) {
            val p0 = points[i]
            val p1 = points[i + 1]
            val controlX = (p0.x + p1.x) / 2f
            linePath.cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
          }

          val fillPath =
            Path().apply {
              addPath(linePath)
              lineTo(points.last().x, topPad + chartHeight)
              lineTo(points.first().x, topPad + chartHeight)
              close()
            }

          drawPath(
            path = fillPath,
            brush =
              Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = 0.28f), primaryColor.copy(alpha = 0.01f)),
                startY = topPad,
                endY = topPad + chartHeight,
              ),
          )

          drawPath(
            path = linePath,
            color = primaryColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
        }

        // Vertical guide for selected point
        val activeIdx = (selectedIndex ?: points.lastIndex).coerceIn(0, points.lastIndex)
        val activePoint = points[activeIdx]
        drawLine(
          color = primaryColor.copy(alpha = 0.35f),
          start = Offset(activePoint.x, topPad),
          end = Offset(activePoint.x, topPad + chartHeight),
          strokeWidth = 1.5.dp.toPx(),
          pathEffect = dashEffect,
        )

        // Draw dots for each recorded day
        points.forEachIndexed { idx, pt ->
          val item = letters[idx]
          val dotColor = scoreColorFor(item.score)
          val isSelected = idx == activeIdx
          if (isSelected) {
            drawCircle(
              color = dotColor.copy(alpha = 0.22f),
              radius = 12.dp.toPx(),
              center = pt,
            )
            drawCircle(
              color = surfaceBg,
              radius = 7.dp.toPx(),
              center = pt,
            )
            drawCircle(
              color = dotColor,
              radius = 5.dp.toPx(),
              center = pt,
            )
          } else {
            drawCircle(
              color = surfaceBg,
              radius = 4.5.dp.toPx(),
              center = pt,
            )
            drawCircle(
              color = dotColor,
              radius = 3.2.dp.toPx(),
              center = pt,
            )
          }
        }

        // X-axis Shamsi date labels (first, middle if >=5, last)
        val labelIndices =
          when {
            points.size == 1 -> listOf(0)
            points.size <= 4 -> listOf(0, points.lastIndex)
            else -> listOf(0, points.size / 2, points.lastIndex)
          }

        labelIndices.forEach { idx ->
          val labelText = letters[idx].toShamsiDate().formattedShort()
          val measured = textMeasurer.measure(labelText, style = axisTextStyle)
          val rawX = points[idx].x - measured.size.width / 2f
          val clampedX =
            rawX.coerceIn(leftPad - 4.dp.toPx(), size.width - measured.size.width - 4.dp.toPx())
          drawText(
            textLayoutResult = measured,
            topLeft = Offset(clampedX, topPad + chartHeight + 8.dp.toPx()),
          )
        }
      }
    }
  }
}
