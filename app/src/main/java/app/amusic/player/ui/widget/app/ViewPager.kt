package app.amusic.player.ui.widget.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.SharedFlow
import app.amusic.player.data.model.misc.Library
import app.amusic.player.ui.screen.RemoteScreen
import app.amusic.player.ui.screen.library.AlbumScreen
import app.amusic.player.ui.screen.library.ArtistScreen
import app.amusic.player.ui.screen.library.FavoriteScreen
import app.amusic.player.ui.screen.library.FolderScreen
import app.amusic.player.ui.screen.library.GenreScreen
import app.amusic.player.ui.screen.library.PlayListScreen
import app.amusic.player.ui.screen.library.RecentScreen
import app.amusic.player.ui.screen.library.SongScreen
import app.amusic.player.viewmodel.settingViewModel
import app.amusic.player.viewmodel.settings.SettingViewModel

@Composable
fun ViewPager(
  modifier: Modifier = Modifier,
  libraries: List<Library>,
  pagerState: PagerState,
  scrollToCurrentEvent: SharedFlow<Unit>? = null,
  vm: SettingViewModel = settingViewModel
) {
  HorizontalPager(
    modifier = modifier,
    state = pagerState,
    beyondViewportPageCount = 1
  ) { page ->
    val library = libraries.getOrNull(page) ?: return@HorizontalPager
    when (library.tag) {
      Library.TAG_SONG -> SongScreen(scrollToCurrentEvent)
      Library.TAG_FAVORITE -> FavoriteScreen()
      Library.TAG_PLAYLIST -> PlayListScreen()
      Library.TAG_FOLDER -> FolderScreen()
      Library.TAG_ALBUM -> AlbumScreen()
      Library.TAG_ARTIST -> ArtistScreen()
      Library.TAG_GENRE -> GenreScreen()
      Library.TAG_RECENT -> RecentScreen()
      Library.TAG_REMOTE -> RemoteScreen()
      else -> PageContent("Page: ${libraries[page]}")
    }
  }

  val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
  val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current

  LaunchedEffect(pagerState.isScrollInProgress) {
    if (pagerState.isScrollInProgress) {
      focusManager.clearFocus()
      keyboardController?.hide()
    }
  }

  LaunchedEffect(pagerState.currentPage) {
    focusManager.clearFocus()
    keyboardController?.hide()
    libraries.getOrNull(pagerState.currentPage)?.let {
      vm.changeLibrary(it)
    }
  }
}

@Composable
fun PageContent(data: String) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.LightGray)
      .padding(16.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = data,
      fontSize = 24.sp,
      fontWeight = FontWeight.Bold,
      modifier = Modifier
        .padding(bottom = 16.dp)
        .fillMaxSize()
    )
  }
}
