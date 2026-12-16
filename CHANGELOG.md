# Changelog

All notable changes to A-Music are documented in this file.

## [2.9.15] — 2026-12-16

### Fixed
- **Crash on launch of the standard (non-FOSS) build when online.** The in-app update check expected the old release-name format and threw an `IndexOutOfBoundsException` on 2.9.14. The update check now reads the version from the release tag (e.g. `v2.9.15`), can no longer crash the app, and offers the APK that matches the installed build (standard or FOSS).

## [2.9.14] — 2026-12-16

### Fixed
- **Release builds crashed on launch** on a clean install (minified builds failed while creating the Retrofit API clients). Added the missing R8 keep rules for the GitHub and Last.fm API interfaces.

### Changed
- **New application id `app.amusic.player`** (replaces the previous application id). This installs as a separate app: it does not upgrade an existing install, and playlists, favorites and settings are not carried over.
- In-app update checker now reads releases from this repository (`Juni4567/MusicPlayer`).
- About screen links (GitHub, Releases, Issues, Privacy) point to this repository; feedback opens GitHub Issues.
- Removed the donation/support screen and the Play Store "rate" entry.
- Pruned ~190 unused string resources across all locales and ~130 unused color/dimen resources.

### Performance
- Media-session album art is now loaded at a bounded size (512 px) instead of full resolution, cutting memory use on every track change.
- Notification placeholder bitmap is decoded lazily.
- Mini-player progress bar no longer recomposes every frame (throttled to 50 ms).
- Removed dead code and 24 unused drawables.

## [2.9.13] — 2026-11-29
- Close button in the notification and in Android 13+ media controls; closing stops the playback service cleanly.
- Fixed a frozen seekbar in the notification and lock screen (playback position and speed are now kept in sync).
- Song title in the main player supports two lines.

## [2.9.12] — 2026-11-18
- Album cover is now static (no bounce/rotate/pulse during playback); track-change transitions are unchanged.
- Mood presets span the full width; tapping an active preset turns it off and restores default playback. Added a Reset Mood button.

## [2.9.11] — 2026-11-18
- Larger mood preset chips, compact "Up Next" pill, "Reset Mood" action next to Equalizer and Sleep Timer; share moved into the player's overflow menu.
- Fixed vertical drag on the cover so the player can be dismissed from anywhere on the artwork.
- Smoother list scrolling: generative cover paths and brushes are cached.
- Fixed custom cover upload for songs, albums and playlists.
- Generative covers: 12 palettes and 8 styles.
- Notification and media session show the real title/artist, keep artwork, tint to the app theme, and have a Close action.

## [2.9.10] — 2026-11-17
- New flat matte app icon (white beamed note on a gradient).
- Redesigned "Up Next" pill in the player; 5 new generative cover concepts.
- Floating button centers the playing track in the song list.
- Search placeholder shows the library track count.
- `<unknown>` and empty metadata placeholders are stripped everywhere.
- Settings regrouped into rounded cards with 52 dp touch targets.

## [2.9.9] — 2026-11-17
- Mood presets combine playback (speed, pitch, echo) with 5-band equalizer, bass boost and virtualizer settings (Bass Slam, Spatial 3D, Vocal Pure, Slowed & Reverb, Nightcore, Lo-Fi, Vaporwave, and more).
- Redesigned "Up Next" queue sheet.
- New adaptive icon; center-on-playing floating button; metadata sanitization.
- 8 procedural fallback covers for songs without artwork.

## [2.9.8] — 2026-11-16
- Fixed the search field keeping focus and re-opening the keyboard; focus is cleared on play, scroll, search, clear, shuffle and tab swipe.

## [2.9.7] — 2026-11-16
- Favorites, Playlists and Recent are now top-level tabs; every tab (Albums, Artists, Genres, Recent, Remote) can be toggled in Settings.
- Live in-place search on the same row as Shuffle.
- Solid Now Playing background, dedicated lyrics button, themed seekbar and play button.
- Floating pill notices replace snackbars and toasts.

## [2.9.6] — 2026-11-16
- Interactive mini-player seekbar.
- Mood presets moved to the Now Playing screen.
- Swipe down on the cover to minimize the player.
- Removed the swipe-up lyric search gesture and the dark gradient behind the title bar.

## [2.1.9.5] — 2026-11-16
- UI refresh: floating capsule mini-player, denser 56 dp song rows, rounded album and artist grids, more list rows above the fold, rebalanced portrait player layout.

## [2.1.9.4] — 2026-11-16
- Removed crash-reporting SDK, in-app billing, shake-to-skip, the custom lock-screen activity and floating desktop lyrics (and the `SYSTEM_ALERT_WINDOW` permission).
- Removed the 500 ms lyric polling loop.
- No third-party telemetry or commercial SDKs.

## [2.1.9.3] — 2026-11-16
- Mood and immersion presets (Slowed & Reverb, Nightcore, Vaporwave, Cardio, Lo-Fi).
- Equalizer enhancement profiles (Clear Vocals, Sub-Bass Surge, 3D Spatial, Anti-Fatigue, Acoustic Hall).
- Volume boost up to 200% via the volume controls, with an in-app HUD.

## [2.1.9.2] — 2026-11-16
- Unified Playback & Equalizer sheet; continuous speed (0.50–2.00x) and pitch (0.50–1.50) sliders.
- Localized strings for English, Chinese (Simplified/Traditional), Japanese and Polish.

## [2.1.9.0 – 2.1.9.1] — 2026-10-19
- New A-Music launcher icon (pink–orange gradient with white note), rebuilt from an SVG source with proper adaptive layers.

## [2.1.8.0] — 2026-10-19
- Removed audio trim; `minSdk` back to 21.

## [2.1.7.0] — 2026-10-19
- Compact Playback, Equalizer and Sleep timer sheets with shared styling.

## [2.1.6.0] — 2026-10-19
- Added audio trim for local tracks (removed again in 2.1.8.0).

## [2.1.5.x] — 2026-10-18
- Working DSP echo in the audio pipeline (Small / Medium / Large / Hall / Large hall / Plate).
- Fixed `ERROR_CODE_FAILED_RUNTIME_CHECK`; volume boost is applied in the ReplayGain processor.
- Full-width Now Playing seekbar with a single time label.

## [2.1.4.0] — 2026-10-18
- Playback sheet: speed, pitch, echo and volume boost up to 200%.

## [2.1.3.0] — 2026-10-18
- Rebranded to **A-Music** with a new adaptive launcher icon.
- Dark UI redesign for the library and Now Playing; equalizer, speed and sleep timer as bottom sheets.
- APE format support; Polish language pack; 16 KB page-size ELF alignment for Android 15+.

## [2.1.2.x] — 2026-09
- `targetSdk` raised to Android 16.

[2.9.15]: https://github.com/Juni4567/MusicPlayer/releases/tag/v2.9.15
[2.9.14]: https://github.com/Juni4567/MusicPlayer/releases/tag/v2.9.14
[2.9.13]: https://github.com/Juni4567/MusicPlayer/releases/tag/v2.9.13
