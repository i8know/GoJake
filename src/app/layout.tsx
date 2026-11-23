import type { Metadata, Viewport } from 'next';
import { Inter, Plus_Jakarta_Sans } from 'next/font/google';
import './globals.css';

const plusJakartaSans = Plus_Jakarta_Sans({
  subsets: ['latin'],
  weight: ['500', '600', '700', '800'],
  variable: '--font-jakarta',
  display: 'swap',
});

const inter = Inter({
  subsets: ['latin'],
  weight: ['400', '500', '600', '700'],
  variable: '--font-inter',
  display: 'swap',
});

export const metadata: Metadata = {
  title: 'Gojek Super-App Clone (Release 2.1–2.2) | Nusantara Urban Mobility',
  description:
    'Implementasi Full-Stack PRD Release 2.1–2.2: GoSafe SOS (FR-13), GoBareng Carpool (FR-14), GoCommute Multi-Stop (FR-15), GoGreen Carbon Tracker (FR-16), dan Mode Sinyal Lemah & SMS Fallback (FR-17).',
};

export const viewport: Viewport = {
  width: 'device-width',
  initialScale: 1,
  maximumScale: 1,
  themeColor: '#00AA13',
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="id" className={`${plusJakartaSans.variable} ${inter.variable}`}>
      <body className="font-sans antialiased bg-slate-950 text-[#141B2B]">
        {children}
      </body>
    </html>
  );
}
