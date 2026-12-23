# AUNN — Ăn Uống Ngủ Nghỉ

A fast, offline-first Android app for tracking daily Vietnamese đồng (VND) food and living expenses, built with Kotlin and Jetpack Compose (Material 3).

## Features

- **Fast VND entry:** Tap standard Vietnamese banknote denominations (`1,000 ₫` – `500,000 ₫`) with undo/clear, or switch to manual shorthand (`×1,000`, e.g. `35` → `35,000 ₫`).
- **Smart Vietnamese suggestions:** Diacritic-insensitive autocomplete remembers frequent items and auto-fills their last price; long-press a suggestion chip to remove it.
- **Monthly target & "To pay" summary:** Tracks monthly total against a configurable target (`To pay = target − monthly total`) with an explicit over-target indicator.
- **Easy navigation:** Step month-to-month or tap the month header to jump via the month/year picker; delete expenses with Snackbar undo.
- **Excel export (`.xlsx`):** One-tap export of the selected month from the top-left bar using FastExcel, with localized headers, VND formatting, and live `SUM` / `To Pay` formulas.
- **Backup & Restore (JSON):** Export a timestamped JSON backup (`aunn-backup-YYYY-MM-DD-HH-mm-ss.json`) and atomically restore all expenses, suggestions, and settings via Android's Storage Access Framework (no storage permissions required).
- **Bilingual & themed:** English and Tiếng Việt per-app language switcher, plus System / Light / Dark theme modes.

## Requirements & Tech Stack

- **Android:** `minSdk = 26` (Android 8.0 Oreo), `compileSdk` / `targetSdk = 36`
- **JDK:** Java 11+ (AGP 9.5, Gradle 9.6)
- **Libraries:** Kotlin, Jetpack Compose (Material 3), Room, DataStore Preferences, FastExcel (`org.dhatim:fastexcel`)

## Build & Test

```powershell
# Run local unit tests
.\gradlew.bat testDebugUnitTest

# Build debug APK (versionName: <semver>-debug)
.\gradlew.bat assembleDebug
```

## Versioning

App version follows **Semantic Versioning (`MAJOR.MINOR.PATCH`)** defined in `gradle.properties`:

```properties
APP_VERSION_MAJOR=1
APP_VERSION_MINOR=0
APP_VERSION_PATCH=0
```

`versionCode` is derived automatically as `MAJOR * 10000 + MINOR * 100 + PATCH` (`1.0.0` → `10000`).

## License

This project is licensed under the **GNU General Public License v3.0** — see [LICENSE](LICENSE) for the full text.
