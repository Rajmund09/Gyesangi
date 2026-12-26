<div align="center">

# Calibre (Gyesangi)

**A precision native Android calculator crafted with Kotlin, Jetpack Compose, and tactile hardware-inspired design.**

<p>
  <img src="https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin 2.1.20" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android API 26+" />
  <img src="https://img.shields.io/badge/Architecture-MVVM%20%2B%20StateFlow-1E1F21?style=for-the-badge" alt="Architecture" />
</p>

<p>
  <a href="https://github.com/Rajmund09/Gyesangi/releases/latest">
    <img src="https://img.shields.io/badge/Download%20APK-v1.0.0%20(7.4%20MB)-ED6454?style=for-the-badge&logo=android&logoColor=white" alt="Download APK v1.0.0" />
  </a>
</p>

<p>
  Switch seamlessly between a <strong>Retro 3D</strong> tactile hardware aesthetic and a <strong>Classic Minimal</strong> editorial interface — backed by an exact <code>BigDecimal</code> Shunting-Yard parser, synthesized low-latency sound profiles, scientific mode, calculation history, and an offline currency converter.
</p>

</div>

---

## Screenshots

<div align="center">

<table>
  <tr>
    <td align="center"><b>Retro 3D</b></td>
    <td align="center"><b>Classic Minimal</b></td>
    <td align="center"><b>History</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/retro_3d.png" width="220" alt="Retro 3D Calculator Theme" /></td>
    <td align="center"><img src="docs/screenshots/classic_minimal.png" width="220" alt="Classic Minimal Calculator Theme" /></td>
    <td align="center"><img src="docs/screenshots/history.png" width="220" alt="Calculation History Panel" /></td>
  </tr>
  <tr>
    <td align="center"><sub>Tactile 3D keycaps & inverted LCD bezel</sub></td>
    <td align="center"><sub>Flat matte editorial interface</sub></td>
    <td align="center"><sub>Date-grouped log with one-tap recall</sub></td>
  </tr>
</table>

<br />

<table>
  <tr>
    <td align="center"><b>Exchange Rate Converter</b></td>
    <td align="center"><b>Settings & Customization</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/currency.png" width="220" alt="Currency Converter Screen" /></td>
    <td align="center"><img src="docs/screenshots/settings.png" width="220" alt="Settings Screen" /></td>
  </tr>
  <tr>
    <td align="center"><sub>11 currencies · offline snapshot · <code>00</code> & tall <code>=</code></sub></td>
    <td align="center"><sub>Themes, styles, fonts, sound profiles & haptics</sub></td>
  </tr>
</table>

<br />

<table>
  <tr>
    <td align="center"><b>Landscape Scientific Mode</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/scientific_landscape.png" width="700" alt="Landscape Scientific Calculator" /></td>
  </tr>
  <tr>
    <td align="center"><sub>Two-panel scientific grid · <code>2nd</code>, trig, hyperbolic, logs, powers, roots & memory</sub></td>
  </tr>
</table>

</div>

---

## Key Features

### Precision Calculation Engine
- **Shunting-Yard Parser & `BigDecimal` Math** — Respects exact mathematical operator precedence (`^` → `×`/`÷` → `+`/`−`) with zero binary floating-point artifacts (e.g., `0.1 + 0.2 = 0.3`).
- **Flagship 15-Digit Standard** — Matches Samsung & Vivo per-operand input limits with instant right-edge pinning, automatic font downscaling, and a soft left-edge fade mask for long expressions.
- **Smart Input Guardrails** — Prevents duplicate decimals, unnecessary leading zeros, and invalid consecutive operators; handles division by zero and overflow gracefully.
- **Smart Percentage & Chaining** — Computes contextual percentages (e.g., `200 + 10% = 220`) and supports seamless chaining from the previous result.

### Design, Audio & Customization
- **Two Switchable Design Styles** — *Retro 3D* (physical press-travel pill keys + inverted LCD bezel) and *Classic Minimal* (flat matte editorial layout).
- **Dark & Light Themes** — Carefully balanced palettes across both design styles, persisted locally.
- **4 Selectable Font Styles** — *Retro Tech* (`Orbitron`), *Digital LCD* (`Chakra Petch`), *Studio Mono* (`DM Mono`), and *Modern Sans* (`Space Grotesk`) with live previews.
- **Synthesized PCM Sound Profiles** — Ultra-low-latency 16-bit PCM `AudioTrack` engine playing over media volume (works even when Android touch sounds are off):
  - **Apple Tock** · **Samsung Crisp** · **Vivo Soft** · **Retro Beep**
