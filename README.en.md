# HyperCar F52 · BMW 1 Series × Xiaomi 17

[简体中文](README.md) · [F52 downloads](https://github.com/WangZhen0525/hypercar/releases) · [Upstream](https://github.com/fw867/hypercar)

I maintain this fork for my own BMW 1 Series sedan (F52) with a factory EntryEVO head unit and a Xiaomi 17 running HyperOS 4 (Android 17). I use Xiaomi CarWith over wireless CarPlay with H.264 video. The app's `bmw_id85` profile is a compatibility setting for this setup. Other combinations remain untested.

## Test status

- Navigation prompts and entertainment volume can be adjusted separately. I am testing the full navigation declaration to prevent the display from returning to the BMW menu.
- The app monitors HFP, A2DP and SCO. Hands-free calling during projection is still under investigation.
- The app reports the requested frame rate separately from phone capture and transmission rates. With H.264 passthrough, the source can exceed the request. The actual display rate on the head unit remains unknown.
- F52 705 tests forwarding BMW MAP requests to CarWith. When parked, try MAP from the music screen. If the display stays black after BMW returns the screen, the home screen offers a manual keyframe request.

## Updates

For a first installation or an upgrade from F52 702, install the `HyperCar-F52-<version>.apk` asset from [Releases](https://github.com/WangZhen0525/hypercar/releases). Starting with 703, use **About → Check for updates** and choose the in-app background download. Allow installation from HyperCar F52 when prompted, then confirm the update in Android. The F52 package is `io.github.hypercar.f52`. This CarWith setup requires neither root nor Shizuku. Only interact with the app while parked.

## Source and license

[HyperCar F52 705](https://github.com/WangZhen0525/hypercar/tree/f52-v0.1.0.705) is based on [fw867/hypercar v0.1.0.705](https://github.com/fw867/hypercar/commit/a34c870fce34efa4c19b208a254427b219421259). Credit goes to the original author and contributors. This personal fork adds BMW navigation audio adjustments, phone and frame rate diagnostics, and a separate update channel.

See [build instructions](README.md#构建测试包) and the [GPL-3.0 license](LICENSE). This project is independent of BMW, Xiaomi and Apple.
