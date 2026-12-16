package app.amusic.player.glide

import android.content.Context
import android.net.Uri
import com.bumptech.glide.Priority
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.Key
import com.bumptech.glide.load.Options
import com.bumptech.glide.load.data.DataFetcher
import com.bumptech.glide.load.model.ModelLoader
import com.bumptech.glide.load.model.ModelLoaderFactory
import com.bumptech.glide.load.model.MultiModelLoaderFactory
import dagger.hilt.android.EntryPointAccessors
import app.amusic.player.data.db.room.entity.PlayList
import app.amusic.player.data.model.audio.AMusicModel
import app.amusic.player.data.model.audio.Album
import app.amusic.player.data.model.audio.Artist
import app.amusic.player.data.model.audio.Genre
import app.amusic.player.data.model.audio.Song
import app.amusic.player.data.prefs.CoverPrefs
import app.amusic.player.data.prefs.CoverPrefsEntryPoint
import java.io.InputStream
import java.nio.ByteBuffer
import java.security.MessageDigest

class AMusicUriLoader(
  private val concreteLoader: ModelLoader<Uri, InputStream>,
  private val coverPrefs: CoverPrefs,
  private val uriFetcher: UriFetcher
) : ModelLoader<AMusicModel, InputStream> {

  override fun buildLoadData(
    model: AMusicModel,
    width: Int,
    height: Int,
    options: Options
  ): ModelLoader.LoadData<InputStream> {
    val version = when (model) {
      is Song, is Album -> coverPrefs.getAlbumVersion()
      is Artist -> coverPrefs.getArtistVersion()
      is PlayList -> coverPrefs.getPlayListVersion()
      else -> 0
    }
    val key = uriFetcher.cacheKey(model)
    return ModelLoader.LoadData(
      AMusicSignature(key, version),
      AMusicFetcher(model, concreteLoader, width, height, options, uriFetcher)
    )
  }

  override fun handles(model: AMusicModel): Boolean {
    return model is Song || model is Album || model is Artist || model is PlayList || model is Genre
  }

  class Factory(private val context: Context) : ModelLoaderFactory<AMusicModel, InputStream> {
    override fun build(multiFactory: MultiModelLoaderFactory): ModelLoader<AMusicModel, InputStream> {
      val coverPrefs =
        EntryPointAccessors.fromApplication(context, CoverPrefsEntryPoint::class.java).coverPrefs()

      val uriFetcher =
        EntryPointAccessors.fromApplication(context, UriFetcherEntryPoint::class.java).uriFetcher()

      return AMusicUriLoader(
        multiFactory.build(Uri::class.java, InputStream::class.java),
        coverPrefs,
        uriFetcher
      )
    }

    override fun teardown() {
    }
  }

  private class AMusicFetcher(
    private val model: AMusicModel,
    private val concreteLoader: ModelLoader<Uri, InputStream>,
    private val width: Int,
    private val height: Int,
    private val options: Options,
    private val uriFetcher: UriFetcher
  ) : DataFetcher<InputStream> {

    @Volatile
    private var delegateFetcher: DataFetcher<InputStream>? = null

    @Volatile
    private var resolvedDataSource: DataSource? = null

    override fun loadData(priority: Priority, callback: DataFetcher.DataCallback<in InputStream>) {
      try {
        val uri = uriFetcher.fetch(model)
        if (uri == Uri.EMPTY) {
          callback.onLoadFailed(Exception("Empty URI for model: $model"))
          return
        }

        val loadData = concreteLoader.buildLoadData(uri, width, height, options)
        if (loadData == null) {
          callback.onLoadFailed(Exception("Failed to build load data for uri: $uri"))
          return
        }

        delegateFetcher = loadData.fetcher
        resolvedDataSource = delegateFetcher?.dataSource
        delegateFetcher?.loadData(priority, callback)
      } catch (e: Exception) {
        callback.onLoadFailed(e)
      }
    }

    override fun cleanup() {
      delegateFetcher?.cleanup()
    }

    override fun cancel() {
      delegateFetcher?.cancel()
    }

    override fun getDataClass(): Class<InputStream> = InputStream::class.java

    override fun getDataSource(): DataSource = resolvedDataSource ?: delegateFetcher?.dataSource ?: DataSource.REMOTE
  }
}

private class AMusicSignature(
  private val key: String,
  private val version: Int
) : Key {
  override fun updateDiskCacheKey(messageDigest: MessageDigest) {
    messageDigest.update(key.toByteArray(Key.CHARSET))
    messageDigest.update(ByteBuffer.allocate(4).putInt(version).array())
  }

  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is AMusicSignature) return false

    if (key != other.key) return false
    if (version != other.version) return false

    return true
  }

  override fun hashCode(): Int {
    var result = key.hashCode()
    result = 31 * result + version
    return result
  }
}
