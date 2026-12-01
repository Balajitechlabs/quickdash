<div align="center">

# QuickDash

**One gesture. Every useful tool — right on top of whatever you're doing.**

Built by **||BTL||<sup>™</sup>** (`@Balajitechlabs`)

[![Release](https://img.shields.io/github/v/release/Balajitechlabs/quickdash?style=for-the-badge&color=6750A4)](https://github.com/Balajitechlabs/quickdash/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/Balajitechlabs/quickdash/build.yml?branch=master&style=for-the-badge)](https://github.com/Balajitechlabs/quickdash/actions/workflows/build.yml)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue.svg?style=for-the-badge)](LICENSE)
[![FOSS](https://img.shields.io/badge/100%25-FOSS%20%C2%B7%20Zero%20Trackers-2E7D32?style=for-the-badge)](PRIVACY.md)

</div>

---

QuickDash is a lightweight, tracker-free Android utility app built with Jetpack Compose and Material 3 Expressive (`QuickDashKit`). Instead of switching apps ten times a day to scan a QR code, send a WhatsApp/Telegram message without saving a number, or show your UPI QR, you can summon QuickDash right over your current screen.

## What's Inside

- **Floating Pills & Quick Search** — Summon QuickDash anywhere via Quick Tile, double-press Volume keys, Shake gesture, Text Selection menu, or the Home Screen Search Bar widget.
- **Quick Pay (UPI)** — Show your UPI QR code with preset amount chips, auto-brightness boost, and multiple UPI profiles.
- **Quick Chat** — Start a chat in WhatsApp, Telegram, Signal, or SMS without cluttering your contacts list.
- **QR & Barcode Scanner** — Scan UPI codes, links, phone numbers, and Wi-Fi passwords on-device.
- **Text Menu Actions** — Highlight any phone number, `@username`, UPI ID, or text anywhere on Android and act on it directly with QuickDash.
- **10 Languages** — English, Russian (`Русский`), Hindi (`हिन्दी`), Tamil (`தமிழ்`), Spanish (`Español`), French (`Français`), German (`Deutsch`), Portuguese (`Português`), Japanese (`日本語`), and Chinese Simplified (`简体中文`).
- **In-App Updates & Crash Reporter** — Checks GitHub Releases (Stable or Pre-release), warns on dev builds, notifies you when an update drops, and lets you attach local crash logs directly to a GitHub bug report.
- **JSON Backup & Restore** — Export and restore your profiles, quick contacts, and preferences offline.

## Why Each Permission Is Used

| Permission | Why QuickDash asks for it |
|---|---|
| **Display over other apps** | Lets Floating Pills and Quick Search appear on top of your current app. |
| **Notifications** | Shows Quick Tile status and notifies you when a new GitHub release is available. |
| **Camera** | Used only when you open the built-in QR & barcode scanner. |
| **Accessibility** *(optional)* | Used only for hardware triggers (Volume double-press & Shake). Screen content is never read or stored. |
| **Install unknown apps** *(optional)* | Lets you install APK updates directly from the in-app updater. |

Read the full [Privacy Policy](PRIVACY.md) — **zero analytics, zero ads, zero tracking**.

## Build From Source

```bash
git clone https://github.com/Balajitechlabs/quickdash.git
cd quickdash
./gradlew assembleFossDebug
```

Requirements: JDK 17+, Android SDK (compileSdk 37, minSdk 26).

## Community & Support

- **GitHub Issues:** [Report a bug or request a feature](https://github.com/Balajitechlabs/quickdash/issues)
- **Email:** `quickdash@balajitechlabs.com`
- **Reddit:** [r/balajitechlabs](https://reddit.com/r/balajitechlabs)
- **Support Development:** UPI (`balaji07@kotakbank`) · [Razorpay](https://razorpay.me/@balajitechlabs)

## License

QuickDash is free software licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).

Copyright © 2026 **||BTL||<sup>™</sup>** (`Balajitechlabs`).
