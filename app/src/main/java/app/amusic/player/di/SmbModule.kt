package app.amusic.player.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import app.amusic.player.data.model.smb.SmbClientDelegate
import timber.log.Timber
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SmbModule {

  @Provides
  @Singleton
  fun provideSmbClientDelegate(): SmbClientDelegate? {
    return try {
      val clazz = Class.forName("app.amusic.player.smb.SmbClientDelegateImpl")
      clazz.getDeclaredConstructor().newInstance() as SmbClientDelegate
    } catch (e: Exception) {
      Timber.e(e, "Failed to load SmbClientDelegateImpl")
      null
    }
  }
}