'use client';

import React, { Suspense, useState } from 'react';
import Link from 'next/link';
import { useRouter, useSearchParams } from 'next/navigation';
import {
  ArrowLeft,
  Check,
  Flag,
  Leaf,
  MessageCircle,
  Phone,
  RefreshCw,
  ShieldAlert,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';

function GoBarengTrackingContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const isEV = searchParams.get('ev') === '1';
  const fare = Number(searchParams.get('fare') || 24000);

  const [currentStep, setCurrentStep] = useState<1 | 2 | 3>(2);
  const [isCompleting, setIsCompleting] = useState(false);
  const [chatNotice, setChatNotice] = useState<string | null>(null);

  const handleFinishCarpool = async () => {
    setIsCompleting(true);
    try {
      const tripId = `trip-carpool-${Date.now()}`;
      const res = await fetch('/api/v2/trips/complete', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          tripId,
          distanceKm: 8.4,
          vehiclePower: isEV ? 'EV' : 'CARPOOL',
          routeLabel: isEV
            ? 'GoBareng EV Fatmawati -> SCBD Tower 2'
            : 'GoBareng Carpool Fatmawati -> SCBD Tower 2',
          finalFare: fare,
        }),
      });
      const data = await res.json();
      const co2 = data?.record?.co2_saved_gram ?? (isEV ? 1008 : 588);
      const pts = data?.record?.points_earned ?? (isEV ? 56 : 35);
      router.push(
        `/trip/summary?co2=${co2}&points=${pts}&power=${isEV ? 'EV' : 'CARPOOL'}&fare=${fare}&service=${encodeURIComponent(
          isEV ? 'GoBareng EV' : 'GoBareng Carpool'
        )}`
      );
    } finally {
      setIsCompleting(false);
    }
  };

  const steps = [
    {
      num: 1,
      title: 'Jemput Anda (Siska)',
      addr: 'Jl. Fatmawati Raya No. 42',
      eta: 'Selesai • 08:24 WIB',
    },
    {
      num: 2,
      title: 'Jemput Rekan (Rian P.)',
      addr: 'Lobi Menara Palma • Toleransi 3 mnt',
      eta: currentStep > 2 ? 'Selesai • 08:33 WIB' : '~3 mnt lagi',
    },
    {
      num: 3,
      title: 'Tujuan Bersama: SCBD Tower 2',
      addr: 'Pemberhentian Terakhir',
      eta: 'Est. 08:48 WIB',
    },
  ];

  return (
    <MobileShell activeScreenId="SCR-07">
      {/* Header + Seat Occupancy & Eco Impact */}
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 pt-3 pb-2.5 border-b border-zinc-200/70">
        <div className="flex items-center justify-between">
          <button
            type="button"
            onClick={() => router.push('/gobareng')}
            className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 flex items-center justify-center text-zinc-700 cursor-pointer"
          >
            <ArrowLeft className="w-4 h-4" />
          </button>

          <div className="text-center">
            <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
              SCR-07 • FR-14 Tracking
            </span>
            <h1 className="text-xs font-black text-[#141B2B] mt-0.5">
              Pelacakan Multi-Penumpang
            </h1>
          </div>

          <Link
            href="/trip"
            title="Buka Kontrol GoSafe SOS"
            className="w-8 h-8 rounded-full bg-red-50 text-[#EE2737] border border-red-200 flex items-center justify-center"
          >
            <ShieldAlert className="w-4 h-4" />
          </Link>
        </div>

        <div className="mt-2.5 bg-gradient-to-r from-[#E6F6F4] to-[#E8F7EA] border border-teal-200 rounded-xl px-3 py-2 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <div className="flex items-center -space-x-1.5">
              <span className="w-6 h-6 rounded-full bg-[#00A88F] text-white text-[9px] font-black flex items-center justify-center border-2 border-white">
                SS
              </span>
              <span className="w-6 h-6 rounded-full bg-teal-900 text-white text-[9px] font-black flex items-center justify-center border-2 border-white">
                RP
              </span>
              <span className="w-6 h-6 rounded-full bg-zinc-200 text-zinc-500 text-[9px] font-bold flex items-center justify-center border-2 border-white">
                +1
              </span>
            </div>
            <div>
              <div className="text-[10px] font-extrabold text-teal-950">
                2 dari 3 Kursi Terisi • Tarif Terkunci Rp {fare.toLocaleString('id-ID')}
              </div>
              <div className="text-[9px] text-[#00880C] font-bold flex items-center gap-1">
                <Leaf className="w-3 h-3" /> -{isEV ? '1.008' : '588'}g CO₂ • +{isEV ? '56' : '35'} Eco-Points
              </div>
            </div>
          </div>
          <span className="text-[9px] font-black bg-[#00A88F] text-white px-2 py-0.5 rounded-full">
            Hemat 40%
          </span>
        </div>
      </header>

      {/* Multi-Stop Map */}
      <section className="relative flex-1 min-h-[260px] bg-slate-100 overflow-hidden">
        <svg
          className="absolute inset-0 w-full h-full opacity-75"
          viewBox="0 0 390 270"
          preserveAspectRatio="none"
          xmlns="http://www.w3.org/2000/svg"
        >
          <defs>
            <pattern id="track-grid" width="32" height="32" patternUnits="userSpaceOnUse">
              <path d="M 32 0 L 0 0 0 32" fill="none" stroke="#CBD5E1" strokeWidth="0.8" />
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#track-grid)" />
          <path d="M 48 210 Q 95 170 135 150" fill="none" stroke="#00AA13" strokeWidth="5" strokeLinecap="round" />
          <path
            d="M 135 150 Q 185 122 232 142"
            fill="none"
            stroke="#00A88F"
            strokeWidth="5"
            strokeDasharray={currentStep >= 2 ? 'none' : '6 4'}
            strokeLinecap="round"
          />
          <path
            d="M 232 142 Q 285 110 335 60"
            fill="none"
            stroke={currentStep === 3 ? '#00AA13' : '#94A3B8'}
            strokeWidth="4"
            strokeDasharray="5 4"
            strokeLinecap="round"
          />
        </svg>

        <div className="absolute bottom-[50px] left-[30px] flex flex-col items-center">
          <div className="w-5 h-5 rounded-full bg-[#00AA13] border-2 border-white shadow text-white flex items-center justify-center">
            <Check className="w-3 h-3" />
          </div>
          <span className="bg-white/95 px-1.5 py-0.5 rounded text-[8px] font-bold text-zinc-700 shadow mt-1">
            1. Siska
          </span>
        </div>

        <div className="absolute top-[128px] left-[142px] flex flex-col items-center">
          <div className="w-7 h-7 rounded-full bg-[#00A88F] border-2 border-white shadow-lg flex items-center justify-center text-white text-xs animate-carpool-pulse">
            🚗
          </div>
          <span className="bg-[#141B2B] text-white text-[8px] font-black px-2 py-0.5 rounded-full mt-1">
            {isEV ? 'Dewi K. (EV)' : 'Pak Bambang'} • 35 km/h
          </span>
        </div>

        <div className="absolute top-[118px] right-[95px] flex flex-col items-center">
          <div className="w-6 h-6 rounded-full bg-[#00A88F] border-2 border-white shadow text-white text-[10px] font-black flex items-center justify-center">
            2
          </div>
          <span className="bg-[#E6F6F4] border border-teal-300 text-teal-900 px-1.5 py-0.5 rounded text-[8px] font-black shadow mt-1">
            Jemput Rian P.
          </span>
        </div>

        <div className="absolute top-[38px] right-[26px] flex flex-col items-center">
          <div className="w-5 h-5 rounded-full bg-[#141B2B] border-2 border-white shadow text-white text-[9px] flex items-center justify-center">
            🏁
          </div>
          <span className="bg-white/95 px-1.5 py-0.5 rounded text-[8px] font-bold text-zinc-800 shadow mt-1">
            3. SCBD
          </span>
        </div>

        <button
          type="button"
          onClick={() => setCurrentStep((s) => (s >= 3 ? 1 : ((s + 1) as 1 | 2 | 3)))}
          className="absolute bottom-3 left-3 bg-white/95 hover:bg-white text-zinc-800 border border-zinc-200 text-[10px] font-extrabold px-2.5 py-1.5 rounded-xl shadow flex items-center gap-1 cursor-pointer"
        >
          <RefreshCw className="w-3 h-3 text-[#00A88F]" />
          Simulasi Transit (Tahap {currentStep}/3)
        </button>
      </section>

      {/* Bottom Sheet: Sequential Waypoint Timeline */}
      <section className="bg-white rounded-t-3xl shadow-[0_-8px_32px_rgba(17,24,39,0.12)] border-t border-zinc-200/80 p-4 space-y-3">
        {chatNotice && (
          <div className="bg-teal-50 border border-teal-200 text-teal-900 text-[10px] font-bold px-3 py-1.5 rounded-xl">
            {chatNotice}
          </div>
        )}

        <div className="flex items-center justify-between">
          <div>
            <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-wider">
              Estimasi Tiba di SCBD
            </span>
            <div className="text-lg font-black text-[#141B2B] tabular-nums">
              {currentStep === 3 ? '5 menit lagi' : '19 menit lagi'}{' '}
              <span className="text-xs font-semibold text-zinc-500">(08:48 WIB)</span>
            </div>
          </div>
          <span className="text-[10px] font-extrabold text-[#00A88F] bg-[#E6F6F4] border border-teal-200 px-2.5 py-1 rounded-full">
            Detour +6 mnt OK
          </span>
        </div>

        {/* Ordered Pickup Timeline */}
        <div className="bg-[#F7F9FA] border border-zinc-200/80 rounded-2xl p-3 space-y-2.5">
          <div className="text-[10px] font-extrabold text-zinc-400 uppercase tracking-wider">
            Urutan Penjemputan &amp; Pengantaran (pickup_seq)
          </div>

          {steps.map((st, idx) => {
            const done = st.num < currentStep;
            const active = st.num === currentStep;
            return (
              <div key={st.num} className="flex items-start gap-2.5">
                <div className="flex flex-col items-center">
                  <span
                    className={`w-5 h-5 rounded-full text-[10px] font-black flex items-center justify-center ${
                      done
                        ? 'bg-[#00AA13] text-white'
                        : active
                          ? 'bg-[#00A88F] text-white ring-4 ring-teal-100'
                          : 'bg-zinc-800 text-white'
                    }`}
                  >
                    {done ? <Check className="w-3 h-3" /> : st.num}
                  </span>
                  {idx < steps.length - 1 && (
                    <span className={`w-0.5 h-6 ${done ? 'bg-[#00AA13]' : 'bg-zinc-200'}`} />
                  )}
                </div>
                <div className="flex-1 -mt-0.5">
                  <div className="flex items-center justify-between gap-2">
                    <span
                      className={`text-xs font-extrabold ${
                        active ? 'text-teal-900' : 'text-[#141B2B]'
                      }`}
                    >
                      {st.title}
                    </span>
                    <span
                      className={`text-[10px] font-bold ${
                        done
                          ? 'text-[#00AA13]'
                          : active
                            ? 'text-[#00A88F] bg-[#E6F6F4] px-1.5 py-0.5 rounded'
                            : 'text-zinc-400'
                      }`}
                    >
                      {st.eta}
                    </span>
                  </div>
                  <p className="text-[10px] text-zinc-500">{st.addr}</p>
                </div>
              </div>
            );
          })}
        </div>

        {/* Driver & Group Chat */}
        <div className="flex items-center justify-between pt-0.5">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-full bg-[#141B2B] text-white font-black text-xs flex items-center justify-center border border-[#00A88F]">
              {isEV ? 'DK' : 'BP'}
            </div>
            <div>
              <div className="text-xs font-black text-[#141B2B]">
                {isEV ? 'Dewi Kartika' : 'Bambang Prasetyo'}
              </div>
              <div className="text-[10px] text-zinc-500 font-semibold">
                {isEV ? 'Hyundai Ioniq 5 EV • B 2025 EVG' : 'Avanza Putih • B 1294 KRO'}
              </div>
            </div>
          </div>

          <div className="flex items-center gap-1.5">
            <button
              type="button"
              onClick={() =>
                setChatNotice('Chat grup teranonimisasi aktif (nomor telepon tetap disembunyikan).')
              }
              className="px-3 py-1.5 rounded-full bg-zinc-100 hover:bg-zinc-200 text-zinc-700 text-[10px] font-extrabold flex items-center gap-1 cursor-pointer"
            >
              <MessageCircle className="w-3.5 h-3.5" /> Chat
            </button>
            <button
              type="button"
              onClick={() => setChatNotice('Menghubungi driver melalui VoIP aman.')}
              className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 text-zinc-700 flex items-center justify-center cursor-pointer"
            >
              <Phone className="w-3.5 h-3.5" />
            </button>
          </div>
        </div>

        <button
          type="button"
          disabled={isCompleting}
          onClick={handleFinishCarpool}
          className="w-full h-11 bg-[#00AA13] hover:bg-[#00880C] disabled:opacity-60 text-white rounded-full text-xs font-extrabold flex items-center justify-center gap-2 shadow-md cursor-pointer"
        >
          <Flag className="w-4 h-4" />
          {isCompleting
            ? 'Memproses trip.completed.v2...'
            : 'Selesaikan Perjalanan & Lihat Eco-Receipt (SCR-10)'}
        </button>
      </section>
    </MobileShell>
  );
}

export default function GoBarengTrackingPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-slate-950" />}>
      <GoBarengTrackingContent />
    </Suspense>
  );
}
