package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ShamsiCalendarDialog
import com.example.ui.theme.scoreColorFor
import com.example.util.ShamsiCalendar
import com.example.util.ShamsiDate
import com.example.util.toPersianDigits
import kotlin.math.roundToInt

@Composable
fun WriteScreen(
  selectedDate: ShamsiDate,
  today: ShamsiDate,
  title: String,
  body: String,
  score: Int,
  isExisting: Boolean,
  savedScoresByDateKey: Map<String, Int>,
  onSelectDate: (ShamsiDate) -> Unit,
  onPrevDay: () -> Unit,
  onNextDay: () -> Unit,
  onGoToday: () -> Unit,
  onTitleChange: (String) -> Unit,
  onBodyChange: (String) -> Unit,
  onScoreChange: (Int) -> Unit,
  onSaveClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showCalendarDialog by remember { mutableStateOf(false) }
  val animatedScoreColor by
    animateColorAsState(
      targetValue = scoreColorFor(score),
      animationSpec = tween(durationMillis = 240),
      label = "scoreColor",
    )

  val wordCount =
    remember(body) {
      val trimmed = body.trim()
      if (trimmed.isEmpty()) 0 else trimmed.split(Regex("\\s+")).size
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .widthIn(max = 680.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Top Shamsi Date Selector Header
      ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors =
          CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
          ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            IconButton(
              onClick = onPrevDay,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("prev_day_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.write_prev_day),
              )
            }

            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.weight(1f),
            ) {
              Text(
                text = selectedDate.formattedFull(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = selectedDate.formattedNumeric(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            IconButton(
              onClick = onNextDay,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("next_day_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.write_next_day),
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AssistChip(
              onClick = { showCalendarDialog = true },
              label = { Text(text = stringResource(R.string.write_pick_date)) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Filled.CalendarMonth,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("shamsi_calendar_button"),
            )

            AnimatedVisibility(visible = selectedDate != today) {
              Row {
                Spacer(modifier = Modifier.width(8.dp))
                AssistChip(
                  onClick = onGoToday,
                  label = { Text(text = stringResource(R.string.write_go_today)) },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Outlined.Today,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                  },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("go_today_button"),
                )
              }
            }
          }
        }
      }

      // Lined Stationery Letter Card
      val lineColor = MaterialTheme.colorScheme.outlineVariant
      OutlinedCard(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors =
          CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
          ),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.EditNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = stringResource(R.string.letter_body_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            if (wordCount > 0) {
              Text(
                text = "${wordCount.toPersianDigits()} کلمه",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.letter_title_label)) },
            placeholder = { Text(stringResource(R.string.letter_title_placeholder)) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.fillMaxWidth().testTag("letter_title_input"),
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Lined stationery background for letter body
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f))
                .drawBehind {
                  val stepPx = 32.dp.toPx()
                  var y = stepPx
                  while (y < size.height) {
                    drawLine(
                      color = lineColor.copy(alpha = 0.55f),
                      start = Offset(12.dp.toPx(), y),
                      end = Offset(size.width - 12.dp.toPx(), y),
                      strokeWidth = 1.dp.toPx(),
                    )
                    y += stepPx
                  }
                }
          ) {
            OutlinedTextField(
              value = body,
              onValueChange = onBodyChange,
              placeholder = { Text(stringResource(R.string.letter_body_placeholder)) },
              shape = MaterialTheme.shapes.medium,
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = Color.Transparent,
                  unfocusedContainerColor = Color.Transparent,
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier = Modifier.fillMaxWidth().heightIn(min = 190.dp).testTag("letter_body_input"),
            )
          }
        }
      }

      // Self-Score Card (0 to 100)
      ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors =
          CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
          ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = stringResource(R.string.score_card_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = animatedScoreColor.copy(alpha = 0.14f),
              ) {
                Text(
                  text = ShamsiCalendar.scoreMoodLabel(score),
                  style = MaterialTheme.typography.labelLarge,
                  color = animatedScoreColor,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            // Big Score Badge
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = score.toPersianDigits(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = animatedScoreColor,
                modifier = Modifier.testTag("score_value_text"),
              )
              Text(
                text = stringResource(R.string.score_out_of_hundred),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Slider + -1/+1 stepper buttons
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilledTonalIconButton(
              onClick = { onScoreChange(score - 1) },
              enabled = score > 0,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("score_decrease_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = stringResource(R.string.score_decrease),
              )
            }

            Slider(
              value = score.toFloat(),
              onValueChange = { onScoreChange(it.roundToInt()) },
              valueRange = 0f..100f,
              colors =
                SliderDefaults.colors(
                  thumbColor = animatedScoreColor,
                  activeTrackColor = animatedScoreColor,
                  inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
              modifier = Modifier.weight(1f).testTag("score_slider"),
            )

            FilledTonalIconButton(
              onClick = { onScoreChange(score + 1) },
              enabled = score < 100,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("score_increase_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.score_increase),
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(10.dp))

          // Quick preset score chips (0, 25, 50, 75, 100)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            listOf(0, 25, 50, 75, 100).forEach { preset ->
              FilterChip(
                selected = score == preset,
                onClick = { onScoreChange(preset) },
                label = {
                  Text(
                    text = preset.toPersianDigits(),
                    style = MaterialTheme.typography.labelLarge,
                  )
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              )
            }
          }
        }
      }

      // Primary Save / Update Action
      Button(
        onClick = onSaveClick,
        shape = MaterialTheme.shapes.large,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier =
          Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("save_letter_button"),
      ) {
        Icon(imageVector = Icons.Filled.Check, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            if (isExisting) stringResource(R.string.action_update_letter)
            else stringResource(R.string.action_save_letter),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }

  if (showCalendarDialog) {
    ShamsiCalendarDialog(
      selectedDate = selectedDate,
      today = today,
      savedScoresByDateKey = savedScoresByDateKey,
      onDateSelected = onSelectDate,
      onDismiss = { showCalendarDialog = false },
    )
  }
}
