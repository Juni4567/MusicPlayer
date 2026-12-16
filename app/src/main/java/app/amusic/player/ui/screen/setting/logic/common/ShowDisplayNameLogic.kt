package app.amusic.player.ui.screen.setting.logic.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.amusic.player.R
import app.amusic.player.ui.screen.setting.SwitchPreference
import app.amusic.player.viewmodel.libraryViewModel
import app.amusic.player.viewmodel.settingViewModel

@Composable
fun ShowDisplayNameLogic() {
  val libraryVM = libraryViewModel
  val settingVM = settingViewModel
  val settingState by settingVM.settingsState.collectAsStateWithLifecycle()

  SwitchPreference(
    stringResource(R.string.show_displayname),
    stringResource(R.string.show_displayname_tip),
    settingState.common.showDisplayName
  ) {
    settingVM.setShowDisplayName(it)
    libraryVM.fetchMedia()
  }
}