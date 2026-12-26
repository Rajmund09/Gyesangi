# Calibre (Gyesangi)

A native Android calculator built with **Kotlin**, **Jetpack Compose**, and **Material 3**. Designed with two switchable visual identities (**Retro 3D** and **Classic Minimal**), synthesized low-latency button sounds, selectable typography, scientific mode, calculation history, and an offline currency converter.

## Features

- **Core Calculator**: Arbitrary-precision `BigDecimal` arithmetic via a Dijkstra Shunting-Yard parser (proper operator precedence, zero binary float artifacts, graceful division-by-zero & overflow handling).
- **Flagship 15-Digit Standard**: Matches Samsung/Vivo per-operand input limits with instant end-pinned scrolling, smooth proportional font scaling, and a soft left-edge overflow fade.
- **Memory Operations**: `mc`, `m+`, `m−`, `mr` with active-memory indicator.
- **Scientific Mode**: Toggleable in portrait and side-by-side in landscape (`2nd`, `Rad`/`Deg`, `( )`, `x²`, `x³`, `xʸ`, `10ˣ`, `eˣ`, `√`, `∛`, `1/x`, `x!`, `sin`/`cos`/`tan` + inverses, `sinh`/`cosh`/`tanh`, `lg`, `ln`, `π`, `EE`, `Rand`).
- **History Panel**: Date-grouped calculation log persisted locally with DataStore, tappable recall, and *Clear history*.
- **Exchange Rate Converter**: Offline reference converter across 11 common currencies with swap, picker dialog, and dedicated `00` + tall `=` keypad.
- **Two Switchable Design Styles**:
  - **Retro 3D** — Tactile hardware pill keycaps with vertical press travel into a shadow lip and inverted LCD bezel (Cream chassis / Charcoal LCD or Charcoal chassis / Cream LCD).
  - **Classic Minimal** — Flat matte editorial design with borderless display and hairline key borders.
- **Settings** (all persisted with Jetpack DataStore):
  - **Font Style**: *Retro Tech* (`Orbitron`), *Digital LCD* (`Chakra Petch`), *Studio Mono* (`DM Mono`), *Modern Sans* (`Space Grotesk`).
  - **Sound Profiles**: Synthesized PCM `AudioTrack` engine playing over media volume — *Apple Tock*, *Samsung Crisp*, *Vivo Soft*, *Retro Beep*.
  - **Haptic Feedback** & **Dark/Light Theme** toggles.
- **Smart Back Navigation**: Android Back button/gesture steps cleanly out of Settings, Currency, History, and Scientific mode before exiting.

## Tech Stack

- **Language**: Kotlin 2.1.20
- **UI**: Jetpack Compose (BOM 2025.05.00), Material 3, Downloadable Google Fonts
- **Architecture**: Clean separation (`domain/`, `data/`, `viewmodel/`, `ui/`)
- **State**: `ViewModel` + `StateFlow`
- **Persistence**: Jetpack DataStore Preferences
- **Audio**: Synthesized low-latency 16-bit PCM via `AudioTrack`

## Project Structure

```text
app/src/main/java/com/calibre/calculator/
├── data/preferences/      # DataStore persistence (theme, style, font, sound, history)
├── domain/
│   ├── calculator/        # Shunting-Yard evaluator, engine, formatter, tokens
│   └── currency/          # Offline reference currency rates
├── viewmodel/             # CalculatorUiState, CalculatorViewModel, factory
├── ui/
│   ├── components/        # 3D/flat keycaps, LCD display, PCM sound player, history, scientific
│   ├── screens/           # Calculator, Currency Converter, Settings
│   └── theme/             # Retro 3D & Classic Minimal palettes + font styles
└── MainActivity.kt        # Edge-to-edge host + BackHandler navigation
```

## Running in Android Studio

1. Open the repository root in **Android Studio**.
2. Let Gradle sync (Android Studio will automatically configure `local.properties` for your SDK).
3. Run the `app` configuration on an emulator or physical device (Android 8.0 / API 26+).
4. Run unit tests via `CalculatorEngineTest` in `app/src/test/`.