- **Tactile Haptics** — Toggleable vibration feedback paired with crisp, zero-lag keystroke rendering.

### Modes & Productivity
- **Scientific Mode** — Toggleable in portrait and automatically expanded in landscape (`2nd`, `Rad`/`Deg`, `( )`, `x²`, `x³`, `xʸ`, `10ˣ`, `eˣ`, `√`, `∛`, `1/x`, `x!`, `sin`/`cos`/`tan` + inverses, `sinh`/`cosh`/`tanh`, `lg`, `ln`, `π`, `EE`, `Rand`).
- **Memory Operations** — `mc`, `m+`, `m−`, and `mr` with active-memory highlight.
- **Calculation History** — Inline, date-grouped (`yyyy.MM.dd`) log persisted via DataStore with one-tap recall and *Clear history*.
- **Exchange Rate Converter** — Built-in offline reference rates for 11 common currencies (`USD`, `INR`, `EUR`, `GBP`, `JPY`, `CAD`, `AUD`, `AED`, `SGD`, `CHF`, `CNY`) with currency picker and quick swap.
- **Smart Back Navigation** — Android Back button/gesture cleanly exits Settings, Currency, History, and Scientific mode before closing the app.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin `2.1.20` |
| **UI Framework** | Jetpack Compose (BOM `2025.05.00`) & Material 3 |
| **Architecture** | Clean separation (`domain/`, `data/`, `viewmodel/`, `ui/`) |
| **State Management** | AndroidX `ViewModel` + `StateFlow` |
| **Persistence** | Jetpack DataStore Preferences |
| **Typography** | Google Fonts (Downloadable Fonts API) |
| **Audio Engine** | In-memory 16-bit PCM synthesis via `AudioTrack` |
| **Testing** | JUnit 4 |

---

## Project Structure

```text
app/src/main/java/com/calibre/calculator/
├── data/
│   └── preferences/        # DataStore persistence (theme, style, font, sound, haptics, history)
├── domain/
│   ├── calculator/         # Shunting-Yard evaluator, BigDecimal engine, formatter, tokens
│   └── currency/           # Offline reference currency rates & conversion logic
├── viewmodel/              # CalculatorUiState, CalculatorViewModel, factory
├── ui/
│   ├── components/         # 3D/flat keycaps, LCD display, PCM sound engine, history, scientific
│   ├── screens/            # CalculatorScreen, CurrencyConverterScreen, SettingsScreen
│   └── theme/              # Retro 3D & Classic Minimal palettes + selectable font families
└── MainActivity.kt         # Edge-to-edge host + BackHandler navigation

app/src/test/java/com/calibre/calculator/
└── domain/calculator/      # Unit tests for precedence, decimals, memory, scientific & errors
```

---

## Download & Install

Grab the signed release APK from **[GitHub Releases](https://github.com/Rajmund09/Gyesangi/releases/latest)**:

| Detail | Value |
|---|---|
| **Version** | `1.0.0` |
| **APK Size** | `7.4 MB` |
| **Minimum Android** | Android `8.0` (API `26+`) |

1. Download `Calibre-v1.0.0.apk` (or `app-release.apk`) from the latest release.
2. Open the file on your Android device.
3. If prompted, allow **Install from unknown sources** and complete installation.

---

## Getting Started (Build from Source)

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Rajmund09/Gyesangi.git
   ```
2. **Open in Android Studio** (Ladybug / Meerkat or newer recommended).
3. Wait for **Gradle Sync** to complete (`compileSdk = 36`, `minSdk = 26`, JDK 17).
4. Select an **Android Emulator** or physical device and click **Run ▶**.
5. **Run Unit Tests:** Open `app/src/test/java/com/calibre/calculator/domain/calculator/CalculatorEngineTest.kt` and click the green Run icon next to the test class.

---

<div align="center">

Built by **[Rajmund09](https://github.com/Rajmund09)**

</div>
