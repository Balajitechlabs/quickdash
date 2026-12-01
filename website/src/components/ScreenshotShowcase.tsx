"use client";

import { useState } from "react";
import { ChevronLeft, ChevronRight } from "lucide-react";

const SHOTS = [
  {
    src: "/assets/screenshots/1_onboarding.png",
    label: "Onboarding",
    desc: "One gesture anywhere — setup in seconds with zero trackers.",
  },
  {
    src: "/assets/screenshots/2_home.png",
    label: "Home & Tools",
    desc: "Quick Pay, Quick Chat, upcoming tools & expressive update badge.",
  },
  {
    src: "/assets/screenshots/3_settings.png",
    label: "Settings & 10 Languages",
    desc: "Custom triggers, native LocaleManager, JSON backup & crash logs.",
  },
  {
    src: "/assets/screenshots/4_float.png",
    label: "Floating Pills",
    desc: "Summon QuickDash tools cleanly right on top of any screen.",
  },
  {
    src: "/assets/screenshots/5_search.png",
    label: "Quick Search",
    desc: "Search apps, ₹amount, @chat, or scan QR codes in one bar.",
  },
];

export function ScreenshotShowcase() {
  const [active, setActive] = useState(1);

  const prev = () => setActive((i) => (i - 1 + SHOTS.length) % SHOTS.length);
  const next = () => setActive((i) => (i + 1) % SHOTS.length);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-center gap-2">
        {SHOTS.map((shot, idx) => (
          <button
            key={shot.src}
            type="button"
            onClick={() => setActive(idx)}
            className={`cursor-pointer rounded-full px-4 py-1.5 text-xs font-semibold transition ${
              active === idx
                ? "bg-white text-zinc-950 shadow-lg"
                : "border border-white/10 bg-white/5 text-zinc-300 hover:bg-white/10"
            }`}
          >
            {idx + 1}. {shot.label}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-5">
        {SHOTS.map((shot, idx) => {
          const isSelected = active === idx;
          return (
            <button
              key={shot.src}
              type="button"
              onClick={() => setActive(idx)}
              className={`group cursor-pointer overflow-hidden rounded-2xl border text-left transition duration-300 ${
                isSelected
                  ? "scale-[1.03] border-white/40 bg-white/10 shadow-[0_20px_50px_rgba(0,0,0,0.7)]"
                  : "border-white/10 bg-white/5 opacity-80 hover:opacity-100"
              }`}
            >
              <img
                src={shot.src}
                alt={shot.label}
                className="w-full transition duration-300 group-hover:scale-[1.02]"
                loading="lazy"
              />
            </button>
          );
        })}
      </div>

      <div className="glass-card mx-auto flex max-w-xl items-center justify-between gap-4 rounded-2xl px-4 py-3">
        <button
          type="button"
          onClick={prev}
          aria-label="Previous screenshot"
          className="cursor-pointer rounded-full border border-white/10 bg-white/5 p-2 text-zinc-300 transition hover:bg-white/15 hover:text-white"
        >
          <ChevronLeft className="h-4 w-4" />
        </button>
        <div className="text-center">
          <p className="text-sm font-semibold text-white">{SHOTS[active].label}</p>
          <p className="text-xs text-zinc-400">{SHOTS[active].desc}</p>
        </div>
        <button
          type="button"
          onClick={next}
          aria-label="Next screenshot"
          className="cursor-pointer rounded-full border border-white/10 bg-white/5 p-2 text-zinc-300 transition hover:bg-white/15 hover:text-white"
        >
          <ChevronRight className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}
