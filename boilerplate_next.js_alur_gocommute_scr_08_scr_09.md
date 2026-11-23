# Boilerplate Next.js (App Router) — Alur GoCommute: SCR-08 & SCR-09
## Gojek Clone Release 2.2 | Integrasi Langganan Rute Komuter Anti-Surge & Pengaturan Multi-Stop (FR-15)

Boilerplate ini menyajikan implementasi **Next.js 14/15 (App Router, TypeScript, dan Tailwind CSS)** untuk alur **GoCommute (Paket Langganan Komuter Harian - FR-15)** yang mencakup 2 layar utama:
1. **SCR-08: Dasbor Langganan GoCommute** — Tampilan kartu paket aktif (Garansi Anti-Surge 100%, kuota 14/20 trip, hemat Rp 240.000/bln), jadwal komuter terjadwal (Senin–Jumat 07:30 WIB & 17:45 WIB), pilihan perpanjangan paket (Paket Mingguan, Bulanan SCBD, Flexi-Pass), dan status driver prioritas.
2. **SCR-09: Pengaturan Rute Multi-Stop & Driver Favorit** — Konfigurasi rute harian multi-stop (Titik 1: Rumah → Titik 2: Sekolah/Daycare → Titik 3: Kantor SCBD), manajemen saklar pengemudi favorit (Pak Bambang Prasetyo & Pak Hendra Gunawan) dengan preferensi auto-assign, serta tombol aktivasi jadwal berulang otomatis.

---

### 1. Struktur Folder Kode
```text
my-gojek-app/
├── app/
│   ├── layout.tsx                          # Root layout (Plus Jakarta Sans)
│   ├── commute/
│   │   ├── page.tsx                        # SCR-08: Dasbor Langganan GoCommute
│   │   └── configure/
│   │       └── page.tsx                    # SCR-09: Pengaturan Rute Multi-Stop & Driver
│   └── globals.css                         # Tailwind utilities & pulse animations
├── components/
│   └── commute/
│       ├── ActiveSubscriptionCard.tsx      # Kartu kuota trip & garansi tarif flat
│       ├── SchedulePlannerCard.tsx         # Jadwal komuter pagi & sore otomatis
│       ├── MultiStopConfigurator.tsx       # Form input multi-stop (Rumah - Sekolah - Kantor)
│       ├── FavoriteDriverList.tsx          # Toggle saklar driver prioritas
│       └── BottomNavbar.tsx                # Navigasi tab bar GoCommute aktif
└── tailwind.config.ts                      # Token warna Gojek Green, Sky Commute, & Amber
```

---

### 2. Layar 1: `app/commute/page.tsx` (SCR-08: Dasbor Langganan GoCommute)

