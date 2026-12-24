# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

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

[1.0.1]: https://github.com/CrazyBene/PizzaDoughCalculator/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/CrazyBene/PizzaDoughCalculator/releases/tag/v1.0.0
