package app.amusic.player.ui.widget.library

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.amusic.player.R
import app.amusic.player.data.model.audio.Song
import app.amusic.player.data.prefs.SettingPrefs
import app.amusic.player.service.Command
import app.amusic.player.service.MusicServiceRemote.setPlayQueue
import app.amusic.player.ui.nav.MessageNotifier
import app.amusic.player.ui.theme.LocalTheme
import app.amusic.player.util.MusicUtil
import app.amusic.player.util.ext.clickableWithoutRipple

@Composable
fun SongListHeader(songs: List<Song>) {
  if (songs.isEmpty()) {
    return
  }
  Row(
    modifier = Modifier
      .height(48.dp)
      .fillMaxWidth()
      .background(LocalTheme.current.mainBackground)
      .clickableWithoutRipple(remember { MutableInteractionSource() }) {
        if (songs.isEmpty()) {
          MessageNotifier.show(R.string.no_song)
          return@clickableWithoutRipple
        }
        setPlayQueue(songs, MusicUtil.makeCmdIntent(Command.SKIP_TO_NEXT, true))
      },
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      modifier = Modifier.padding(start = 16.dp, end = 8.dp),
      painter = painterResource(R.drawable.ic_shuffle_white_24dp),
      tint = LocalTheme.current.secondary,
      contentDescription = "ListHeaderIcon"
    )
    Text(
      text = stringResource(R.string.play_random, songs.size),
      color = LocalTheme.current.textSecondary
    )
  }
}

@Composable
fun ModeHeader(grid: Boolean, onClick: (mode: Int) -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .background(LocalTheme.current.mainBackground),
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      modifier = Modifier.clickableWithoutRipple(interactionSource = remember { MutableInteractionSource() }) {
        onClick(SettingPrefs.GRID_MODE)
      },
      painter = painterResource(R.drawable.ic_apps_white_24dp),
      contentDescription = "ModeGrid",
      tint = if (grid) LocalTheme.current.secondary else LocalTheme.current.textMuted
    )
    Icon(
      modifier = Modifier
        .padding(horizontal = 18.dp)
        .clickableWithoutRipple(interactionSource = remember { MutableInteractionSource() }) {
          onClick(SettingPrefs.LIST_MODE)
        },
      painter = painterResource(R.drawable.ic_format_list_bulleted_white_24dp),
      contentDescription = "ModeList",
      tint = if (!grid) LocalTheme.current.secondary else LocalTheme.current.textMuted
    )
  }
}