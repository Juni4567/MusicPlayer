package app.amusic.player.ui.widget.common

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.amusic.player.R
import app.amusic.player.helper.SleepTimer
import app.amusic.player.ui.nav.LocalNavController
import app.amusic.player.ui.nav.RouteSearch
import app.amusic.player.ui.theme.LocalTheme
import app.amusic.player.viewmodel.timerViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommonAppBar(
  title: String?,
  showBack: Boolean = true,
  onBack: (() -> Unit)? = null,
  actions: @Composable () -> Unit
) {
  val navController = LocalNavController.current
  val theme = LocalTheme.current
  val onPrimary = theme.primaryReverse

  TopAppBar(
    windowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
    title = {
      if (!title.isNullOrEmpty()) {
        Text(
          title,
          color = onPrimary,
          fontSize = 18.sp,
          modifier = Modifier.padding(start = 4.dp)
        )
      }
    },
    modifier = Modifier,
    navigationIcon = {
      if (showBack) {
        IconButton(onClick = {
          if (onBack != null) {
            onBack.invoke()
          } else {
            navController.popBackStack()
          }
        }) {
          Icon(
            painter = painterResource(R.drawable.ic_arrow_back_white_24dp),
            contentDescription = "Back",
            tint = onPrimary
          )
        }
      }
    },
    actions = {
      actions()
    },
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = theme.primary,
      scrolledContainerColor = theme.primary,
      navigationIconContentColor = onPrimary,
      actionIconContentColor = onPrimary,
    ),
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommonAppBar(
  title: String,
  showBack: Boolean = true,
  onBack: (() -> Unit)? = null,
  actions: List<AppBarAction> = defaultAppBarActions
) {
  CommonAppBar(
    title,
    showBack,
    onBack,
    actions = {
      actions.map {
        IconButton(onClick = it.action) {
          Icon(
            painter = painterResource(it.icon),
            contentDescription = it.contentDescription
          )
        }
      }
    },
  )
}

/** Home library: timer only — search lives in [app.amusic.player.ui.widget.library.LibraryChrome]. */
val homeAppBarActions: List<AppBarAction>
  @Composable
  get() {
    val timerVM = timerViewModel
    val timerRunning by SleepTimer.runningState.collectAsStateWithLifecycle()
    val timerIcon = if (timerRunning) R.drawable.ic_timer_on_24dp else R.drawable.ic_timer_white_24dp
    return listOf(
      AppBarAction(timerIcon, "Sleep timer") {
        timerVM.showTimerDialog()
      }
    )
  }

/** Detail / secondary screens: timer + search. */
val defaultAppBarActions: List<AppBarAction>
  @Composable
  get() {
    val timerVM = timerViewModel
    val nav = LocalNavController.current
    val timerRunning by SleepTimer.runningState.collectAsStateWithLifecycle()
    val timerIcon = if (timerRunning) R.drawable.ic_timer_on_24dp else R.drawable.ic_timer_white_24dp

    return listOf(
      AppBarAction(timerIcon, "Sleep timer") {
        timerVM.showTimerDialog()
      },
      AppBarAction(R.drawable.ic_search_white_24dp, "Search") {
        nav.navigate(RouteSearch)
      })
  }


class AppBarAction(
  val icon: Int,
  val contentDescription: String? = null,
  val action: () -> Unit
)
