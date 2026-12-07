# Calculator

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A clean, modern, and modular Android calculator built with **Kotlin** and **Jetpack Compose (Material 3)**. Designed to keep the core calculator fast and clutter-free while letting users install and enable optional calculator modules on demand.

---

## Features

### Core Calculator
- **Material 3 & System Theme**: Follows system Light/Dark theme automatically, with Dynamic Color (Material You) on Android 12+ and Google Material Icons Rounded throughout.
- **Editable Equation Cursor**: Tap anywhere inside the current equation to move the blinking cursor and insert or delete numbers and operators mid-expression.
- **Smart Parentheses `()`**: Automatically inserts `(` or `)` based on context and open parenthesis balance.
- **Periodic Decimal Fraction Display**: Repeating rational decimals (e.g., `0.33333333...`) automatically show their exact reduced fraction (`= 1/3`) underneath the result.
- **Equals Promotion Animation**: Pressing `=` smoothly animates the evaluated result into the active equation slot while moving the previous equation above it.
- **Collapsible Scientific Mode**: Expands trigonometry (`sin`, `cos`, `tan`, `DEG`/`RAD`), logarithms (`ln`, `log`), roots, powers, factorials, and constants (`π`, `e`) while keeping display height stable.
- **Calculation History with Pause/Resume**: View, reuse, or clear past calculations, or pause history recording at any time.
- **Rounded Keypad Typography**: Uses **Quicksand Bold** (with rounded fallback) for crisp, high-legibility keypad buttons.

### Modular Packages (23 Modules)
Start lean with **Metric & Currency Conversions** pre-installed (with offline fallback + live exchange-rate sync), and optionally install or toggle any of the **22 additional packages** from the built-in Packages manager:

| Category | Packages |
| --- | --- |
| **Conversions** | Metric & Currency Conversions *(installed by default)* |
| **Finance** | Investing Calculator, Loan & Mortgage Calculator, Tip & Bill Splitter, Discount & VAT / Sales Tax, Compound Interest & Savings |
| **Math & STEM** | Geometry Calculations, Graphing Calculator, Equation Solver, Matrix & Vector Operations, Statistics & Probability, Fraction & Ratio Calculator, Constants & Formula Library |
| **Developer** | Programmer Mode (`HEX`/`DEC`/`OCT`/`BIN` & bitwise), Data Size & Bandwidth, Color & Aspect Ratio (WCAG), Electronics (Ohm's Law & Resistor Bands) |
| **Everyday** | Date & Time Calculator, Fuel & Trip Cost, Health & Fitness (BMI/BMR/TDEE/Pace) |
| **Smart Input** | Photo Scan (offline OCR), Voice Input, Notepad / Tape Calculator |

### Multi-Language Support (16 Languages)
Includes full UI localization and **Android 13+ per-app language selection** (`locales_config.xml`), with RTL layout support for Arabic:

> English (`en`), Czech (`cs`), Spanish (`es`), French (`fr`), German (`de`), Italian (`it`), Portuguese (`pt`), Polish (`pl`), Russian (`ru`), Ukrainian (`uk`), Turkish (`tr`), Chinese Simplified (`zh-CN`), Japanese (`ja`), Korean (`ko`), Arabic (`ar`), Hindi (`hi`)

---

## Tech Stack

- **Language**: Kotlin `2.2.10`
- **UI**: Jetpack Compose (BOM `2024.11.00`), Material 3
- **Architecture**: Single-activity MVVM with unidirectional state (`StateFlow`), pure-Kotlin recursive-descent math engine (`MathExpressionParser`), and modular `CalculatorPackage` registry
- **Build System**: Gradle `9.1.0`, Android Gradle Plugin `9.0.0`, Java 21
- **Android SDK**: `minSdk = 26` (Android 8.0), `compileSdk = 36`, `targetSdk = 36`
- **Release Optimization**: R8 code shrinking, resource shrinking, HTTPS-only network security config, and Android App Bundle (`.aab`) splits by language, density, and ABI

---

## Getting Started

### Prerequisites
- Android Studio (Meerkat / Narwhal or newer) with JDK 21+
- Android SDK Platform 35

### Clone & Run
```bash
git clone https://github.com/petrdavidlanca/Calculator.git
cd Calculator
```

Open the project in Android Studio and run the `app` configuration, or build from the command line:

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

On Windows PowerShell:
```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

---

## Building for Google Play Release

Release builds enable R8 minification and resource shrinking.

1. Verify the application ID in `app/build.gradle.kts` (`io.github.petrdavidlanca.calculator` by default; override via `-PappId=...` if needed).
2. Copy `keystore.properties.example` to `keystore.properties` (git-ignored) and fill in your upload keystore credentials:
   ```properties
   storeFile=release-upload-key.jks
   storePassword=your_store_password
   keyAlias=upload
   keyPassword=your_key_password
   ```
   *(Alternatively, set `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` environment variables.)*
3. Build the signed Android App Bundle:
   ```bash
   ./gradlew bundleRelease
   ```
   The `.aab` will be generated under `app/build/outputs/bundle/release/`. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for the Play Console privacy policy.

---

## Project Structure

```text
app/src/main/
├── java/com/example/calculator/
│   ├── data/          # Persistence (history & installed packages)
│   ├── domain/        # Expression parser, evaluator, periodic fraction detector
│   ├── packages/      # Modular CalculatorPackage registry & 23 feature modules
│   │   ├── common/    # Shared UI components for modules
│   │   ├── converter/ # Metric & currency converter + rate sync
│   │   ├── developer/ # Programmer, data/bandwidth, color, electronics
│   │   ├── everyday/  # Date/time, fuel, health/fitness
│   │   ├── finance/   # Investing, loan, tip, discount/VAT, compound interest
│   │   ├── input/     # Photo scan, voice input, notepad/tape
│   │   └── math/      # Geometry, graphing, equations, matrix, stats, fractions, constants
│   └── ui/            # Main screen, display, keypad, history sheet, packages UI & theme
└── res/
    ├── values/        # Default English resources & themes
    ├── values-*/      # 15 additional language translations
    └── xml/           # locales_config.xml & backup/extraction rules
```

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
