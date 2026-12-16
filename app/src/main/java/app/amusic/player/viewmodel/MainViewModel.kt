package app.amusic.player.viewmodel

import android.content.Context
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import app.amusic.player.BuildConfig
import app.amusic.player.R
import app.amusic.player.data.model.audio.AMusicModel
import app.amusic.player.data.model.github.Release
import app.amusic.player.misc.update.DownloadWorker
import app.amusic.player.misc.update.InAppUpdater
import app.amusic.player.ui.dialog.DialogState
import app.amusic.player.ui.dialog.runWithLoadingResult
import app.amusic.player.ui.nav.MessageNotifier
import app.amusic.player.util.Util
import app.amusic.player.util.ext.updateIf
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
  @param:ApplicationContext private val context: Context,
  private val inAppUpdater: InAppUpdater
) : ViewModel() {

  val playingScreenState = AnchoredDraggableState(
    initialValue = PlayingScreenValue.Hidden
  )

  private val _inAppUpdateState = MutableStateFlow(InAppUpdateState())
  val inAppUpdateState = _inAppUpdateState.asStateFlow()

  private var inAppUpdateChecked = false

  fun checkInAppUpdate(force: Boolean = false) {
    if (!BuildConfig.ENABLE_UPDATE) {
      return
    }
    if (inAppUpdateChecked && !force) {
      return
    }
    inAppUpdater.cancelDownloadWorker()
    inAppUpdateChecked = true
    viewModelScope.launch {
      val release = try {
        inAppUpdater.checkUpdate(force)
      } catch (e: Exception) {
        // An update check must never take the app down.
        Timber.w(e, "checkInAppUpdate failed")
        null
      }
      Timber.v("checkInAppUpdate release: $release")
      showInAppUpdateDialog(release ?: return@launch)
    }
  }

  fun startDownload(context: Context, release: Release) {
    if (!BuildConfig.ENABLE_UPDATE) {
      return
    }
    viewModelScope.launch {

      suspend fun awaitWorkerAndGetPath(): String? {
        return inAppUpdater
          .startDownloadWorker(release)
          .onEach {
            Timber.v("DownloadWorker, state: ${it?.state}")
          }
          .first { info ->
            info?.state == WorkInfo.State.SUCCEEDED
          }?.outputData?.getString(DownloadWorker.EXTRA_FILE_PATH)
      }

      MessageNotifier.show(R.string.downloading)

      val path = if (release.isForceUpdate()) {
        runWithLoadingResult(false, context.getString(R.string.updating)) {
          awaitWorkerAndGetPath()
        }
      } else {
        awaitWorkerAndGetPath()
      }

      if (path.isNullOrEmpty()) {
        return@launch
      }
      Util.installApk(context, path)
    }
  }

  fun showInAppUpdateDialog(release: Release) {
    _inAppUpdateState.updateIf(
      condition = { !_inAppUpdateState.value.dialogState.isOpen },
      transform = {
        it.dialogState.show()
        it.copy(release = release)
      })
  }

  fun ignoreForever() {
    inAppUpdater.ignoreForever()
  }

  fun ignoreCurrentVersion(release: Release) {
    inAppUpdater.ignoreVersion(inAppUpdater.getOnlineVersionCode(release))
  }

  private val _multiSelectState = MutableStateFlow(MultiSelectState())
  val multiSelectState = _multiSelectState.asStateFlow()

  fun showMultiSelect(
    context: Context,
    where: MultiSelectState.Where,
    initialSelect: AMusicModel
  ) {
    _multiSelectState.updateIf(
      condition = { it.where != where && !it.isShowing() },
      transform = {
        Util.vibrate(context, 50)
        it.copy(
          where = where,
          selectedModels = listOf(initialSelect)
        )
      }
    )
  }

  fun closeMultiSelect() {
    _multiSelectState.update {
      it.copy(
        where = MultiSelectState.Where.None,
        selectedModels = emptyList()
      )
    }
  }

  fun updateMultiSelectModel(model: AMusicModel) {
    _multiSelectState.update {
      val modelKey = model.getKey()
      val selectedModels = it.selectedModels.toMutableList()
      val removed = selectedModels.removeAll { selected ->
        selected.getKey() == modelKey
      }
      if (!removed) {
        selectedModels.add(model)
      }

      if (selectedModels.isEmpty()) {
        MultiSelectState()
      } else {
        it.copy(selectedModels = selectedModels)
      }
    }
  }

  fun updateMultiSelectModelsAll(models: List<AMusicModel>) {
    _multiSelectState.update {
      it.copy(selectedModels = models.distinctBy { model -> model.getKey() })
    }
  }
}

@Stable
data class MultiSelectState(
  val where: Where = Where.None,
  val selectedModels: List<AMusicModel> = emptyList()
) {

  fun isShowing() = where != Where.None

  fun isShowInLibrary() =
    where == Where.Song || where == Where.Album || where == Where.Artist || where == Where.Genre ||
        where == Where.PlayList || where == Where.Folder

  fun isShowInDetail() = where == Where.Detail

  fun isShowInLastAdded() = where == Where.LastAdded

  fun isShowInSearch() = where == Where.Search

  fun selectedModels(target: Where): Set<String> {
    return if (target == where) {
      selectedModels.map { it.getKey() }.toSet()
    } else {
      emptySet()
    }
  }

  enum class Where {
    None,
    Song,
    Album,
    Artist,
    Genre,
    PlayList,
    Folder,
    Detail,
    LastAdded,
    Search
  }
}

@Stable
data class InAppUpdateState(
  val dialogState: DialogState = DialogState(),
  val release: Release? = null
)

enum class PlayingScreenValue { Hidden, Expanded }