```tsx
'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';

export default function GoCommuteDashboardPage() {
  const router = useRouter();
  const [autoRenew, setAutoRenew] = useState<boolean>(true);

  return (
    <div className="min-h-screen bg-slate-900 flex justify-center selection:bg-sky-500 selection:text-white">
      {/* Mobile Viewport Container (Maks. 390px) */}
      <main className="w-full max-w-[390px] min-h-screen bg-[#F9F9FF] shadow-2xl relative flex flex-col justify-between pb-20 overflow-x-hidden font-sans">
        
        {/* ========================================================
            1. TOP APP BAR (HEADER)
           ======================================================== */}
        <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 pt-3 pb-2.5 border-b border-zinc-200/70 shadow-xs flex items-center justify-between">
          <button
            onClick={() => router.push('/')}
            className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 active:scale-95 flex items-center justify-center text-zinc-700 transition-colors"
          >
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M15 19l-7-7 7-7" />
            </svg>
          </button>

          <div className="text-center">
            <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
              Gojek R2.2 • FR-15
            </span>
            <h1 className="text-xs font-black text-zinc-900 mt-0.5">
              Langganan GoCommute
            </h1>
          </div>

          <Link
            href="/commute/configure"
            className="w-8 h-8 rounded-full bg-sky-50 text-sky-700 flex items-center justify-center text-xs font-bold hover:bg-sky-100 active:scale-95 transition-colors"
            title="Pengaturan Rute"
          >
            ⚙️
          </Link>
        </header>

        {/* ========================================================
            2. KARTU PAKET AKTIF & GARANSI ANTI-SURGE
           ======================================================== */}
        <section className="p-4 space-y-3.5">
          {/* Main Hero Card: Paket Bulanan SCBD */}
          <div className="bg-gradient-to-br from-sky-600 via-sky-700 to-indigo-800 text-white rounded-3xl p-4 shadow-xl relative overflow-hidden">
            <div className="absolute -right-6 -bottom-6 w-36 h-36 rounded-full bg-white/10 pointer-events-none" />

            <div className="flex items-center justify-between mb-3">
              <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-white/20 backdrop-blur-md text-[10px] font-black uppercase tracking-wider text-sky-100 border border-white/20">
                <span className="w-2 h-2 rounded-full bg-amber-400 animate-pulse" />
                Anti-Surge 100% Aktif
              </span>
              <span className="text-[10px] font-bold text-sky-200">
                Berlaku s.d. 31 Des 2025
              </span>
            </div>

            <h2 className="text-lg font-black tracking-tight leading-snug">
              Paket Komuter Prioritas SCBD
            </h2>
            <p className="text-[11px] text-sky-100 font-medium mt-0.5">
              Tarif flat terkunci tanpa lonjakan harga jam sibuk
            </p>

            {/* Quota Progress Bar */}
            <div className="mt-4 bg-black/20 rounded-2xl p-3 border border-white/10 space-y-1.5">
              <div className="flex items-center justify-between text-xs">
                <span className="font-semibold text-sky-200">Sisa Kuota Perjalanan</span>
                <span className="font-black text-white text-sm">14 / 20 Trip</span>
              </div>
              <div className="w-full bg-white/20 rounded-full h-2.5 overflow-hidden">
                <div
                  className="bg-amber-400 h-full rounded-full transition-all duration-500"
                  style={{ width: '70%' }}
                />
              </div>
              <div className="flex items-center justify-between text-[10px] text-sky-200 pt-0.5">
                <span>Terpakai 6 trip</span>
                <span className="text-emerald-300 font-bold">Hemat Rp 240.000 bln ini</span>
              </div>
            </div>
          </div>

          {/* ========================================================
              3. JADWAL KOMUTER RUTIN (SENIN - JUMAT)
             ======================================================== */}
          <div className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs space-y-3">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <span className="text-base">⏰</span>
                <div>
                  <h3 className="text-xs font-black text-zinc-900">Jadwal Keberangkatan Harian</h3>
                  <p className="text-[10px] text-zinc-400">Senin s.d. Jumat (Otomatis dialokasikan)</p>
                </div>
              </div>
              <Link
                href="/commute/configure"
                className="text-[11px] font-bold text-sky-600 hover:underline"
              >
                Ubah
              </Link>
            </div>

            <div className="grid grid-cols-2 gap-2 text-left">
              {/* Trip Pagi */}
              <div className="bg-sky-50/70 border border-sky-200/80 rounded-xl p-2.5 space-y-1">
                <div className="flex items-center justify-between">
                  <span className="text-[9px] font-black uppercase tracking-wider text-sky-800">
                    Pagi • Menuju Kantor
                  </span>
                  <span className="text-[10px]">☀️</span>
                </div>
                <div className="text-sm font-black text-zinc-900">07:30 WIB</div>
                <div className="text-[10px] text-zinc-500 truncate">
                  Rumah ➜ SCBD Tower 2
                </div>
                <span className="inline-block bg-sky-200 text-sky-900 text-[8px] font-extrabold px-1.5 py-0.2 rounded">
                  Flat Rp 18.000
                </span>
              </div>

              {/* Trip Sore */}
              <div className="bg-indigo-50/70 border border-indigo-200/80 rounded-xl p-2.5 space-y-1">
                <div className="flex items-center justify-between">
                  <span className="text-[9px] font-black uppercase tracking-wider text-indigo-800">
                    Sore • Pulang Kerja
                  </span>
                  <span className="text-[10px]">🌙</span>
                </div>
                <div className="text-sm font-black text-zinc-900">17:45 WIB</div>
                <div className="text-[10px] text-zinc-500 truncate">
                  SCBD ➜ Rumah (+Stop)
                </div>
                <span className="inline-block bg-indigo-200 text-indigo-900 text-[8px] font-extrabold px-1.5 py-0.2 rounded">
                  Flat Rp 22.000
                </span>
              </div>
            </div>
          </div>

          {/* ========================================================
              4. DRIVER PRIORITAS TERPASANG (PREFERENSI CEPAT)
             ======================================================== */}
          <div className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs space-y-2.5">
            <div className="flex items-center justify-between">
              <h3 className="text-xs font-black text-zinc-900 flex items-center gap-1.5">
                <span>⭐</span> Driver Favorit Terjadwal (2 Pengemudi)
              </h3>
              <span className="text-[9px] font-extrabold bg-emerald-50 text-emerald-800 border border-emerald-200 px-2 py-0.5 rounded-full">
                Auto-Assign Aktif
              </span>
            </div>

            <div className="flex items-center justify-between bg-zinc-50 p-2.5 rounded-xl border border-zinc-200/60">
              <div className="flex items-center gap-2.5">
                <div className="w-8 h-8 rounded-full bg-zinc-800 text-white font-black text-xs flex items-center justify-center border border-sky-400">
                  BP
                </div>
                <div>
                  <div className="text-xs font-bold text-zinc-800">Pak Bambang Prasetyo</div>
                  <div className="text-[10px] text-zinc-400">★ 4.96 • Avanza Putih (B 1294 KRO)</div>
                </div>
              </div>
              <span className="text-[10px] font-bold text-sky-700 bg-sky-100 px-2 py-0.5 rounded">
                Alokasi Pagi
              </span>
            </div>

            <Link
              href="/commute/configure"
              className="w-full py-2 bg-zinc-100 hover:bg-zinc-200 active:scale-98 rounded-xl text-zinc-700 font-extrabold text-[11px] flex items-center justify-center gap-1.5 transition-all"
            >
              <span>⚙️</span> Atur Rute Multi-Stop & Preferensi Pengemudi (SCR-09)
            </Link>
          </div>

          {/* Auto-Renew Switch */}
          <div className="bg-white rounded-xl p-3 border border-zinc-200/80 flex items-center justify-between">
            <div>
              <div className="text-xs font-bold text-zinc-800">Perpanjangan Otomatis Bulanan</div>
              <div className="text-[10px] text-zinc-400">Potong saldo GoPay setiap tanggal 1</div>
            </div>
            <label className="relative inline-flex items-center cursor-pointer">
              <input
                type="checkbox"
                checked={autoRenew}
                onChange={(e) => setAutoRenew(e.target.checked)}
                className="sr-only peer"
              />
              <div className="w-9 h-5 bg-zinc-200 peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-zinc-300 after:border after:rounded-full after:h-4 after:w-4 after:transition-all peer-checked:bg-sky-600" />
            </label>
          </div>
        </section>

        {/* Bottom Persistent Nav */}
        <nav className="fixed bottom-0 inset-x-0 max-w-[390px] mx-auto bg-white/95 backdrop-blur-md border-t border-zinc-200/70 flex items-center justify-around py-2.5 px-2 z-40 shadow-lg">
          <Link href="/" className="flex flex-col items-center gap-1 text-zinc-400 hover:text-zinc-600">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
            </svg>
            <span className="text-[10px]">Beranda</span>
          </Link>
          <div className="flex flex-col items-center gap-1 text-sky-600 font-extrabold">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
            </svg>
            <span className="text-[10px]">GoCommute</span>
          </div>
          <Link href="/gogreen" className="flex flex-col items-center gap-1 text-zinc-400 hover:text-zinc-600">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 3v4M3 5h4M6 17v4m-2-2h4m5-16l2.286 6.857L21 12l-5.714 2.143L13 21l-2.286-6.857L5 12l5.714-2.143L13 3z" />
            </svg>
            <span className="text-[10px]">GoGreen</span>
          </Link>
        </nav>

      </main>
    </div>
  );
}
```

