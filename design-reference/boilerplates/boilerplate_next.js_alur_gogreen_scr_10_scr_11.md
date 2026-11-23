# Boilerplate Next.js (App Router) — Alur GoGreen: SCR-10 & SCR-11
## Gojek Clone Release 2.2 | Integrasi Eco-Receipt Carbon Tracker & Dasbor Tukar Eco-Points (FR-16)

Boilerplate ini menyajikan implementasi **Next.js 14/15 (App Router, TypeScript, dan Tailwind CSS)** untuk alur **GoGreen (Sistem Poin Karbon & Eco-Receipt - FR-16)** yang mencakup 2 layar utama:
1. **SCR-10: Ringkasan Perjalanan & GoGreen Carbon Tracker (Eco-Receipt)** — Layar struk digital usai perjalanan yang menampilkan penghematan emisi karbon (-580g CO₂), kalkulasi ekuivalensi bibit mangrove (0.28 bibit), perolehan +35 Eco-Points, rincian pembayaran GoPay, serta tombol berbagi langsung (*Share to Instagram Stories*).
2. **SCR-11: Dasbor GoGreen & Tukar Eco-Points (Katalog Reward Net-Zero)** — Dasbor lengkap pencapaian karbon kumulatif pengguna (1.450 Poin / Level 3 Pejuang Hijau), bilah progres menuju Level 4, total emisi terhindar (28.4 kg CO₂), pohon tertanam digital (14 bibit), katalog penukaran reward (Voucher Diskon GoRide EV, Kopi Keliling Ramah Lingkungan, Bibit Pohon Mangrove LindungiHutan), serta tab riwayat kontribusi hijau.

---

### 1. Struktur Folder Kode
```text
my-gojek-app/
├── app/
│   ├── layout.tsx                          # Root layout (Plus Jakarta Sans)
│   ├── trip/
│   │   └── summary/
│   │       └── page.tsx                    # SCR-10: Ringkasan Perjalanan & Eco-Receipt
│   ├── gogreen/
│   │   └── page.tsx                        # SCR-11: Dasbor GoGreen & Tukar Eco-Points
│   └── globals.css                         # Tailwind utilities & pulse animations
├── components/
│   └── gogreen/
│       ├── EcoReceiptCard.tsx              # Kartu struk digital emisi & mangrove
│       ├── CarbonStatsBanner.tsx           # Widget akumulasi emisi & pohon terselamatkan
│       ├── RewardCatalogGrid.tsx           # Grid penukaran voucher & kontribusi hijau
│       ├── EcoLevelBadge.tsx               # Badge indikator level Pejuang Hijau
│       └── BottomNavbar.tsx                # Navigasi tab bar GoGreen aktif
└── tailwind.config.ts                      # Token warna Gojek Green, Forest Green, & Emerald
```

---

### 2. Layar 1: `app/trip/summary/page.tsx` (SCR-10: Ringkasan Perjalanan & Carbon Tracker)

