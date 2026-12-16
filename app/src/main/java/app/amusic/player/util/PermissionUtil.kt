package app.amusic.player.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.hjq.permissions.Permission
import app.amusic.player.App
import app.amusic.player.BuildConfig

object PermissionUtil {
  private fun has(vararg permissions: String): Boolean {
    return permissions.all {
      ContextCompat.checkSelfPermission(
        App.context,
        it
      ) == PackageManager.PERMISSION_GRANTED
    }
  }

  fun hasNecessaryPermission(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      has(Permission.READ_MEDIA_AUDIO)
    } else {
      has(Permission.READ_EXTERNAL_STORAGE)
    }
  }

}