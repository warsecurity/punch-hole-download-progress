# Punch-hole Download Progress

**English** | [简体中文](README.zh-CN.md)

Xposed module that renders download progress as an animated ring around the camera cutout.

<div align="center">

![Android CI](https://github.com/hxreborn/punch-hole-download-progress/actions/workflows/android-ci.yml/badge.svg)
![Kotlin](https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fhxreborn%2Fpunch-hole-download-progress%2Fmain%2Fgradle%2Flibs.versions.toml&query=%24.versions.kotlin&label=Kotlin&color=7F52FF&style=flat&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/API-28%2B-3DDC84?logo=android&logoColor=white)

</div>

<div align="center">
  <img src=".github/assets/demo-pop.gif" alt="Download progress animation" width="320" />
</div>

<!-- notch-line-support -->
## Display styles

Switch between them with **Calibrate ring → Notch line mode**.

### Circular punch-hole camera (mode off)

The original ring around the camera, shown while a download runs.

### Waterdrop notch (mode on)

A line along the top edge that curves around the notch.

<div align="center">
  <img src="nonpunch.png" alt="Notch line on an OPPO A18" width="320" />
</div>

- Download progress fills along the line
- A sweep highlight with adjustable color and speed (0.25x to 4x)
- Notification animation: 3 sweeps in random preset colors when a notification arrives
- Adjustable width, height, position and corners
- Hides in landscape

**Setup:** enable the module in LSPosed with **System UI** in scope, turn on **Notch line mode**, then adjust the sliders until the line follows your notch.

## CPU graph (experimental)

A live CPU usage graph on a thin vertical line at the left or right edge of the screen, filling from bottom to top. Portrait only.

- Green: 0–30%
- Blue: 31–60%
- Orange: 61–85%
- Red: 86–100%

Speed modes: **Fast** (0.5s), **Balanced** (1s) and **Saver** (2s). Side, length, thickness and distance from the bottom are adjustable.

**Setup** (needs KernelSU or Magisk):

1. Open **Calibrate ring → CPU graph (experimental)**
2. Tap **Export module** to save `cpu-graph.zip` to Downloads
3. Install the zip in KernelSU or Magisk, then reboot
4. Allow root for the app and turn **Show CPU graph** on

The screen shows the status of root access and the module.

Credit: based on [hxreborn/punch-hole-download-progress](https://github.com/hxreborn/punch-hole-download-progress).

## Features

- Progress ring around the camera cutout (via native `DisplayCutout` API) with per-state color, thickness, opacity, and direction (active/completed/failed)
- Completion animations with optional haptic feedback
- Download counter badge
- [Duo Status Bar](https://github.com/kvmy666/duoStatusBar) integration: download progress drawn on the Duo ring (System > Integrations, needs Duo [1.4.3-beta.1](https://github.com/kvmy666/duoStatusBar/releases/tag/24-1.4.3-beta.1) or newer)
- Download speed label reading the receive counters of the interface carrying the download (whole-device traffic, not per-download), in bits or bytes per second
- Per-rotation calibration for text and badge offsets
- Foldable support with separate ring calibration for each posture (folded/unfolded)
- Hot reload, applying a module update without restarting SystemUI on frameworks with libxposed API 102
- Test mode, battery saver rendering, and pill-cutout path support

## Requirements

- Android 9+ (API 28)
- An Xposed manager with libxposed API 101 support, such as Vector 2.1 or newer (API 102, from Vector 2.2, adds hot reload)
- Root optional (needed for `Restart SystemUI` and the CPU graph)

## Installation

1. Download the APK:

   <a href="https://f-droid.org/packages/eu.hxreborn.phdp"><img src=".github/assets/badge_fdroid.png" height="60" alt="Get it on F-Droid" /></a>
   <a href="https://apt.izzysoft.de/fdroid/index/apk/eu.hxreborn.phdp"><img src=".github/assets/badge_izzyondroid.png" height="60" alt="Get it on IzzyOnDroid" /></a>
   <a href="../../releases"><img src=".github/assets/badge_github.png" height="60" alt="Get it on GitHub" /></a>
   <a href="http://apps.obtainium.imranr.dev/redirect.html?r=obtainium://app/%7B%22id%22%3A%22eu.hxreborn.phdp%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fhxreborn%2Fpunch-hole-download-progress%22%2C%22author%22%3A%22rafareborn%22%2C%22name%22%3A%22Punch-hole%20Download%20Progress%22%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%7D%22%7D"><img src=".github/assets/badge_obtainium.png" height="60" alt="Get it on Obtainium" /></a>

2. Install and enable the module in your Xposed manager.
3. Scope to `com.android.systemui`
4. Restart SystemUI or reboot the device

The app includes a built-in `Restart SystemUI` option in the overflow menu. Magisk will prompt for permission; KernelSU/APatch require adding the app manually.

## Build

```bash
git clone https://github.com/hxreborn/punch-hole-download-progress.git
cd punch-hole-download-progress
./gradlew assembleRelease
```

Requires JDK 21 and Android SDK. Configure `local.properties`:

```properties
sdk.dir=/path/to/android/sdk

# Optional signing
RELEASE_STORE_FILE=<path/to/keystore.jks>
RELEASE_STORE_PASSWORD=<store_password>
RELEASE_KEY_ALIAS=<key_alias>
RELEASE_KEY_PASSWORD=<key_password>
```

## Contributing

Pull requests welcome. [Open an issue](https://github.com/hxreborn/punch-hole-download-progress/issues/new/choose) for bugs or feature requests.

## Also found in

- [Lunaris AOSP](https://github.com/Lunaris-AOSP/frameworks_base/commit/c60d3e785a3261872caa99dc755e6f00a4714ce1)

## License

<a href="LICENSE"><img src=".github/assets/gplv3.svg" height="90" alt="GPLv3"></a>

This project is licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE) for details.
