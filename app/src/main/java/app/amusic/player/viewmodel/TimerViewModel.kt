package app.amusic.player.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import app.amusic.player.R
import app.amusic.player.data.prefs.SettingPrefs
import app.amusic.player.helper.SleepTimer.Companion.getMillisUntilFinish
import app.amusic.player.helper.SleepTimer.Companion.isTicking
import app.amusic.player.helper.SleepTimer.Companion.toggleTimer
import app.amusic.player.service.playback.MusicStateSource
import app.amusic.player.ui.dialog.DialogState
import app.amusic.player.ui.nav.MessageNotifier
import javax.inject.Inject

@HiltViewModel
class TimerViewModel @Inject constructor(
  private val savedStateHandle: SavedStateHandle,
  @param:ApplicationContext private val context: Context,
  val settingPrefs: SettingPrefs,
) : ViewModel() {

  private val _dialogState = DialogState(false)
  val dialogState = _dialogState

  fun showTimerDialog() {
    if (isTicking()) {
      periodUpdateProgress()
    } else {
      cancelUpdateProgress()
      updateState(durationInSec = 0, progress = 0)
    }
    _dialogState.show()
  }

  fun startPresetMinutes(minutes: Int) {
    startDurationSeconds(minutes * 60)
  }

  fun startEndOfCurrentSong() {
    val progress = MusicStateSource.currentProgressState
    val remainingMs = (progress.duration - progress.position).coerceAtLeast(1_000L)
    startDurationSeconds((remainingMs / 1000L).toInt().coerceAtLeast(1))
  }

  fun cancelActiveTimer() {
    if (isTicking()) {
      toggleTimer(0)
    }
    cancelUpdateProgress()
    updateState(
      durationInSec = 0,
      progress = 0,
      positiveButtonText = R.string.start_timer
    )
    _dialogState.dismiss()
  }

  private fun startDurationSeconds(seconds: Int) {
    if (seconds <= 0) {
      MessageNotifier.show(R.string.plz_set_correct_time)
      return
    }
    if (isTicking()) {
      toggleTimer(0)
    }
    updateState(
      durationInSec = seconds,
      progress = seconds,
      positiveButtonText = R.string.cancel_timer
    )
    toggleTimer(seconds * 1000L)
    periodUpdateProgress()
    _dialogState.dismiss()
  }

  private var progressJob: Job? = null
  fun periodUpdateProgress() {
    assert(progressJob?.isActive != true)
    progressJob = viewModelScope.launch {
      while (isActive) {
        val remainSecond = getMillisUntilFinish().toInt() / 1000
        updateState(durationInSec = remainSecond, progress = remainSecond)
        delay(1000)
      }
    }
  }

  fun cancelUpdateProgress() {
    progressJob?.cancel()
    progressJob = null
  }

  fun toggle() {
    if (_timerState.value.durationInSec <= 0 && !isTicking()) {
      MessageNotifier.show(R.string.plz_set_correct_time)
      return
    }
    toggleTimer((_timerState.value.durationInSec * 1000).toLong())
    updateState(positiveButtonText = if (isTicking()) R.string.cancel_timer else R.string.start_timer)
  }

  private val _timerState = MutableStateFlow(
    TimerState(
      timerStartAuto = settingPrefs.timerStartAuto,
      exitAfterTimerFinish = settingPrefs.exitAfterTimerFinish,
      timerDefaultDuration = settingPrefs.timerDefaultDuration
    )
  )
  val timerState = _timerState.asStateFlow()

  fun updateState(
    durationInSec: Int = _timerState.value.durationInSec,
    progress: Int = _timerState.value.progress,
    timerStartAuto: Boolean = _timerState.value.timerStartAuto,
    exitAfterTimerFinish: Boolean = _timerState.value.exitAfterTimerFinish,
    positiveButtonText: Int = _timerState.value.positiveButtonText,
    timerDefaultDuration: Int = _timerState.value.timerDefaultDuration
  ) {
    settingPrefs.timerStartAuto = timerStartAuto && timerDefaultDuration > 0
    settingPrefs.timerDefaultDuration = timerDefaultDuration
    _timerState.value = _timerState.value.copy(
      durationInSec = durationInSec,
      progress = progress,
      timerStartAuto = timerStartAuto,
      exitAfterTimerFinish = exitAfterTimerFinish,
      positiveButtonText = positiveButtonText,
      timerDefaultDuration = timerDefaultDuration
    )
  }
}

data class TimerState(
  val durationInSec: Int = 0,
  val progress: Int = 0,
  val timerStartAuto: Boolean,
  val exitAfterTimerFinish: Boolean,
  val positiveButtonText: Int = R.string.start_timer,
  val timerDefaultDuration: Int
)
