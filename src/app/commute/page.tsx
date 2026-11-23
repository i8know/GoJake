'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import {
  ArrowLeft,
  CalendarClock,
  CheckCircle2,
  Lock,
  PauseCircle,
  PlayCircle,
  Settings,
  ShieldCheck,
  Star,
  Zap,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';
import { BottomNavbar } from '@/components/BottomNavbar';
import type { CommuteSubscriptionRecord } from '@/lib/types';

interface DispatchResult {
  dispatched: boolean;
  duplicatePreventedByLock: boolean;
  orderId?: string;
  slotKey?: string;
  liveSurgeFare?: number;
  fixedFareCap?: number;
  billedFare?: number;
  surgeSaved?: number;
  exclusiveDriverOfferWindowSec?: number;
  assignedPriorityDriver?: {
    name: string;
    rating: number;
    distanceKm: number;
    vehiclePlate: string;
  } | null;
  message?: string;
}

export default function GoCommuteDashboardPage() {
  const router = useRouter();
  const [sub, setSub] = useState<CommuteSubscriptionRecord | null>(null);
  const [dispatchInfo, setDispatchInfo] = useState<DispatchResult | null>(null);
  const [isUpdating, setIsUpdating] = useState(false);

  const loadSub = () => {
    fetch('/api/v2/commute/subscriptions')
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data?.subscriptions?.[0]) {
          setSub(data.subscriptions[0]);
        }
      })
      .catch(() => {});
  };

  useEffect(() => {
    loadSub();
  }, []);

  const handleToggleStatus = async () => {
    if (!sub) return;
    setIsUpdating(true);
    const nextStatus = sub.status === 'ACTIVE' ? 'PAUSED' : 'ACTIVE';
    try {
      const res = await fetch(`/api/v2/commute/subscriptions/${sub.sub_id}`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status: nextStatus }),
      });
      if (res.ok) {
        loadSub();
      }
    } finally {
      setIsUpdating(false);
    }
  };

  const handleToggleAutoRenew = async () => {
    if (!sub) return;
    const res = await fetch(`/api/v2/commute/subscriptions/${sub.sub_id}`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ autoRenew: !sub.auto_renew }),
    });
    if (res.ok) loadSub();
  };

  const handleSimulateCronDispatch = async () => {
    if (!sub) return;
    const slotKey = '2026-11-24T07:30';
    const res = await fetch(`/api/v2/commute/subscriptions/${sub.sub_id}/dispatch`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ slotKey, liveSurgeFare: 38000 }),
    });
    const data = await res.json();
    setDispatchInfo(data);
    loadSub();
  };

  const quotaRemaining = sub ? Math.max(0, sub.quota_total - sub.quota_used) : 14;
  const quotaTotal = sub?.quota_total ?? 20;
  const quotaPct = Math.round((quotaRemaining / quotaTotal) * 100);

  return (
    <MobileShell activeScreenId="SCR-08">
      {/* Header */}
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 h-14 border-b border-zinc-200/70 flex items-center justify-between">
        <button
          type="button"
          onClick={() => router.push('/')}
          className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 flex items-center justify-center text-zinc-700 cursor-pointer"
        >
          <ArrowLeft className="w-4 h-4" />
        </button>

        <div className="text-center">
          <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
            SCR-08 • FR-15 GoCommute
          </span>
          <h1 className="text-xs font-black text-[#141B2B] mt-0.5">
            Dasbor Langganan Komuter
          </h1>
        </div>

        <Link
          href="/commute/configure"
          className="w-8 h-8 rounded-full bg-sky-50 text-[#0081A0] hover:bg-sky-100 flex items-center justify-center"
          title="Atur Multi-Stop & Driver Favorit"
        >
          <Settings className="w-4 h-4" />
        </Link>
      </header>

      <div className="flex-1 p-4 space-y-3.5 pb-6">
        {/* Hero Card: Active Package & Anti-Surge Guarantee */}
        <section className="bg-gradient-to-br from-[#0081A0] via-sky-700 to-indigo-900 text-white rounded-3xl p-4 shadow-xl relative overflow-hidden">
          <div className="absolute -right-8 -bottom-8 w-36 h-36 rounded-full bg-white/10 pointer-events-none" />

          <div className="flex items-center justify-between mb-2.5">
            <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-white/20 text-[10px] font-black uppercase tracking-wider border border-white/20">
              <span
                className={`w-2 h-2 rounded-full ${
                  sub?.status === 'PAUSED' ? 'bg-amber-300' : 'bg-emerald-300 animate-pulse'
                }`}
              />
              {sub?.status === 'PAUSED' ? 'JEDA (PAUSED)' : 'Anti-Surge 100% Aktif'}
            </span>
            <span className="text-[10px] font-bold text-sky-100">
              s.d. {sub?.valid_until || '2026-12-31'}
            </span>
          </div>

          <h2 className="text-base font-black leading-snug">
            {sub?.package_name || 'Paket Komuter Prioritas SCBD'}
          </h2>
          <p className="text-[11px] text-sky-100 mt-0.5">
            Kunci tarif tetap maks.{' '}
            <strong className="text-white tabular-nums">
              Rp {(sub?.fixed_fare_cap ?? 22000).toLocaleString('id-ID')}
            </strong>{' '}
            meski jam sibuk melonjak
          </p>

          {/* Quota Progress */}
          <div className="mt-3.5 bg-black/25 rounded-2xl p-3 border border-white/10 space-y-1.5">
            <div className="flex items-center justify-between text-xs">
              <span className="font-semibold text-sky-100">Sisa Kuota Perjalanan</span>
              <span className="font-black text-white tabular-nums">
                {quotaRemaining} / {quotaTotal} Trip
              </span>
            </div>
            <div className="w-full bg-white/20 rounded-full h-2.5 overflow-hidden">
              <div
                className="bg-amber-400 h-full rounded-full transition-all duration-500"
                style={{ width: `${quotaPct}%` }}
              />
            </div>
            <div className="flex items-center justify-between text-[10px] text-sky-100">
              <span>Terpakai {sub?.quota_used ?? 6} trip</span>
              <span className="text-emerald-300 font-bold">Hemat Rp 240.000 bln ini</span>
            </div>
          </div>

          <button
            type="button"
            disabled={isUpdating}
            onClick={handleToggleStatus}
            className="mt-3 w-full py-2 rounded-full bg-white/15 hover:bg-white/25 border border-white/25 text-[11px] font-extrabold flex items-center justify-center gap-1.5 cursor-pointer"
          >
            {sub?.status === 'PAUSED' ? (
              <>
                <PlayCircle className="w-4 h-4" /> Aktifkan Kembali Langganan
              </>
            ) : (
              <>
                <PauseCircle className="w-4 h-4" /> Jeda Sementara Jadwal (PATCH Status)
              </>
            )}
          </button>
        </section>

        {/* Routine Schedule & Multi-Stop Preview */}
        <section className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs space-y-3">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <CalendarClock className="w-4 h-4 text-[#0081A0]" />
              <div>
                <h3 className="text-xs font-black text-[#141B2B]">
                  Jadwal Otomatis (Cron: <span className="font-mono">{sub?.schedule_cron || '30 7 * * 1-5'}</span>)
                </h3>
                <p className="text-[10px] text-zinc-500">
                  {sub?.waypoints?.length ?? 3} titik singgah • batas tunggu 5 mnt/titik
                </p>
              </div>
            </div>
            <Link href="/commute/configure" className="text-[11px] font-extrabold text-[#0081A0] hover:underline">
              Ubah
            </Link>
          </div>

          {/* Waypoint pills */}
          <div className="space-y-1.5 bg-[#F7F9FA] p-2.5 rounded-xl border border-zinc-200/70">
            {(sub?.waypoints || []).map((wp) => (
              <div key={wp.stop_id} className="flex items-center justify-between text-[11px]">
                <div className="flex items-center gap-2 min-w-0">
                  <span className="w-5 h-5 rounded-full bg-[#0081A0] text-white text-[10px] font-black flex items-center justify-center shrink-0">
                    {wp.sequence_order}
                  </span>
                  <span className="font-semibold text-zinc-800 truncate">{wp.address_label}</span>
                </div>
                <span className="text-[9px] font-mono text-zinc-400 shrink-0 ml-2">
                  {wp.wait_limit_sec / 60}m wait
                </span>
              </div>
            ))}
          </div>

          <div className="grid grid-cols-2 gap-2">
            <div className="bg-sky-50 border border-sky-200 rounded-xl p-2.5">
              <div className="text-[9px] font-black text-sky-800 uppercase">Pagi • Berangkat</div>
              <div className="text-sm font-black text-[#141B2B] mt-0.5 tabular-nums">07:30 WIB</div>
              <span className="inline-block mt-1 bg-sky-200 text-sky-950 text-[9px] font-extrabold px-1.5 py-0.5 rounded tabular-nums">
                Cap Rp {(sub?.fixed_fare_cap ?? 22000).toLocaleString('id-ID')}
              </span>
            </div>
            <div className="bg-indigo-50 border border-indigo-200 rounded-xl p-2.5">
              <div className="text-[9px] font-black text-indigo-800 uppercase">Sore • Pulang</div>
              <div className="text-sm font-black text-[#141B2B] mt-0.5 tabular-nums">17:45 WIB</div>
              <span className="inline-block mt-1 bg-indigo-200 text-indigo-950 text-[9px] font-extrabold px-1.5 py-0.5 rounded">
                Anti-Surge Aktif
              </span>
            </div>
          </div>
        </section>

        {/* Favorite Driver Priority Card (FR-15 10s exclusive window) */}
        <section className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs space-y-2.5">
          <div className="flex items-center justify-between">
            <h3 className="text-xs font-black text-[#141B2B] flex items-center gap-1.5">
              <Star className="w-4 h-4 text-amber-500 fill-amber-400" />
              Prioritas Driver Favorit (10 dtk)
            </h3>
            <span className="text-[9px] font-extrabold bg-[#E8F7EA] text-[#006E08] border border-emerald-200 px-2 py-0.5 rounded-full">
              Radius ≤ 3 km
            </span>
          </div>

          {sub?.preferred_driver ? (
            <div className="flex items-center justify-between bg-[#F7F9FA] p-2.5 rounded-xl border border-zinc-200/70">
              <div className="flex items-center gap-2.5">
                <div className="w-9 h-9 rounded-full bg-[#141B2B] text-white font-black text-xs flex items-center justify-center border-2 border-[#00AA13]">
                  {sub.preferred_driver.initials}
                </div>
                <div>
                  <div className="text-xs font-extrabold text-[#141B2B]">
                    {sub.preferred_driver.name}
                  </div>
                  <div className="text-[10px] text-zinc-500">
                    ★ {sub.preferred_driver.rating.toFixed(1)} • {sub.preferred_driver.vehicle_model} (
                    {sub.preferred_driver.distance_km} km)
                  </div>
                </div>
              </div>
              <span className="text-[10px] font-bold text-[#0081A0] bg-sky-100 px-2 py-0.5 rounded">
                Eksklusif 10s
              </span>
            </div>
          ) : (
            <div className="text-[11px] text-zinc-500 bg-zinc-50 p-2.5 rounded-xl">
              Belum memilih driver favorit. Order otomatis masuk antrean reguler.
            </div>
          )}

          <Link
            href="/commute/configure"
            className="w-full py-2.5 bg-zinc-100 hover:bg-zinc-200 rounded-xl text-zinc-800 font-extrabold text-[11px] flex items-center justify-center gap-1.5"
          >
            <Settings className="w-3.5 h-3.5" />
            Atur Rute Multi-Stop (1–3 Titik) &amp; Driver Favorit (SCR-09)
          </Link>
        </section>

        {/* Distributed Lock Cron Simulator (UAT-17 verification) */}
        <section className="bg-slate-900 text-white rounded-2xl p-3.5 space-y-2.5">
          <div className="flex items-center justify-between">
            <span className="text-[10px] font-extrabold uppercase tracking-wider text-sky-300 flex items-center gap-1">
              <Lock className="w-3.5 h-3.5" /> Tes Cron &amp; Distributed Lock (UAT-17)
            </span>
            <span className="text-[9px] font-mono text-slate-400">Surge Rp 38.000</span>
          </div>

          <button
            type="button"
            onClick={handleSimulateCronDispatch}
            className="w-full py-2.5 px-3 bg-[#00AA13] hover:bg-[#00880C] text-white font-extrabold text-xs rounded-full flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <Zap className="w-3.5 h-3.5" />
            Picu Jadwal Cron Pagi (Klik 2× Uji Anti-Duplikasi)
          </button>

          {dispatchInfo && (
            <div
              className={`rounded-xl p-2.5 text-[10px] space-y-1 border ${
                dispatchInfo.duplicatePreventedByLock
                  ? 'bg-amber-950/70 border-amber-500/40 text-amber-200'
                  : 'bg-emerald-950/70 border-emerald-500/40 text-emerald-100'
              }`}
            >
              {dispatchInfo.duplicatePreventedByLock ? (
                <div className="font-bold flex items-center gap-1">
                  <ShieldCheck className="w-3.5 h-3.5 text-amber-400 shrink-0" />
                  {dispatchInfo.message}
                </div>
              ) : (
                <>
                  <div className="font-extrabold flex items-center gap-1 text-emerald-300">
                    <CheckCircle2 className="w-3.5 h-3.5" /> Order {dispatchInfo.orderId} Dibuat (1× Lock)
                  </div>
                  <div className="tabular-nums">
                    Tarif Surge Rp {(dispatchInfo.liveSurgeFare ?? 38000).toLocaleString('id-ID')} →{' '}
                    <strong>Dikunci Rp {(dispatchInfo.billedFare ?? 22000).toLocaleString('id-ID')}</strong>{' '}
                    (Hemat Rp {(dispatchInfo.surgeSaved ?? 16000).toLocaleString('id-ID')})
                  </div>
                  {dispatchInfo.assignedPriorityDriver && (
                    <div>
                      Penawaran eksklusif {dispatchInfo.exclusiveDriverOfferWindowSec}s ke{' '}
                      <strong>{dispatchInfo.assignedPriorityDriver.name}</strong> (★
                      {dispatchInfo.assignedPriorityDriver.rating},{' '}
                      {dispatchInfo.assignedPriorityDriver.distanceKm} km)
                    </div>
                  )}
                </>
              )}
            </div>
          )}
        </section>

        {/* Auto-Renew Toggle */}
        <section className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 flex items-center justify-between">
          <div>
            <div className="text-xs font-extrabold text-[#141B2B]">Perpanjangan Otomatis</div>
            <div className="text-[10px] text-zinc-500">Potong saldo GoPay setiap tanggal 1</div>
          </div>
          <button
            type="button"
            role="switch"
            aria-checked={Boolean(sub?.auto_renew)}
            onClick={handleToggleAutoRenew}
            className={`w-11 h-6 rounded-full p-0.5 transition-colors cursor-pointer ${
              sub?.auto_renew ? 'bg-[#0081A0]' : 'bg-zinc-300'
            }`}
          >
            <div
              className={`w-5 h-5 rounded-full bg-white shadow transition-transform ${
                sub?.auto_renew ? 'translate-x-5' : 'translate-x-0'
              }`}
            />
          </button>
        </section>
      </div>

      <BottomNavbar activeTab="commute" />
    </MobileShell>
  );
}
