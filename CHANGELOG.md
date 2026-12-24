# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [2.0.0] - 2026-12-24

The app has been rebuilt from the ground up and now runs on Android, desktop and the web.

### Added

- Desktop app for Linux (`.deb`, `.tar.gz`) and Windows (`.msi`, `.zip`)
- Web app, runs in the browser without installing
- Two-column layout on wide screens and windows
- Splash screen and a themed icon on Android 13+

### Changed

- New look: basil green and cream theme with a matching dark mode, sections shown as cards
- "Advanced Settings" is now called "Ratios"
- Ingredients are listed in the order you add them: flour, salt, water, sugar, yeast, oil
- The total weight is shown at the end of the ingredient list
- Ingredients have icons instead of emojis
- A custom dough's minus button turns into a delete button at 0; the extra delete button is gone
- The minus button is disabled at 0
- "Add dough" button with a label
- Weights near a rounding step show the right number of decimals (9.996 g shows "10.0 g", not "10.00 g")
- Stricter input limits: custom dough weights up to 10 000 g, up to 100 dough balls per size, ratios up to 500 %

### Removed

- Support for Android 6 (Android 7.0 or newer is now required)
- Dough sizes and ratios saved by 1.x are not carried over: the app starts with the defaults again after updating

## [1.0.1] - 2026-12-18

### Fixed

- Deleting a custom dough row showed the deleted row's weight on the row below it
- Crash when a ratio field contained only the decimal separator
- Crash when typing a letter or space at the start of a weight field
- Ratio fields accepted invalid input in English (e.g. "5x" became 5 %, "0,76" became 76 %)
- Ratio fields lost precision on long numbers
- Weight fields accepted partial input ("3a" became 3 g), thousands separators (German "1.0" became 10 g), negative numbers and numbers too large to store
- Ratio fields got stuck on values of 1000 % or more after reopening the settings
- Dough weights over about 2.1 billion grams overflowed into wrong totals
- Possible crash when tapping a row's delete button twice very quickly
- Splash screen color setting on Android versions before 12

### Changed

- Ratios accept at most two decimals (e.g. 0.76 %)
- Dough weights accept at most five digits (up to 99 999 g)
- Buttons have screen reader labels in English and German (the delete button was labeled "Decrease amount")

## [1.0.0] - 2025-12-05

### Added

- Calculate flour, water, salt, yeast, oil and sugar for a batch of pizza dough
- Built-in dough sizes (normal 180 g, big 200 g, 2/3 sheet 250 g) and custom dough rows
- Total dough weight
- Advanced settings to change the ingredient ratios, with defaults and a reset button
- Inputs and settings are saved between app starts
- English and German translations
- Light and dark theme

[Unreleased]: https://github.com/CrazyBene/PizzaDoughCalculator/compare/v2.0.0...HEAD
[2.0.0]: https://github.com/CrazyBene/PizzaDoughCalculator/compare/v1.0.1...v2.0.0
[1.0.1]: https://github.com/CrazyBene/PizzaDoughCalculator/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/CrazyBene/PizzaDoughCalculator/releases/tag/v1.0.0
