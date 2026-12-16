package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DailyLetterEntity
import com.example.ui.ChartRange
import com.example.ui.LetterStats
import com.example.ui.components.LetterDetailDialog
import com.example.ui.components.ShamsiScoreChart
import com.example.ui.theme.scoreColorFor
import com.example.util.ShamsiCalendar
import com.example.util.ShamsiDate
import com.example.util.toPersianDigits

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChartScreen(
  chartLetters: List<DailyLetterEntity>,
  allLettersCount: Int,
  stats: LetterStats,
  chartRange: ChartRange,
  onChartRangeChange: (ChartRange) -> Unit,
  onOpenWriteTab: () -> Unit,
  onEditDate: (ShamsiDate) -> Unit,
  onDeleteLetter: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedPointIndex by remember(chartLetters) {
    mutableStateOf(if (chartLetters.isNotEmpty()) chartLetters.lastIndex else null)
  }
  var detailLetter by remember { mutableStateOf<DailyLetterEntity?>(null) }

  LaunchedEffect(chartLetters.size) {
    selectedPointIndex = if (chartLetters.isNotEmpty()) chartLetters.lastIndex else null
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
      // Header
      Column {
        Text(
          text = stringResource(R.string.chart_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = stringResource(R.string.chart_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (allLettersCount == 0) {
        EmptyChartCard(onWriteFirstClick = onOpenWriteTab)
      } else {
        // Summary Stats Grid (2x2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StatTile(
              icon = Icons.Outlined.AutoGraph,
              label = stringResource(R.string.stat_average),
              value = "${stats.averageScore.toPersianDigits()} / ۱۰۰",
              modifier = Modifier.weight(1f),
            )
            StatTile(
              icon = Icons.Outlined.EmojiEvents,
              label = stringResource(R.string.stat_best),
              value = "${stats.bestScore.toPersianDigits()} / ۱۰۰",
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StatTile(
              icon = Icons.Outlined.MailOutline,
              label = stringResource(R.string.stat_total),
              value = "${stats.totalCount.toPersianDigits()} نامه",
              modifier = Modifier.weight(1f),
            )
            StatTile(
              icon = Icons.Outlined.LocalFireDepartment,
              label = stringResource(R.string.stat_streak),
              value = "${stats.currentStreak.toPersianDigits()} روز",
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Timeframe Filter Chips
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          val options =
            listOf(
              ChartRange.WEEK_7 to stringResource(R.string.chart_range_7d),
              ChartRange.MONTH_30 to stringResource(R.string.chart_range_30d),
              ChartRange.CURRENT_SHAMSI_MONTH to stringResource(R.string.chart_range_month),
              ChartRange.ALL to stringResource(R.string.chart_range_all),
            )
          options.forEach { (range, label) ->
            FilterChip(
              selected = chartRange == range,
              onClick = { onChartRangeChange(range) },
              label = { Text(label) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("chart_range_${range.name}"),
            )
          }
        }

        // Main Shamsi Score Chart Card
        ElevatedCard(
          shape = MaterialTheme.shapes.large,
          colors =
            CardDefaults.elevatedCardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
          elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            if (chartLetters.isEmpty()) {
              Box(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(R.string.archive_no_results),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            } else {
              val activeLetter =
                chartLetters.getOrNull(selectedPointIndex ?: chartLetters.lastIndex)
                  ?: chartLetters.last()
              val activeDate = activeLetter.toShamsiDate()
              val badgeColor = scoreColorFor(activeLetter.score)

              // Selected day inspection banner
              Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .clickable { detailLetter = activeLetter }
                    .testTag("chart_selected_day_card"),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = activeDate.formattedFull(),
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    val snippet =
                      activeLetter.title.ifBlank { activeLetter.body }
                    Text(
                      text = snippet,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Box(
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeColor.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                  ) {
                    Text(
                      text = "${activeLetter.score.toPersianDigits()} / ۱۰۰",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = badgeColor,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              ShamsiScoreChart(
                letters = chartLetters,
                selectedIndex = selectedPointIndex,
                onSelectIndex = { idx -> selectedPointIndex = idx },
                modifier = Modifier.testTag("shamsi_score_chart"),
              )

              if (chartLetters.size == 1) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.chart_single_point_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth(),
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedButton(
                onClick = { detailLetter = activeLetter },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
              ) {
                Text(text = stringResource(R.string.action_view_letter))
              }
            }
          }
        }

        // Recent Entries Breakdown
        if (chartLetters.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            chartLetters.reversed().take(10).forEach { item ->
              val itemDate = item.toShamsiDate()
              val color = scoreColorFor(item.score)
              OutlinedCard(
                onClick = { detailLetter = item },
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors =
                  CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                  ),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = itemDate.formattedFull(),
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = ShamsiCalendar.scoreMoodLabel(item.score),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }

                  Box(
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(color.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                  ) {
                    Text(
                      text = item.score.toPersianDigits(),
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = color,
                    )
                  }
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }

  detailLetter?.let { letter ->
    LetterDetailDialog(
      letter = letter,
      onEdit = {
        detailLetter = null
        onEditDate(letter.toShamsiDate())
      },
      onDelete = { onDeleteLetter(letter.shamsiDateKey) },
      onDismiss = { detailLetter = null },
    )
  }
}

@Composable
private fun StatTile(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
      ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(20.dp),
        )
      }
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun EmptyChartCard(onWriteFirstClick: () -> Unit) {
  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_letters),
        contentDescription = stringResource(R.string.chart_empty_title),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(MaterialTheme.shapes.medium),
      )
      Spacer(modifier = Modifier.height(18.dp))
      Text(
        text = stringResource(R.string.chart_empty_title),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.chart_empty_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(18.dp))
      Button(
        onClick = onWriteFirstClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("empty_chart_write_button"),
      ) {
        Icon(imageVector = Icons.Filled.Edit, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = stringResource(R.string.action_write_first_letter))
      }
    }
  }
}
