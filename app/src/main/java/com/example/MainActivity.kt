package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.repository.LetterRepository
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.MainViewModelFactory
import com.example.ui.SnackbarMessage
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.ChartScreen
import com.example.ui.screens.WriteScreen
import com.example.ui.theme.NamehTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getInstance(applicationContext)
    val repository = LetterRepository(database.dailyLetterDao())
    val factory = MainViewModelFactory(repository)

    setContent {
      NamehTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          NamehApp(factory = factory)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NamehApp(factory: MainViewModelFactory) {
  val viewModel: MainViewModel = viewModel(factory = factory)
  val context = LocalContext.current

  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
  val editorTitle by viewModel.editorTitle.collectAsStateWithLifecycle()
  val editorBody by viewModel.editorBody.collectAsStateWithLifecycle()
  val editorScore by viewModel.editorScore.collectAsStateWithLifecycle()
  val isExisting by viewModel.isExistingForSelectedDate.collectAsStateWithLifecycle()
  val allLettersDesc by viewModel.allLettersDesc.collectAsStateWithLifecycle()
  val savedScoresByDateKey by viewModel.savedScoresByDateKey.collectAsStateWithLifecycle()
  val chartLetters by viewModel.filteredChartLetters.collectAsStateWithLifecycle()
  val chartRange by viewModel.chartRange.collectAsStateWithLifecycle()
  val stats by viewModel.stats.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val archiveLetters by viewModel.filteredArchiveLetters.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(viewModel) {
    viewModel.snackbarEvents.collect { event ->
      val message =
        when (event) {
          is SnackbarMessage.Saved -> context.getString(R.string.msg_letter_saved, event.shortDate)
          is SnackbarMessage.Updated ->
            context.getString(R.string.msg_letter_updated, event.shortDate)
          SnackbarMessage.Deleted -> context.getString(R.string.msg_letter_deleted)
          SnackbarMessage.EmptyBodyWarning -> context.getString(R.string.msg_empty_letter_warning)
        }
      snackbarHostState.showSnackbar(message)
    }
  }

  // Handle back button on secondary tabs to return to the Write home tab
  BackHandler(enabled = currentTab != AppTab.WRITE) {
    viewModel.selectTab(AppTab.WRITE)
  }

  val navItems =
    listOf(
      Triple(
        AppTab.WRITE,
        stringResource(R.string.nav_write),
        Icons.Filled.EditNote to Icons.Outlined.EditNote,
      ),
      Triple(
        AppTab.CHART,
        stringResource(R.string.nav_chart),
        Icons.Filled.ShowChart to Icons.Outlined.ShowChart,
      ),
      Triple(
        AppTab.ARCHIVE,
        stringResource(R.string.nav_archive),
        Icons.Filled.AutoStories to Icons.Outlined.AutoStories,
      ),
    )

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        CenterAlignedTopAppBar(
          title = {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          },
          colors =
            TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.background
            ),
        )
      },
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
            navItems.forEach { (tab, label, icons) ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) icons.first else icons.second,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxHeight(),
          ) {
            navItems.forEach { (tab, label, icons) ->
              val selected = currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) icons.first else icons.second,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          AnimatedContent(
            targetState = currentTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tabTransition",
          ) { tab ->
            when (tab) {
              AppTab.WRITE ->
                WriteScreen(
                  selectedDate = selectedDate,
                  today = viewModel.today,
                  title = editorTitle,
                  body = editorBody,
                  score = editorScore,
                  isExisting = isExisting,
                  savedScoresByDateKey = savedScoresByDateKey,
                  onSelectDate = viewModel::selectDate,
                  onPrevDay = viewModel::goToPreviousDay,
                  onNextDay = viewModel::goToNextDay,
                  onGoToday = viewModel::goToToday,
                  onTitleChange = viewModel::onTitleChanged,
                  onBodyChange = viewModel::onBodyChanged,
                  onScoreChange = viewModel::onScoreChanged,
                  onSaveClick = viewModel::saveCurrentLetter,
                )

              AppTab.CHART ->
                ChartScreen(
                  chartLetters = chartLetters,
                  allLettersCount = allLettersDesc.size,
                  stats = stats,
                  chartRange = chartRange,
                  onChartRangeChange = viewModel::onChartRangeChanged,
                  onOpenWriteTab = { viewModel.selectTab(AppTab.WRITE) },
                  onEditDate = viewModel::openDateInEditor,
                  onDeleteLetter = viewModel::deleteLetter,
                )

              AppTab.ARCHIVE ->
                ArchiveScreen(
                  letters = archiveLetters,
                  allLettersCount = allLettersDesc.size,
                  searchQuery = searchQuery,
                  onSearchQueryChange = viewModel::onSearchQueryChanged,
                  onOpenWriteTab = { viewModel.selectTab(AppTab.WRITE) },
                  onEditDate = viewModel::openDateInEditor,
                  onDeleteLetter = viewModel::deleteLetter,
                )
            }
          }
        }
      }
    }
  }
}
