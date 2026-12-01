export default function ChangelogPage() {
  return (
    <div className="mx-auto max-w-3xl px-5 py-14">
      <article className="glass-card space-y-6 rounded-3xl p-8 sm:p-10">
        <div>
          <p className="mb-2 text-xs font-bold tracking-[0.18em] text-zinc-400 uppercase">
            Release Notes
          </p>
          <h1 className="text-3xl font-extrabold text-white">v6.0.0 — Rewritten From Scratch</h1>
          <p className="mt-2 text-sm text-zinc-400">
            Built completely from scratch in Kotlin &amp; Jetpack Compose with Material 3 Expressive (QuickDashKit).
          </p>
        </div>

        <ul className="list-disc space-y-2.5 pl-5 text-sm leading-relaxed text-zinc-300">
          <li>
            <strong>Rewritten From the Ground Up:</strong> Clean single-activity Compose architecture, DataStore preferences, and lightweight Android SDK APIs.
          </li>
          <li>
            <strong>Material 3 Expressive:</strong> Frosted glass (Haze) surfaces, MaterialShapes badges, OLED Pitch Black mode, and AGSL LIQUID_RIPPLE shaders.
          </li>
          <li>
            <strong>10 Languages:</strong> English, Russian, Hindi, Tamil, Spanish, French, German, Portuguese, Japanese, and Chinese Simplified.
          </li>
          <li>
            <strong>In-App GitHub Updater:</strong> Stable &amp; Pre-release channels, dev-build warning banner, 4-hour background JobScheduler notifications, and direct APK install.
          </li>
          <li>
            <strong>Built-in Crash Log Reporter:</strong> Captures uncaught crashes locally so you can select and attach stack traces directly to a GitHub bug report.
          </li>
          <li>
            <strong>Play Store Note:</strong> The Google Play Store version will be releasing this weekend.
          </li>
        </ul>
      </article>
    </div>
  );
}
