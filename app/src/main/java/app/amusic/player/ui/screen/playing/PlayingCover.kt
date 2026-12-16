package app.amusic.player.ui.screen.playing

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import app.amusic.player.R
import app.amusic.player.data.model.audio.Song
import app.amusic.player.data.prefs.SettingPrefs
import app.amusic.player.glide.addBitmapListener
import app.amusic.player.service.Command
import app.amusic.player.service.playback.MusicStateSource
import app.amusic.player.ui.widget.library.PatternCover
import app.amusic.player.viewmodel.playbackViewModel
import app.amusic.player.viewmodel.settingViewModel
import timber.log.Timber

/**
 * 封面切换动画样式
 */
enum class PlayingCoverAnimationStyle(val prefValue: String) {
  /**
   * 经典样式：方向滑动 + 淡入淡出 + 轻微缩放
   */
  CLASSIC(SettingPrefs.COVER_ANIMATION_CLASSIC),

  /**
   * 视差推进：新旧封面使用不同滑动距离
   */
  PARALLAX_PUSH(SettingPrefs.COVER_ANIMATION_PARALLAX_PUSH),

  /**
   * 卡片挤压：通过水平压缩/展开
   */
  CARD_SQUEEZE(SettingPrefs.COVER_ANIMATION_CARD_SQUEEZE),

  /**
   * 翻页：沿垂直轴做左右翻页效果
   */
  PAGE_TURN(SettingPrefs.COVER_ANIMATION_PAGE_TURN),

  /**
   * 分片错峰：封面分片按错峰节奏位移切换
   */
  SLICE_STAGGER(SettingPrefs.COVER_ANIMATION_SLICE_STAGGER),

  /**
   * 溶解缩放：弱位移 + 柔和淡入淡出
   */
  DISSOLVE_ZOOM(SettingPrefs.COVER_ANIMATION_DISSOLVE_ZOOM);

  companion object {
    private val selectableStyles = listOf(
      CLASSIC,
      PARALLAX_PUSH,
      CARD_SQUEEZE,
      PAGE_TURN,
      SLICE_STAGGER,
      DISSOLVE_ZOOM
    )

    fun fromPrefValue(value: String): PlayingCoverAnimationStyle {
      return selectableStyles.firstOrNull { it.prefValue == value } ?: CLASSIC
    }
  }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
internal fun PlayingCover(modifier: Modifier, song: Song) {
  val playbackVM = playbackViewModel
  val settingState by settingViewModel.settingsState.collectAsStateWithLifecycle()
  val coverAnimationStyle = settingState.cover.coverAnimationStyle
  val coverAnimationSpeed = normalizeCoverAnimationSpeed(settingState.cover.coverAnimationSpeed)

  Timber.v("coverAnimationStyle: $coverAnimationStyle")
  val isPrevious = MusicStateSource.currentPlaybackUiState.lastOp == Command.SKIP_TO_PREVIOUS

  AnimatedContent(
    targetState = song,
    modifier = modifier,
    transitionSpec = {
      buildCoverContentTransform(
        style = coverAnimationStyle,
        isPrevious = isPrevious,
        speed = coverAnimationSpeed
      )
    },
    label = "CoverAnimation"
  ) { currentSong ->
    val imageModifier = Modifier
      .fillMaxSize()
      .clip(RoundedCornerShape(20.dp))

    val contentModifier = when (coverAnimationStyle) {
      PlayingCoverAnimationStyle.PAGE_TURN -> {
        horizontalFlip3DModifier(
          modifier = imageModifier,
          isTargetContent = currentSong.id == song.id,
          isPrevious = isPrevious,
          speed = coverAnimationSpeed
        )
      }

      PlayingCoverAnimationStyle.SLICE_STAGGER -> {
        sliceStaggerModifier(
          modifier = imageModifier,
          isTargetContent = currentSong.id == song.id,
          isPrevious = isPrevious,
          speed = coverAnimationSpeed
        )
      }

      else -> imageModifier
    }

    Box(modifier = contentModifier) {
      PatternCover(
        seed = currentSong.id,
        modifier = Modifier.fillMaxSize()
      )
      GlideImage(
        model = currentSong,
        contentDescription = "PlayingCover",
        contentScale = ContentScale.Crop,
        failure = placeholder(R.drawable.transparent_placeholder),
        loading = placeholder(R.drawable.transparent_placeholder),
        modifier = Modifier
          .fillMaxSize()
          .clip(RoundedCornerShape(20.dp))
      ) { builder ->
        builder.addBitmapListener { bitmap ->
          playbackVM.updateSwatch(bitmap)
        }
      }
    }
  }
}
