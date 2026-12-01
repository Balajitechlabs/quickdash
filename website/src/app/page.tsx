import {
  Bug,
  Download,
  Globe,
  MessageSquare,
  QrCode,
  RefreshCw,
  Search,
  ShieldCheck,
  Sparkles,
} from "lucide-react";
import { ScreenshotShowcase } from "@/components/ScreenshotShowcase";

const FEATURES = [
  {
    icon: QrCode,
    title: "Quick Pay (UPI)",
    desc: "Show your UPI QR code with preset amount chips, auto-brightness boost, and multiple UPI profiles.",
  },
  {
    icon: MessageSquare,
    title: "Quick Chat",
    desc: "Start chats in WhatsApp, Telegram, Signal, or SMS without cluttering your contacts list.",
  },
  {
    icon: Search,
    title: "Quick Search & Pills",
    desc: "Launch apps, calculate math, pay ₹amounts, or open @chats from Floating Pills or the Home widget.",
  },
  {
    icon: Sparkles,
    title: "Material 3 Expressive",
    desc: "QuickDashKit frosted glass, AGSL LIQUID_RIPPLE shaders, MaterialShapes & OLED Pitch Black.",
  },
  {
    icon: RefreshCw,
    title: "In-App GitHub Updater",
    desc: "Stable & Pre-release channels, dev-build warnings, 4-hour background checks & direct APK install.",
  },
  {
    icon: Bug,
    title: "Crash Logs & JSON Backup",
    desc: "Attach local crash logs directly to GitHub bug reports and back up your setup offline as JSON.",
  },
];

const COMING_SOON = [
  "Wi-Fi List",
  "Hotspot & QR",
  "Shizuku Power Tools",
  "Raycast Command Bar",
  "URL Shortener & Clean",
  "Download Anything",
  "Clipboard Vault",
  "App Lock & Privacy Guard",
  "Local Share & Drop",
  "Automation Macros",
];

const LANGUAGES = [
  "English",
  "Русский",
  "हिन्दी",
  "தமிழ்",
  "Español",
  "Français",
  "Deutsch",
  "Português",
  "日本語",
  "简体中文",
];

export default function HomePage() {
  return (
    <div className="mx-auto max-w-6xl px-5">
      {/* Hero */}
      <section className="flex flex-col items-center py-16 text-center sm:py-24">
        <img
          src="/assets/quickdash_logo.svg"
          alt="QuickDash Logo"
          className="mb-6 h-24 w-24 drop-shadow-[0_12px_36px_rgba(255,255,255,0.12)]"
        />

        <div className="mb-5 inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/5 px-4 py-1.5 text-xs font-semibold tracking-wider text-zinc-300 backdrop-blur-md">
          <ShieldCheck className="h-3.5 w-3.5 text-emerald-400" />
          <span>||BTL||™ · v6.0.0 · 100% FOSS · ZERO TRACKERS</span>
        </div>

        <h1 className="max-w-3xl text-4xl font-extrabold tracking-tight text-white sm:text-6xl">
          One Gesture.
          <br />
          Every Useful Tool.
        </h1>

        <p className="mt-5 max-w-2xl text-base text-zinc-400 sm:text-lg">
          Summon QuickDash right on top of any app to show your UPI QR, start WhatsApp or Telegram
          chats without saving numbers, scan barcodes, or search apps in a flash.
        </p>

        <div className="mt-8 flex flex-wrap items-center justify-center gap-3">
          <a
            href="https://github.com/Balajitechlabs/quickdash/releases/latest"
            target="_blank"
            rel="noreferrer"
            className="inline-flex items-center gap-2 rounded-full bg-white px-6 py-3 text-sm font-bold text-zinc-950 shadow-xl transition hover:-translate-y-0.5 hover:bg-zinc-200"
          >
            <Download className="h-4 w-4" />
            <span>Download FOSS APK</span>
          </a>
          <a
            href="https://github.com/Balajitechlabs/quickdash"
            target="_blank"
            rel="noreferrer"
            className="inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/5 px-6 py-3 text-sm font-semibold text-white backdrop-blur-md transition hover:-translate-y-0.5 hover:bg-white/10"
          >
            <span>Source on GitHub</span>
          </a>
          <span className="inline-flex items-center gap-2 rounded-full border border-white/10 bg-black/40 px-5 py-3 text-sm font-medium text-zinc-300">
            Google Play · Releasing This Weekend
          </span>
        </div>
      </section>

      {/* Interactive Screenshots */}
      <section id="screenshots" className="py-12">
        <p className="mb-2 text-center text-xs font-bold tracking-[0.18em] text-zinc-400 uppercase">
          Interactive Preview
        </p>
        <h2 className="mb-8 text-center text-2xl font-bold text-white sm:text-3xl">
          Designed with Material 3 Expressive
        </h2>
        <ScreenshotShowcase />
      </section>

      {/* Features */}
      <section id="features" className="py-14">
        <p className="mb-2 text-center text-xs font-bold tracking-[0.18em] text-zinc-400 uppercase">
          Built For Speed
        </p>
        <h2 className="mb-8 text-center text-2xl font-bold text-white sm:text-3xl">
          Everything You Need, Right On Top
        </h2>
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {FEATURES.map((f) => {
            const Icon = f.icon;
            return (
              <div
                key={f.title}
                className="glass-card rounded-3xl p-6 transition duration-200 hover:-translate-y-0.5"
              >
                <div className="mb-4 inline-flex rounded-2xl border border-white/10 bg-white/5 p-3 text-white">
                  <Icon className="h-5 w-5" />
                </div>
                <h3 className="mb-2 text-base font-bold text-white">{f.title}</h3>
                <p className="text-sm leading-relaxed text-zinc-400">{f.desc}</p>
              </div>
            );
          })}
        </div>
      </section>

      {/* Coming Soon Roadmap */}
      <section className="py-10">
        <div className="glass-card rounded-3xl p-7 text-center">
          <p className="mb-2 text-xs font-bold tracking-[0.18em] text-zinc-400 uppercase">
            Roadmap
          </p>
          <h2 className="mb-5 text-xl font-bold text-white">Coming Soon in QuickDash</h2>
          <div className="flex flex-wrap justify-center gap-2.5">
            {COMING_SOON.map((item) => (
              <span
                key={item}
                className="rounded-full border border-white/10 bg-white/5 px-3.5 py-1.5 text-xs font-medium text-zinc-300"
              >
                {item}
              </span>
            ))}
          </div>
        </div>
      </section>

      {/* Languages */}
      <section id="languages" className="py-10 text-center">
        <div className="mb-3 inline-flex items-center gap-2 text-xs font-bold tracking-[0.18em] text-zinc-400 uppercase">
          <Globe className="h-3.5 w-3.5" />
          <span>Global</span>
        </div>
        <h2 className="mb-6 text-2xl font-bold text-white">Available in 10 Languages</h2>
        <div className="flex flex-wrap justify-center gap-2.5">
          {LANGUAGES.map((lang) => (
            <span
              key={lang}
              className="rounded-full border border-white/15 bg-white/5 px-4 py-1.5 text-sm font-medium text-zinc-200"
            >
              {lang}
            </span>
          ))}
        </div>
      </section>
    </div>
  );
}