```tsx
'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';

export default function TripSummaryEcoReceiptPage() {
  const router = useRouter();
  const [rating, setRating] = useState<number>(5);
  const [tipAmount, setTipAmount] = useState<number>(5000);
  const [copiedShareLink, setCopiedShareLink] = useState<boolean>(false);

  const handleShareStory = () => {
    setCopiedShareLink(true);
    setTimeout(() => setCopiedShareLink(false), 2500);
  };

  return (
    <div className="min-h-screen bg-slate-900 flex justify-center selection:bg-emerald-500 selection:text-white">
      {/* Mobile Viewport Container (Maks. 390px) */}
      <main className="w-full max-w-[390px] min-h-screen bg-[#F9F9FF] shadow-2xl relative flex flex-col justify-between pb-8 overflow-x-hidden font-sans">
        
        {/* ========================================================
            1. TOP APP BAR (HEADER)
           ======================================================== */}
        <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 pt-3 pb-2.5 border-b border-zinc-200/70 shadow-xs flex items-center justify-between">
          <button
            onClick={() => router.push('/')}
            className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 active:scale-95 flex items-center justify-center text-zinc-700 transition-colors"
          >
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>

          <div className="text-center">
            <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
              Gojek R2.2 • SCR-10
            </span>
            <h1 className="text-xs font-black text-zinc-900 mt-0.5">
              Ringkasan & Eco-Receipt
            </h1>
          </div>

          <Link
            href="/gogreen"
            className="w-8 h-8 rounded-full bg-emerald-50 text-[#00AA13] flex items-center justify-center text-sm font-bold hover:bg-emerald-100 active:scale-95 transition-colors"
            title="Buka Dasbor GoGreen"
          >
            🌱
          </Link>
        </header>

        {/* ========================================================
            2. STATUS PERJALANAN SELESAI & KARTU UTAMA ECO-RECEIPT
           ======================================================== */}
        <section className="p-4 space-y-3.5 flex-1">
          
          {/* Header Sukses Tiba */}
          <div className="text-center space-y-1">
            <div className="w-12 h-12 rounded-full bg-emerald-100 text-[#00AA13] mx-auto flex items-center justify-center text-xl font-bold shadow-sm">
              ✓
            </div>
            <h2 className="text-base font-black text-zinc-900 tracking-tight">
              Perjalanan Selesai Tepat Waktu!
            </h2>
            <p className="text-[11px] text-zinc-500 font-medium">
              Senin, 15 Des 2025 • 08:47 WIB • SCBD Tower 2
            </p>
          </div>

          {/* ========================================================
              3. HERO CARD: GOGREEN CARBON TRACKER & IMPACT
             ======================================================== */}
          <div className="bg-gradient-to-br from-emerald-600 via-emerald-700 to-teal-800 text-white rounded-3xl p-4.5 shadow-xl relative overflow-hidden space-y-3">
            <div className="absolute -right-6 -bottom-6 w-36 h-36 rounded-full bg-white/10 pointer-events-none" />

            {/* Badge Header GoGreen */}
            <div className="flex items-center justify-between">
              <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-white/20 backdrop-blur-md text-[10px] font-black uppercase tracking-wider text-emerald-100 border border-white/20">
                <span className="w-2 h-2 rounded-full bg-emerald-300 animate-pulse" />
                Dampak Lingkungan Terverifikasi
              </span>
              <span className="text-[10px] font-extrabold bg-emerald-500/50 text-white px-2 py-0.5 rounded-full">
                +35 Eco-Points
              </span>
            </div>

            {/* Metrik Emisi CO2 Terhindar */}
            <div>
              <div className="text-[10px] text-emerald-200 uppercase font-bold tracking-wider">
                Emisi Karbon Terhindar
              </div>
              <div className="text-3xl font-black tracking-tight text-white mt-0.5 flex items-baseline gap-1.5">
                <span>-580</span>
                <span className="text-sm font-bold text-emerald-200">gram CO₂</span>
              </div>
              <p className="text-[11px] text-emerald-100 font-medium mt-1">
                Berkat memilih layanan carpool <strong>GoBareng EV</strong> bersama rekan sejalan.
              </p>
            </div>

            {/* Ekuivalensi Bibit Mangrove */}
            <div className="bg-black/20 rounded-2xl p-3 border border-white/10 flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <span className="text-2xl">🌿</span>
                <div>
                  <div className="text-xs font-bold text-white">
                    Setara 0.28 Bibit Pohon Mangrove
                  </div>
                  <div className="text-[10px] text-emerald-200">
                    Mitra Konservasi: LindungiHutan Pesisir Muara Gembong
                  </div>
                </div>
              </div>
            </div>

            {/* Tombol Bagikan ke Instagram Stories */}
            <button
              onClick={handleShareStory}
              className="w-full py-2.5 bg-white hover:bg-emerald-50 active:scale-98 text-emerald-900 font-black text-xs rounded-full shadow-md flex items-center justify-center gap-2 transition-all"
            >
              <svg className="w-4 h-4 text-pink-600" fill="currentColor" viewBox="0 0 24 24">
                <path d="M12 2.163c3.204 0 3.584.012 4.85.07 3.252.148 4.771 1.691 4.919 4.919.058 1.265.069 1.645.069 4.849 0 3.205-.012 3.584-.069 4.849-.149 3.225-1.664 4.771-4.919 4.919-1.266.058-1.644.07-4.85.07-3.204 0-3.584-.012-4.849-.07-3.26-.149-4.771-1.699-4.919-4.92-.058-1.265-.07-1.644-.07-4.849 0-3.204.013-3.583.07-4.849.149-3.227 1.664-4.771 4.919-4.919 1.266-.057 1.645-.069 4.849-.069zm0-2.163c-3.259 0-3.667.014-4.947.072-4.358.2-6.78 2.618-6.98 6.98-.059 1.281-.073 1.689-.073 4.948 0 3.259.014 3.668.072 4.948.2 4.358 2.618 6.78 6.98 6.98 1.281.058 1.689.072 4.948.072 3.259 0 3.668-.014 4.948-.072 4.354-.2 6.782-2.618 6.979-6.98.059-1.28.073-1.689.073-4.948 0-3.259-.014-3.667-.072-4.947-.196-4.354-2.617-6.78-6.979-6.98-1.281-.059-1.69-.073-4.949-.073zm0 5.838c-3.403 0-6.162 2.759-6.162 6.162s2.759 6.163 6.162 6.163 6.162-2.759 6.162-6.163c0-3.403-2.759-6.162-6.162-6.162zm0 10.162c-2.209 0-4-1.79-4-4 0-2.209 1.791-4 4-4s4 1.791 4 4c0 2.21-1.791 4-4 4zm6.406-11.845c-.796 0-1.441.645-1.441 1.44s.645 1.44 1.441 1.44c.795 0 1.439-.645 1.439-1.44s-.644-1.44-1.439-1.44z"/>
              </svg>
              Bagikan ke Instagram Story
            </button>

            {copiedShareLink && (
              <div className="text-[10px] text-center font-bold text-emerald-200 bg-black/30 rounded-lg py-1 animate-in fade-in">
                ✓ Kartu Eco-Story berhasil disalin! Siap dibagikan ke media sosial.
              </div>
            )}
          </div>

          {/* ========================================================
              4. RINCIAN STRUK PEMBAYARAN DIGITAL (RECEIPT)
             ======================================================== */}
          <div className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-3">
            <div className="flex items-center justify-between border-b border-zinc-100 pb-2.5">
              <div>
                <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-wider block">
                  Metode Pembayaran
                </span>
                <div className="text-xs font-black text-zinc-900 flex items-center gap-1.5 mt-0.5">
                  <span className="w-2 h-2 rounded-full bg-sky-500" />
                  GoPay Saldo
                </div>
              </div>
              <span className="text-[10px] font-bold text-zinc-400 font-mono">
                #TRX-88219-JKT
              </span>
            </div>

            {/* Rincian Tarif */}
            <div className="space-y-1.5 text-xs">
              <div className="flex justify-between text-zinc-500">
                <span>Tarif Dasar Perjalanan (8.4 km)</span>
                <span className="text-zinc-800 font-semibold">Rp 36.000</span>
              </div>
              <div className="flex justify-between text-zinc-500">
                <span>Biaya Jasa Aplikasi & Perlindungan</span>
                <span className="text-zinc-800 font-semibold">Rp 4.000</span>
              </div>
              <div className="flex justify-between text-emerald-600 font-bold">
                <span>Diskon Carpool Bersama (GoBareng 40%)</span>
                <span>-Rp 16.000</span>
              </div>
              <div className="border-t border-zinc-200/80 pt-2 flex justify-between items-baseline">
                <span className="font-extrabold text-zinc-900 text-xs">Total Pembayaran</span>
                <span className="font-black text-base text-zinc-900">Rp 24.000</span>
              </div>
            </div>
          </div>

          {/* ========================================================
              5. RATING DRIVER & APRESIASI TIP
             ======================================================== */}
          <div className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-3">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-full bg-zinc-800 text-white font-black text-xs flex items-center justify-center border-2 border-emerald-500">
                BP
              </div>
              <div>
                <h4 className="text-xs font-bold text-zinc-900">Bambang Prasetyo</h4>
                <p className="text-[10px] text-zinc-500 font-medium">
                  Toyota Avanza Putih • B 1294 KRO
                </p>
              </div>
            </div>

            {/* Bintang Rating */}
            <div className="flex items-center justify-center gap-2 py-1">
              {[1, 2, 3, 4, 5].map((star) => (
                <button
                  key={star}
                  onClick={() => setRating(star)}
                  className={`text-2xl transition-transform active:scale-125 ${
                    star <= rating ? 'text-amber-400' : 'text-zinc-200'
                  }`}
                >
                  ★
                </button>
              ))}
            </div>

            {/* Pilihan Tip Cepat */}
            <div className="grid grid-cols-4 gap-1.5 pt-1">
              {[2000, 5000, 10000, 15000].map((nominal) => (
                <button
                  key={nominal}
                  onClick={() => setTipAmount(nominal)}
                  className={`py-1.5 text-[10px] font-bold rounded-xl border transition-all ${
                    tipAmount === nominal
                      ? 'bg-emerald-50 border-[#00AA13] text-[#00AA13]'
                      : 'bg-[#F9F9FF] border-zinc-200 text-zinc-600 hover:bg-zinc-100'
                  }`}
                >
                  +{nominal.toLocaleString('id-ID')}
                </button>
              ))}
            </div>
          </div>
        </section>

        {/* ========================================================
            6. TOMBOL AKSI BAWAH (MENUJU DASBOR GOGREEN)
           ======================================================== */}
        <section className="px-4 pt-1 space-y-2">
          <Link
            href="/gogreen"
            className="w-full py-3.5 px-4 bg-[#00AA13] hover:bg-emerald-700 active:scale-98 text-white font-extrabold text-xs rounded-full shadow-lg transition-transform flex items-center justify-center gap-2"
          >
            <span>🌱</span>
            Klaim +35 Poin & Buka Dasbor GoGreen
          </Link>
          <Link
            href="/"
            className="w-full py-2.5 text-center text-xs font-bold text-zinc-500 hover:text-zinc-800 block"
          >
            Kembali ke Beranda
          </Link>
        </section>

      </main>
    </div>
  );
}
```

