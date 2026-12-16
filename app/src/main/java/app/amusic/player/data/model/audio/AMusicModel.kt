package app.amusic.player.data.model.audio

import app.amusic.player.data.db.room.entity.PlayList
import app.amusic.player.util.Constants
import java.io.Serializable

/**
 * created by Remix on 2021/4/30
 */

interface AMusicModel : Serializable {

  fun getKey(): String
}

fun AMusicModel.type(): Int {
  return when (this) {
    is Album -> Constants.ALBUM
    is Artist -> Constants.ARTIST
    is PlayList -> Constants.PLAYLIST
    is Genre -> Constants.GENRE
    is Folder -> Constants.FOLDER
    else -> throw IllegalArgumentException("unknown model: $this")
  }
}