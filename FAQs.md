# A-Music FAQs

Answers to common questions about A-Music, a local music player for Android.

---

**1. What is A-Music?**

A-Music is an offline-first music player for Android built with Jetpack Compose. It plays the audio files on your device and can also stream from WebDAV and SMB servers.

---

**2. What are the main features?**

- Configurable library tabs: Songs, Favorites, Playlists, Folders, Albums, Artists, Genres, Recent, Remote
- Embedded, local and online lyrics, including word-by-word lyrics
- Built-in equalizer, playback speed, pitch, echo, volume boost (up to 200%) and mood presets
- Sleep timer
- Light, dark and AMOLED black themes with custom accent colors
- Tag editor, playlist import/export, album and artist artwork download
- Home screen widgets, notification and lock-screen media controls
- Headset and Bluetooth media buttons

---

**3. How do I create a playlist and add songs?**

- Open the **Playlists** tab and tap **+**.
- Name the playlist and add at least one song.
- To add songs later, long-press a song, select the songs you want, and choose the add-to-playlist action in the top bar.

---

**4. How do I rename or delete a playlist?**

Open the **Playlists** tab, tap the 3-dot menu on the playlist, and choose **Rename** or **Delete**.

---

**5. Can I import and export playlists?**

Yes. The option is in **Settings**.

---

**6. How do I sort songs?**

Use the sort icon in the top bar of the library and pick an order. Sorting can also be set per playlist.

---

**7. How do I use the equalizer, speed, pitch and mood presets?**

Open the player and use the **Playback** and **Equalizer** sheet. Mood presets (for example Nightcore, Slowed & Reverb, Lo-Fi) combine speed, pitch, echo and equalizer settings. Tap an active preset again, or use **Reset Mood**, to return to normal playback.

---

**8. Which file types are supported?**

A-Music uses ExoPlayer (Media3) with an FFmpeg decoder and a built-in APE extractor, so it plays the common formats (MP3, AAC, FLAC, OGG, WAV, OPUS, APE and more). Playback of other formats depends on your device.

---

**9. Do I need to scan new songs manually?**

No. The library updates automatically when the media store changes. You can also scan folders manually in **Settings**.

---

**10. Does A-Music contain ads or trackers?**

No. There are no ads, analytics, crash-reporting SDKs or in-app purchases. See the [privacy policy](Privacy.md).

---

**11. Do I have to pay for anything?**

No. All features are free.

---

**12. Which Android versions are supported?**

Android 5.0 (API 21) and newer.

---

**13. Where can I download A-Music?**

From the [GitHub Releases](https://github.com/Juni4567/MusicPlayer/releases) page. Two builds are published for each version:

- `A-Music-V<version>.apk` - standard build
- `A-Music-V<version>-FOSS.apk` - build without any Google libraries

---

**14. The app crashed. What can I do?**

Open an [issue](https://github.com/Juni4567/MusicPlayer/issues/new). Include your device model, Android version, the A-Music version, steps to reproduce, and a logcat if you can.

---

**15. Can I contribute?**

Yes. See [Contributing.md](Contributing.md).
