'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import {
  ArrowRight,
  Bike,
  Car,
  ChevronRight,
  Clock,
  CreditCard,
  Gift,
  Home,
  Leaf,
  Package,
  QrCode,
  Receipt,
  Repeat,
  Search,
  Shield,
  SignalLow,
  Train,
  Users,
  Utensils,
  Wallet,
  WifiOff,
  Zap,
  Briefcase,
  LayoutGrid,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';
import { BottomNavbar } from '@/components/BottomNavbar';

interface WalletSummary {
  pointBalance: number;
  totalCo2Kg: number;
  level: number;
  levelTitle: string;
  nextLevelTarget: number;
}

export default function HomeHubPage() {
  const router = useRouter();
  const [searchQuery, setSearchQuery] = useState('');
  const [simulatedLatencyMs, setSimulatedLatencyMs] = useState<number>(42);
  const [wallet, setWallet] = useState<WalletSummary>({
    pointBalance: 1450,
    totalCo2Kg: 18.4,
    level: 3,
    levelTitle: 'Pejuang Hijau',
    nextLevelTarget: 2000,
  });

  useEffect(() => {
    fetch('/api/v2/eco/wallet')
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data) {
          setWallet({
            pointBalance: data.pointBalance,
            totalCo2Kg: data.totalCo2Kg,
            level: data.level,
            levelTitle: data.levelTitle,
            nextLevelTarget: data.nextLevelTarget,
          });
        }
      })
      .catch(() => {});
  }, []);

  const isLowSignal = simulatedLatencyMs > 1500;
  const levelProgressPct = Math.min(
    100,
    Math.round((wallet.pointBalance / wallet.nextLevelTarget) * 100)
  );

  const handleQuickSearch = (dest?: string) => {
    const target = dest || searchQuery.trim() || 'SCBD Tower 2, Sudirman (Kantor)';
    router.push(`/booking?dest=${encodeURIComponent(target)}`);
  };

  return (
    <MobileShell activeScreenId="SCR-01">
      {/* Top App Bar */}
      <header className="sticky top-0 z-30 bg-[#F9F9FF]/90 backdrop-blur-xl border-b border-zinc-200/70 px-4 h-16 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-2xl bg-[#00AA13] text-white font-black text-base flex items-center justify-center shadow-sm">
            G
          </div>
          <div>
            <div className="text-[10px] font-bold text-[#00880C] uppercase tracking-wider leading-none">
              Gojek R2.1–2.2
            </div>
            <h1 className="text-base font-extrabold text-[#141B2B] tracking-tight leading-tight">
              Beranda
            </h1>
          </div>
        </div>

        <div className="flex items-center gap-2">
          {/* Interactive Network Latency Simulator (FR-17 trigger > 1500ms) */}
          <button
            type="button"
            onClick={() => setSimulatedLatencyMs((prev) => (prev > 1500 ? 42 : 1850))}
            title="Simulasikan latensi > 1.500ms (2G/EDGE)"
            className={`px-2.5 py-1.5 rounded-full text-[10px] font-extrabold flex items-center gap-1 transition-all cursor-pointer ${
              isLowSignal
                ? 'bg-[#FEF3C7] text-[#92400E] border border-[#F59E0B]'
                : 'bg-white text-zinc-600 border border-zinc-200 hover:bg-zinc-50'
            }`}
          >
            <SignalLow className="w-3.5 h-3.5" />
            <span className="tabular-nums">{isLowSignal ? '2G 1850ms' : '4G 42ms'}</span>
          </button>

          <Link
            href="/offline-mode"
            aria-label="Buka Mode Sinyal Lemah"
            className="w-9 h-9 rounded-full bg-white border border-zinc-200 flex items-center justify-center text-zinc-700 hover:bg-zinc-50"
          >
            <WifiOff className="w-4 h-4" />
          </Link>

          <Link
            href="/profile"
            aria-label="Profil Siska Safitri"
            className="w-9 h-9 rounded-full bg-emerald-700 text-white text-xs font-extrabold flex items-center justify-center border-2 border-[#00AA13]"
          >
            SS
          </Link>
        </div>
      </header>

      {/* Auto-Triggered Low-Signal Advisory Banner (FR-17 > 1500ms) */}
      {isLowSignal && (
        <div className="bg-[#FEF3C7] border-b border-[#F59E0B] px-4 py-2.5 flex items-center justify-between gap-2">
          <div className="text-[11px] font-bold text-[#92400E] leading-tight">
            ⚠️ Latensi {simulatedLatencyMs} ms terdeteksi (2G/EDGE). Pindah ke Mode Ringan &lt;50 KB?
          </div>
          <Link
            href="/offline-mode"
            className="shrink-0 bg-[#92400E] text-white text-[10px] font-extrabold px-2.5 py-1 rounded-full"
          >
            Aktifkan
          </Link>
        </div>
      )}

      {/* Main Content */}
      <div className="flex-1 px-4 py-3.5 space-y-4 pb-6">
        {/* 1. Search & Quick Destination Hub */}
        <section className="bg-white p-3 rounded-2xl shadow-[0_4px_20px_rgba(17,24,39,0.06)] border border-zinc-100 space-y-2.5">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              handleQuickSearch();
            }}
            className="flex items-center gap-2 bg-[#F7F9FA] px-3.5 py-2.5 rounded-full border border-zinc-200/80"
          >
            <Search className="w-4 h-4 text-[#00AA13] shrink-0" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Mau ke mana hari ini, Siska?"
              className="w-full bg-transparent text-xs font-medium text-[#141B2B] placeholder:text-zinc-400 focus:outline-none"
            />
            <button
              type="submit"
              aria-label="Cari tujuan"
              className="w-7 h-7 rounded-full bg-[#00AA13] hover:bg-[#00880C] text-white flex items-center justify-center shrink-0 cursor-pointer"
            >
              <ArrowRight className="w-4 h-4" />
            </button>
          </form>

          <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
            <button
              type="button"
              onClick={() => handleQuickSearch('SCBD Tower 2, Sudirman (Kantor)')}
              className="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#F1F3FF] hover:bg-[#E1E8FD] text-[#141B2B] text-[11px] font-semibold shrink-0 cursor-pointer"
            >
              <Briefcase className="w-3.5 h-3.5 text-[#0081A0]" />
              Kantor (SCBD)
            </button>
            <button
              type="button"
              onClick={() => handleQuickSearch('Jl. Fatmawati Raya No. 42 (Rumah)')}
              className="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#F1F3FF] hover:bg-[#E1E8FD] text-[#141B2B] text-[11px] font-semibold shrink-0 cursor-pointer"
            >
              <Home className="w-3.5 h-3.5 text-[#00AA13]" />
              Rumah
            </button>
            <button
              type="button"
              onClick={() => handleQuickSearch('Stasiun MRT Fatmawati')}
              className="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#F1F3FF] hover:bg-[#E1E8FD] text-[#141B2B] text-[11px] font-semibold shrink-0 cursor-pointer"
            >
              <Train className="w-3.5 h-3.5 text-[#00A88F]" />
              MRT Fatmawati
            </button>
          </div>
        </section>

        {/* 2. Dual Balance Pod: GoPay & Live Eco-Points */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/70 shadow-xs space-y-3">
          <div className="grid grid-cols-2 gap-3">
            {/* GoPay */}
            <div className="flex flex-col justify-between">
              <div>
                <div className="flex items-center gap-1.5">
                  <Wallet className="w-4 h-4 text-[#0081A0]" />
                  <span className="text-[11px] font-extrabold text-zinc-500 uppercase tracking-wider">
                    GoPay
                  </span>
                </div>
                <p className="text-lg font-extrabold text-[#141B2B] tabular-nums mt-0.5">
                  Rp 184.500
                </p>
              </div>
              <p className="text-[10px] font-semibold text-[#00880C] mt-1">
                ↗ Hemat Rp 42rb mgg ini
              </p>
            </div>

            {/* Eco-Points Live Pod */}
            <Link
              href="/gogreen"
              className="bg-[#E8F7EA]/80 hover:bg-[#E8F7EA] border border-emerald-200/80 p-2.5 rounded-xl flex flex-col justify-between transition-colors"
            >
              <div className="flex items-center justify-between gap-1">
                <div className="flex items-center gap-1">
                  <Leaf className="w-3.5 h-3.5 text-[#00AA13]" />
                  <span className="text-xs font-extrabold text-[#006E08] tabular-nums">
                    {wallet.pointBalance.toLocaleString('id-ID')} Poin
                  </span>
                </div>
                <span className="text-[9px] font-extrabold bg-[#00AA13] text-white px-1.5 py-0.5 rounded-full">
                  Lv.{wallet.level}
                </span>
              </div>
              <p className="text-[10px] text-zinc-600 mt-1">
                <strong className="text-[#006E08]">{wallet.levelTitle}</strong> • {wallet.totalCo2Kg} kg CO₂
              </p>
              <div className="w-full bg-white/80 h-1.5 rounded-full overflow-hidden mt-1.5">
                <div
                  className="bg-[#00AA13] h-full rounded-full transition-all"
                  style={{ width: `${levelProgressPct}%` }}
                />
              </div>
            </Link>
          </div>

          <div className="grid grid-cols-4 gap-2 pt-1">
            {[
              { label: 'Top Up', icon: CreditCard, href: '/booking', bg: 'bg-sky-50 text-[#0081A0]' },
              { label: 'Bayar', icon: QrCode, href: '/offline-mode', bg: 'bg-[#E8F7EA] text-[#00AA13]' },
              { label: 'Riwayat', icon: Receipt, href: '/trip/summary', bg: 'bg-[#E6F6F4] text-[#00A88F]' },
              { label: 'Tukar', icon: Gift, href: '/gogreen', bg: 'bg-amber-50 text-[#D97706]' },
            ].map((act) => {
              const Icon = act.icon;
              return (
                <Link
                  key={act.label}
                  href={act.href}
                  className="flex flex-col items-center justify-center py-2 rounded-xl bg-[#F7F9FA] hover:bg-zinc-100 transition-colors"
                >
                  <div className={`w-8 h-8 rounded-full flex items-center justify-center mb-1 ${act.bg}`}>
                    <Icon className="w-4 h-4" />
                  </div>
                  <span className="text-[11px] font-semibold text-zinc-700">{act.label}</span>
                </Link>
              );
            })}
          </div>
        </section>

        {/* 3. Release 2.1 Safety & Low-Signal Highlights */}
        <section className="space-y-2.5">
          {/* GoSafe Sentinel */}
          <Link
            href="/trip"
            className="bg-white p-3.5 rounded-2xl border border-zinc-200/70 shadow-xs flex items-center justify-between hover:border-emerald-300 transition-colors"
          >
            <div className="flex items-center gap-3 min-w-0">
              <div className="relative shrink-0">
                <div className="w-10 h-10 rounded-full bg-[#E8F7EA] text-[#00AA13] flex items-center justify-center">
                  <Shield className="w-5 h-5" />
                </div>
                <span className="absolute -top-0.5 -right-0.5 w-3 h-3 rounded-full bg-[#00AA13] animate-ping opacity-75" />
                <span className="absolute -top-0.5 -right-0.5 w-3 h-3 rounded-full bg-[#00AA13]" />
              </div>
              <div className="min-w-0">
                <div className="flex items-center gap-1.5">
                  <h3 className="text-xs font-extrabold text-[#141B2B]">GoSafe Aktif</h3>
                  <span className="bg-[#E8F7EA] text-[#006E08] text-[9px] font-black px-1.5 py-0.5 rounded font-mono">
                    AES-256
                  </span>
                </div>
                <p className="text-[11px] text-zinc-500 truncate">
                  Enkripsi audio kabin &amp; deteksi deviasi &gt;1 km siaga
                </p>
              </div>
            </div>
            <ChevronRight className="w-5 h-5 text-[#00AA13] shrink-0" />
          </Link>

          {/* Low Signal Mode Banner */}
          <div className="bg-[#F1F3FF] border border-indigo-100 p-3.5 rounded-2xl flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-9 h-9 rounded-full bg-[#E6F6F4] text-[#00A88F] flex items-center justify-center shrink-0">
                <SignalLow className="w-4 h-4" />
              </div>
              <div className="min-w-0">
                <p className="text-xs font-extrabold text-[#141B2B]">Sinyal Lemah di Sekitar?</p>
                <p className="text-[11px] text-zinc-500 truncate">
                  Pesan via SMS Fallback &amp; QR Offline
                </p>
              </div>
            </div>
            <Link
              href="/offline-mode"
              className="bg-[#00A88F] hover:bg-teal-700 text-white px-3 py-1.5 rounded-full text-[11px] font-extrabold whitespace-nowrap shrink-0 shadow-xs"
            >
              Mode Lite &lt;50KB
            </Link>
          </div>
        </section>

        {/* 4. Super-App 4x2 Service Grid */}
        <section>
          <div className="flex items-center justify-between mb-2">
            <h2 className="text-sm font-extrabold text-[#141B2B]">Layanan Super-App</h2>
            <span className="text-[11px] font-bold text-[#00880C] bg-[#E8F7EA] px-2 py-0.5 rounded-full">
              Release 2.1–2.2
            </span>
          </div>

          <div className="grid grid-cols-4 gap-y-4 gap-x-2 bg-white p-4 rounded-2xl border border-zinc-200/70 shadow-xs">
            {[
              { label: 'GoRide', href: '/booking?service=goride', icon: Bike, style: 'bg-[#E8F7EA] text-[#00AA13]' },
              { label: 'GoCar', href: '/booking?service=gocar', icon: Car, style: 'bg-[#E8F7EA] text-[#00AA13]' },
              {
                label: 'GoBareng',
                href: '/gobareng',
                icon: Users,
                style: 'bg-[#E6F6F4] text-[#00A88F]',
                badge: 'Hemat 40%',
                badgeColor: 'bg-[#EE2737]',
              },
              {
                label: 'GoCommute',
                href: '/commute',
                icon: Repeat,
                style: 'bg-sky-100 text-[#0081A0]',
                badge: 'Anti-Surge',
                badgeColor: 'bg-[#00AA13]',
              },
              { label: 'GoFood', href: '/booking?service=goride', icon: Utensils, style: 'bg-red-50 text-[#EE2737]' },
              { label: 'GoSend', href: '/booking?service=goride', icon: Package, style: 'bg-sky-50 text-[#0081A0]' },
              {
                label: 'GoGreen',
                href: '/gogreen',
                icon: Leaf,
                style: 'bg-[#E8F7EA] text-[#00880C]',
                badge: 'EV',
                badgeColor: 'bg-[#00A88F]',
              },
              { label: 'UAT/Ops', href: '/profile', icon: LayoutGrid, style: 'bg-zinc-100 text-zinc-600' },
            ].map((svc) => {
              const Icon = svc.icon;
              return (
                <Link
                  key={svc.label}
                  href={svc.href}
                  className="relative flex flex-col items-center text-center group"
                >
                  {svc.badge && (
                    <span
                      className={`absolute -top-2 ${svc.badgeColor} text-white text-[8px] font-black px-1.5 py-0.5 rounded-full shadow-xs z-10 whitespace-nowrap`}
                    >
                      {svc.badge}
                    </span>
                  )}
                  <div
                    className={`w-13 h-13 rounded-2xl flex items-center justify-center group-active:scale-90 transition-transform ${svc.style}`}
                  >
                    <Icon className="w-6 h-6" />
                  </div>
                  <span className="text-[11px] font-bold text-[#141B2B] mt-1.5">{svc.label}</span>
                </Link>
              );
            })}
          </div>
        </section>

        {/* 5. Rute Komuter Cepat */}
        <section className="space-y-2.5">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-sm font-extrabold text-[#141B2B]">Rute Komuter Cepat</h2>
              <p className="text-[11px] text-zinc-500">Prediksi cerdas jadwal harian Anda</p>
            </div>
            <Link href="/commute/configure" className="text-xs font-bold text-[#00AA13] hover:underline">
              Atur Jadwal
            </Link>
          </div>

          <div className="space-y-2">
            <Link
              href="/gobareng"
              className="bg-white p-3.5 rounded-2xl border border-zinc-200/70 shadow-xs flex items-center justify-between hover:border-teal-300 transition-colors"
            >
              <div className="flex items-start gap-3">
                <div className="w-10 h-10 rounded-xl bg-sky-50 text-[#0081A0] flex items-center justify-center shrink-0">
                  <Briefcase className="w-5 h-5" />
                </div>
                <div>
                  <div className="flex items-center gap-1.5">
                    <h4 className="text-xs font-extrabold text-[#141B2B]">Kantor - SCBD Tower 2</h4>
                    <span className="bg-[#E6F6F4] text-[#00A88F] text-[9px] font-extrabold px-1.5 py-0.5 rounded-full">
                      GoBareng
                    </span>
                  </div>
                  <div className="text-[11px] text-zinc-500 flex items-center gap-1.5 mt-0.5 tabular-nums">
                    <span className="inline-flex items-center gap-0.5 text-[#00AA13] font-semibold">
                      <Clock className="w-3 h-3" /> 18 mnt
                    </span>
                    <span>•</span>
                    <strong className="text-[#141B2B]">Rp 24.000</strong>
                    <span className="line-through text-zinc-400 text-[10px]">Rp 40.000</span>
                  </div>
                </div>
              </div>
              <div className="w-9 h-9 rounded-full bg-[#00AA13] text-white flex items-center justify-center shrink-0">
                <ArrowRight className="w-4 h-4" />
              </div>
            </Link>

            <Link
              href="/booking?service=goride_ev&ev=1&dest=Stasiun+MRT+Fatmawati"
              className="bg-white p-3.5 rounded-2xl border border-zinc-200/70 shadow-xs flex items-center justify-between hover:border-emerald-300 transition-colors"
            >
              <div className="flex items-start gap-3">
                <div className="w-10 h-10 rounded-xl bg-[#E8F7EA] text-[#00AA13] flex items-center justify-center shrink-0">
                  <Zap className="w-5 h-5" />
                </div>
                <div>
                  <div className="flex items-center gap-1.5">
                    <h4 className="text-xs font-extrabold text-[#141B2B]">Stasiun MRT Fatmawati</h4>
                    <span className="bg-[#E8F7EA] text-[#006E08] text-[9px] font-extrabold px-1.5 py-0.5 rounded-full">
                      Armada EV
                    </span>
                  </div>
                  <div className="text-[11px] text-zinc-500 flex items-center gap-1.5 mt-0.5 tabular-nums">
                    <span className="inline-flex items-center gap-0.5 text-[#00AA13] font-semibold">
                      <Clock className="w-3 h-3" /> 9 mnt
                    </span>
                    <span>•</span>
                    <strong className="text-[#141B2B]">Rp 14.000</strong>
                    <span className="text-[#00A88F] font-bold text-[10px]">🌱 +20 pts</span>
                  </div>
                </div>
              </div>
              <div className="w-9 h-9 rounded-full bg-[#00A88F] text-white flex items-center justify-center shrink-0">
                <ArrowRight className="w-4 h-4" />
              </div>
            </Link>
          </div>
        </section>

        {/* 6. GoGreen Highlight Banner */}
        <section className="rounded-2xl bg-gradient-to-br from-[#141B2B] via-slate-800 to-emerald-950 text-white p-4 shadow-md relative overflow-hidden">
          <div className="absolute -right-8 -bottom-8 w-36 h-36 rounded-full bg-[#00AA13]/25 pointer-events-none" />
          <div className="relative z-10 space-y-1.5">
            <span className="inline-flex items-center gap-1 text-[9px] font-extrabold bg-[#00AA13] text-white px-2 py-0.5 rounded-full uppercase tracking-wider">
              <Zap className="w-3 h-3" /> GoGreen Net-Zero R2.2
            </span>
            <h3 className="text-sm font-extrabold leading-snug">
              Perjalanan Cerdas, Nol Emisi
            </h3>
            <p className="text-[11px] text-slate-300 leading-relaxed">
              Anda sudah menghemat <strong className="text-emerald-300">{wallet.totalCo2Kg} kg CO₂</strong>. Tukarkan Eco-Points dengan voucher EV atau donasi mangrove.
            </p>
            <Link
              href="/gogreen"
              className="mt-2 inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-white text-[#141B2B] text-[11px] font-extrabold shadow-sm hover:bg-emerald-50"
            >
              Lihat Progres Saya
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
        </section>
      </div>

      <BottomNavbar activeTab="home" />
    </MobileShell>
  );
}