---

### 3. Layar 2: `app/gogreen/page.tsx` (SCR-11: Dasbor GoGreen & Tukar Eco-Points)

```tsx
'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';

export default function GoGreenDashboardPage() {
  const router = useRouter();
  const [activeTab, setActiveTab] = useState<'rewards' | 'history'>('rewards');
  const [userPoints, setUserPoints] = useState<number>(1450);
  const [redeemSuccessMsg, setRedeemSuccessMsg] = useState<string | null>(null);

  // List Katalog Voucher & Reward Ramah Lingkungan
  const rewardsList = [
    {
      id: 'rwd-1',
      title: 'Diskon 50% GoRide EV (Motor Listrik)',
      pointsCost: 350,
      partner: 'Gojek EV Eco-Fleet',
      icon: '🛵',
      desc: 'Maks. potongan Rp 12.000 untuk 3 perjalanan EV bebas emisi knalpot.',
    },
    {
      id: 'rwd-2',
      title: 'Voucher Kopi Keliling Cold Brew Ramah Lingkungan',
      pointsCost: 500,
      partner: 'Kopi Keliling Nusantara',
      icon: '☕',
      desc: 'Tukarkan kopi cold brew gratis dengan membawa tumbler sendiri.',
    },
    {
      id: 'rwd-3',
      title: 'Adopsi 1 Bibit Pohon Mangrove Muara Gembong',
      pointsCost: 800,
      partner: 'Yayasan LindungiHutan',
      icon: '🌳',
      desc: 'Pohon ditanam atas nama profil Anda lengkap dengan sertifikat digital & tag GPS.',
    },
    {
      id: 'rwd-4',
      title: 'Diskon 30% Belanja Eco-Refill & Sayur Organik',
      pointsCost: 600,
      partner: 'ZeroWaste Mart ID',
      icon: '🥬',
      desc: 'Potongan harga paket sembako tanpa kemasan plastik sekali pakai.',
    },
  ];

  const handleRedeem = (item: typeof rewardsList[0]) => {
    if (userPoints >= item.pointsCost) {
      setUserPoints((prev) => prev - item.pointsCost);
      setRedeemSuccessMsg(`Sukses menukarkan: ${item.title}`);
      setTimeout(() => setRedeemSuccessMsg(null), 3000);
    } else {
      alert('Poin Anda tidak mencukupi untuk reward ini.');
    }
  };

  return (
    <div className="min-h-screen bg-slate-900 flex justify-center selection:bg-emerald-500 selection:text-white">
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
              Gojek R2.2 • SCR-11
            </span>
            <h1 className="text-xs font-black text-zinc-900 mt-0.5">
              Dasbor GoGreen Net-Zero
            </h1>
          </div>

          <button
            onClick={() => alert('Informasi Metodologi Kalkulasi Karbon IPCC & LindungiHutan')}
            className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 active:scale-95 flex items-center justify-center text-zinc-700 text-xs transition-colors"
            title="Info Sertifikasi"
          >
            ℹ️
          </button>
        </header>

        {/* ========================================================
            2. HERO STATS & LEVEL PEJUANG HIJAU
           ======================================================== */}
        <section className="p-4 space-y-4">
          
          {/* Main Card Saldo Eco-Points & Progress Level */}
          <div className="bg-gradient-to-br from-emerald-600 via-emerald-700 to-teal-900 text-white rounded-3xl p-4.5 shadow-xl relative overflow-hidden space-y-3.5">
            <div className="absolute -right-6 -bottom-6 w-36 h-36 rounded-full bg-white/10 pointer-events-none" />

            <div className="flex items-center justify-between">
              <div className="flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-white/20 backdrop-blur-md text-[10px] font-black uppercase tracking-wider text-emerald-100 border border-white/20">
                <span>🌱</span> Level 3: Pejuang Hijau
              </div>
              <span className="text-[10px] font-extrabold text-emerald-200">
                Peringkat #142 di Jakarta
              </span>
            </div>

            {/* Saldo Poin Karbon */}
            <div>
              <span className="text-[10px] text-emerald-200 uppercase font-bold tracking-wider">
                Total Saldo Eco-Points Anda
              </span>
              <div className="text-3xl font-black tracking-tight text-white mt-0.5 flex items-baseline gap-2">
                <span>{userPoints.toLocaleString('id-ID')}</span>
                <span className="text-sm font-bold text-emerald-200">Poin Aktif</span>
              </div>
            </div>

            {/* Level Progres Menuju Level 4: Pahlawan Lestari */}
            <div className="bg-black/20 rounded-2xl p-3 border border-white/10 space-y-1.5">
              <div className="flex items-center justify-between text-xs">
                <span className="font-semibold text-emerald-200">Menuju Level 4 (Pahlawan Lestari)</span>
                <span className="font-black text-white text-[11px]">{userPoints} / 2.000 Pts</span>
              </div>
              <div className="w-full bg-white/20 rounded-full h-2.5 overflow-hidden">
                <div
                  className="bg-emerald-300 h-full rounded-full transition-all duration-500"
                  style={{ width: `${Math.min(100, (userPoints / 2000) * 100)}%` }}
                />
              </div>
              <div className="flex items-center justify-between text-[10px] text-emerald-200 pt-0.5">
                <span>Kurang 550 poin lagi</span>
                <span className="text-emerald-300 font-bold">+10% Bonus Poin di Level 4</span>
              </div>
            </div>
          </div>

          {/* ========================================================
              3. STATISTIK AKUMULASI DAMPAK NYATA
             ======================================================== */}
          <div className="grid grid-cols-2 gap-2.5">
            {/* Emisi Terhindar */}
            <div className="bg-white rounded-2xl p-3 border border-zinc-200/80 shadow-xs space-y-1 text-left">
              <div className="flex items-center justify-between">
                <span className="text-[10px] font-bold text-zinc-400 uppercase">Emisi Terhindar</span>
                <span className="text-sm">📉</span>
              </div>
              <div className="text-lg font-black text-zinc-900">28.4 kg</div>
              <p className="text-[9px] text-emerald-600 font-bold">
                ↗ 4.2 kg bulan ini
              </p>
            </div>

            {/* Pohon Mangrove */}
            <div className="bg-white rounded-2xl p-3 border border-zinc-200/80 shadow-xs space-y-1 text-left">
              <div className="flex items-center justify-between">
                <span className="text-[10px] font-bold text-zinc-400 uppercase">Pohon Tertanam</span>
                <span className="text-sm">🌳</span>
              </div>
              <div className="text-lg font-black text-zinc-900">14 Bibit</div>
              <p className="text-[9px] text-teal-600 font-bold">
                Muara Gembong, Jabar
              </p>
            </div>
          </div>

          {/* ========================================================
              4. TAB KATALOG REWARD & RIWAYAT KONTRIBUSI
             ======================================================== */}
          <div className="space-y-3">
            {/* Tab Switcher */}
            <div className="flex bg-zinc-100 p-1 rounded-2xl border border-zinc-200/70">
              <button
                onClick={() => setActiveTab('rewards')}
                className={`flex-1 py-2 rounded-xl text-xs font-bold transition-all ${
                  activeTab === 'rewards'
                    ? 'bg-white text-zinc-900 shadow-xs font-extrabold'
                    : 'text-zinc-500 hover:text-zinc-800'
                }`}
              >
                Katalog Reward Net-Zero
              </button>
              <button
                onClick={() => setActiveTab('history')}
                className={`flex-1 py-2 rounded-xl text-xs font-bold transition-all ${
                  activeTab === 'history'
                    ? 'bg-white text-zinc-900 shadow-xs font-extrabold'
                    : 'text-zinc-500 hover:text-zinc-800'
                }`}
              >
                Riwayat Poin Karbon
              </button>
            </div>

            {/* Notifikasi Sukses Redeem */}
            {redeemSuccessMsg && (
              <div className="bg-emerald-50 text-emerald-800 border border-emerald-200 rounded-xl p-2.5 text-center text-xs font-bold animate-in fade-in">
                ✓ {redeemSuccessMsg}
              </div>
            )}

            {/* Konten Tab 1: Katalog Reward */}
            {activeTab === 'rewards' && (
              <div className="space-y-2.5">
                {rewardsList.map((reward) => (
                  <div
                    key={reward.id}
                    className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs flex items-center justify-between gap-3 hover:border-emerald-300 transition-colors"
                  >
                    <div className="w-11 h-11 rounded-2xl bg-emerald-50 border border-emerald-100 flex items-center justify-center text-2xl flex-shrink-0">
                      {reward.icon}
                    </div>

                    <div className="flex-1 text-left">
                      <h4 className="text-xs font-black text-zinc-900 leading-snug">
                        {reward.title}
                      </h4>
                      <p className="text-[10px] text-zinc-400 font-semibold mt-0.5">
                        {reward.partner}
                      </p>
                      <p className="text-[10px] text-zinc-500 line-clamp-1 mt-0.5">
                        {reward.desc}
                      </p>
                    </div>

                    <button
                      onClick={() => handleRedeem(reward)}
                      disabled={userPoints < reward.pointsCost}
                      className={`px-3 py-2 rounded-xl text-[10px] font-black flex flex-col items-center flex-shrink-0 transition-transform ${
                        userPoints >= reward.pointsCost
                          ? 'bg-[#00AA13] hover:bg-emerald-700 active:scale-95 text-white shadow-xs'
                          : 'bg-zinc-200 text-zinc-400 cursor-not-allowed'
                      }`}
                    >
                      <span>Tukar</span>
                      <span>{reward.pointsCost} Pts</span>
                    </button>
                  </div>
                ))}
              </div>
            )}

            {/* Konten Tab 2: Riwayat Poin Karbon */}
            {activeTab === 'history' && (
              <div className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs divide-y divide-zinc-100">
                <div className="py-2 flex items-center justify-between text-left">
                  <div>
                    <div className="text-xs font-bold text-zinc-900">GoBareng SCBD Tower 2</div>
                    <div className="text-[10px] text-zinc-400">Hari ini • 08:47 WIB</div>
                  </div>
                  <span className="text-xs font-black text-[#00AA13] bg-emerald-50 px-2 py-0.5 rounded-full">
                    +35 Pts
                  </span>
                </div>
                <div className="py-2 flex items-center justify-between text-left">
                  <div>
                    <div className="text-xs font-bold text-zinc-900">GoRide EV Stasiun Fatmawati</div>
                    <div className="text-[10px] text-zinc-400">Kemarin • 17:30 WIB</div>
                  </div>
                  <span className="text-xs font-black text-[#00AA13] bg-emerald-50 px-2 py-0.5 rounded-full">
                    +20 Pts
                  </span>
                </div>
                <div className="py-2 flex items-center justify-between text-left">
                  <div>
                    <div className="text-xs font-bold text-zinc-900">Penukaran Kopi Tumbler</div>
                    <div className="text-[10px] text-zinc-400">12 Des 2025 • 10:15 WIB</div>
                  </div>
                  <span className="text-xs font-black text-zinc-500 bg-zinc-100 px-2 py-0.5 rounded-full">
                    -500 Pts
                  </span>
                </div>
              </div>
            )}
          </div>
        </section>

        {/* ========================================================
            5. PERSISTENT BOTTOM NAVIGATION BAR
           ======================================================== */}
        <nav className="fixed bottom-0 inset-x-0 max-w-[390px] mx-auto bg-white/95 backdrop-blur-md border-t border-zinc-200/70 flex items-center justify-around py-2.5 px-2 z-40 shadow-lg">
          <Link href="/" className="flex flex-col items-center gap-1 text-zinc-400 hover:text-zinc-600">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
            </svg>
            <span className="text-[10px]">Beranda</span>
          </Link>
          <Link href="/commute" className="flex flex-col items-center gap-1 text-zinc-400 hover:text-zinc-600">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
            </svg>
            <span className="text-[10px]">GoCommute</span>
          </Link>
          <div className="flex flex-col items-center gap-1 text-[#00AA13] font-extrabold">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M5 3v4M3 5h4M6 17v4m-2-2h4m5-16l2.286 6.857L21 12l-5.714 2.143L13 21l-2.286-6.857L5 12l5.714-2.143L13 3z" />
            </svg>
            <span className="text-[10px]">GoGreen</span>
          </div>
          <Link href="/profile" className="flex flex-col items-center gap-1 text-zinc-400 hover:text-zinc-600">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
            </svg>
            <span className="text-[10px]">Profil</span>
          </Link>
        </nav>

      </main>
    </div>
  );
}
```

