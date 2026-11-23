'use client';

import React, { Suspense, useState } from 'react';
import Link from 'next/link';
import { useRouter, useSearchParams } from 'next/navigation';
import {
  Check,
  CheckCircle2,
  Leaf,
  Share2,
  Star,
  Trees,
  X,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';

function TripSummaryContent() {
  const router = useRouter();
  const searchParams = useSearchParams();

  const co2SavedGram = Number(searchParams.get('co2') || 588);
  const pointsEarned = Number(searchParams.get('points') || 35);
  const power = searchParams.get('power') === 'EV' ? 'EV' : 'CARPOOL';
  const finalFare = Number(searchParams.get('fare') || 24000);
  const serviceName = searchParams.get('service') || (power === 'EV' ? 'GoCar EV' : 'GoBareng Carpool');

  const [rating, setRating] = useState(5);
  const [tipAmount, setTipAmount] = useState(5000);
  const [saveFavoriteDriver, setSaveFavoriteDriver] = useState(true);
  const [favoriteSavedMsg, setFavoriteSavedMsg] = useState<string | null>(null);
  const [sharedStory, setSharedStory] = useState(false);

  const treeEquivalent = (co2SavedGram / 2000).toFixed(2);
  const baseFare = power === 'CARPOOL' ? 40000 : finalFare;
  const discountVal = Math.max(0, baseFare - finalFare);

  const handleToggleFavorite = async () => {
    const next = !saveFavoriteDriver;
    setSaveFavoriteDriver(next);
    const driverId = power === 'EV' ? 'drv-ev-001' : 'drv-bambang-001';
    const res = await fetch('/api/v2/commute/subscriptions/sub-commute-001', {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ preferredDriverId: next ? driverId : null }),
    });
    if (res.ok) {
      setFavoriteSavedMsg(
        next
          ? 'Driver disimpan sebagai Driver Favorit GoCommute (TC-COMM-04).'
          : 'Driver dihapus dari prioritas GoCommute.'
      );
    }
  };

  return (
    <MobileShell activeScreenId="SCR-10">
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 h-14 border-b border-zinc-200/70 flex items-center justify-between">
        <button
          type="button"
          onClick={() => router.push('/')}
          className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 flex items-center justify-center text-zinc-700 cursor-pointer"
        >
          <X className="w-4 h-4" />
        </button>

        <div className="text-center">
          <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
            SCR-10 • FR-16 Eco-Receipt
          </span>
          <h1 className="text-xs font-black text-[#141B2B] mt-0.5">
            Ringkasan &amp; Carbon Tracker
          </h1>
        </div>

        <Link
          href="/gogreen"
          className="w-8 h-8 rounded-full bg-[#E8F7EA] text-[#00AA13] flex items-center justify-center"
        >
          <Leaf className="w-4 h-4" />
        </Link>
      </header>

      <div className="flex-1 p-4 space-y-3.5 overflow-y-auto">
        {/* Completed Header */}
        <div className="text-center space-y-1">
          <div className="w-12 h-12 rounded-full bg-[#E8F7EA] text-[#00AA13] mx-auto flex items-center justify-center shadow-xs">
            <Check className="w-6 h-6 stroke-[3]" />
          </div>
          <h2 className="text-base font-black text-[#141B2B]">
            Perjalanan Selesai Tepat Waktu!
          </h2>
          <p className="text-[11px] text-zinc-500">
            {serviceName} • 8.4 km • Tiba di SCBD Tower 2
          </p>
        </div>

        {/* Hero Eco-Impact Card */}
        <section className="bg-gradient-to-br from-[#00AA13] via-emerald-700 to-[#006B5A] text-white rounded-3xl p-4 shadow-xl relative overflow-hidden space-y-3">
          <div className="absolute -right-8 -bottom-8 w-36 h-36 rounded-full bg-white/10 pointer-events-none" />

          <div className="flex items-center justify-between">
            <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-white/20 text-[10px] font-black uppercase tracking-wider border border-white/20">
              <span className="w-2 h-2 rounded-full bg-emerald-300 animate-pulse" />
              trip.completed.v2 Terverifikasi
            </span>
            <span className="text-[10px] font-extrabold bg-black/25 text-emerald-200 px-2.5 py-0.5 rounded-full tabular-nums">
              +{pointsEarned} Eco-Points
            </span>
          </div>

          <div>
            <div className="text-[10px] text-emerald-100 uppercase font-bold tracking-wider">
              Emisi Karbon Berhasil Dihemat
            </div>
            <div className="text-3xl font-black tracking-tight mt-0.5 flex items-baseline gap-1.5 tabular-nums">
              <span>-{co2SavedGram.toLocaleString('id-ID')}</span>
              <span className="text-sm font-bold text-emerald-200">gram CO₂</span>
            </div>
            <p className="text-[11px] text-emerald-100 mt-1">
              Otomatis dikreditkan 1× (idempoten via <code className="font-mono text-[10px]">trip_id</code>) ke dompet Eco-Points Anda.
            </p>
          </div>

          <div className="bg-black/20 rounded-2xl p-3 border border-white/10 flex items-center gap-2.5">
            <Trees className="w-7 h-7 text-emerald-300 shrink-0" />
            <div>
              <div className="text-xs font-extrabold">
                Setara {treeEquivalent} Bibit Pohon Mangrove
              </div>
              <div className="text-[10px] text-emerald-200">
                Mitra Konservasi: LindungiHutan Muara Gembong
              </div>
            </div>
          </div>

          <button
            type="button"
            onClick={() => {
              setSharedStory(true);
              setTimeout(() => setSharedStory(false), 2600);
            }}
            className="w-full py-2.5 bg-white hover:bg-emerald-50 text-emerald-950 font-black text-xs rounded-full shadow flex items-center justify-center gap-2 cursor-pointer"
          >
            <Share2 className="w-4 h-4 text-[#00A88F]" />
            Bagikan Badge Eco-Receipt ke Instagram Story
          </button>

          {sharedStory && (
            <div className="text-[10px] text-center font-bold bg-black/30 rounded-xl py-1.5 text-emerald-200">
              ✓ Kartu Eco-Story disiapkan &amp; siap dibagikan!
            </div>
          )}
        </section>

        {/* Payment Receipt */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-2.5">
          <div className="flex items-center justify-between border-b border-zinc-100 pb-2">
            <div>
              <span className="text-[10px] font-bold text-zinc-400 uppercase block">
                Metode Pembayaran
              </span>
              <span className="text-xs font-black text-[#141B2B]">GoPay Saldo</span>
            </div>
            <span className="text-[10px] font-mono font-bold text-zinc-400">
              #TRX-R22-88219
            </span>
          </div>

          <div className="space-y-1.5 text-xs tabular-nums">
            <div className="flex justify-between text-zinc-500">
              <span>Tarif Dasar ({serviceName}, 8.4 km)</span>
              <span className="text-zinc-800 font-semibold">
                Rp {baseFare.toLocaleString('id-ID')}
              </span>
            </div>
            {discountVal > 0 && (
              <div className="flex justify-between text-[#00880C] font-bold">
                <span>Diskon GoBareng Carpool (40%)</span>
                <span>-Rp {discountVal.toLocaleString('id-ID')}</span>
              </div>
            )}
            <div className="flex justify-between text-zinc-500">
              <span>Tip Apresiasi Driver</span>
              <span className="text-zinc-800 font-semibold">
                Rp {tipAmount.toLocaleString('id-ID')}
              </span>
            </div>
            <div className="border-t border-zinc-200/80 pt-2 flex justify-between items-baseline">
              <span className="font-extrabold text-[#141B2B]">Total Pembayaran</span>
              <span className="font-black text-base text-[#141B2B]">
                Rp {(finalFare + tipAmount).toLocaleString('id-ID')}
              </span>
            </div>
          </div>
        </section>

        {/* Driver Rating, Tip & Save as Favorite Driver Switch (TC-COMM-04) */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-3">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2.5">
              <div className="w-10 h-10 rounded-full bg-[#141B2B] text-white font-black text-xs flex items-center justify-center border-2 border-[#00AA13]">
                {power === 'EV' ? 'DK' : 'BP'}
              </div>
              <div>
                <h3 className="text-xs font-black text-[#141B2B]">
                  {power === 'EV' ? 'Dewi Kartika' : 'Bambang Prasetyo'}
                </h3>
                <p className="text-[10px] text-zinc-500">
                  {power === 'EV'
                    ? 'Hyundai Ioniq 5 EV • B 2025 EVG'
                    : 'Toyota Avanza Putih • B 1294 KRO'}
                </p>
              </div>
            </div>
            <span className="text-[10px] font-bold text-amber-700 bg-amber-50 px-2 py-0.5 rounded border border-amber-200">
              ★ 5.0
            </span>
          </div>

          <div className="flex items-center justify-center gap-2">
            {[1, 2, 3, 4, 5].map((s) => (
              <button
                key={s}
                type="button"
                onClick={() => setRating(s)}
                className="cursor-pointer transition-transform active:scale-125"
              >
                <Star
                  className={`w-7 h-7 ${
                    s <= rating ? 'text-amber-400 fill-amber-400' : 'text-zinc-200'
                  }`}
                />
              </button>
            ))}
          </div>

          <div className="grid grid-cols-4 gap-1.5">
            {[0, 2000, 5000, 10000].map((val) => (
              <button
                key={val}
                type="button"
                onClick={() => setTipAmount(val)}
                className={`py-1.5 text-[10px] font-extrabold rounded-xl border cursor-pointer tabular-nums ${
                  tipAmount === val
                    ? 'bg-[#E8F7EA] border-[#00AA13] text-[#00880C]'
                    : 'bg-[#F7F9FA] border-zinc-200 text-zinc-600'
                }`}
              >
                {val === 0 ? 'Tanpa Tip' : `+${val.toLocaleString('id-ID')}`}
              </button>
            ))}
          </div>

          {/* TC-COMM-04: Save as GoCommute Favorite Driver */}
          <div className="pt-2.5 border-t border-zinc-100 flex items-center justify-between gap-2">
            <div>
              <div className="text-xs font-extrabold text-[#141B2B]">
                Simpan sebagai Driver Favorit GoCommute
              </div>
              <div className="text-[10px] text-zinc-500">
                Prioritas penawaran 10 dtk pada jadwal komuter rutin
              </div>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={saveFavoriteDriver}
              onClick={handleToggleFavorite}
              className={`w-11 h-6 rounded-full p-0.5 transition-colors shrink-0 cursor-pointer ${
                saveFavoriteDriver ? 'bg-[#0081A0]' : 'bg-zinc-300'
              }`}
            >
              <div
                className={`w-5 h-5 rounded-full bg-white shadow transition-transform ${
                  saveFavoriteDriver ? 'translate-x-5' : 'translate-x-0'
                }`}
              />
            </button>
          </div>

          {favoriteSavedMsg && (
            <div className="bg-sky-50 border border-sky-200 text-sky-900 text-[10px] font-bold px-3 py-1.5 rounded-xl flex items-center gap-1.5">
              <CheckCircle2 className="w-3.5 h-3.5 shrink-0" /> {favoriteSavedMsg}
            </div>
          )}
        </section>
      </div>

      <footer className="sticky bottom-0 bg-white border-t border-zinc-200/80 p-4 space-y-2">
        <Link
          href="/gogreen"
          className="w-full h-12 bg-[#00AA13] hover:bg-[#00880C] text-white font-extrabold text-xs rounded-full shadow-lg flex items-center justify-center gap-2"
        >
          <Leaf className="w-4 h-4" />
          Buka Dasbor GoGreen &amp; Tukar Eco-Points (SCR-11)
        </Link>
        <Link
          href="/"
          className="block text-center text-xs font-bold text-zinc-500 hover:text-zinc-800 py-1"
        >
          Kembali ke Beranda
        </Link>
      </footer>
    </MobileShell>
  );
}

export default function TripSummaryPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-slate-950" />}>
      <TripSummaryContent />
    </Suspense>
  );
}
