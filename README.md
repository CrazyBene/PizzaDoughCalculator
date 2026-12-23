# Pizza Dough Calculator

An Android app that works out how much of each ingredient you need for a batch of pizza dough.
Enter how many dough balls of each size you want, and it shows the weights of flour, water, salt,
yeast, oil and sugar.

Made for pizza Saturdays.

## Features

- Built-in dough sizes (normal 180 g, big 200 g, 2/3 sheet 250 g), plus your own custom sizes
- Ingredient weights and total dough weight, updated as you type
- Adjustable ingredient ratios (baker's percentages relative to flour), with defaults and a reset button
- Your doughs and ratios are saved between app starts
- English and German
- Light and dark theme

## Download

Get the latest APK from the [releases page](https://github.com/CrazyBene/PizzaDoughCalculator/releases/latest)
and open it on your phone. Requires Android 6.0 or newer. You may need to allow installing apps from
unknown sources.

## How the calculation works

The ratios are baker's percentages: every ingredient is given relative to the flour (flour = 100 %).
With the defaults (water 57 %, salt 2 %, yeast 0.76 %, oil 3 %, sugar 1 %), the total dough weight is
split so that each ingredient gets its share:

```
ingredient weight = total dough weight / sum of all ratios × ingredient ratio
```

## Building

Requirements: JDK 21 and the Android SDK. Gradle 8.13 doesn't run on newer JDKs, so point Gradle to
JDK 21 if it isn't your default, e.g. with `org.gradle.java.home` in `~/.gradle/gradle.properties`.

```bash
./gradlew assembleDebug                # build a debug APK
./gradlew :app:testDebugUnitTest       # run the unit tests
./gradlew :app:connectedAndroidTest    # run the UI tests (needs an emulator or device)
```

Built with Kotlin, Jetpack Compose and Material 3. Data is stored with Jetpack DataStore.

## Roadmap

Version 2.0 is planned as a Kotlin Multiplatform app for Android, desktop (Linux and Windows) and the
web. See the [changelog](CHANGELOG.md) for what changed in each version.

## License

[MIT](LICENSE). Bundled icons are under their own licenses, see [NOTICE.md](NOTICE.md).
