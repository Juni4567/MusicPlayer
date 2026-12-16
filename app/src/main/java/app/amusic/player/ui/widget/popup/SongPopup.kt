package app.amusic.player.ui.widget.popup

import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import app.amusic.player.R
import app.amusic.player.data.model.audio.AMusicModel
import app.amusic.player.data.model.audio.Song
import app.amusic.player.service.Command
import app.amusic.player.service.MusicService.Companion.EXTRA_SONG
import app.amusic.player.ui.activity.base.BaseActivity
import app.amusic.player.ui.nav.LocalNavController
import app.amusic.player.ui.nav.RouteCustomCoverCrop
import app.amusic.player.ui.nav.RouteTagEdit
import app.amusic.player.ui.theme.LocalTheme
import app.amusic.player.ui.theme.popupButton
import app.amusic.player.util.Constants
import app.amusic.player.util.MusicUtil
import app.amusic.player.util.Util
import app.amusic.player.util.ext.clickWithRipple
import app.amusic.player.viewmodel.libraryViewModel
import app.amusic.player.viewmodel.settingViewModel
import app.amusic.player.viewmodel.tagEditViewModel

@Composable
fun SongPopupButton(
  modifier: Modifier = Modifier,
  song: Song,
  parent: AMusicModel,
  enabled: Boolean = true
) {
  var expanded by remember { mutableStateOf(false) }
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .clickWithRipple(enabled = enabled) {
        expanded = !expanded
      }
      .size(dimensionResource(id = R.dimen.item_list_btn_size))
  ) {
    SongDropdownMenu(expanded, song, parent) {
      expanded = false
    }

    Image(
      painter = painterResource(R.drawable.icon_player_more),
      contentDescription = "song button",
      colorFilter = ColorFilter.tint(LocalTheme.current.popupButton())
    )
  }
}

@Composable
private fun SongDropdownMenu(
  expanded: Boolean,
  song: Song,
  parent: AMusicModel,
  onDismissRequest: () -> Unit
) {
  val menuItems =
    listOf(
      R.string.add_to_next_song,
      R.string.add_to_playlist,
      R.string.song_detail,
      R.string.song_edit,
      R.string.collect,
      R.string.share,
      R.string.delete
    )
  val activity = LocalActivity.current as? BaseActivity
  val settingVM = settingViewModel
  val tagEditVM = tagEditViewModel
  val libraryVM = libraryViewModel
  val nav = LocalNavController.current

  DropdownMenu(
    modifier = Modifier.wrapContentSize(Alignment.TopEnd),
    expanded = expanded,
    // TODO
//    offset = DpOffset(0.dp, -dimensionResource(R.dimen.item_list_btn_size)),
    containerColor = LocalTheme.current.dialogBackground,
    onDismissRequest = onDismissRequest
  ) {
    menuItems.forEachIndexed { _, res ->
      DropdownMenuItem(
        text = { Text(stringResource(res), color = LocalTheme.current.textPrimary) },
        onClick = {
          onDismissRequest()

          if (activity == null) {
            return@DropdownMenuItem
          }

          when (res) {
            R.string.add_to_next_song -> {
              Util.sendLocalBroadcast(
                MusicUtil.makeCmdIntent(Command.ADD_TO_NEXT_SONG)
                  .putExtra(EXTRA_SONG, song)
              )
            }

            R.string.add_to_playlist -> {
              settingVM.showAddSongToPlayListDialog(listOf(song.id), "")
            }

            R.string.song_detail -> {
              settingVM.showSongDetailDialog(song)
            }

            R.string.song_edit -> {
              if (song.isLocal()) {
                tagEditVM.startTagEdit(song)
                nav.navigate(RouteTagEdit)
              }
            }

            R.string.set_album_cover -> {
              nav.navigate("${RouteCustomCoverCrop}/${song.albumId}/${Constants.ALBUM}")
            }

            R.string.collect -> {
              val favorite =
                libraryVM.playLists.value.firstOrNull { it.isFavorite() } ?: return@DropdownMenuItem

              libraryVM.addSongsToPlayList(listOf(song.id), favorite.name)
            }

            R.string.share -> {
              activity.startActivity(
                Intent.createChooser(Util.createShareSongFileIntent(song, activity), null)
              )
            }

            R.string.delete -> {
              settingVM.showDeleteSongDialog(listOf(song), parent = parent)
            }
          }
        }
      )
    }
  }

}