---

### 4. Poin-Poin Kunci & Keselarasan Desain

1. **Sinkronisasi 1:1 dengan Kanvas**:
   - `SCR-10`: Menampilkan struk digital pasca perjalanan, komparasi penghematan karbon (-580g CO₂), kalkulasi ekuivalensi bibit pohon mangrove (0.28 bibit), perolehan +35 Eco-Points, rincian biaya GoPay (diskon carpool 40%), serta integrasi tombol salin dan share langsung ke *Instagram Story*.
   - `SCR-11`: Menampilkan dasbor kumulatif level pengguna (*Level 3: Pejuang Hijau* / 1.450 Poin), bilah progres target 2.000 poin menuju Level 4, total emisi terhindar 28.4 kg CO₂, 14 pohon tertanam digital di Muara Gembong, katalog reward net-zero interaktif, serta tab riwayat penukaran poin.
2. **Kesesuaian Desain Sistem *Nusantara Urban Mobility***:
   - Menggunakan warna identitas GoGreen Green `#00AA13`, Forest Teal `#00A88F`, font *Plus Jakarta Sans*, container ponsel terpusat `max-w-[390px]`, dan sudut kelengkungan kartu 16px/24px (`rounded-2xl`, `rounded-3xl`).
3. **Simulasi Interaktivitas Nyata**:
   - Terdapat interaksi rating bintang 1–5, opsi tip driver cepat, pemotongan saldo poin otomatis saat melakukan penukaran reward di katalog, notifikasi status interaktif, serta transisi mulus antar rute `/trip/summary` dan `/gogreen`.
