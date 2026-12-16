package app.amusic.player.ui.screen.setting.logic.cover

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.amusic.player.R
import app.amusic.player.ui.screen.setting.SwitchPreference
import app.amusic.player.viewmodel.libraryViewModel
import app.amusic.player.viewmodel.settingViewModel

@Composable
fun IgnoreMediaStoreLogic() {
  val settingVM = settingViewModel
  val settingState by settingVM.settingsState.collectAsStateWithLifecycle()

  val libraryVM = libraryViewModel

  SwitchPreference(
    stringResource(R.string.ignore_mediastore_artwork),
    stringResource(R.string.ignore_mediastore_artwork_tips),
    settingState.cover.ignoreMediaStore
  ) {
    settingVM.setIgnoreMediaStore(it)
    libraryVM.fetchMedia(true)
  }
}