import type { Metadata } from "next";
import { Footer } from "@/components/Footer";
import { LiquidSilkCanvas } from "@/components/LiquidSilkCanvas";
import { Navbar } from "@/components/Navbar";
import { ScrollProgress } from "@/components/ScrollProgress";
import "./globals.css";

export const metadata: Metadata = {
  title: "QuickDash — One Gesture. Every Useful Tool.",
  description:
    "Fast, 100% FOSS, tracker-free Android utility dashboard by ||BTL||™ for instant UPI QR, Quick Chat, QR scanning, and Quick Search.",
  icons: {
    icon: "/assets/quickdash_logo.svg",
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
