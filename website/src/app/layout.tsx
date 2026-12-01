import type { Metadata } from "next";
import { Footer } from "@/components/Footer";
import { LiquidSilkCanvas } from "@/components/LiquidSilkCanvas";
import { Navbar } from "@/components/Navbar";
import { ScrollProgress } from "@/components/ScrollProgress";
import "./globals.css";

export const metadata: Metadata = {
  metadataBase: new URL("https://quickdash.balajitechlabs.com"),
  title: "QuickDash — One Gesture. Every Useful Tool.",
  description:
    "Fast, 100% FOSS, tracker-free Android utility dashboard by ||BTL||™ for instant UPI QR, Quick Chat, QR scanning, and Quick Search.",
  icons: {
    icon: [
      { url: "/assets/quickdash_logo.svg", type: "image/svg+xml" },
      { url: "/icon.png", sizes: "512x512", type: "image/png" },
    ],
    apple: "/apple-icon.png",
  },
  openGraph: {
    title: "QuickDash v6.0.0 — One Gesture. Every Useful Tool.",
    description:
      "Rewritten from scratch in Kotlin & Material 3 Expressive. Instant UPI QR, Quick Chat, QR scanner, and Floating Pills — 100% FOSS with zero trackers.",
    url: "https://quickdash.balajitechlabs.com",
    siteName: "QuickDash",
    type: "website",
    images: [
      {
        url: "/og-banner.png",
        width: 1200,
        height: 630,
        alt: "QuickDash v6.0.0 — 5-screen preview banner",
      },
    ],
  },
  twitter: {
    card: "summary_large_image",
    title: "QuickDash v6.0.0 — One Gesture. Every Useful Tool.",
    description:
      "Rewritten from scratch in Kotlin & Material 3 Expressive. 100% FOSS, zero trackers.",
    images: ["/og-banner.png"],
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en" className="dark">
      <body className="flex min-h-screen flex-col text-white antialiased">
        <ScrollProgress />
        <LiquidSilkCanvas />
        <Navbar />
        <main className="flex-1">{children}</main>
        <Footer />
      </body>
    </html>
  );
}
