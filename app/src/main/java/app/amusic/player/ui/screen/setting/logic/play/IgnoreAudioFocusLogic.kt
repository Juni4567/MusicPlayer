package app.amusic.player.ui.screen.setting.logic.play

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.amusic.player.R
import app.amusic.player.ui.screen.setting.SwitchPreference
import app.amusic.player.viewmodel.settingViewModel

@Composable
fun IgnoreAudioFocusLogic() {
  val settingVM = settingViewModel
  val settingState by settingVM.settingsState.collectAsStateWithLifecycle()

  SwitchPreference(
    stringResource(R.string.audio_focus),
    stringResource(R.string.audio_focus_tip),
    settingState.play.ignoreAudioFocus
  ) {
    settingVM.setIgnoreAudioFocus(it)
  }
}