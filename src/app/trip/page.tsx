'use client';

import React, { Suspense, useCallback, useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter, useSearchParams } from 'next/navigation';
import {
  AlertTriangle,
  ArrowLeft,
  CheckCircle2,
  Flag,
  MessageCircle,
  Phone,
  Shield,
  ShieldAlert,
  Timer,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';
import { RouteDeviationModal } from '@/components/RouteDeviationModal';
import type { SafetyTriggerType } from '@/lib/types';

function ActiveTripContent() {
  const router = useRouter();
  const searchParams = useSearchParams();

  const serviceName = searchParams.get('service') || 'GoCar EV';
  const vehiclePower = searchParams.get('power') === 'EV' ? 'EV' : 'CARPOOL';
  const fare = Number(searchParams.get('fare') || 24000);
  const destination = searchParams.get('dest') || 'SCBD Tower 2, Sudirman (Kantor)';
  const initialDeviationOpen = searchParams.get('deviation') === '1';

  const [showDeviationModal, setShowDeviationModal] = useState(initialDeviationOpen);
  const [modalTriggerType, setModalTriggerType] = useState<SafetyTriggerType>(
    initialDeviationOpen ? 'DEV' : 'SOS'
  );
  const [deviationKm, setDeviationKm] = useState(initialDeviationOpen ? 1.2 : 0);
  const [stopMinutes, setStopMinutes] = useState(0);
  const [isTriggeringSos, setIsTriggeringSos] = useState(false);
  const [isCompleting, setIsCompleting] = useState(false);
  const [telemetryToast, setTelemetryToast] = useState<string | null>(null);
  const [driverActionToast, setDriverActionToast] = useState<string | null>(null);

  useEffect(() => {
    if (searchParams.get('deviation') === '1') {
      setDeviationKm(1.2);
      setModalTriggerType('DEV');
      setShowDeviationModal(true);
    }
  }, [searchParams]);

  const simulateTelemetryAnomaly = async (mode: 'DEV' | 'STOP') => {
    const devVal = mode === 'DEV' ? 1.3 : 0.1;
    const stopVal = mode === 'STOP' ? 6.0 : 0;

    try {
      const res = await fetch('/api/v2/safety/telemetry', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          tripId: 'trip-active-001',
          lat: -6.2408,
          lng: 106.8091,
          speedKmh: mode === 'STOP' ? 0 : 42,
          deviationKm: devVal,
          unplannedStopMinutes: stopVal,
        }),
      });
      const data = await res.json();
      setDeviationKm(devVal);
      setStopMinutes(stopVal);
      if (data.anomalyDetected) {
        setModalTriggerType(data.triggerType || mode);
        setShowDeviationModal(true);
        setTelemetryToast(data.reason);
      }
    } catch {
      setDeviationKm(devVal);
      setStopMinutes(stopVal);
      setModalTriggerType(mode);
      setShowDeviationModal(true);
    }
  };

  const handleConfirmSOS = useCallback(async () => {
    setIsTriggeringSos(true);
    try {
      const res = await fetch('/api/v2/safety/alerts/sos', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          tripId: 'trip-active-001',
          triggerType: modalTriggerType,
          currentLat: -6.2408,
          currentLng: 106.8091,
          deviationKm: deviationKm || (modalTriggerType === 'DEV' ? 1.2 : 0),
        }),
      });
      const data = await res.json();
      setShowDeviationModal(false);
      router.push(`/guardian/${data.shareToken || 'guardian-siska-live-2026'}?sos=1`);
    } finally {
      setIsTriggeringSos(false);
    }
  }, [deviationKm, modalTriggerType, router]);

  const handleCompleteTrip = async () => {
    setIsCompleting(true);
    try {
      const tripId = `trip-done-${Date.now()}`;
      const res = await fetch('/api/v2/trips/complete', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          tripId,
          distanceKm: 8.4,
          vehiclePower,
          routeLabel: `${serviceName} -> ${destination}`,
          finalFare: fare,
        }),
      });
      const data = await res.json();
      const co2 = data?.record?.co2_saved_gram ?? (vehiclePower === 'EV' ? 1008 : 588);
      const pts = data?.record?.points_earned ?? (vehiclePower === 'EV' ? 56 : 35);
      router.push(
        `/trip/summary?co2=${co2}&points=${pts}&power=${vehiclePower}&fare=${fare}&service=${encodeURIComponent(
          serviceName
        )}`
      );
    } finally {
      setIsCompleting(false);
    }
  };

  return (
    <MobileShell activeScreenId={showDeviationModal ? 'SCR-04' : 'SCR-03'}>
      {/* Top App Bar + AES-256 Encryption Bar */}
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 pt-3 pb-2.5 border-b border-zinc-200/70">
        <div className="flex items-center justify-between">
          <button
            type="button"
            onClick={() => router.push('/booking')}
            className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 flex items-center justify-center text-zinc-700 cursor-pointer"
          >
            <ArrowLeft className="w-4 h-4" />
          </button>

          <div className="text-center">
            <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
              SCR-03 • FR-13 GoSafe
            </span>
            <h1 className="text-xs font-black text-[#141B2B] mt-0.5 truncate max-w-[210px]">
              Menuju {destination}
            </h1>
          </div>

          <Link
            href="/profile"
            className="w-8 h-8 rounded-full bg-[#E8F7EA] text-[#00AA13] flex items-center justify-center"
            title="Kelola Kontak Darurat"
          >
            <Shield className="w-4 h-4" />
          </Link>
        </div>

        {/* AES-256 Cabin Audio Encryption Status */}
        <div className="mt-2.5 bg-[#E8F7EA]/90 border border-emerald-200 rounded-xl px-3 py-1.5 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="flex items-center gap-0.5 h-4">
              <span className="w-1 bg-[#00AA13] rounded-full animate-audio-wave" />
              <span
                className="w-1 bg-[#00AA13] rounded-full animate-audio-wave"
                style={{ animationDelay: '0.2s' }}
              />
              <span
                className="w-1 bg-[#00AA13] rounded-full animate-audio-wave"
                style={{ animationDelay: '0.4s' }}
              />
              <span
                className="w-1 bg-[#00AA13] rounded-full animate-audio-wave"
                style={{ animationDelay: '0.1s' }}
              />
            </div>
            <div>
              <div className="text-[10px] font-extrabold text-[#006E08] flex items-center gap-1.5">
                Audio Kabin Terenkripsi
                <span className="text-[8px] bg-emerald-200 text-emerald-950 px-1.5 py-0.5 rounded font-mono font-bold">
                  AES-256-GCM
                </span>
              </div>
              <p className="text-[9px] text-zinc-600">
                Retensi otomatis hapus 30 hari (UU PDP) • Monitoring GPS aktif
              </p>
            </div>
          </div>
          <span className="w-2 h-2 rounded-full bg-[#00AA13] animate-pulse shrink-0" />
        </div>
      </header>

      {/* Interactive Vector Route Map */}
      <section className="relative flex-1 min-h-[320px] bg-slate-100 overflow-hidden">
        <svg
          className="absolute inset-0 w-full h-full opacity-75"
          viewBox="0 0 390 340"
          preserveAspectRatio="none"
          xmlns="http://www.w3.org/2000/svg"
        >
          <defs>
            <pattern id="trip-grid" width="36" height="36" patternUnits="userSpaceOnUse">
              <path d="M 36 0 L 0 0 0 36" fill="none" stroke="#CBD5E1" strokeWidth="0.8" />
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#trip-grid)" />
          {/* Planned green route */}
          <path
            d="M 55 265 Q 130 200 195 165 T 335 75"
            fill="none"
            stroke="#00AA13"
            strokeWidth="5"
            strokeLinecap="round"
          />
          {/* Deviation anomaly dashed red path */}
          <path
            d="M 195 165 Q 245 145 295 170"
            fill="none"
            stroke="#EE2737"
            strokeWidth="3.5"
            strokeLinecap="round"
            strokeDasharray="6 5"
          />
        </svg>

        {/* Origin pin */}
        <div className="absolute bottom-[56px] left-[36px] flex items-center gap-1.5">
          <div className="w-4 h-4 rounded-full bg-[#00AA13] border-2 border-white shadow" />
          <span className="bg-white/95 px-2 py-0.5 rounded-md text-[9px] font-bold text-zinc-700 shadow border border-zinc-200">
            Fatmawati
          </span>
        </div>

        {/* Live vehicle marker */}
        <div className="absolute top-[140px] left-[165px] flex flex-col items-center">
          <div className="relative flex items-center justify-center">
            <span className="animate-ping absolute inline-flex h-10 w-10 rounded-full bg-[#00AA13] opacity-55" />
            <div className="w-8 h-8 rounded-full bg-[#00AA13] border-2 border-white shadow-lg flex items-center justify-center text-white text-xs font-black z-10">
              🚗
            </div>
          </div>
          <span className="bg-[#141B2B]/90 text-white text-[9px] font-bold px-2 py-0.5 rounded-full shadow mt-1 tabular-nums">
            {vehiclePower === 'EV' ? 'Dewi K. (EV)' : 'Pak Bambang'} • 38 km/h
          </span>
        </div>

        {/* Destination pin */}
        <div className="absolute top-[52px] right-[32px] flex items-center gap-1.5">
          <div className="w-5 h-5 rounded-full bg-[#141B2B] border-2 border-white shadow flex items-center justify-center text-white text-[9px]">
            🏁
          </div>
          <span className="bg-white/95 px-2 py-0.5 rounded-md text-[9px] font-extrabold text-zinc-800 shadow border border-zinc-200">
            SCBD Tower 2
          </span>
        </div>

        {/* Deviation warning tag */}
        {deviationKm > 1 && (
          <div className="absolute top-[168px] right-[26px] flex items-center gap-1 bg-red-50 text-[#EE2737] border border-red-200 px-2 py-0.5 rounded-md text-[9px] font-black shadow">
            <span className="w-2 h-2 rounded-full bg-[#EE2737] animate-pulse" />
            Deviasi +{deviationKm.toFixed(1)} km
          </div>
        )}

        {/* Anomaly Simulation Controls (FR-13 UAT-15) */}
        <div className="absolute top-3 left-3 flex flex-wrap gap-1.5 z-20">
          <button
            type="button"
            onClick={() => simulateTelemetryAnomaly('DEV')}
            className="bg-[#141B2B]/85 hover:bg-[#141B2B] text-white text-[10px] font-bold px-2.5 py-1.5 rounded-xl shadow backdrop-blur-sm flex items-center gap-1 cursor-pointer"
          >
            <AlertTriangle className="w-3 h-3 text-amber-400" />
            Tes Deviasi &gt;1 km (SCR-04)
          </button>
          <button
            type="button"
            onClick={() => simulateTelemetryAnomaly('STOP')}
            className="bg-white/95 hover:bg-white text-zinc-800 border border-zinc-200 text-[10px] font-bold px-2.5 py-1.5 rounded-xl shadow flex items-center gap-1 cursor-pointer"
          >
            <Timer className="w-3 h-3 text-[#EE2737]" />
            Tes Berhenti &gt;5 mnt
          </button>
        </div>

        {/* 1-Tap Floating GoSafe SOS Button (Thumb Reach Zone) */}
        <div className="absolute bottom-4 right-4 z-20">
          <div className="relative">
            <div className="absolute inset-0 rounded-full bg-[#EE2737] opacity-55 animate-radar-ripple pointer-events-none" />
            <div
              className="absolute inset-0 rounded-full bg-[#EE2737] opacity-30 animate-radar-ripple pointer-events-none"
              style={{ animationDelay: '0.8s' }}
            />
            <button
              type="button"
              onClick={() => {
                setModalTriggerType('SOS');
                setShowDeviationModal(true);
              }}
              aria-label="Picu Bantuan Darurat GoSafe SOS"
              className="relative flex items-center gap-2 bg-[#EE2737] hover:bg-red-700 active:scale-95 text-white font-extrabold px-4 py-3 rounded-full shadow-[0_0_24px_rgba(238,39,55,0.45)] border-2 border-white cursor-pointer"
            >
              <ShieldAlert className="w-4 h-4" />
              <span className="text-xs uppercase tracking-wider font-black">SOS Bantuan</span>
            </button>
          </div>
        </div>
      </section>

      {/* Bottom Sheet: Active Trip & Driver Info */}
      <section className="bg-white rounded-t-3xl shadow-[0_-8px_32px_rgba(17,24,39,0.12)] border-t border-zinc-200/80 p-4 z-20 space-y-3">
        <div className="mx-auto w-9 h-1 rounded-full bg-zinc-300 -mt-1 mb-1" />

        {telemetryToast && (
          <div className="bg-amber-50 border border-amber-200 text-amber-900 text-[10px] font-bold px-3 py-2 rounded-xl">
            {telemetryToast}
          </div>
        )}

        {driverActionToast && (
          <div className="bg-emerald-50 border border-emerald-200 text-emerald-900 text-[10px] font-bold px-3 py-2 rounded-xl flex items-center gap-1.5">
            <CheckCircle2 className="w-3.5 h-3.5" /> {driverActionToast}
          </div>
        )}

        <div className="flex items-center justify-between">
          <div>
            <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-wider">
              Estimasi Tiba • {serviceName}
            </span>
            <div className="text-lg font-black text-[#141B2B] tabular-nums">
              14 menit lagi <span className="text-xs font-semibold text-zinc-500">(08:42 WIB)</span>
            </div>
          </div>
          <span className="inline-flex items-center gap-1 text-[10px] font-extrabold text-[#00880C] bg-[#E8F7EA] px-2.5 py-1 rounded-full border border-emerald-200">
            <span className="w-1.5 h-1.5 rounded-full bg-[#00AA13] animate-pulse" />
            ON_TRIP
          </span>
        </div>

        <div className="w-full bg-zinc-100 rounded-full h-2 overflow-hidden">
          <div className="bg-[#00AA13] h-full rounded-full w-[58%]" />
        </div>

        {/* Driver Card */}
        <div className="bg-[#F7F9FA] border border-zinc-200/90 rounded-2xl p-3 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-11 h-11 rounded-full bg-[#141B2B] text-white font-black text-xs flex items-center justify-center border-2 border-[#00AA13]">
              {vehiclePower === 'EV' ? 'DK' : 'BP'}
            </div>
            <div>
              <div className="flex items-center gap-1.5">
                <h4 className="text-xs font-black text-[#141B2B]">
                  {vehiclePower === 'EV' ? 'Dewi Kartika' : 'Bambang Prasetyo'}
                </h4>
                <span className="text-[10px] font-bold text-amber-700 bg-amber-50 px-1.5 py-0.5 rounded border border-amber-200">
                  ★ 5.0
                </span>
              </div>
              <p className="text-[11px] text-zinc-500 font-semibold mt-0.5">
                {vehiclePower === 'EV'
                  ? 'Hyundai Ioniq 5 EV • B 2025 EVG'
                  : 'Toyota Avanza Putih • B 1294 KRO'}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-1.5">
            <button
              type="button"
              onClick={() => setDriverActionToast('Chat terenkripsi dengan mitra driver terbuka.')}
              className="w-9 h-9 rounded-full bg-white border border-zinc-200 flex items-center justify-center text-zinc-700 hover:bg-zinc-50 cursor-pointer"
              title="Chat Driver"
            >
              <MessageCircle className="w-4 h-4" />
            </button>
            <button
              type="button"
              onClick={() => setDriverActionToast('Panggilan VoIP masking nomor terhubung ke driver.')}
              className="w-9 h-9 rounded-full bg-white border border-zinc-200 flex items-center justify-center text-zinc-700 hover:bg-zinc-50 cursor-pointer"
              title="Telepon Driver"
            >
              <Phone className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Actions */}
        <div className="grid grid-cols-2 gap-2">
          <Link
            href="/guardian/guardian-siska-live-2026"
            className="py-2.5 px-3 bg-sky-50 hover:bg-sky-100 text-[#0081A0] border border-sky-200 rounded-xl font-extrabold text-[11px] flex items-center justify-center gap-1.5"
          >
            <Shield className="w-3.5 h-3.5" /> Live Guardian
          </Link>

          <button
            type="button"
            disabled={isCompleting}
            onClick={handleCompleteTrip}
            className="py-2.5 px-3 bg-[#00AA13] hover:bg-[#00880C] disabled:opacity-60 text-white rounded-xl font-extrabold text-[11px] flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <Flag className="w-3.5 h-3.5" />
            {isCompleting ? 'Memproses...' : 'Selesai (SCR-10)'}
          </button>
        </div>
      </section>

      {/* SCR-04 Modal */}
      <RouteDeviationModal
        isOpen={showDeviationModal}
        triggerType={modalTriggerType}
        deviationDistanceKm={deviationKm || 1.2}
        stopMinutes={stopMinutes || 6}
        initialSeconds={10}
        isSubmitting={isTriggeringSos}
        onSafe={() => {
          setShowDeviationModal(false);
          setDeviationKm(0);
          setTelemetryToast('Status dikonfirmasi aman. Pemantauan GoSafe tetap aktif.');
        }}
        onConfirmSOS={handleConfirmSOS}
      />
    </MobileShell>
  );
}

export default function ActiveTripPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-slate-950" />}>
      <ActiveTripContent />
    </Suspense>
  );
}
