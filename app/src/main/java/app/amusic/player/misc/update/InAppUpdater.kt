package app.amusic.player.misc.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json
import app.amusic.player.App
import app.amusic.player.BuildConfig
import app.amusic.player.R
import app.amusic.player.data.model.github.Release
import app.amusic.player.data.prefs.InAppUpdatePrefs
import app.amusic.player.request.network.GithubApi
import app.amusic.player.ui.nav.MessageNotifier
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InAppUpdater @Inject constructor(
  @param:ApplicationContext private val context: Context,
  private val inAppUpdatePrefs: InAppUpdatePrefs,
  private val githubApi: GithubApi
) {

  private val workManager by lazy {
    WorkManager.getInstance(context)
  }

  private val notificationManager: NotificationManager by lazy {
    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
  }

  init {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      createNotificationChannelIfNeed()
    }
  }

  @RequiresApi(Build.VERSION_CODES.O)
  private fun createNotificationChannelIfNeed() {
    val updateNotificationChannel = NotificationChannel(
      UPDATE_NOTIFICATION_CHANNEL_ID,
      context.getString(R.string.update_notification),
      NotificationManager.IMPORTANCE_LOW
    )
    updateNotificationChannel.setShowBadge(false)
    updateNotificationChannel.enableLights(false)
    updateNotificationChannel.enableVibration(false)
    updateNotificationChannel.description =
      context.getString(R.string.update_notification_description)
    notificationManager.createNotificationChannel(updateNotificationChannel)
  }

  fun cancelDownloadWorker() {
    workManager.cancelUniqueWork(UNIQUE_NAME)
  }

  fun startDownloadWorker(release: Release): Flow<WorkInfo?> {
    val json = Json.encodeToString(release)
    val downloadRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
      .setInputData(workDataOf("release" to json))
      .build()

    workManager.enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.REPLACE, downloadRequest)
    return workManager.getWorkInfoByIdFlow(downloadRequest.id)
  }

  suspend fun checkUpdate(force: Boolean): Release? {
    val showToast = force

    if (!force && inAppUpdatePrefs.ignoreForever) {
      return null
    }

    val release = try {
      githubApi.fetchLatestRelease("Juni4567", "MusicPlayer")
    } catch (e: Exception) {
      Timber.tag(TAG).v("e: $e")
      return null
    }
    Timber.v("assets: ${release.assets?.map { "asset: ${it.name}" }}")

    // Pick the APK that matches this build flavor (the FOSS build ships as "...-FOSS.apk").
    val wantFoss = BuildConfig.FLAVOR.contains("foss", ignoreCase = true)
    val asset = release.assets?.run {
      firstOrNull { it.name?.endsWith(".apk", ignoreCase = true) == true && (it.name?.contains("foss", ignoreCase = true) == true) == wantFoss }
        ?: firstOrNull { it.name?.endsWith(".apk", ignoreCase = true) == true }
    }
    if (asset == null) {
      if (showToast) {
        MessageNotifier.show(R.string.no_update)
      }
      return null
    }

    // Compare release version (from the tag/name, e.g. "v2.9.14") with the installed version.
    val versionCode = getOnlineVersionCode(release)
    if (versionCode <= getLocalVersionCode()) {
      if (showToast) {
        MessageNotifier.show(R.string.no_update)
      }
      return null
    }

    // ignore this update?
    if (!force && inAppUpdatePrefs.isVersionIgnored(versionCode)) {
      return null
    }

    // check args
    if (asset.size < 0 || asset.browser_download_url.isNullOrEmpty()) {
      if (showToast) {
        MessageNotifier.show("illegal args")
      }
      return null
    }

    return release
  }

  fun ignoreVersion(versionCode: Int) {
    inAppUpdatePrefs.setIgnoreVersion(versionCode, true)
  }

  fun ignoreForever() {
    inAppUpdatePrefs.ignoreForever = true
  }

  /** Installed version as a comparable key, derived from [BuildConfig.VERSION_NAME]. */
  private fun getLocalVersionCode(): Int = versionKey(BuildConfig.VERSION_NAME)

  /**
   * Comparable key for the release version, parsed from the tag (e.g. "v2.9.14") or the release
   * name. Returns 0 when no version can be found so a malformed release never crashes the app.
   */
  fun getOnlineVersionCode(release: Release): Int {
    return versionKey(release.tag_name).takeIf { it > 0 } ?: versionKey(release.name)
  }

  private fun versionKey(version: String?): Int {
    val parts = VERSION_REGEX.find(version.orEmpty())?.value
      ?.split(".")
      ?.map { it.toIntOrNull()?.coerceIn(0, 99) ?: 0 }
      ?: return 0
    return (0 until 4).fold(0) { acc, index -> acc * 100 + (parts.getOrNull(index) ?: 0) }
  }

  companion object {

    private const val TAG = "InAppUpdater"

    private val VERSION_REGEX = Regex("""\d+(\.\d+)+""")

    private const val UNIQUE_NAME = "download_apk"

    private const val UPDATE_NOTIFICATION_CHANNEL_ID = "update_notification"
    private const val UPDATE_NOTIFICATION_ID = 3
  }
}
