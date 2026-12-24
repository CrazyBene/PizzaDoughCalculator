# Pizza Dough Calculator

[![CI](https://github.com/CrazyBene/PizzaDoughCalculator/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/CrazyBene/PizzaDoughCalculator/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/CrazyBene/PizzaDoughCalculator)](https://github.com/CrazyBene/PizzaDoughCalculator/releases/latest)
[![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20Linux%20%7C%20Windows%20%7C%20Web-4C8C3A)](#download)
[![License: MIT](https://img.shields.io/github/license/CrazyBene/PizzaDoughCalculator)](LICENSE)

An app that works out how much of each ingredient you need for a batch of pizza dough. Enter how
many dough balls of each size you want, and it shows the weights of flour, salt, water, sugar,
yeast and oil.

Made for pizza Saturdays. Runs on Android, on Linux and Windows desktops, and in the browser.

<p>
  <img src="docs/screenshots/phone-light.png" alt="The app on a phone, light theme" width="270">
  <img src="docs/screenshots/phone-dark.png" alt="The app on a phone, dark theme" width="270">
</p>
<p>
  <img src="docs/screenshots/desktop-light.png" alt="The app on the desktop, with dough and ingredients side by side" width="560">
</p>

## Features

- Built-in dough sizes (normal 180 g, big 200 g, 2/3 sheet 250 g), plus your own custom sizes
- Ingredient weights and total dough weight, updated as you type
- Adjustable ingredient ratios (baker's percentages relative to flour), with defaults and a reset
  button
- Your doughs and ratios are saved between app starts
- English and German
- Light and dark theme, following your system setting
- Two columns on wide windows

## Download

Get the app from the [latest release](https://github.com/CrazyBene/PizzaDoughCalculator/releases/latest):

| Platform | File | Requires |
|---|---|---|
| Android | `…-v<version>.apk`: open it on your phone; you may need to allow installing apps from unknown sources | Android 7.0 or newer |
| Windows | `…-windows-x64.msi` (installer) or `…-windows-x64.zip` (unzip and run) | Windows 10 or 11, 64-bit |
| Linux | `…-linux-x64.deb` (Debian, Ubuntu, Mint) or `…-linux-x64.tar.gz` (unpack and run) | 64-bit |
| Web | No download: [open it in the browser](https://crazybene.github.io/PizzaDoughCalculator/) | Chrome or Edge 119+, Firefox 120+, Safari 18.2+ |

The desktop apps bring their own Java runtime, so you don't need to install Java. The Windows
installer isn't code-signed, so Windows may show a SmartScreen warning ("More info" → "Run
anyway").

## How the calculation works

The ratios are baker's percentages: every ingredient is given relative to the flour (flour =
100 %). With the defaults (water 57 %, salt 2 %, yeast 0.76 %, oil 3 %, sugar 1 %), the total dough
weight is split so that each ingredient gets its share:

```
ingredient weight = total dough weight / sum of all ratios × ingredient ratio
```

## Building

The project uses [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) with
Compose Multiplatform and Material 3, built with the
[Kotlin Toolchain](https://kotlin-toolchain.org/). The `./kotlin` script (`kotlin.bat` on Windows)
downloads the toolchain and a JDK on first use. The Android app also needs the Android SDK.

```bash
./kotlin build                      # build all apps
./kotlin test                       # run all tests (the web tests download a headless Chromium)
./kotlin run -m androidApp          # install and start on a connected device or emulator
./kotlin run -m desktopApp          # start the desktop app
./kotlin run -m webApp              # serve the web app on http://localhost:8080
```

The desktop installers are made with `jpackage` from a JDK 17 or newer:
`desktopApp/packaging/package-linux.sh` on Linux (needs `fakeroot`) and
`desktopApp/packaging/package-windows.ps1` on Windows (needs the [WiX Toolset](https://wixtoolset.org/)).
The comments at the top of each script list the details.

See the [changelog](CHANGELOG.md) for what changed in each version.

## License

[MIT](LICENSE). Bundled icons are under their own licenses, see [NOTICE.md](NOTICE.md).
