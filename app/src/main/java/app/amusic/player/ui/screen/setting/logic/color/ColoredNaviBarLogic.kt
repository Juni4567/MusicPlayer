package app.amusic.player.ui.screen.setting.logic.color

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.amusic.player.R
import app.amusic.player.ui.screen.setting.SwitchPreference
import app.amusic.player.viewmodel.settingViewModel

@Composable
fun ColoredNaviBarLogic() {
  val settingVM = settingViewModel
  val settingState by settingVM.settingsState.collectAsStateWithLifecycle()

  SwitchPreference(
    stringResource(R.string.navigation_color),
    stringResource(R.string.navigation_is_show),
    settingState.color.coloredNaviBar
  ) {
    settingVM.setColoredNaviBar(it)
  }
}