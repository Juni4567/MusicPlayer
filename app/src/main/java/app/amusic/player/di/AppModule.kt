package app.amusic.player.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import app.amusic.player.ui.theme.ThemeController
import app.amusic.player.ui.theme.ThemeControllerImpl
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class AppModule {
  @Singleton
  @Binds
  abstract fun bindThemeController(controller: ThemeControllerImpl): ThemeController
}