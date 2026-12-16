package app.amusic.player.util

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.provider.MediaStore
import android.provider.MediaStore.Audio
import android.provider.Settings
import androidx.core.net.toUri
import app.amusic.player.R
import app.amusic.player.service.MusicService
import app.amusic.player.ui.nav.MessageNotifier

object MusicUtil {

  fun makeCmdIntent(cmd: Int, shuffle: Boolean): Intent {
    return Intent(MusicService.ACTION_CMD).putExtra(MusicService.EXTRA_COMMAND, cmd)
      .putExtra(MusicService.EXTRA_SHUFFLE, shuffle)
  }

  fun makeCmdIntent(cmd: Int): Intent {
    return makeCmdIntent(cmd, false)
  }

}
