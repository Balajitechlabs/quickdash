import Link from "next/link";

export function Footer() {
  return (
    <footer className="mt-24 border-t border-white/10 bg-black/70 py-10 backdrop-blur-md">
      <div className="mx-auto flex max-w-6xl flex-col items-center justify-between gap-4 px-5 text-center text-sm text-neutral-400 sm:flex-row sm:text-left">
        <div className="flex items-center gap-2.5">
          <img src="/assets/quickdash_logo.svg" alt="QuickDash" className="h-6 w-6" />
          <span>
            Licensed under <strong className="text-neutral-200">GNU GPL-3.0</strong> ·{" "}
            <strong className="text-white">||BTL||™</strong>
          </span>
        </div>

        <div className="flex flex-wrap items-center justify-center gap-5">
          <Link href="/privacy" className="transition hover:text-white">
            Privacy
          </Link>
          <Link href="/changelog" className="transition hover:text-white">
            Changelog
          </Link>
          <a href="https://github.com/Balajitechlabs/quickdash" target="_blank" rel="noreferrer" className="transition hover:text-white">
            GitHub
          </a>
          <a href="https://t.me/btldotdev/" target="_blank" rel="noreferrer" className="transition hover:text-white">
            Telegram
          </a>
          <a href="https://www.reddit.com/r/balajitechlabs/" target="_blank" rel="noreferrer" className="transition hover:text-white">
            Reddit
          </a>
          <a href="https://rzp.io/rzp/btl-donation" target="_blank" rel="noreferrer" className="transition hover:text-white">
            Razorpay
          </a>
          <a href="mailto:quickdash@balajitechlabs.com" className="transition hover:text-white">
            Contact
          </a>
        </div>
      </div>
    </footer>
  );
}
