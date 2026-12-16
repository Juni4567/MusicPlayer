package app.amusic.player.ui.screen.setting.logic.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.amusic.player.R
import app.amusic.player.ui.nav.MessageNotifier
import app.amusic.player.ui.screen.setting.NormalPreference
import app.amusic.player.viewmodel.libraryViewModel
import app.amusic.player.viewmodel.settingViewModel

@Composable
fun RestoreDeleteLogic() {
  val libraryVM = libraryViewModel
  val settingVM = settingViewModel

  NormalPreference(
    stringResource(R.string.restore_songs),
    stringResource(R.string.restore_songs_tip)
  ) {
    settingVM.setDeleteIds(emptySet())
    libraryVM.fetchMedia()
    MessageNotifier.show(R.string.alread_restore_songs)
  }

}