package app.amusic.player.ui.screen.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import app.amusic.player.R
import app.amusic.player.data.model.misc.Library
import app.amusic.player.ui.dialog.CreatePlayListDialog
import app.amusic.player.ui.theme.LocalTheme
import app.amusic.player.ui.widget.app.BottomBar
import app.amusic.player.ui.widget.app.Drawer
import app.amusic.player.ui.widget.app.FAButton
import app.amusic.player.ui.widget.app.MultiSelectBar
import app.amusic.player.ui.widget.app.ViewPager
import app.amusic.player.viewmodel.libraryViewModel
import app.amusic.player.viewmodel.mainViewModel
import app.amusic.player.viewmodel.settingViewModel
import app.amusic.player.viewmodel.smbViewModel
import app.amusic.player.viewmodel.webDavViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
@Composable
fun HomeScreen() {
  val mainVM = mainViewModel
  val libraryVM = libraryViewModel

  val multiSelectState by mainVM.multiSelectState.collectAsStateWithLifecycle()
  val drawerState = rememberDrawerState(DrawerValue.Closed)
  val scope = rememberCoroutineScope()

  BackHandler(enabled = drawerState.isOpen || multiSelectState.isShowing()) {
    if (drawerState.isOpen) {
      scope.launch {
        drawerState.close()
      }
    } else if (multiSelectState.isShowing()) {
      mainVM.closeMultiSelect()
    }
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = { Drawer(drawerState) }) {

    val libraries by settingViewModel.enabledLibraries.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState { libraries.size }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
      flingAnimationSpec = null,
      snapAnimationSpec = null
    )

    val showMultiSelect by remember {
      derivedStateOf {
        multiSelectState.isShowInLibrary()
      }
    }

    Scaffold(
      Modifier
        .fillMaxSize()
        .nestedScroll(scrollBehavior.nestedScrollConnection),
      containerColor = LocalTheme.current.libraryBackground,
      contentWindowInsets = WindowInsets.systemBars,
      floatingActionButton = {
        val selectLibrary by remember(libraries) {
          derivedStateOf {
            libraries.getOrElse(pagerState.currentPage) { libraries.first() }
          }
        }

        CreatePlayListDialog()

        var showAddRemoteMenu by remember { mutableStateOf(false) }

        val webDavVM = webDavViewModel
        val smbVM = smbViewModel
        Column {
          if (showAddRemoteMenu) {
            DropdownMenu(
              expanded = true,
              containerColor = LocalTheme.current.dialogBackground,
              onDismissRequest = { showAddRemoteMenu = false }
            ) {
              DropdownMenuItem(
                text = {
                  Text(
                    stringResource(R.string.webdav),
                    color = LocalTheme.current.textPrimary
                  )
                },
                onClick = {
                  showAddRemoteMenu = false
                  webDavVM.showAddWebDavDialog()
                }
              )
              if (smbVM.supportSmb) {
                SmbDropDownMenu(smbVM) {
                  showAddRemoteMenu = false
                  smbVM.showAddSmbDialog()
                }
              }
            }
          }

          FAButton(
            selectLibrary.tag == Library.TAG_PLAYLIST || selectLibrary.tag == Library.TAG_REMOTE
          ) {
            if (mainVM.multiSelectState.value.isShowing()) {
              return@FAButton
            }

            if (selectLibrary.tag == Library.TAG_PLAYLIST) {
              libraryVM.showCreatePlaylistDialog()
            } else if (selectLibrary.tag == Library.TAG_REMOTE) {
              showAddRemoteMenu = true
            }
          }
        }

      })
    { contentPadding ->
      Column(
        Modifier
          .fillMaxSize()
          .background(LocalTheme.current.libraryBackground)
      ) {
        // TopAppBar 直接参与 Column 布局：收起时高度变化即时传播，
        // 避免 Scaffold topBar slot（SubcomposeLayout）测量滞后在 bar 底部露出缝隙
        AnimatedContent(
          targetState = showMultiSelect,
          transitionSpec = {
            if (targetState) {
              slideInVertically() togetherWith slideOutVertically { height -> height / 2 }
            } else {
              slideInVertically { height -> height } togetherWith slideOutVertically()
            }
          }
        ) { isMultiSelect ->
          if (!isMultiSelect) {
            HomeAppBar(scrollBehavior, drawerState)
          } else {
            MultiSelectBar(
              state = multiSelectState,
              scrollBehavior = scrollBehavior,
            )
          }
        }
        HomeContent(Modifier.weight(1f), contentPadding, pagerState, libraries)
      }
    }
  }
}

@Composable
private fun HomeContent(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues,
  pagerState: PagerState,
  libraries: List<Library>,
) {
  val scope = rememberCoroutineScope()
  val scrollToCurrentEvent = remember { MutableSharedFlow<Unit>() }
  val settingVM = settingViewModel

  LaunchedEffect(libraries) {
    settingVM.pendingLibraryTag.collect { tag ->
      val index = libraries.indexOfFirst { it.tag == tag }
      if (index >= 0) {
        pagerState.animateScrollToPage(index)
      }
    }
  }

  val layoutDirection = LocalLayoutDirection.current

  // 顶部由 Column 里的 TopAppBar 占位；这里只应用底部（导航栏）与左右 insets
  Column(
    modifier = modifier
      .padding(
        start = contentPadding.calculateLeftPadding(layoutDirection),
        end = contentPadding.calculateRightPadding(layoutDirection),
        bottom = contentPadding.calculateBottomPadding(),
      )
      .background(LocalTheme.current.libraryBackground)
  ) {
    if (libraries.size > 1) {
      ScrollableTabRow(
        selectedTabIndex = pagerState.currentPage,
        indicator = { tabPositions ->
          TabRowDefaults.SecondaryIndicator(
            modifier = Modifier
              .tabIndicatorOffset(tabPositions[pagerState.currentPage])
              .padding(horizontal = 14.dp)
              .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
            height = 3.dp,
            color = LocalTheme.current.secondary
          )
        },
        edgePadding = 8.dp,
        containerColor = LocalTheme.current.mainBackground
      ) {
        libraries.forEachIndexed { index, library ->
          val theme = LocalTheme.current
          var lastClickTime by remember { mutableLongStateOf(0L) }
          val isSelected = pagerState.currentPage == index

          Tab(
            modifier = Modifier.height(40.dp),
            selected = isSelected,
            onClick = {
              val currentTime = System.currentTimeMillis()
              if (currentTime - lastClickTime < 300) {
                if (library.tag == Library.TAG_SONG) {
                  scope.launch { scrollToCurrentEvent.emit(Unit) }
                }
                return@Tab
              }
              lastClickTime = currentTime
              scope.launch { pagerState.animateScrollToPage(index) }
            },
            text = {
              Text(
                stringResource(library.stringRes),
                maxLines = 1,
                fontSize = 13.5.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
              )
            },
            selectedContentColor = theme.secondary,
            unselectedContentColor = theme.textSecondary
          )
        }
      }
    }

    ViewPager(
      modifier = Modifier.weight(1f),
      libraries = libraries,
      pagerState = pagerState,
      scrollToCurrentEvent = scrollToCurrentEvent
    )

    BottomBar()
  }
}


