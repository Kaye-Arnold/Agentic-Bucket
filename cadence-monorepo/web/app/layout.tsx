import type { Metadata, Viewport } from 'next';
import { Bebas_Neue, DM_Sans } from 'next/font/google';
import './globals.css';

const display = Bebas_Neue({ weight: '400', subsets: ['latin'], variable: '--font-display', display: 'swap' });
const body = DM_Sans({ subsets: ['latin'], variable: '--font-body', display: 'swap' });

export const metadata: Metadata = {
  title: 'Cadence — Voice-First Daily Accountability',
  description: 'A private, offline-first daily accountability companion. Plan your day, act on local reminders, and reflect without punitive streaks.',
  applicationName: 'Cadence',
  openGraph: {
    title: 'Cadence — Make today count',
    description: 'A calm, voice-first daily loop. Your tasks stay on your phone.',
    type: 'website',
  },
};

export const viewport: Viewport = { width: 'device-width', initialScale: 1, themeColor: '#f5f6fc' };

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body className={`${display.variable} ${body.variable}`}>{children}</body>
    </html>
  );
}
