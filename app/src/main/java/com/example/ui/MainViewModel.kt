package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DailyLetterEntity
import com.example.data.repository.LetterRepository
import com.example.util.ShamsiCalendar
import com.example.util.ShamsiDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
  WRITE,
  CHART,
  ARCHIVE,
}

enum class ChartRange {
  WEEK_7,
  MONTH_30,
  CURRENT_SHAMSI_MONTH,
  ALL,
}

data class LetterStats(
  val averageScore: Int = 0,
  val bestScore: Int = 0,
  val totalCount: Int = 0,
  val currentStreak: Int = 0,
)

sealed interface SnackbarMessage {
  data class Saved(val shortDate: String) : SnackbarMessage

  data class Updated(val shortDate: String) : SnackbarMessage

  data object Deleted : SnackbarMessage

  data object EmptyBodyWarning : SnackbarMessage
}

class MainViewModel(
  private val repository: LetterRepository,
) : ViewModel() {

  val today: ShamsiDate
    get() = ShamsiCalendar.today()

  private val _currentTab = MutableStateFlow(AppTab.WRITE)
  val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

  private val _selectedDate = MutableStateFlow(ShamsiCalendar.today())
  val selectedDate: StateFlow<ShamsiDate> = _selectedDate.asStateFlow()

  private val _editorTitle = MutableStateFlow("")
  val editorTitle: StateFlow<String> = _editorTitle.asStateFlow()

  private val _editorBody = MutableStateFlow("")
  val editorBody: StateFlow<String> = _editorBody.asStateFlow()

  private val _editorScore = MutableStateFlow(75)
  val editorScore: StateFlow<Int> = _editorScore.asStateFlow()

  private val _isExistingForSelectedDate = MutableStateFlow(false)
  val isExistingForSelectedDate: StateFlow<Boolean> = _isExistingForSelectedDate.asStateFlow()

  private val _chartRange = MutableStateFlow(ChartRange.MONTH_30)
  val chartRange: StateFlow<ChartRange> = _chartRange.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<SnackbarMessage>(extraBufferCapacity = 4)
  val snackbarEvents: SharedFlow<SnackbarMessage> = _snackbarEvents.asSharedFlow()

  val allLettersDesc: StateFlow<List<DailyLetterEntity>> =
    repository.allLettersDesc.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val allLettersAsc: StateFlow<List<DailyLetterEntity>> =
    repository.allLettersAsc.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val savedScoresByDateKey: StateFlow<Map<String, Int>> =
    allLettersDesc
      .map { list -> list.associate { it.shamsiDateKey to it.score } }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap(),
      )

  val filteredChartLetters: StateFlow<List<DailyLetterEntity>> =
    combine(allLettersAsc, _chartRange) { letters, range ->
        if (letters.isEmpty()) return@combine emptyList()
        val refToday = ShamsiCalendar.today()
        when (range) {
          ChartRange.WEEK_7 -> {
            val cutoffKey = refToday.minusDays(6).toKey()
            letters.filter { it.shamsiDateKey >= cutoffKey }
          }
          ChartRange.MONTH_30 -> {
            val cutoffKey = refToday.minusDays(29).toKey()
            letters.filter { it.shamsiDateKey >= cutoffKey }
          }
          ChartRange.CURRENT_SHAMSI_MONTH -> {
            letters.filter {
              it.shamsiYear == refToday.year && it.shamsiMonth == refToday.month
            }
          }
          ChartRange.ALL -> letters
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  val stats: StateFlow<LetterStats> =
    allLettersDesc
      .map { letters ->
        if (letters.isEmpty()) {
          LetterStats()
        } else {
          val avg = letters.map { it.score }.average().toInt()
          val best = letters.maxOf { it.score }
          val streak = calculateStreak(letters.map { it.shamsiDateKey }.toSet(), ShamsiCalendar.today())
          LetterStats(
            averageScore = avg,
            bestScore = best,
            totalCount = letters.size,
            currentStreak = streak,
          )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LetterStats(),
      )

  val filteredArchiveLetters: StateFlow<List<DailyLetterEntity>> =
    combine(allLettersDesc, _searchQuery) { letters, query ->
        val q = query.trim()
        if (q.isEmpty()) {
          letters
        } else {
          letters.filter { letter ->
            letter.title.contains(q, ignoreCase = true) ||
              letter.body.contains(q, ignoreCase = true) ||
              letter.toShamsiDate().formattedFull().contains(q)
          }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  init {
    loadDateIntoEditor(_selectedDate.value)
  }

  fun selectTab(tab: AppTab) {
    _currentTab.value = tab
  }

  fun selectDate(date: ShamsiDate) {
    _selectedDate.value = date
    loadDateIntoEditor(date)
  }

  fun openDateInEditor(date: ShamsiDate) {
    selectDate(date)
    _currentTab.value = AppTab.WRITE
  }

  fun goToToday() {
    selectDate(ShamsiCalendar.today())
  }

  fun goToPreviousDay() {
    selectDate(_selectedDate.value.previousDay())
  }

  fun goToNextDay() {
    selectDate(_selectedDate.value.nextDay())
  }

  fun onTitleChanged(title: String) {
    _editorTitle.value = title
  }

  fun onBodyChanged(body: String) {
    _editorBody.value = body
  }

  fun onScoreChanged(score: Int) {
    _editorScore.value = score.coerceIn(0, 100)
  }

  fun onChartRangeChanged(range: ChartRange) {
    _chartRange.value = range
  }

  fun onSearchQueryChanged(query: String) {
    _searchQuery.value = query
  }

  fun saveCurrentLetter() {
    val body = _editorBody.value.trim()
    val title = _editorTitle.value.trim()
    if (body.isEmpty()) {
      _snackbarEvents.tryEmit(SnackbarMessage.EmptyBodyWarning)
      return
    }
    val date = _selectedDate.value
    val score = _editorScore.value.coerceIn(0, 100)
    viewModelScope.launch {
      val wasUpdate = repository.saveLetter(date, title, body, score)
      _isExistingForSelectedDate.value = true
      _snackbarEvents.emit(
        if (wasUpdate) SnackbarMessage.Updated(date.formattedShort())
        else SnackbarMessage.Saved(date.formattedShort())
      )
    }
  }

  fun deleteLetter(dateKey: String) {
    viewModelScope.launch {
      repository.deleteLetter(dateKey)
      if (_selectedDate.value.toKey() == dateKey) {
        _editorTitle.value = ""
        _editorBody.value = ""
        _editorScore.value = 75
        _isExistingForSelectedDate.value = false
      }
      _snackbarEvents.emit(SnackbarMessage.Deleted)
    }
  }

  private fun loadDateIntoEditor(date: ShamsiDate) {
    viewModelScope.launch {
      val existing = repository.getByDate(date)
      if (existing != null) {
        _editorTitle.value = existing.title
        _editorBody.value = existing.body
        _editorScore.value = existing.score
        _isExistingForSelectedDate.value = true
      } else {
        _editorTitle.value = ""
        _editorBody.value = ""
        _editorScore.value = 75
        _isExistingForSelectedDate.value = false
      }
    }
  }

  private fun calculateStreak(savedKeys: Set<String>, refToday: ShamsiDate): Int {
    if (savedKeys.isEmpty()) return 0
    var cursor = if (savedKeys.contains(refToday.toKey())) refToday else refToday.previousDay()
    var count = 0
    while (savedKeys.contains(cursor.toKey())) {
      count++
      cursor = cursor.previousDay()
    }
    return count
  }
}

class MainViewModelFactory(
  private val repository: LetterRepository,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
      return MainViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
