# Contributing to A-Music

Thanks for your interest in improving A-Music. Bug reports, feature ideas, translations and pull requests are all welcome.

## Reporting a bug

Search the [open and closed issues](https://github.com/Juni4567/MusicPlayer/issues?q=is%3Aissue) first. If it is new, [open an issue](https://github.com/Juni4567/MusicPlayer/issues/new) with:

- Steps to reproduce
- A-Music version and build (standard or FOSS)
- Android version and device model
- A logcat or screenshot if relevant

## Suggesting a feature

Open an issue describing the problem you want to solve and how you would like it to work. Please discuss large features or UI changes in an issue before sending a pull request.

Small fixes (typos, translations) do not need an issue.

## Building

Requirements: Android Studio (or JDK 17+), Android SDK 36, NDK 27.1, CMake 3.22.

```bash
git clone --recurse-submodules https://github.com/Juni4567/MusicPlayer.git
cd MusicPlayer
./gradlew :app:assembleFossDebug
```

Build variants:

| Flavor | Notes |
|--------|-------|
| `foss` | No Google libraries |
| `normal` | Standard build |
| `google` | Adds Play Feature Delivery |

Run `./gradlew :app:lintFossDebug` before sending a change.

## Pull requests

- Work on a topic branch.
- Keep changes focused and avoid unrelated formatting changes.
- Write clear commit messages.
- Describe what changed and why in the pull request, and link the related issue.
- Update [CHANGELOG.md](CHANGELOG.md) for user-visible changes.

## License

By contributing, you agree that your contributions are licensed under the project's [GPL-3.0 license](LICENSE).
