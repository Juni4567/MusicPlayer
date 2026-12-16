package app.amusic.player.service

import android.util.Log

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.request.transition.Transition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import app.amusic.player.R
import app.amusic.player.data.model.audio.Song
import app.amusic.player.data.model.audio.Song.Companion.EMPTY_SONG
import app.amusic.player.data.prefs.SettingPrefs
import app.amusic.player.service.playback.Playback
import app.amusic.player.ui.nav.MessageNotifier
import app.amusic.player.ui.theme.ThemeController
import app.amusic.player.util.ext.tryLaunch
import timber.log.Timber
import javax.inject.Inject

/** Snapshot of non-playback state shown as MediaSession custom actions. */
data class MediaSessionExtras(
  val isFavorite: Boolean,
  val playMode: Int,
  val timerRunning: Boolean,
)

class MediaSessionUpdater @Inject constructor(
  private val themeController: ThemeController
) {

  fun clear(mediaSession: MediaSessionCompat) {
    mediaSession.setMetadata(MediaMetadataCompat.Builder().build())
    mediaSession.setPlaybackState(
      PlaybackStateCompat.Builder().setState(PlaybackStateCompat.STATE_NONE, 0, 1f).build()
    )
  }

  fun updateMediaSessionQueue(
    scope: CoroutineScope,
    mediaSession: MediaSessionCompat,
    playlist: List<Song>,
    title: String?
  ) {
    Timber.v("updateQueueItem")
    scope.tryLaunch(block = {
      val queue = withContext(Dispatchers.Default) {
        ArrayList(playlist)
          .map { song ->
            return@map MediaSessionCompat.QueueItem(
              MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_MEDIA_ID, song.id.toString())
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, song.title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, song.artist)
                .build().description, song.id
            )
          }
      }
      Timber.v("updateQueueItem, queue: ${queue.size}")
      mediaSession.setQueueTitle(title)
      mediaSession.setQueue(queue)
    }, catch = {
      MessageNotifier.show(it.toString())
      Timber.w(it)
    })
  }

  fun updateMetadata(
    context: Context,
    mediaSession: MediaSessionCompat,
    playback: Playback,
    extras: MediaSessionExtras,
  ) {
    val currentSong = playback.currentSong ?: EMPTY_SONG
    if (currentSong == EMPTY_SONG) {
      return
    }

    val title = currentSong.showName.ifEmpty {
      currentSong.title.ifEmpty { context.getString(R.string.unknown_song) }
    }
    val artist = currentSong.cleanArtist.ifEmpty {
      currentSong.artist.ifEmpty { context.getString(R.string.unknown_artist) }
    }

    val builder = MediaMetadataCompat.Builder()
      .putString(MediaMetadataCompat.METADATA_KEY_MEDIA_ID, currentSong.id.toString())
      .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, currentSong.album)
      .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, artist)
      .putString(MediaMetadataCompat.METADATA_KEY_ALBUM_ARTIST, artist)
      .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, currentSong.duration)
      .putLong(MediaMetadataCompat.METADATA_KEY_TRACK_NUMBER, (playback.currentIndex + 1).toLong())
      .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
      .putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_TITLE, title)
      .putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_SUBTITLE, artist)
      .putLong(MediaMetadataCompat.METADATA_KEY_NUM_TRACKS, playback.itemCount.toLong())

    mediaSession.setMetadata(builder.build())
    updatePlaybackState(context, mediaSession, playback, extras)

    val placeholder =
      if (themeController.appTheme.isLight) R.drawable.album_empty_bg_day else R.drawable.album_empty_bg_night
    Glide.with(context)
      .asBitmap()
      .load(currentSong)
      .error(placeholder)
      .centerCrop()
      .override(MEDIA_SESSION_ART_SIZE, MEDIA_SESSION_ART_SIZE)
      .into(object : CustomTarget<Bitmap>() {
        override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
          setMediaSessionData(resource)
        }

        override fun onLoadFailed(errorDrawable: Drawable?) {
          setMediaSessionData((errorDrawable as? BitmapDrawable)?.bitmap)
        }

        private fun setMediaSessionData(result: Bitmap?) {
          val copied = copy(result)
          builder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, copied)
          builder.putBitmap(MediaMetadataCompat.METADATA_KEY_ART, copied)
          builder.putBitmap(MediaMetadataCompat.METADATA_KEY_DISPLAY_ICON, copied)
          mediaSession.setMetadata(builder.build())
          updatePlaybackState(context, mediaSession, playback, extras)
        }

        override fun onLoadCleared(placeholder: Drawable?) {
        }
      })
  }

  fun updatePlaybackState(
    context: Context,
    mediaSession: MediaSessionCompat,
    playback: Playback,
    extras: MediaSessionExtras,
  ) {
    val builder = PlaybackStateCompat.Builder()
    builder.setActiveQueueItemId(playback.currentSong?.id ?: return)
      .setState(
        if (playback.isPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED,
        playback.position,
        playback.speed
      )
      .setActions(MEDIA_SESSION_ACTIONS)

    // Volume / media-output panel custom actions (Android 13+). Keep labels short.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      builder.addCustomAction(
        PlaybackStateCompat.CustomAction.Builder(
          MusicService.ACTION_LOVE,
          context.getString(
            if (extras.isFavorite) R.string.media_action_unfavorite else R.string.media_action_favorite
          ),
          if (extras.isFavorite) R.drawable.widget_btn_like_prs else R.drawable.widget_btn_like_nor
        ).build()
      )
      builder.addCustomAction(
        PlaybackStateCompat.CustomAction.Builder(
          MusicService.ACTION_CHANGE_MODE,
          context.getString(modeLabelRes(extras.playMode)),
          modeIconRes(extras.playMode)
        ).build()
      )
      builder.addCustomAction(
        PlaybackStateCompat.CustomAction.Builder(
          MusicService.ACTION_TOGGLE_TIMER,
          context.getString(
            if (extras.timerRunning) R.string.cancel_timer else R.string.start_timer
          ),
          if (extras.timerRunning) R.drawable.ic_timer_on_24dp else R.drawable.ic_player_timer_24dp
        ).build()
      )
      builder.addCustomAction(
        PlaybackStateCompat.CustomAction.Builder(
          MusicService.ACTION_CLOSE,
          context.getString(R.string.close),
          R.drawable.ic_close_white_24dp
        ).build()
      )
    }
    mediaSession.setPlaybackState(builder.build())
  }

  private fun modeLabelRes(playMode: Int): Int = when (playMode) {
    SettingPrefs.MODE_SHUFFLE -> R.string.model_random
    SettingPrefs.MODE_REPEAT -> R.string.model_repeat
    else -> R.string.model_normal
  }

  private fun modeIconRes(playMode: Int): Int = when (playMode) {
    SettingPrefs.MODE_SHUFFLE -> R.drawable.play_btn_shuffle
    SettingPrefs.MODE_REPEAT -> R.drawable.play_btn_loop_one
    else -> R.drawable.play_btn_loop
  }

  private fun copy(bitmap: Bitmap?): Bitmap? {
    if (bitmap == null || bitmap.isRecycled) {
      return null
    }
    val config: Bitmap.Config = bitmap.config ?: return null
    return try {
      bitmap.copy(config, false)
    } catch (e: OutOfMemoryError) {
      Log.e("AMusic", "Error", e)
      null
    }
  }

  private companion object {
    private const val MEDIA_SESSION_ACTIONS = (PlaybackStateCompat.ACTION_PLAY
        or PlaybackStateCompat.ACTION_PAUSE
        or PlaybackStateCompat.ACTION_PLAY_PAUSE
        or PlaybackStateCompat.ACTION_SKIP_TO_NEXT
        or PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
        or PlaybackStateCompat.ACTION_STOP
        or PlaybackStateCompat.ACTION_SEEK_TO)
  }
}

/** Max edge (px) of album art handed to the MediaSession; avoids holding full-resolution covers. */
private const val MEDIA_SESSION_ART_SIZE = 512
