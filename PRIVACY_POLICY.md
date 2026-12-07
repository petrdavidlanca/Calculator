# Privacy Policy for Calculator

**Effective Date:** December 7, 2026  
**Developer:** Petr David Lanča  
**Package Name:** `io.github.petrdavidlanca.calculator`  
**Contact:** xlancap00@vut.cz

## Overview

Calculator is designed with privacy first. We do **not** collect, store, sell, or share any personal data, analytics, advertising identifiers, or usage telemetry.

## Data Stored on Your Device

The app stores the following preferences locally on your device using Android SharedPreferences (and standard Android Auto Backup if enabled in your device settings):

- **Calculation history** (can be paused or cleared at any time inside the app)
- **Installed/enabled optional packages**
- **Cached currency exchange rates** (when you choose to sync rates in the Metric & Currency Conversions module)

This data never leaves your device to any developer-operated server.

## Network Requests

The app requests the Android `INTERNET` permission solely for the optional **"Sync rates"** button in the **Metric & Currency Conversions** package. When you tap **Sync rates**, the app makes an HTTPS request to public currency exchange-rate endpoints (`api.frankfurter.app` or `open.er-api.com`) to fetch latest reference currency rates. No personal information, account data, or device identifiers are sent.

All other calculations and packages work completely offline.

## Optional Device Features (Photo Scan & Voice Input)

If you choose to install and use the optional **Photo Scan** or **Voice Input** modules:

- **Photo Scan**: Uses Android's system camera/photo picker intent to capture or select an image and processes it **locally on-device**. Images are never uploaded to external servers.
- **Voice Input**: Delegates speech recognition and text-to-speech to your device's system speech provider (`RECOGNIZE_SPEECH` / `TTS_SERVICE`), subject to your Android system speech service settings.

## Third-Party Services, Ads & Analytics

- **No advertisements**
- **No third-party analytics or crash-tracking SDKs**
- **No user accounts or sign-in**

## Children's Privacy

This app does not knowingly collect any personal information from anyone, including children under the age of 13.

## Changes to This Policy

If this privacy policy changes in future updates, the updated policy will be published at this URL with a revised effective date.

## Contact

If you have any questions about this Privacy Policy, please contact **Petr David Lanča** at [xlancap00@vut.cz](mailto:xlancap00@vut.cz) or open an issue at [github.com/petrdavidlanca/Calculator](https://github.com/petrdavidlanca/Calculator).
