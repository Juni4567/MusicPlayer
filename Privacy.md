# A-Music Privacy Policy

**Effective date:** 2026-12-16

A-Music ("the app") is a free, open-source music player for Android. This policy explains what the app does with your data.

## Data collection

**A-Music does not collect, store on a server, or transmit any personally identifiable information.** It has no analytics, no advertising and no crash-reporting SDKs. Your library, playlists, favorites, play history and settings stay on your device.

## Permissions

- **Audio / storage (`READ_MEDIA_AUDIO`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`):** read your audio files, and write tags or exported playlists when you ask it to.
- **Foreground service / notifications (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`, `WAKE_LOCK`):** play music in the background and show playback controls.
- **Network (`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`):** used only for the features listed below.
- **Vibrate:** haptic feedback.

## Network use

The app connects to the internet only when you use a feature that needs it:

- **Online lyrics and artwork:** song, album or artist names are sent to lyrics and artwork providers (NetEase, KuGou, QQ Music, Last.fm) to find matches. The app only does this when lyrics or artwork are not found locally.
- **WebDAV / SMB sources:** the app connects to the servers you add, with the credentials you enter. These are stored locally on your device.
- **Update check:** the app asks the GitHub API for the latest release of this repository. No personal data is sent.

Those services have their own privacy policies. The app never uploads your listening history or your files to any server operated by the developer.

## Third-party libraries

The **FOSS** build contains no Google libraries. The **Google** build flavor additionally includes Google Play Feature Delivery, which is subject to [Google's privacy policy](https://policies.google.com/privacy).

## Children

The app does not knowingly collect information from anyone, including children under 13.

## Changes

If this policy changes, the updated version is published in this repository with a new effective date.

## Contact

Questions? Open an issue at https://github.com/Juni4567/MusicPlayer/issues
