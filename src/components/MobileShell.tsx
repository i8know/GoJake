'use client';

import React from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import {
  Car,
  Compass,
  Home,
  Leaf,
  MapPin,
  Receipt,
  Repeat,
  ShieldAlert,
  ShieldCheck,
  SlidersHorizontal,
  UserCheck,
  Users,
  WifiOff,
} from 'lucide-react';

interface MobileShellProps {
  children: React.ReactNode;
  activeScreenId: string;
  liteMode?: boolean;
}

const SCREEN_INDEX = [
  { id: 'SCR-01', label: 'Beranda Hub', href: '/', tag: 'Core', icon: Home },
  { id: 'SCR-02', label: 'Pemesanan & Filter EV', href: '/booking', tag: 'FR-14/16', icon: Car },
  { id: 'SCR-03', label: 'Perjalanan + GoSafe SOS', href: '/trip', tag: 'FR-13', icon: ShieldAlert },
  { id: 'SCR-04', label: 'Modal Deviasi Rute', href: '/trip?deviation=1', tag: 'FR-13', icon: Compass },
  {
    id: 'SCR-05',
    label: 'Live Guardian Escort',
    href: '/guardian/guardian-siska-live-2026',
    tag: 'FR-13',
    icon: ShieldCheck,
  },
  { id: 'SCR-06', label: 'Pencocokan GoBareng', href: '/gobareng', tag: 'FR-14', icon: Users },
  { id: 'SCR-07', label: 'Lacak Multi-Penumpang', href: '/gobareng/tracking', tag: 'FR-14', icon: MapPin },
  { id: 'SCR-08', label: 'Dasbor GoCommute', href: '/commute', tag: 'FR-15', icon: Repeat },
  { id: 'SCR-09', label: 'Multi-Stop & Favorit', href: '/commute/configure', tag: 'FR-15', icon: SlidersHorizontal },
  { id: 'SCR-10', label: 'Struk & Carbon Tracker', href: '/trip/summary', tag: 'FR-16', icon: Receipt },
  { id: 'SCR-11', label: 'Dasbor GoGreen & Poin', href: '/gogreen', tag: 'FR-16', icon: Leaf },
  { id: 'SCR-12', label: 'Mode Sinyal Lemah', href: '/offline-mode', tag: 'FR-17', icon: WifiOff },
  { id: 'OPS', label: 'Kontak Darurat & DB', href: '/profile', tag: 'UAT/DB', icon: UserCheck },
];

export function MobileShell({ children, activeScreenId, liteMode = false }: MobileShellProps) {
  const pathname = usePathname();

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-950 via-slate-900 to-emerald-950/60 flex justify-center lg:gap-8 lg:py-6 lg:px-6">
      {/* Desktop Quick Screen Navigator (hidden on mobile screens) */}
      <aside className="hidden lg:flex lg:flex-col w-72 shrink-0 bg-slate-900/80 backdrop-blur-xl border border-white/10 rounded-3xl p-4 text-slate-100 h-fit sticky top-6 shadow-2xl">
        <div className="flex items-center justify-between pb-3 border-b border-white/10">
          <div>
            <div className="flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 rounded-full bg-[#00AA13]" />
              <span className="text-[11px] font-extrabold uppercase tracking-wider text-emerald-400">
                Gojek Clone R2.1–2.2
              </span>
            </div>
            <h2 className="text-sm font-extrabold text-white mt-0.5">
              Navigator 12 Layar UAT
            </h2>
          </div>
          <span className="text-[10px] font-mono bg-white/10 text-emerald-300 px-2 py-0.5 rounded-full">
            {activeScreenId}
          </span>
        </div>

        <div className="mt-3 space-y-1 max-h-[74vh] overflow-y-auto no-scrollbar pr-0.5">
          {SCREEN_INDEX.map((item) => {
            const Icon = item.icon;
            const isCurrent =
              activeScreenId === item.id ||
              (item.href !== '/' && pathname.startsWith(item.href.split('?')[0]) && activeScreenId === item.id);
            return (
              <Link
                key={item.id}
                href={item.href}
                className={`flex items-center justify-between px-2.5 py-2 rounded-xl text-xs transition-all ${
                  isCurrent
                    ? 'bg-[#00AA13] text-white font-bold shadow-md shadow-emerald-950/50'
                    : 'text-slate-300 hover:bg-white/10 hover:text-white font-medium'
                }`}
              >
                <div className="flex items-center gap-2 min-w-0">
                  <Icon className="w-3.5 h-3.5 shrink-0" />
                  <span className="truncate">
                    <span className="font-mono text-[10px] opacity-80 mr-1.5">{item.id}</span>
                    {item.label}
                  </span>
                </div>
                <span
                  className={`text-[9px] font-mono px-1.5 py-0.5 rounded shrink-0 ${
                    isCurrent ? 'bg-black/20 text-white' : 'bg-white/5 text-slate-400'
                  }`}
                >
                  {item.tag}
                </span>
              </Link>
            );
          })}
        </div>

        <div className="mt-3 pt-3 border-t border-white/10 text-[10px] text-slate-400 space-y-1">
          <div className="flex items-center justify-between">
            <span>SQLite 9 Entitas UML</span>
            <span className="text-emerald-400 font-bold">● Live</span>
          </div>
          <div className="flex items-center justify-between">
            <span>API Kontrak /v2/*</span>
            <span className="text-sky-400 font-mono">8 Endpoints</span>
          </div>
        </div>
      </aside>

      {/* Mobile Super-App Viewport (390-412px ergonomics) */}
      <main
        className={`w-full max-w-[412px] min-h-screen lg:min-h-[844px] ${
          liteMode ? 'bg-white' : 'bg-[#F9F9FF]'
        } lg:rounded-[34px] lg:border lg:border-white/15 shadow-2xl relative flex flex-col justify-between overflow-x-hidden`}
      >
        {children}
      </main>
    </div>
  );
}
