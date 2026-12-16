package app.amusic.player.ui.screen.setting.logic.playingscreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.amusic.player.R
import app.amusic.player.ui.screen.setting.SwitchPreference
import app.amusic.player.viewmodel.settingViewModel

@Composable
fun KeepScreenOnLogic() {
  val settingVM = settingViewModel
  val settingState by settingVM.settingsState.collectAsStateWithLifecycle()

  SwitchPreference(
    stringResource(R.string.screen_always_on_title),
    stringResource(R.string.screen_always_on_tip),
    settingState.playingScreen.keepScreenOn
  ) {
    settingVM.setKeepScreenOn(it)
  }
}