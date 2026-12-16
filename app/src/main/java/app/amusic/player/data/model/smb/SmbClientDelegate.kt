package app.amusic.player.data.model.smb

import app.amusic.player.data.db.room.entity.Smb
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

interface SmbClientDelegate {

  suspend fun listFiles(smb: Smb, url: String): List<SmbFile>
  suspend fun checkConnection(smb: Smb)
}

@Singleton
class SmbClientDelegateProvider @Inject constructor() {

  private var cachedDelegate: SmbClientDelegate? = null

  fun getDelegate(): SmbClientDelegate? {
    if (cachedDelegate != null) return cachedDelegate

    return try {
      val clazz = Class.forName("app.amusic.player.smb.SmbClientDelegateImpl")
      cachedDelegate = clazz.getDeclaredConstructor().newInstance() as SmbClientDelegate
      cachedDelegate
    } catch (e: Exception) {
      Timber.w(e, "Failed to load SmbClientDelegateImpl (module might not be installed)")
      null
    }
  }
}