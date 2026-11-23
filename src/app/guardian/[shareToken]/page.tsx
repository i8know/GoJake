'use client';

import React, { use, useEffect, useState } from 'react';
import Link from 'next/link';
import {
  ArrowLeft,
  BatteryCharging,
  CheckCircle2,
  Lock,
  Phone,
  ShieldAlert,
  ShieldCheck,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';

interface GuardianSession {
  shareToken: string;
  tripId: string;
  passengerName: string;
  passengerPhoneMasked: string;
  passengerBattery: number;
  originLabel: string;
  destinationLabel: string;
  liveCoords: { lat: number; lng: number };
  speedKmh: number;
  etaMinutes: number;
  remainingKm: number;
  driverName: string;
  driverInitials: string;
  driverRating: number;
  vehicleModel: string;
  vehiclePlate: string;
  faceVerified: boolean;
  deviationKm: number;
  routeStatus: string;
  satgasStatus: string;
  satgasTicketId: string | null;
  alertStatus: string;
  encryptedAudioHash: string | null;
  audioRetentionUntil: string | null;
}

export default function LiveGuardianPage({
  params,
}: {
  params: Promise<{ shareToken: string }>;
}) {
  const { shareToken } = use(params);
  const [session, setSession] = useState<GuardianSession | null>(null);
  const [lastPingSec, setLastPingSec] = useState(1);
  const [actionMsg, setActionMsg] = useState<string | null>(null);

  const loadSession = () => {
    fetch(`/api/v2/safety/guardian/${encodeURIComponent(shareToken)}`)
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data) setSession(data);
      })
      .catch(() => {});
  };

  useEffect(() => {
    loadSession();
    const timer = setInterval(() => {
      setLastPingSec((p) => (p >= 5 ? 1 : p + 1));
    }, 1000);
    return () => clearInterval(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [shareToken]);

  const handleResolveAlert = async () => {
    const res = await fetch(`/api/v2/safety/guardian/${encodeURIComponent(shareToken)}`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ action: 'RESOLVE' }),
    });
    if (res.ok) {
      setActionMsg('Tiket SOS berhasil ditandai RESOLVED (Penumpang dikonfirmasi aman).');
      loadSession();
    }
  };

  const isSosActive = session?.alertStatus === 'OPEN';

  return (
    <MobileShell activeScreenId="SCR-05">
      {/* Header */}
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 pt-3 pb-2.5 border-b border-zinc-200/70">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Link
              href="/trip"
              className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 flex items-center justify-center text-zinc-700"
            >
              <ArrowLeft className="w-4 h-4" />
            </Link>
            <div>
              <span className="text-[9px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
                SCR-05 • Live Guardian
              </span>
              <h1 className="text-xs font-black text-[#141B2B] mt-0.5">
                Pengawalan {session?.passengerName || 'Siska Safitri'}
              </h1>
            </div>
          </div>

          <div className="flex items-center gap-1.5 bg-zinc-100 px-2.5 py-1 rounded-full text-[10px] font-bold text-zinc-700 tabular-nums">
            <BatteryCharging className="w-3.5 h-3.5 text-[#00AA13]" />
            <span>{session?.passengerBattery ?? 78}%</span>
            <span>•</span>
            <span className="flex items-center gap-1 text-[#00AA13]">
              <span className="w-1.5 h-1.5 rounded-full bg-[#00AA13] animate-ping" />
              Live
            </span>
          </div>
        </div>

        {/* Status Banner: Red if SOS Open, Blue/Emerald if Normal */}
        <div
          className={`mt-2.5 rounded-xl px-3 py-2 flex items-center justify-between border ${
            isSosActive
              ? 'bg-red-50 border-[#EE2737] text-red-950'
              : 'bg-sky-50 border-sky-200 text-sky-950'
          }`}
        >
          <div className="flex items-center gap-2 min-w-0">
            {isSosActive ? (
              <ShieldAlert className="w-4 h-4 text-[#EE2737] shrink-0" />
            ) : (
              <Lock className="w-4 h-4 text-[#0081A0] shrink-0" />
            )}
            <div className="min-w-0">
              <div className="text-[10px] font-black flex items-center gap-1.5 flex-wrap">
                {isSosActive
                  ? `DARURAT SOS AKTIF • ${session?.satgasTicketId}`
                  : 'Telemetri GPS Terenkripsi AES-256'}
              </div>
              <div className="text-[9px] opacity-80 truncate">
                {isSosActive
                  ? `Satgas P0 siaga • Deviasi +${(session?.deviationKm ?? 1.2).toFixed(1)} km`
                  : `Rute sesuai koridor resmi • ${(session?.deviationKm ?? 0).toFixed(1)} km simpangan`}
              </div>
            </div>
          </div>
          <span className="text-[9px] font-mono opacity-75 shrink-0 tabular-nums">
            Ping {lastPingSec}s
          </span>
        </div>
      </header>

      {/* Live Map */}
      <section className="relative flex-1 min-h-[290px] bg-slate-100 overflow-hidden">
        <svg
          className="absolute inset-0 w-full h-full opacity-75"
          viewBox="0 0 390 300"
          preserveAspectRatio="none"
          xmlns="http://www.w3.org/2000/svg"
        >
          <defs>
            <pattern id="grd-grid" width="32" height="32" patternUnits="userSpaceOnUse">
              <path d="M 32 0 L 0 0 0 32" fill="none" stroke="#CBD5E1" strokeWidth="0.8" />
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#grd-grid)" />
          <path
            d="M 48 235 Q 98 185 155 155"
            fill="none"
            stroke="#00AA13"
            strokeWidth="5"
            strokeLinecap="round"
          />
          <path
            d="M 155 155 Q 230 115 330 58"
            fill="none"
            stroke={isSosActive ? '#EE2737' : '#0081A0'}
            strokeWidth="4"
            strokeDasharray="6 4"
            strokeLinecap="round"
          />
        </svg>

        <div className="absolute bottom-[48px] left-[30px] flex items-center gap-1.5">
          <span className="w-3.5 h-3.5 rounded-full bg-[#00AA13] border-2 border-white shadow" />
          <span className="bg-white/95 px-2 py-0.5 rounded text-[9px] font-bold text-zinc-700 shadow">
            Jemput (08:24)
          </span>
        </div>

        <div className="absolute top-[132px] left-[135px] flex flex-col items-center">
          <div className="relative flex items-center justify-center">
            <span
              className={`animate-ping absolute inline-flex h-10 w-10 rounded-full opacity-65 ${
                isSosActive ? 'bg-[#EE2737]' : 'bg-[#0081A0]'
              }`}
            />
            <div
              className={`w-8 h-8 rounded-full border-2 border-white shadow-lg flex items-center justify-center text-white text-xs font-black z-10 ${
                isSosActive ? 'bg-[#EE2737]' : 'bg-[#0081A0]'
              }`}
            >
              🚗
            </div>
          </div>
          <span className="bg-[#141B2B]/90 text-white text-[9px] font-black px-2 py-0.5 rounded-full mt-1 tabular-nums">
            {session?.driverName || 'Bambang Prasetyo'} • {session?.speedKmh ?? 38} km/h
          </span>
        </div>

        <div className="absolute top-[36px] right-[26px] flex items-center gap-1.5">
          <span className="w-5 h-5 rounded-full bg-[#141B2B] text-white text-[9px] flex items-center justify-center border-2 border-white shadow">
            🏁
          </span>
          <span className="bg-white/95 px-2 py-0.5 rounded text-[9px] font-extrabold text-zinc-800 shadow">
            SCBD Tower 2
          </span>
        </div>

        <div className="absolute bottom-3 left-3 bg-white/95 backdrop-blur-md border border-zinc-200 rounded-full px-3 py-1 flex items-center gap-1.5 shadow-sm">
          <span
            className={`w-2 h-2 rounded-full animate-pulse ${
              isSosActive ? 'bg-[#EE2737]' : 'bg-[#00AA13]'
            }`}
          />
          <span className="text-[10px] font-extrabold text-[#141B2B]">
            GPS: {session?.liveCoords.lat.toFixed(4) ?? '-6.2441'},{' '}
            {session?.liveCoords.lng.toFixed(4) ?? '106.8005'}
          </span>
        </div>
      </section>

      {/* Guardian Telemetry Bottom Sheet */}
      <section className="bg-white rounded-t-3xl shadow-[0_-8px_32px_rgba(17,24,39,0.12)] border-t border-zinc-200/80 p-4 space-y-3">
        {actionMsg && (
          <div className="bg-[#E8F7EA] border border-emerald-200 text-[#006E08] text-[11px] font-bold px-3 py-2 rounded-xl flex items-center gap-1.5">
            <CheckCircle2 className="w-4 h-4 shrink-0" /> {actionMsg}
          </div>
        )}

        <div className="flex items-center justify-between border-b border-zinc-100 pb-2.5">
          <div>
            <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-wider block">
              Estimasi Tiba Tujuan
            </span>
            <div className="text-lg font-black text-[#141B2B] tabular-nums">
              {session?.etaMinutes ?? 12} menit lagi{' '}
              <span className="text-xs font-semibold text-zinc-500">(08:44 WIB)</span>
            </div>
          </div>
          <span className="text-xs font-black text-[#0081A0] bg-sky-50 px-2.5 py-1 rounded-lg border border-sky-200 tabular-nums">
            Sisa {session?.remainingKm ?? 4.2} km
          </span>
        </div>

        {/* Encrypted Audio Evidence Card (when SOS triggered) */}
        {session?.encryptedAudioHash && (
          <div className="bg-slate-900 text-slate-100 rounded-2xl p-3 space-y-1">
            <div className="flex items-center justify-between">
              <span className="text-[10px] font-extrabold text-emerald-400 uppercase tracking-wider flex items-center gap-1">
                <ShieldCheck className="w-3.5 h-3.5" /> Hash Bukti Audio AES-256
              </span>
              <span className="text-[9px] font-mono bg-white/10 px-1.5 py-0.5 rounded text-amber-300">
                {session.satgasStatus}
              </span>
            </div>
            <p className="text-[10px] font-mono text-slate-300 break-all">
              {session.encryptedAudioHash}
            </p>
            {session.audioRetentionUntil && (
              <p className="text-[9px] text-slate-400">
                Auto-purge UU PDP: {new Date(session.audioRetentionUntil).toLocaleDateString('id-ID')}
              </p>
            )}
          </div>
        )}

        {/* Passenger & Driver Cards */}
        <div className="grid grid-cols-1 gap-2">
          <div className="bg-[#F7F9FA] border border-zinc-200/80 rounded-2xl p-3 flex items-center justify-between">
            <div className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-full bg-purple-100 text-purple-800 font-black text-xs flex items-center justify-center">
                SS
              </div>
              <div>
                <div className="text-[9px] font-bold text-zinc-400 uppercase">Penumpang Dikawal</div>
                <div className="text-xs font-black text-[#141B2B]">
                  {session?.passengerName || 'Siska Safitri'}
                </div>
                <div className="text-[10px] text-zinc-500 font-mono">
                  {session?.passengerPhoneMasked || '+62812-****-9000'}
                </div>
              </div>
            </div>
            <button
              type="button"
              onClick={() => setActionMsg('Menghubungi penumpang Siska Safitri melalui saluran darurat...')}
              className="px-3 py-1.5 rounded-full bg-purple-50 hover:bg-purple-100 text-purple-800 text-[10px] font-extrabold border border-purple-200 flex items-center gap-1 cursor-pointer"
            >
              <Phone className="w-3 h-3" /> Hubungi
            </button>
          </div>

          <div className="bg-[#F7F9FA] border border-zinc-200/80 rounded-2xl p-3 flex items-center justify-between">
            <div className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-full bg-[#141B2B] text-white font-black text-xs flex items-center justify-center border-2 border-[#00AA13]">
                {session?.driverInitials || 'BP'}
              </div>
              <div>
                <div className="flex items-center gap-1.5">
                  <span className="text-xs font-black text-[#141B2B]">
                    {session?.driverName || 'Bambang Prasetyo'}
                  </span>
                  <span className="text-[9px] font-bold text-amber-700 bg-amber-50 px-1.5 rounded border border-amber-200">
                    ★ {session?.driverRating ?? 5.0}
                  </span>
                </div>
                <div className="text-[10px] text-zinc-500">
                  {session?.vehicleModel || 'Toyota Avanza Putih'} •{' '}
                  <strong className="text-zinc-800">{session?.vehiclePlate || 'B 1294 KRO'}</strong>
                </div>
              </div>
            </div>
            <span className="text-[9px] font-extrabold text-[#00880C] bg-[#E8F7EA] px-2 py-0.5 rounded border border-emerald-200">
              Wajah Valid
            </span>
          </div>
        </div>

        {/* Emergency CTA */}
        <div className="space-y-2 pt-1">
          <button
            type="button"
            onClick={() =>
              setActionMsg(
                `Tersambung ke Satgas GoSafe 24/7 (Hotline 1193). Tiket: ${session?.satgasTicketId || 'SIAGA-LIVE'}`
              )
            }
            className="w-full h-12 px-4 bg-[#EE2737] hover:bg-red-700 active:scale-[0.98] text-white font-extrabold text-xs rounded-full shadow-lg flex items-center justify-center gap-2 cursor-pointer"
          >
            <ShieldAlert className="w-4 h-4" />
            Hubungi Satgas Darurat GoSafe (1193)
          </button>

          {isSosActive && (
            <button
              type="button"
              onClick={handleResolveAlert}
              className="w-full h-10 px-4 bg-[#E8F7EA] hover:bg-emerald-100 text-[#006E08] font-extrabold text-xs rounded-full border border-emerald-200 cursor-pointer"
            >
              Tandai Penumpang Aman (Selesaikan Tiket SOS)
            </button>
          )}
        </div>
      </section>
    </MobileShell>
  );
}
