<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="120" alt="A-Music 图标" />
</p>

<h1 align="center">A-Music</h1>

<p align="center">
  基于 Jetpack Compose 的现代化、无广告安卓本地音乐播放器。
</p>

[![License: GPL v3](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Release](https://img.shields.io/github/v/release/Juni4567/MusicPlayer)](https://github.com/Juni4567/MusicPlayer/releases/latest)

[English](README.md)

## 下载

从 [GitHub Releases](https://github.com/Juni4567/MusicPlayer/releases/latest) 下载最新版本：

- `A-Music-V<版本号>.apk` - 标准版
- `A-Music-V<版本号>-FOSS.apk` - 不含任何 Google 库的版本

需要 Android 5.0 (API 21) 及以上。

## 截图

| 音乐库 | 正在播放 | 歌词 | 播放与均衡器 |
|:-:|:-:|:-:|:-:|
| <img src="screenshots/1-library.png" width="200" alt="音乐库" /> | <img src="screenshots/2-now-playing.png" width="200" alt="正在播放" /> | <img src="screenshots/3-lyrics.png" width="200" alt="歌词" /> | <img src="screenshots/4-playback-equalizer.png" width="200" alt="播放与均衡器" /> |

| 睡眠定时 | 深色音乐库 | 深色播放页 |
|:-:|:-:|:-:|
| <img src="screenshots/5-sleep-timer.png" width="200" alt="睡眠定时" /> | <img src="screenshots/6-dark-library.png" width="200" alt="深色音乐库" /> | <img src="screenshots/7-dark-now-playing.png" width="200" alt="深色播放页" /> |

| 横屏 |
|:-:|
| <img src="screenshots/8-landscape.png" width="480" alt="横屏" /> |

## 特点

- **音乐库**：首页 Tab 可配置（歌曲、收藏、播放列表、文件夹、专辑、艺术家、流派、最近、远程），支持原位实时搜索
- **歌词**：内嵌、本地 `.lrc` 与在线歌词，支持逐字歌词
- **音效**：内置均衡器、倍速、变调、回声、回放增益，音量增强最高 200%
- **心情预设**：一键组合速度、音调、回声与均衡器（慢速混响、Nightcore、Lo-Fi 等）
- **主题**：浅色、深色与纯黑，可自定义主题色
- **封面**：无封面歌曲自动生成封面，并可自动下载专辑与艺术家封面
- **标签编辑**：标题、艺术家、专辑、歌词
- **播放列表**：新建、编辑、导入、导出与排序
- **串流**：支持 WebDAV 与 SMB 服务器
- **睡眠定时**、桌面小组件、锁屏与通知栏控制
- **耳机与蓝牙**按键支持
- **隐私**：无广告、无统计、无内购（见 [Privacy.md](Privacy.md)）

## 构建

```bash
git clone --recurse-submodules https://github.com/Juni4567/MusicPlayer.git
cd MusicPlayer
./gradlew :app:assembleFossDebug
```

构建环境与版本说明见 [Contributing.md](Contributing.md)。

## 文档

- [常见问题](FAQs.md)
- [更新日志](CHANGELOG.md)
- [隐私政策](Privacy.md)
- [贡献指南](Contributing.md)

## 开源库

[Jetpack Compose](https://developer.android.com/jetpack/compose)、[Media3 / ExoPlayer](https://github.com/androidx/media)、[Hilt](https://dagger.dev/hilt/)、[Room](https://developer.android.com/jetpack/androidx/releases/room)、[Glide](https://github.com/bumptech/glide)、[Retrofit](https://github.com/square/retrofit)、[TagLib](https://github.com/taglib/taglib)、[Timber](https://github.com/JakeWharton/timber)、[LeakCanary](https://github.com/square/leakcanary)、[XXPermissions](https://github.com/getActivity/XXPermissions)、[Android Image Cropper](https://github.com/CanHub/Android-Image-Cropper)、[smbj](https://github.com/hierynomus/smbj)。

## 许可证

A-Music 使用 [GNU GPL v3.0](LICENSE) 许可证。

## 贡献与反馈

欢迎提交 Pull Request。问题与建议请[提交 Issue](https://github.com/Juni4567/MusicPlayer/issues)。
