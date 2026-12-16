package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.theme.scoreColorFor
import com.example.util.ShamsiCalendar
import com.example.util.ShamsiDate
import com.example.util.toPersianDigits

@Composable
fun ShamsiCalendarDialog(
  selectedDate: ShamsiDate,
  today: ShamsiDate,
  savedScoresByDateKey: Map<String, Int>,
  onDateSelected: (ShamsiDate) -> Unit,
  onDismiss: () -> Unit,
) {
  var displayYear by remember(selectedDate) { mutableIntStateOf(selectedDate.year) }
  var displayMonth by remember(selectedDate) { mutableIntStateOf(selectedDate.month) }

  val firstDayOfMonth = ShamsiDate(displayYear, displayMonth, 1)
  val startOffset = firstDayOfMonth.dayOfWeekIndex // 0 = شنبه .. 6 = جمعه
  val daysInMonth = ShamsiCalendar.daysInMonth(displayYear, displayMonth)
  val totalCells = startOffset + daysInMonth
  val rows = (totalCells + 6) / 7

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
      tonalElevation = 6.dp,
      modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = stringResource(R.string.calendar_dialog_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Month & Year header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = {
              if (displayMonth == 1) {
                displayMonth = 12
                displayYear -= 1
              } else {
                displayMonth -= 1
              }
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("calendar_prev_month"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = stringResource(R.string.calendar_prev_month),
            )
          }

          Text(
            text = "${ShamsiCalendar.monthName(displayMonth)} ${displayYear.toPersianDigits()}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )

          IconButton(
            onClick = {
              if (displayMonth == 12) {
                displayMonth = 1
                displayYear += 1
              } else {
                displayMonth += 1
              }
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("calendar_next_month"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
              contentDescription = stringResource(R.string.calendar_next_month),
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Weekday header row (شنبه .. جمعه)
        Row(modifier = Modifier.fillMaxWidth()) {
          ShamsiCalendar.shortWeekdayHeaders.forEach { label ->
            Text(
              text = label,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calendar grid
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          for (row in 0 until rows) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              for (col in 0 until 7) {
                val cellIndex = row * 7 + col
                val dayNum = cellIndex - startOffset + 1
                if (dayNum in 1..daysInMonth) {
                  val cellDate = ShamsiDate(displayYear, displayMonth, dayNum)
                  val cellKey = cellDate.toKey()
                  val savedScore = savedScoresByDateKey[cellKey]
                  val isSelected = cellDate == selectedDate
                  val isToday = cellDate == today

                  val bgColor =
                    when {
                      isSelected -> MaterialTheme.colorScheme.primary
                      isToday -> MaterialTheme.colorScheme.primaryContainer
                      else -> Color.Transparent
                    }
                  val textColor =
                    when {
                      isSelected -> MaterialTheme.colorScheme.onPrimary
                      isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                      else -> MaterialTheme.colorScheme.onSurface
                    }

                  Box(
                    modifier =
                      Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .then(
                          if (isToday && !isSelected) {
                            Modifier.border(
                              width = 1.dp,
                              color = MaterialTheme.colorScheme.primary,
                              shape = RoundedCornerShape(12.dp),
                            )
                          } else {
                            Modifier
                          }
                        )
                        .clickable {
                          onDateSelected(cellDate)
                          onDismiss()
                        },
                    contentAlignment = Alignment.Center,
                  ) {
                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.Center,
                    ) {
                      Text(
                        text = dayNum.toPersianDigits(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight =
                          if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                        color = textColor,
                      )
                      if (savedScore != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                          modifier =
                            Modifier
                              .size(6.dp)
                              .clip(CircleShape)
                              .background(
                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else scoreColorFor(savedScore)
                              )
                        )
                      }
                    }
                  }
                } else {
                  Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Legend & actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary)
            )
            Text(
              text = stringResource(R.string.calendar_legend_saved),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(
              onClick = {
                onDateSelected(today)
                onDismiss()
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(text = stringResource(R.string.write_go_today))
            }
            TextButton(
              onClick = onDismiss,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(text = stringResource(R.string.action_cancel))
            }
          }
        }
      }
    }
  }
}
