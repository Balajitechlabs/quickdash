# Contributing to QuickDash

Thank you for helping improve **QuickDash** (`||BTL||™`)!

## Contribution Rules (Please Follow These)
1. **100% FOSS & Zero Trackers** — Never add analytics, crashlytics, ad SDKs, telemetry, or closed-source binaries.
2. **No Plaintext Secrets** — Never commit API keys, tokens, keystores, or `.env*` files.
3. **No Hardcoded UI Strings** — Every user-facing string must live in `app/src/main/res/values/strings.xml` so all 10+ languages stay supported.
4. **Follow `QuickDashKit` & Material 3 Expressive** — Reuse existing `QuickDashKit` components, `MaterialTheme.colorScheme`, `HapticFeedbackConstants`, and `SheetRipple` / `AppRipple` rather than duplicating custom styles.
5. **Keep PRs Focused & Clean** — Use small, atomic commits and test that `./gradlew assembleFossDebug` builds cleanly before opening a PR.
6. **GPL-3.0 Compliance** — All contributions are licensed under **GNU GPL-3.0** (see [LICENSE](LICENSE)).

## How to Contribute
1. Fork the repository and create a branch from `master`.
2. Build locally:
   ```bash
   ./gradlew assembleFossDebug
   ```
3. To add or fix a translation, edit `app/src/main/res/values-<lang>/strings.xml` (and register new locales in `app/src/main/res/xml/locales_config.xml` + `AppLanguageManager.kt`).
4. Open a Pull Request using the PR template and link any related issue.

## Support Development
- **Razorpay:** [rzp.io/rzp/btl-donation](https://rzp.io/rzp/btl-donation)
- **GitHub Sponsors:** [github.com/sponsors/balajitechlabs](https://github.com/sponsors/balajitechlabs)
