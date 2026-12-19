# HyperCar F52 · 宝马 1 系 × 小米 17

[下载 F52 测试版](https://github.com/WangZhen0525/hypercar/releases) · [上游项目](https://github.com/fw867/hypercar) · [English](README.en.md)

这是我自用的 HyperCar 适配版。我用小米 17 的 CarWith，通过宝马原车无线 CarPlay 显示导航和音乐，并保留原车旋钮操作。这里只记录我在这套设备上的测试结果，其他车型和手机尚未验证。

## 实测设备

| 项目 | 配置 |
| --- | --- |
| 汽车 | 宝马 1 系三厢轿车（F52） |
| 车机 | 原厂 EntryEVO，支持无线 CarPlay |
| 手机 | 小米 17，澎湃 OS 4（Android 17） |
| 投屏 | 小米 CarWith，视频固定为 H.264 |
| 应用内车机档案 | BMW / ID7–8.5（`bmw_id85`），用于兼容原车 EntryEVO |

## 目前的使用情况

- **导航和音乐** · 已实测可以分别调整导航播报和娱乐音量。导航开始、结束时偶尔会退回原车界面，目前优先测试「完整声明」。
- **蓝牙电话** · 沿用手机和车机的原生免提功能。首页可查看电话（HFP）、媒体（A2DP）和通话音频（SCO）状态。投屏期间能否保持免提连接仍在验证。
- **视频** · 首页分别显示请求帧率和手机端采入、发送帧率。H.264 直通时，源端可能超出请求值。车机实际显示帧率尚未测得。
- **MAP 键** · 705 开始试验把主屏的地图请求交给 CarWith。请停车后从音乐页按一次 MAP 检查效果。连续 1.5 秒内的重复请求会合并。
- **主屏** · 车机临时占用主屏时等待归还。若已归还但画面仍黑，可停车后在首页点「黑屏时刷新画面」请求关键帧。测试时请先开启诊断记录，并在断开前导出 F52 测试报告。

## 安装和更新

首次安装或从 F52 702 升级时，请在[发布页](https://github.com/WangZhen0525/hypercar/releases)选择 `HyperCar-F52-版本号.apk`。从 703 开始，可在「关于 → 检查更新」手动更新。703、704 请选择「后台下载」，705 起请选择「应用内下载更新」。校验成功后，首次需允许 HyperCar F52 安装应用，再按系统提示确认。更新会中断投屏，请先停车。

F52 使用独立包名 `io.github.hypercar.f52`。当前 CarWith 方案无需 Root 或 Shizuku。请停车后再操作，分享诊断信息前请移除设备标识、位置和通话信息。

## 源码与许可

本仓库从 [fw867/hypercar](https://github.com/fw867/hypercar) 派生，感谢原作者及所有贡献者。F52 705 已合入上游 [v0.1.0.705](https://github.com/fw867/hypercar/commit/a34c870fce34efa4c19b208a254427b219421259)，在此基础上调整了宝马导航音频、蓝牙通话诊断、帧率统计和应用内更新。可查阅 [705 对应源码](https://github.com/WangZhen0525/hypercar/tree/f52-v0.1.0.705) 和 [GPL-3.0 许可证](LICENSE)。

这是个人维护的独立版本，与宝马、小米和 Apple 没有隶属关系。

## 构建测试包

按 [构建文档](docs/BUILD.md) 准备 JDK、Android SDK / NDK、cargo-ndk 和 Gradle 8.10.2。在项目根目录执行以下 PowerShell 命令。

~~~powershell
$env:RUSTFLAGS="--remap-path-prefix=$env:USERPROFILE=/user"
$env:CFLAGS_aarch64_linux_android="-ffile-prefix-map=$($env:USERPROFILE.Replace('\','/'))=/user -ffile-prefix-map=$env:USERPROFILE=/user"
Push-Location rust-core
cargo ndk -t arm64-v8a -o ../app/src/main/jniLibs build --release --locked
Pop-Location
gradle.bat -Pf52=true :app:assembleF52Compact :app:testDebugUnitTest
~~~

f52Compact 使用 R8 和本机 Android 调试签名，关闭 debuggable。其他电脑生成的签名通常不同，无法直接覆盖已安装的测试版。修改按上游 GPLv3 许可证提供。