---

### 3. Layar 2: `app/commute/configure/page.tsx` (SCR-09: Pengaturan Rute Multi-Stop & Driver Favorit)

```tsx
'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';

export default function CommuteConfigPage() {
  const router = useRouter();

  // State Form Multi-Stop
  const [stop1, setStop1] = useState<string>('Jl. Fatmawati Raya No. 42 (Rumah)');
  const [stop2, setStop2] = useState<string>('Daycare Bintang Kecil, Cilandak');
  const [stop3, setStop3] = useState<string>('SCBD Tower 2, Sudirman (Kantor)');
  const [includeStop2, setIncludeStop2] = useState<boolean>(true);

  // State Driver Favorit
  const [driverBambang, setDriverBambang] = useState<boolean>(true);
  const [driverHendra, setDriverHendra] = useState<boolean>(true);
  const [savedNotification, setSavedNotification] = useState<boolean>(false);

  const handleSaveSettings = () => {
    setSavedNotification(true);
    setTimeout(() => {
      router.push('/commute');
    }, 900);
  };

  return (
    <div className="min-h-screen bg-slate-900 flex justify-center selection:bg-sky-500 selection:text-white">
      {/* Mobile Viewport Container (Maks. 390px) */}
      <main className="w-full max-w-[390px] min-h-screen bg-[#F9F9FF] shadow-2xl relative flex flex-col justify-between overflow-x-hidden font-sans">
        
        {/* ========================================================
            1. TOP APP BAR (HEADER)
           ======================================================== */}
        <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 pt-3 pb-2.5 border-b border-zinc-200/70 shadow-xs flex items-center justify-between">
          <button
            onClick={() => router.push('/commute')}
            className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 active:scale-95 flex items-center justify-center text-zinc-700 transition-colors"
          >
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M15 19l-7-7 7-7" />
            </svg>
          </button>

          <div className="text-center">
            <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
              Gojek R2.2 • SCR-09
            </span>
            <h1 className="text-xs font-black text-zinc-900 mt-0.5">
              Rute Multi-Stop & Driver
            </h1>
          </div>

          <div className="w-8 h-8 flex items-center justify-center text-sky-600 font-bold text-sm">
            🛣️
          </div>
        </header>

        {/* ========================================================
            2. PENGATURAN RUTE MULTI-STOP BERTAHAP
           ======================================================== */}
        <section className="p-4 space-y-4 flex-1">
          
          {/* Banner Petunjuk Multi-Stop */}
          <div className="bg-sky-50 border border-sky-200 rounded-2xl p-3 flex items-start gap-2.5">
            <span className="text-sky-600 text-sm mt-0.5">💡</span>
            <p className="text-[11px] text-sky-900 leading-relaxed font-medium">
              Atur urutan penjemputan dan pemberhentian harian Anda. Driver akan dialokasikan mengikuti koridor rute tetap ini.
            </p>
          </div>

          {/* Form Input Urutan Titik Pemberhentian */}
          <div className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-3">
            <div className="flex items-center justify-between mb-1">
              <h3 className="text-xs font-black text-zinc-900 uppercase tracking-wider">
                Urutan Titik Rute Komuter
              </h3>
              <span className="text-[9px] font-extrabold text-sky-700 bg-sky-100 px-2 py-0.5 rounded-full">
                3 Titik Terhubung
              </span>
            </div>

            {/* Titik 1: Jemput (Rumah) */}
            <div className="flex items-start gap-3">
              <div className="flex flex-col items-center mt-1">
                <span className="w-4 h-4 rounded-full bg-[#00AA13] border-2 border-white shadow flex items-center justify-center text-[9px] text-white font-bold">
                  A
                </span>
                <span className="w-0.5 h-10 bg-zinc-200" />
              </div>
              <div className="flex-1">
                <label className="text-[10px] font-bold text-zinc-400 block">
                  Titik Awal (Penjemputan Pagi 07:30)
                </label>
                <input
                  type="text"
                  value={stop1}
                  onChange={(e) => setStop1(e.target.value)}
                  className="w-full bg-[#F9F9FF] border border-zinc-200 rounded-xl px-3 py-2 text-xs font-semibold text-zinc-800 focus:outline-none focus:border-sky-500 mt-1"
                />
              </div>
            </div>

            {/* Titik 2: Drop Antara (Daycare / Sekolah) */}
            <div className="flex items-start gap-3">
              <div className="flex flex-col items-center mt-1">
                <span className="w-4 h-4 rounded-full bg-amber-500 border-2 border-white shadow flex items-center justify-center text-[9px] text-white font-bold">
                  B
                </span>
                <span className="w-0.5 h-10 bg-zinc-200" />
              </div>
              <div className="flex-1">
                <div className="flex items-center justify-between">
                  <label className="text-[10px] font-bold text-zinc-400">
                    Pemberhentian Antara (Drop Singgah)
                  </label>
                  <label className="flex items-center gap-1 cursor-pointer">
                    <input
                      type="checkbox"
                      checked={includeStop2}
                      onChange={(e) => setIncludeStop2(e.target.checked)}
                      className="w-3.5 h-3.5 text-sky-600 rounded"
                    />
                    <span className="text-[10px] text-zinc-500 font-semibold">Aktif</span>
                  </label>
                </div>
                <input
                  type="text"
                  disabled={!includeStop2}
                  value={stop2}
                  onChange={(e) => setStop2(e.target.value)}
                  className={`w-full border rounded-xl px-3 py-2 text-xs font-semibold mt-1 transition-colors ${
                    includeStop2
                      ? 'bg-[#F9F9FF] border-zinc-200 text-zinc-800 focus:outline-none focus:border-sky-500'
                      : 'bg-zinc-100 border-zinc-200 text-zinc-400 cursor-not-allowed'
                  }`}
                />
              </div>
            </div>

            {/* Titik 3: Tujuan Akhir (Kantor SCBD) */}
            <div className="flex items-start gap-3">
              <div className="flex flex-col items-center mt-1">
                <span className="w-4 h-4 rounded-full bg-zinc-900 border-2 border-white shadow flex items-center justify-center text-[9px] text-white font-bold">
                  C
                </span>
              </div>
              <div className="flex-1">
                <label className="text-[10px] font-bold text-zinc-400 block">
                  Tujuan Terakhir (Kantor)
                </label>
                <input
                  type="text"
                  value={stop3}
                  onChange={(e) => setStop3(e.target.value)}
                  className="w-full bg-[#F9F9FF] border border-zinc-200 rounded-xl px-3 py-2 text-xs font-semibold text-zinc-800 focus:outline-none focus:border-sky-500 mt-1"
                />
              </div>
            </div>
          </div>

          {/* ========================================================
              3. PREFERENSI DRIVER FAVORIT (AUTO-ASSIGN)
             ======================================================== */}
          <div className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-3">
            <div>
              <h3 className="text-xs font-black text-zinc-900 uppercase tracking-wider">
                Pengemudi Favorit Pilihan Anda
              </h3>
              <p className="text-[10px] text-zinc-400 mt-0.5">
                Sistem akan memprioritaskan penugasan otomatis ke driver favorit jika sedang bertugas di koridor Anda.
              </p>
            </div>

            {/* Driver 1: Bambang Prasetyo */}
            <div className="flex items-center justify-between p-2.5 rounded-xl border border-zinc-100 bg-[#F9F9FF]">
              <div className="flex items-center gap-2.5">
                <div className="w-9 h-9 rounded-full bg-zinc-800 text-white font-black text-xs flex items-center justify-center border-2 border-[#00AA13]">
                  BP
                </div>
                <div>
                  <div className="text-xs font-bold text-zinc-900">Bambang Prasetyo</div>
                  <div className="text-[10px] text-zinc-500">★ 4.96 • Toyota Avanza (B 1294 KRO)</div>
                </div>
              </div>
              <input
                type="checkbox"
                checked={driverBambang}
                onChange={(e) => setDriverBambang(e.target.checked)}
                className="w-4 h-4 text-sky-600 rounded focus:ring-sky-500"
              />
            </div>

            {/* Driver 2: Hendra Gunawan */}
            <div className="flex items-center justify-between p-2.5 rounded-xl border border-zinc-100 bg-[#F9F9FF]">
              <div className="flex items-center gap-2.5">
                <div className="w-9 h-9 rounded-full bg-zinc-700 text-white font-black text-xs flex items-center justify-center border-2 border-sky-500">
                  HG
                </div>
                <div>
                  <div className="text-xs font-bold text-zinc-900">Hendra Gunawan</div>
                  <div className="text-[10px] text-zinc-500">★ 4.92 • Honda Mobilio (B 2041 TZA)</div>
                </div>
              </div>
              <input
                type="checkbox"
                checked={driverHendra}
                onChange={(e) => setDriverHendra(e.target.checked)}
                className="w-4 h-4 text-sky-600 rounded focus:ring-sky-500"
              />
            </div>
          </div>
        </section>

        {/* ========================================================
            4. TOMBOL SIMPAN KONFIGURASI RUTIN
           ======================================================== */}
        <section className="bg-white p-4 border-t border-zinc-200/80 shadow-2xl z-20 space-y-2">
          {savedNotification && (
            <div className="bg-emerald-50 text-emerald-800 border border-emerald-200 rounded-xl p-2 text-center text-xs font-bold animate-in fade-in">
              ✓ Konfigurasi Rute & Driver Berhasil Disimpan!
            </div>
          )}

          <button
            onClick={handleSaveSettings}
            className="w-full py-3.5 px-4 bg-sky-600 hover:bg-sky-700 active:scale-98 text-white font-extrabold text-xs rounded-full shadow-lg transition-transform flex items-center justify-center gap-2"
          >
            <span>💾</span>
            Simpan Konfigurasi Jadwal Komuter
          </button>
        </section>

      </main>
    </div>
  );
}
```

---

### 4. Poin Kunci & Keselarasan Desain

1. **Sinkronisasi 1:1 dengan Kanvas**:
   - `SCR-08`: Menyajikan kartu hero kuota trip (14/20), garansi flat 100% Anti-Surge, kartu jadwal harian otomatis (Pagi 07:30 & Sore 17:45), serta switch perpanjangan otomatis.
   - `SCR-09`: Menyajikan formulir penyesuaian multi-stop berurutan (Titik A: Rumah, Titik B: Daycare/Sekolah opsional, Titik C: SCBD), serta integrasi saklar checklist preferensi penugasan driver favorit (*Pak Bambang* & *Pak Hendra*).
2. **Kesesuaian Desain Sistem *Nusantara Urban Mobility***:
   - Menggunakan warna identitas GoCommute Sky Blue `#0284c7`, Gojek Green `#00AA13`, Amber `#f59e0b`, font *Plus Jakarta Sans*, dan sudut melengkung kartu 16px/24px (`rounded-2xl`, `rounded-3xl`).
3. **Simulasi State Dinamis**:
   - Terdapat toggle aktifasi drop antara pada titik B, switch driver prioritas, notifikasi sukses penyimpanan, dan transisi antar rute `/commute` dan `/commute/configure`.
