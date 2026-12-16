package app.amusic.player.ui.screen.setting.logic.lyric

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.amusic.player.R
import app.amusic.player.service.Command
import app.amusic.player.ui.screen.setting.SwitchPreference
import app.amusic.player.util.MusicUtil
import app.amusic.player.util.Util.isSupportStatusBarLyric
import app.amusic.player.util.Util.sendLocalBroadcast
import app.amusic.player.viewmodel.settingViewModel

@Composable
fun StatusBarLyricLogic() {
  val context = LocalContext.current
  if (!isSupportStatusBarLyric(context)) {
    return
  }

  val settingVM = settingViewModel
  val settingState by settingVM.settingsState.collectAsStateWithLifecycle()

  SwitchPreference(
    stringResource(R.string.statusbar_lrc),
    checked = settingState.lyric.statusBarLyricEnabled
  ) {
    settingVM.setStatusBarLyricEnabled(it)

    val intent =
      MusicUtil.makeCmdIntent(Command.TOGGLE_STATUS_BAR_LRC)
    sendLocalBroadcast(intent)
  }
}