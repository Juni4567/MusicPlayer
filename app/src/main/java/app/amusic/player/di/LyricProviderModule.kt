package app.amusic.player.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import app.amusic.player.lyric.provider.DefProvider
import app.amusic.player.lyric.provider.EmbeddedProvider
import app.amusic.player.lyric.provider.ILyricsProvider
import app.amusic.player.lyric.provider.IgnoredProvider
import app.amusic.player.lyric.provider.LocalFileProvider
import app.amusic.player.lyric.provider.network.KuGouProvider
import app.amusic.player.lyric.provider.network.NetEaseProvider
import app.amusic.player.lyric.provider.network.QQProvider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LyricProviderModule {

  @Provides
  @Singleton
  @IntoSet
  fun provideEmbedded(provider: EmbeddedProvider): ILyricsProvider = provider

  @Provides
  @Singleton
  @IntoSet
  fun provideIgnored(provider: IgnoredProvider): ILyricsProvider = provider

  @Provides
  @Singleton
  @IntoSet
  fun provideKuGou(kuGouProvider: KuGouProvider): ILyricsProvider = kuGouProvider

  @Provides
  @Singleton
  @IntoSet
  fun provideQQ(provider: QQProvider): ILyricsProvider = provider

  @Provides
  @Singleton
  @IntoSet
  fun provideNetEase(provider: NetEaseProvider): ILyricsProvider = provider

  @Provides
  @Singleton
  @IntoSet
  fun provideLocal(provider: LocalFileProvider): ILyricsProvider = provider

  @Provides
  @Singleton
  @IntoSet
  fun provideDef(provider: DefProvider): ILyricsProvider = provider
}