"use client";

import Link from "next/link";
import { Github } from "lucide-react";

export function Navbar() {
  return (
    <header className="sticky top-0 z-30 border-b border-white/10 bg-[#080a0d]/70 backdrop-blur-xl">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-5">
        <Link href="/" className="flex items-center gap-3 font-bold tracking-tight">
          <img
            src="/assets/quickdash_logo.svg"
            alt="QuickDash"
            className="h-8 w-8"
          />
          <span className="text-base text-white">quickdash</span>
          <span className="hidden rounded-full border border-white/15 bg-white/5 px-2.5 py-0.5 text-[11px] font-semibold text-zinc-300 sm:inline-block">
            ||BTL||™
          </span>
        </Link>

        <nav className="flex items-center gap-5 text-sm text-zinc-400">
          <Link href="/#screenshots" className="hidden transition hover:text-white sm:inline">
            Preview
          </Link>
          <Link href="/#features" className="hidden transition hover:text-white sm:inline">
            Features
          </Link>
          <Link href="/changelog" className="transition hover:text-white">
            Changelog
          </Link>
          <Link href="/privacy" className="transition hover:text-white">
            Privacy
          </Link>
          <a
            href="https://github.com/Balajitechlabs/quickdash"
            target="_blank"
            rel="noreferrer"
            className="inline-flex items-center gap-1.5 rounded-full border border-white/15 bg-white/5 px-3.5 py-1.5 text-xs font-semibold text-white transition hover:bg-white/10"
          >
            <Github className="h-3.5 w-3.5" />
            <span>GitHub</span>
          </a>
        </nav>
      </div>
    </header>
  );
}
