package app.amusic.player.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import app.amusic.player.repo.AlbumRepoImpl
import app.amusic.player.repo.AlbumRepository
import app.amusic.player.repo.ArtistRepoImpl
import app.amusic.player.repo.ArtistRepository
import app.amusic.player.repo.FolderRepoImpl
import app.amusic.player.repo.FolderRepository
import app.amusic.player.repo.GenreRepoImpl
import app.amusic.player.repo.GenreRepository
import app.amusic.player.repo.HistoryRepoImpl
import app.amusic.player.repo.HistoryRepository
import app.amusic.player.repo.PlayListRepoImpl
import app.amusic.player.repo.PlayListRepository
import app.amusic.player.repo.PlayQueueRepoImpl
import app.amusic.player.repo.PlayQueueRepository
import app.amusic.player.repo.SmbRepoImpl
import app.amusic.player.repo.SmbRepository
import app.amusic.player.repo.SongRepoImpl
import app.amusic.player.repo.SongRepository
import app.amusic.player.repo.WebDavRepository
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class RepositoryModule {
  @Singleton
  @Binds
  abstract fun bindSongRepo(repo: SongRepoImpl): SongRepository

  @Singleton
  @Binds
  abstract fun bindAlbumRepo(repo: AlbumRepoImpl): AlbumRepository

  @Singleton
  @Binds
  abstract fun bindArtistRepo(repo: ArtistRepoImpl): ArtistRepository

  @Singleton
  @Binds
  abstract fun bindGenreRepo(repo: GenreRepoImpl): GenreRepository

  @Singleton
  @Binds
  abstract fun bindPlayListRepo(repo: PlayListRepoImpl): PlayListRepository

  @Singleton
  @Binds
  abstract fun bindFolderRepo(repo: FolderRepoImpl): FolderRepository

  @Singleton
  @Binds
  abstract fun bindPlayQueueRepo(repo: PlayQueueRepoImpl): PlayQueueRepository

  @Singleton
  @Binds
  abstract fun bindHistoryRepo(repo: HistoryRepoImpl): HistoryRepository

  @Singleton
  @Binds
  abstract fun bindWebDavRepo(repo: app.amusic.player.repo.WebDavRepoImpl): WebDavRepository

  @Singleton
  @Binds
  abstract fun bindSmbRepo(repo: SmbRepoImpl): SmbRepository
}
