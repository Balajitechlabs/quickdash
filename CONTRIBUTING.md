# Contributing to QuickDash

Thank you for helping improve **QuickDash**!

## Ways to Contribute
- **Report bugs** or **suggest features** via GitHub Issues (or directly inside the app under **Settings → Feedback**).
- **Add or improve translations** in `app/src/main/res/values-<lang>/strings.xml` and register the locale in `app/src/main/res/xml/locales_config.xml` and `AppLanguageManager.kt`.
- **Submit pull requests** for bug fixes or UI/tool improvements.

## Local Setup
1. Clone the repository and open it in Android Studio (or build from terminal with `./gradlew assembleFossDebug`).
2. Keep all user-facing strings in `strings.xml` (no hardcoded UI text).
3. Keep QuickDash **100% FOSS and tracker-free** — do not add proprietary SDKs, analytics, or plaintext API keys.
4. Test your changes with `./gradlew assembleFossDebug` before opening a PR.
