<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="120" alt="A-Music icon" />
</p>

<h1 align="center">A-Music</h1>

<p align="center">
  A modern, ad-free local music player for Android, built with Jetpack Compose.
</p>

[![License: GPL v3](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Release](https://img.shields.io/github/v/release/Juni4567/MusicPlayer)](https://github.com/Juni4567/MusicPlayer/releases/latest)

[中文](README_CN.md)

## Download

Get the latest APK from [GitHub Releases](https://github.com/Juni4567/MusicPlayer/releases/latest):

- `A-Music-V<version>.apk` - standard build
- `A-Music-V<version>-FOSS.apk` - build without any Google libraries

Requires Android 5.0 (API 21) or newer.

## Screenshots

| Library | Now Playing | Lyrics | Playback & Equalizer |
|:-:|:-:|:-:|:-:|
| <img src="screenshots/1-library.png" width="200" alt="Library" /> | <img src="screenshots/2-now-playing.png" width="200" alt="Now Playing" /> | <img src="screenshots/3-lyrics.png" width="200" alt="Lyrics" /> | <img src="screenshots/4-playback-equalizer.png" width="200" alt="Playback and Equalizer" /> |

| Sleep Timer | Dark Library | Dark Now Playing |
|:-:|:-:|:-:|
| <img src="screenshots/5-sleep-timer.png" width="200" alt="Sleep Timer" /> | <img src="screenshots/6-dark-library.png" width="200" alt="Dark Library" /> | <img src="screenshots/7-dark-now-playing.png" width="200" alt="Dark Now Playing" /> |

| Landscape |
|:-:|
| <img src="screenshots/8-landscape.png" width="480" alt="Landscape" /> |

## Features

- **Library**: configurable tabs (songs, favorites, playlists, folders, albums, artists, genres, recent, remote) with live in-place search
- **Lyrics**: embedded, local `.lrc` and online lyrics, including word-by-word lyrics
- **Sound**: built-in equalizer, playback speed, pitch, echo, ReplayGain and volume boost up to 200%
- **Mood presets**: one-tap combinations of speed, pitch, echo and equalizer settings (Slowed & Reverb, Nightcore, Lo-Fi, and more)
- **Themes**: light, dark and AMOLED black, with custom accent colors
- **Artwork**: generated covers for songs without artwork, plus automatic album and artist artwork download
- **Tag editor** for title, artist, album and lyrics
- **Playlists**: create, edit, import, export and sort
- **Streaming** from your own WebDAV or SMB server
- **Sleep timer**, home screen widgets, lock screen and notification controls
- **Headset and Bluetooth** media button support
- **Privacy**: no ads, no analytics, no in-app purchases (see [Privacy.md](Privacy.md))

## Build

```bash
git clone --recurse-submodules https://github.com/Juni4567/MusicPlayer.git
cd MusicPlayer
./gradlew :app:assembleFossDebug
```

See [Contributing.md](Contributing.md) for build requirements and flavors.

## Documentation

- [FAQs](FAQs.md)
- [Changelog](CHANGELOG.md)
- [Privacy policy](Privacy.md)
- [Contributing](Contributing.md)

## Open-source libraries

[Jetpack Compose](https://developer.android.com/jetpack/compose), [Media3 / ExoPlayer](https://github.com/androidx/media), [Hilt](https://dagger.dev/hilt/), [Room](https://developer.android.com/jetpack/androidx/releases/room), [Glide](https://github.com/bumptech/glide), [Retrofit](https://github.com/square/retrofit), [TagLib](https://github.com/taglib/taglib), [Timber](https://github.com/JakeWharton/timber), [LeakCanary](https://github.com/square/leakcanary), [XXPermissions](https://github.com/getActivity/XXPermissions), [Android Image Cropper](https://github.com/CanHub/Android-Image-Cropper), [smbj](https://github.com/hierynomus/smbj).

## License

A-Music is licensed under the [GNU General Public License v3.0](LICENSE).

## Contributing and support

Pull requests are welcome. For bugs and questions, [open an issue](https://github.com/Juni4567/MusicPlayer/issues).
