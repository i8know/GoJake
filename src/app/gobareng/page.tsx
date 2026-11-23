'use client';

import React, { Suspense, useCallback, useEffect, useState } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import {
  AlertCircle,
  ArrowLeft,
  BatteryCharging,
  Clock,
  ShieldCheck,
  Tag,
  Users,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';

interface CarpoolMatchResponse {
  matched: boolean;
  poolId?: string;
  bookingId?: string;
  regularFare?: number;
  splitFare?: number;
  discountPct?: number;
  estimatedDetourMin?: number;
  detourKm?: number;
  seatsFilled?: number;
  maxSeats?: number;
  corridorMatchPct?: number;
  isEV?: boolean;
  coRider?: {
    alias: string;
    pickupLabel: string;
    destinationLabel: string;
    verified: boolean;
  };
  driver?: {
    name: string;
    initials: string;
    rating: number;
    vehicleModel: string;
    vehiclePlate: string;
    vehicleType: 'EV' | 'ICE';
  };
  timeoutSeconds?: number;
  message?: string;
  fallbackService?: {
    serviceId: string;
    name: string;
    regularFare: number;
    etaMinutes: number;
  };
}

function GoBarengContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const origin = searchParams.get('origin') || 'Jl. Fatmawati Raya No. 42 (Rumah)';
  const destination = searchParams.get('dest') || 'SCBD Tower 2, Sudirman (Kantor)';

  const [isEVOnly, setIsEVOnly] = useState(searchParams.get('ev') === '1');
  const [matchResult, setMatchResult] = useState<CarpoolMatchResponse | null>(null);
  const [agreementChecked, setAgreementChecked] = useState(true);
  const [isLoading, setIsLoading] = useState(true);
  const [isConfirming, setIsConfirming] = useState(false);

  const runCarpoolMatch = useCallback(
    async (evMode: boolean, simulateNoMatch = false) => {
      setIsLoading(true);
      try {
        const res = await fetch('/api/v2/carpool/match', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            origin,
            destination,
            passengerCount: 1,
            isEVOnly: evMode,
            simulateNoMatch,
          }),
        });
        const data = await res.json();
        setMatchResult(data);
      } finally {
        setIsLoading(false);
      }
    },
    [destination, origin]
  );

  useEffect(() => {
    runCarpoolMatch(isEVOnly, false);
  }, [isEVOnly, runCarpoolMatch]);

  const handleConfirmRide = () => {
    setIsConfirming(true);
    setTimeout(() => {
      router.push(
        `/gobareng/tracking?poolId=${encodeURIComponent(matchResult?.poolId || 'pool-scbd-001')}&ev=${
          matchResult?.isEV ? '1' : '0'
        }&fare=${matchResult?.splitFare || 24000}`
      );
    }, 350);
  };

  return (
    <MobileShell activeScreenId="SCR-06">
      {/* Header */}
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 h-14 border-b border-zinc-200/70 flex items-center justify-between">
        <button
          type="button"
          onClick={() => router.push('/booking')}
          className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 flex items-center justify-center text-zinc-700 cursor-pointer"
        >
          <ArrowLeft className="w-4 h-4" />
        </button>

        <div className="text-center">
          <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
            SCR-06 • FR-14 Carpool
          </span>
          <h1 className="text-xs font-black text-[#141B2B] mt-0.5">
            Konfirmasi Pencocokan GoBareng
          </h1>
        </div>

        <button
          type="button"
          onClick={() => setIsEVOnly(!isEVOnly)}
          title="Filter Carpool EV"
          className={`px-2 py-1 rounded-full text-[10px] font-extrabold flex items-center gap-1 cursor-pointer border ${
            isEVOnly
              ? 'bg-[#00A88F] text-white border-[#00A88F]'
              : 'bg-zinc-100 text-zinc-600 border-zinc-200'
          }`}
        >
          <BatteryCharging className="w-3 h-3" />
          EV
        </button>
      </header>

      {/* Corridor Overlap Vector Map */}
      <section className="relative flex-1 min-h-[215px] bg-slate-100 overflow-hidden border-b border-zinc-200">
        <svg
          className="absolute inset-0 w-full h-full opacity-75"
          viewBox="0 0 390 220"
          preserveAspectRatio="none"
          xmlns="http://www.w3.org/2000/svg"
        >
          <defs>
            <pattern id="match-grid" width="28" height="28" patternUnits="userSpaceOnUse">
              <path d="M 28 0 L 0 0 0 28" fill="none" stroke="#CBD5E1" strokeWidth="0.8" />
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#match-grid)" />
          <path
            d="M 45 170 Q 150 95 330 55"
            fill="none"
            stroke="#00AA13"
            strokeWidth="5"
            strokeLinecap="round"
          />
          <path
            d="M 122 126 Q 175 168 242 96"
            fill="none"
            stroke="#00A88F"
            strokeWidth="4"
            strokeDasharray="5 4"
            strokeLinecap="round"
          />
        </svg>

        <div className="absolute top-3 left-3 bg-white/95 backdrop-blur-md border border-emerald-200 rounded-full px-3 py-1 flex items-center gap-1.5 shadow-xs">
          <span className="w-2 h-2 rounded-full bg-[#00AA13] animate-ping" />
          <span className="text-[10px] font-extrabold text-[#006E08]">
            {isLoading
              ? 'Mencocokkan koridor searah...'
              : matchResult?.matched
                ? `Kesesuaian Rute ${matchResult.corridorMatchPct}% (Searah)`
                : 'Timeout 45 dtk • Rekomendasi GoCar'}
          </span>
        </div>

        {/* 45s No-Match Fallback Tester */}
        <button
          type="button"
          onClick={() => runCarpoolMatch(isEVOnly, Boolean(matchResult?.matched))}
          className="absolute top-3 right-3 bg-[#141B2B]/85 text-white text-[9px] font-bold px-2.5 py-1 rounded-lg shadow cursor-pointer"
        >
          {matchResult?.matched ? 'Tes Timeout 45 dtk' : 'Cari Pool Lagi'}
        </button>

        <div className="absolute bottom-[30px] left-[32px] flex items-center gap-1.5">
          <span className="w-3.5 h-3.5 rounded-full bg-[#00AA13] border-2 border-white shadow" />
          <span className="bg-white/95 px-2 py-0.5 rounded text-[9px] font-extrabold text-zinc-800 shadow">
            Jemput Anda
          </span>
        </div>

        <div className="absolute top-[95px] left-[138px] flex items-center gap-1.5">
          <span className="w-3.5 h-3.5 rounded-full bg-[#00A88F] border-2 border-white shadow" />
          <span className="bg-[#E6F6F4] border border-teal-200 px-2 py-0.5 rounded text-[9px] font-black text-teal-900 shadow">
            {matchResult?.coRider?.alias || 'Rian P.'} (+{matchResult?.detourKm ?? 1.1} km)
          </span>
        </div>

        <div className="absolute top-[36px] right-[24px] flex items-center gap-1.5">
          <span className="w-5 h-5 rounded-full bg-[#141B2B] text-white text-[9px] flex items-center justify-center border-2 border-white shadow">
            🏁
          </span>
          <span className="bg-white/95 px-2 py-0.5 rounded text-[9px] font-extrabold text-zinc-800 shadow">
            SCBD Tower 2
          </span>
        </div>
      </section>

      {/* Bottom Sheet: Match Details OR 45s Regular GoCar Fallback */}
      <section className="bg-white rounded-t-3xl shadow-[0_-8px_32px_rgba(17,24,39,0.12)] border-t border-zinc-200/80 p-4 space-y-3.5">
        {!isLoading && matchResult && !matchResult.matched ? (
          <div className="space-y-3">
            <div className="bg-amber-50 border border-amber-200 rounded-2xl p-4 flex items-start gap-3">
              <AlertCircle className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
              <div className="space-y-1">
                <h2 className="text-xs font-black text-amber-950">
                  Tidak Ditemukan Kecocokan dalam {matchResult.timeoutSeconds} Detik
                </h2>
                <p className="text-[11px] text-amber-900 leading-relaxed">
                  {matchResult.message}
                </p>
              </div>
            </div>

            <button
              type="button"
              onClick={() =>
                router.push(
                  `/trip?service=${encodeURIComponent(
                    matchResult.fallbackService?.name || 'GoCar Reguler'
                  )}&power=${isEVOnly ? 'EV' : 'CARPOOL'}&fare=${
                    matchResult.fallbackService?.regularFare || 40000
                  }`
                )
              }
              className="w-full h-12 bg-[#00AA13] hover:bg-[#00880C] text-white font-extrabold text-xs rounded-full shadow-lg cursor-pointer"
            >
              Beralih Cepat ke {matchResult.fallbackService?.name} (Rp{' '}
              {(matchResult.fallbackService?.regularFare || 40000).toLocaleString('id-ID')})
            </button>
          </div>
        ) : (
          <>
            {/* Discount 30-40% Savings Banner */}
            <div className="flex items-center justify-between bg-[#E6F6F4] border border-teal-200 rounded-2xl p-3">
              <div className="flex items-center gap-2.5">
                <div className="w-10 h-10 rounded-xl bg-[#00A88F] text-white flex items-center justify-center shadow-xs">
                  <Tag className="w-5 h-5" />
                </div>
                <div>
                  <span className="text-[10px] font-bold text-teal-900 uppercase tracking-wider block">
                    Tarif Berbagi Hemat {matchResult?.isEV ? 'EV' : 'Carpool'}
                  </span>
                  <div className="flex items-baseline gap-2 tabular-nums">
                    <span className="text-xl font-black text-[#141B2B]">
                      Rp {(matchResult?.splitFare ?? 24000).toLocaleString('id-ID')}
                    </span>
                    <span className="text-xs line-through text-zinc-400 font-bold">
                      Rp {(matchResult?.regularFare ?? 40000).toLocaleString('id-ID')}
                    </span>
                  </div>
                </div>
              </div>
              <span className="bg-[#EE2737] text-white text-[10px] font-black px-2.5 py-1 rounded-full uppercase">
                Hemat {matchResult?.discountPct ?? 40}%
              </span>
            </div>

            {/* Privacy-Masked Co-Rider & Detour <= 10m Card */}
            <div className="bg-[#F7F9FA] border border-zinc-200/80 rounded-2xl p-3.5 space-y-2.5">
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2.5 min-w-0">
                  <div className="w-10 h-10 rounded-full bg-teal-100 border border-teal-300 text-teal-900 font-black text-xs flex items-center justify-center shrink-0">
                    {(matchResult?.coRider?.alias || 'RP').slice(0, 2).toUpperCase()}
                  </div>
                  <div className="min-w-0">
                    <div className="flex items-center gap-1.5 flex-wrap">
                      <h3 className="text-xs font-black text-[#141B2B]">
                        {matchResult?.coRider?.alias || 'Rian P.'}
                      </h3>
                      <span className="text-[9px] font-bold bg-emerald-100 text-emerald-900 px-1.5 py-0.5 rounded inline-flex items-center gap-0.5">
                        <ShieldCheck className="w-2.5 h-2.5" /> Privasi Disamarkan
                      </span>
                    </div>
                    <p className="text-[10px] text-zinc-500 truncate mt-0.5">
                      Searah: <strong className="text-zinc-700">{matchResult?.coRider?.destinationLabel || 'Gedung Bursa Efek (SCBD)'}</strong>
                    </p>
                  </div>
                </div>

                <div className="text-right shrink-0">
                  <span className="text-[10px] font-extrabold text-[#00A88F] bg-white border border-teal-200 px-2 py-0.5 rounded-full inline-block tabular-nums">
                    +{matchResult?.estimatedDetourMin ?? 6} mnt (≤10 mnt)
                  </span>
                  <div className="text-[10px] text-zinc-400 font-semibold mt-0.5 tabular-nums">
                    Deviasi +{matchResult?.detourKm ?? 1.1} km
                  </div>
                </div>
              </div>

              <div className="pt-2 border-t border-zinc-200/70 flex items-center justify-between text-[11px]">
                <span className="text-zinc-600 font-medium truncate">
                  {matchResult?.driver?.vehicleModel || 'Toyota Avanza Putih'} (
                  <strong>{matchResult?.driver?.vehiclePlate || 'B 1294 KRO'}</strong>)
                </span>
                <span className="font-extrabold text-[#00880C] bg-[#E8F7EA] px-2 py-0.5 rounded border border-emerald-200 shrink-0 tabular-nums">
                  {matchResult?.seatsFilled ?? 2}/{matchResult?.maxSeats ?? 3} Kursi
                </span>
              </div>
            </div>

            {/* Fair Waiting Policy */}
            <div className="bg-amber-50/90 border border-amber-200 rounded-xl p-3 flex items-start gap-2 text-[10px] text-amber-950">
              <Clock className="w-4 h-4 text-amber-600 shrink-0 mt-0.5" />
              <p className="leading-relaxed">
                <strong>Privasi &amp; Toleransi 3 Menit:</strong> Nama lengkap &amp; nomor telepon antar-penumpang tidak pernah dibagikan. Driver melanjutkan perjalanan jika lewat 3 menit di titik jemput.
              </p>
            </div>

            {/* Agreement & CTA */}
            <div className="space-y-2.5">
              <label className="flex items-center gap-2 cursor-pointer select-none">
                <input
                  type="checkbox"
                  checked={agreementChecked}
                  onChange={(e) => setAgreementChecked(e.target.checked)}
                  className="w-4 h-4 rounded accent-[#00A88F]"
                />
                <span className="text-[11px] font-semibold text-zinc-600">
                  Saya menyetujui rute berbagi &amp; tambahan ETA ≤ 10 menit
                </span>
              </label>

              <button
                type="button"
                disabled={!agreementChecked || isLoading || isConfirming}
                onClick={handleConfirmRide}
                className="w-full h-12 bg-[#00A88F] hover:bg-teal-700 disabled:bg-zinc-300 disabled:text-zinc-500 active:scale-[0.98] text-white font-extrabold text-xs rounded-full shadow-lg flex items-center justify-center gap-2 transition-all cursor-pointer"
              >
                <Users className="w-4 h-4" />
                {isConfirming
                  ? 'Menghubungkan ke Pool...'
                  : `Pesan GoBareng Sekarang (Rp ${(matchResult?.splitFare ?? 24000).toLocaleString('id-ID')})`}
              </button>
            </div>
          </>
        )}
      </section>
    </MobileShell>
  );
}

export default function GoBarengPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-slate-950" />}>
      <GoBarengContent />
    </Suspense>
  );
}
