export default function PrivacyPage() {
  return (
    <div className="mx-auto max-w-3xl px-5 py-14">
      <article className="glass-card space-y-6 rounded-3xl p-8 sm:p-10">
        <div>
          <p className="mb-2 text-xs font-bold tracking-[0.18em] text-zinc-400 uppercase">
            ||BTL||™ · 100% FOSS
          </p>
          <h1 className="text-3xl font-extrabold text-white">Privacy Policy</h1>
          <p className="mt-2 text-sm text-zinc-400">
            QuickDash is built with one simple rule: your data belongs strictly on your phone.
          </p>
        </div>

        <section className="space-y-2">
          <h2 className="text-lg font-bold text-white">What QuickDash Does Not Do</h2>
          <ul className="list-disc space-y-1.5 pl-5 text-sm text-zinc-300">
            <li>
              <strong>No analytics or telemetry:</strong> Zero Firebase, Crashlytics, or third-party tracking SDKs.
            </li>
            <li>
              <strong>No ads:</strong> Zero ad networks or advertising IDs.
            </li>
            <li>
              <strong>No cloud servers:</strong> Your UPI profiles, Quick Chat contacts, and preferences stay on your device.
            </li>
          </ul>
        </section>

        <section className="space-y-2">
          <h2 className="text-lg font-bold text-white">Network Requests</h2>
          <p className="text-sm leading-relaxed text-zinc-300">
            QuickDash only connects to the internet when checking GitHub Releases for app updates (and downloading the APK if you choose to update), or when you explicitly open a link.
          </p>
        </section>

        <section className="space-y-2">
          <h2 className="text-lg font-bold text-white">Local Crash Logs</h2>
          <p className="text-sm leading-relaxed text-zinc-300">
            If QuickDash crashes, the stack trace is saved locally on your device. Nothing is uploaded automatically — you choose if and when to attach a log to a GitHub bug report.
          </p>
        </section>

        <section className="space-y-2">
          <h2 className="text-lg font-bold text-white">Contact</h2>
          <p className="text-sm text-zinc-300">
            Questions? Email{" "}
            <a href="mailto:quickdash@balajitechlabs.com" className="font-semibold text-white underline">
              quickdash@balajitechlabs.com
            </a>
            .
          </p>
        </section>
      </article>
    </div>
  );
}
