package app.amusic.player.lyric

import android.text.SpannedString
import androidx.annotation.ColorInt
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import kotlinx.serialization.Serializable

@Serializable
data class PerWordLyricLine(
  override val time: Long, val words: List<Word>, override val translation: String? = null
) : LyricLine() {
  init {
    require(words.isNotEmpty() && time <= words[0].time)
  }

  override val content by lazy {
    words.joinToString("") { it.content }
  }

  override fun withTranslation(newTranslation: String?): PerWordLyricLine {
    return PerWordLyricLine(time, words, newTranslation)
  }

  /**
   * @return 0 到 `words.size` 之间的值
   */
  fun getProgress(time: Long, endTime: Long): Double {
    require(time >= this.time && time <= endTime)
    var index = words.binarySearchBy(time) { it.time }
    if (index >= 0) {
      return index.toDouble()
    }
    index = -(index + 1)
    check(index >= 0 && index <= words.size)
    return if (index == 0) {
      0.0
    } else {
      index - 1 + (time - words[index - 1].time).toDouble() / ((if (index == words.size) endTime else words[index].time) - words[index - 1].time)
    }
  }

}
