package app.amusic.player.ui.appwidgets.big

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import app.amusic.player.R
import app.amusic.player.data.model.audio.Song
import app.amusic.player.service.MusicService
import app.amusic.player.ui.appwidgets.AppWidgetSkin
import app.amusic.player.ui.appwidgets.BaseAppwidget
import app.amusic.player.util.Util

/**
 * @ClassName
 * @Description
 * @Author Xiaoborui
 * @Date 2017/1/23 10:58
 */

class AppWidgetBig : BaseAppwidget() {

  override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
    super.onUpdate(context,appWidgetManager,appWidgetIds)
    defaultAppWidget(context, appWidgetIds)
    val intent = Intent(MusicService.ACTION_WIDGET_UPDATE)
    intent.putExtra(EXTRA_WIDGET_NAME, this.javaClass.simpleName)
    intent.putExtra(EXTRA_WIDGET_IDS, appWidgetIds)
    Util.sendLocalBroadcast(intent)
  }

  private fun defaultAppWidget(context: Context, appWidgetIds: IntArray) {
    val remoteViews = RemoteViews(context.packageName, R.layout.app_widget_big)
    buildAction(context, remoteViews)
    pushUpdate(context, appWidgetIds, remoteViews)
  }

  override fun updateWidget(
    context: Context,
    appWidgetIds: IntArray?,
    reloadCover: Boolean,
    primaryColor: Int
  ) {
    val song = playbackState.song
    if(song == Song.EMPTY_SONG){
      return
    }
    if(!hasInstances(context)){
      return
    }
    val remoteViews = RemoteViews(context.packageName, R.layout.app_widget_big)
    buildAction(context, remoteViews)
    skin = AppWidgetSkin.WHITE_1F
    updateRemoteViews(context, remoteViews, song, primaryColor)
    //设置时间
    val currentTime = progressState.position
    if (currentTime > 0) {
      remoteViews.setTextViewText(R.id.appwidget_progress, Util.getTime(currentTime))
    }
    //设置封面
    updateCover(context, remoteViews, appWidgetIds, reloadCover)
  }

  override fun partiallyUpdateWidget(context: Context, primaryColor: Int) {
    val song = playbackState.song
    if(song == Song.EMPTY_SONG){
      return
    }
    if(!hasInstances(context)){
      return
    }
    val remoteViews = RemoteViews(context.packageName, R.layout.app_widget_big)
    buildAction(context, remoteViews)
    skin = AppWidgetSkin.WHITE_1F
    updateRemoteViews(context, remoteViews, song, primaryColor)
    //设置时间
    val currentTime = progressState.position
    if (currentTime > 0) {
      remoteViews.setTextViewText(R.id.appwidget_progress, Util.getTime(currentTime))
    }
    val appIds = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, javaClass))
    pushPartiallyUpdate(context,appIds,remoteViews)
  }

  companion object {
    @Volatile
    private var INSTANCE: AppWidgetBig? = null

    @JvmStatic
    fun getInstance(): AppWidgetBig =
        INSTANCE ?: synchronized(this) {
          INSTANCE ?: AppWidgetBig()
        }
  }
}
