package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.ui.components.LetterDetailDialog
import com.example.ui.theme.scoreColorFor
import com.example.util.ShamsiCalendar
import com.example.util.ShamsiDate
import com.example.util.toPersianDigits

@Composable
fun ArchiveScreen(
  letters: List<DailyLetterEntity>,
  allLettersCount: Int,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  onOpenWriteTab: () -> Unit,
  onEditDate: (ShamsiDate) -> Unit,
  onDeleteLetter: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var detailLetter by remember { mutableStateOf<DailyLetterEntity?>(null) }

  val groupedLetters =
    remember(letters) {
      letters.groupBy { it.toShamsiDate().formattedMonthYear() }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp).padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = stringResource(R.string.archive_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )

      Spacer(modifier = Modifier.height(12.dp))

      if (allLettersCount > 0) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = onSearchQueryChange,
          placeholder = { Text(stringResource(R.string.archive_search_hint)) },
          leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchQueryChange("") },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Filled.Clear,
                  contentDescription = stringResource(R.string.action_cancel),
                )
              }
            }
          },
          singleLine = true,
          shape = MaterialTheme.shapes.large,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ),
          modifier = Modifier.fillMaxWidth().testTag("archive_search_input"),
        )
        Spacer(modifier = Modifier.height(12.dp))
      }

      if (allLettersCount == 0) {
        EmptyArchiveCard(onWriteFirstClick = onOpenWriteTab)
      } else if (letters.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.archive_no_results),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          groupedLetters.forEach { (monthYear, monthLetters) ->
            item(key = "header_$monthYear") {
              Text(
                text = monthYear,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
              )
            }

            items(items = monthLetters, key = { it.shamsiDateKey }) { letter ->
              ArchiveLetterCard(
                letter = letter,
                onClick = { detailLetter = letter },
              )
            }
          }
        }
      }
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
private fun ArchiveLetterCard(
  letter: DailyLetterEntity,
  onClick: () -> Unit,
) {
  val date = letter.toShamsiDate()
  val badgeColor = scoreColorFor(letter.score)

  OutlinedCard(
    onClick = onClick,
    shape = MaterialTheme.shapes.large,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    colors =
      CardDefaults.outlinedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
      ),
    modifier = Modifier.fillMaxWidth().testTag("archive_card_${letter.shamsiDateKey}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = "${date.dayOfWeekName}، ${date.formattedShort()}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = ShamsiCalendar.scoreMoodLabel(letter.score),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(badgeColor.copy(alpha = 0.14f))
              .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Text(
            text = "${letter.score.toPersianDigits()} / ۱۰۰",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = badgeColor,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (letter.title.isNotBlank()) {
        Text(
          text = letter.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
      }

      Text(
        text = letter.body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun EmptyArchiveCard(onWriteFirstClick: () -> Unit) {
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
        contentDescription = stringResource(R.string.archive_empty_title),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(MaterialTheme.shapes.medium),
      )
      Spacer(modifier = Modifier.height(18.dp))
      Text(
        text = stringResource(R.string.archive_empty_title),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.archive_empty_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(18.dp))
      Button(
        onClick = onWriteFirstClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("empty_archive_write_button"),
      ) {
        Icon(imageVector = Icons.Filled.Edit, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = stringResource(R.string.action_write_first_letter))
      }
    }
  }
}
