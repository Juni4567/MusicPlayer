package app.amusic.player.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import app.amusic.player.misc.manager.DynamicModuleManager
import app.amusic.player.misc.manager.GoogleDynamicModuleManager

@Module
@InstallIn(SingletonComponent::class)
abstract class DynamicModuleBinderModule {

  @Binds
  abstract fun bindDynamicModuleManager(impl: GoogleDynamicModuleManager): DynamicModuleManager
}
