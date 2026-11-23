'use client';

import React, { useEffect, useRef, useState } from 'react';
import { ShieldAlert } from 'lucide-react';
import type { SafetyTriggerType } from '@/lib/types';

interface RouteDeviationModalProps {
  isOpen: boolean;
  triggerType: SafetyTriggerType;
  deviationDistanceKm?: number;
  stopMinutes?: number;
  initialSeconds?: number;
  isSubmitting?: boolean;
  onSafe: () => void;
  onConfirmSOS: () => void;
}

export function RouteDeviationModal({
  isOpen,
  triggerType,
  deviationDistanceKm = 1.2,
  stopMinutes = 6,
  initialSeconds = 10,
  isSubmitting = false,
  onSafe,
  onConfirmSOS,
}: RouteDeviationModalProps) {
  const [secondsLeft, setSecondsLeft] = useState(initialSeconds);
  const autoFiredRef = useRef(false);

  useEffect(() => {
    if (!isOpen) {
      autoFiredRef.current = false;
      return;
    }

    setSecondsLeft(initialSeconds);
    const interval = setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev <= 1) {
          clearInterval(interval);
          if (!autoFiredRef.current) {
            autoFiredRef.current = true;
            onConfirmSOS();
          }
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(interval);
  }, [isOpen, initialSeconds, onConfirmSOS]);

  if (!isOpen) return null;

  const isStopAnomaly = triggerType === 'STOP';
  const isManualSos = triggerType === 'SOS';

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label="Modal Peringatan GoSafe SOS"
      className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-end sm:items-center justify-center p-4"
    >
      <div className="w-full max-w-[368px] bg-white rounded-3xl p-5 shadow-2xl text-center border-t-4 border-[#EE2737]">
        {/* Countdown Timer Glow */}
        <div className="mx-auto w-20 h-20 rounded-full bg-red-50 border-2 border-[#EE2737] flex flex-col items-center justify-center animate-timer-glow mb-3">
          <span className="text-2xl font-black text-[#EE2737] font-mono tabular-nums leading-none">
            {String(secondsLeft).padStart(2, '0')}
          </span>
          <span className="text-[9px] text-zinc-500 uppercase tracking-widest font-extrabold mt-1">
            Detik
          </span>
        </div>

        <div className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-red-100 text-[#EE2737] text-[10px] font-black uppercase mb-1.5">
          <span className="w-2 h-2 rounded-full bg-[#EE2737] animate-ping" />
          SCR-04 • {isStopAnomaly ? 'Berhenti Anomali > 5 Mnt' : isManualSos ? 'Konfirmasi Darurat SOS' : 'Deviasi Rute > 1 KM'}
        </div>

        <h3 className="text-base font-extrabold text-zinc-900 leading-snug">
          {isStopAnomaly
            ? 'Kendaraan Berhenti Tak Wajar Terdeteksi!'
            : isManualSos
              ? 'Aktifkan Bantuan Darurat GoSafe?'
              : 'Kendaraan Menyimpang dari Rute Acuan!'}
        </h3>

        <p className="text-[11px] text-zinc-600 mt-1.5 mb-4 leading-relaxed">
          {isStopAnomaly ? (
            <>
              Kendaraan berhenti di luar titik macet selama{' '}
              <strong className="text-[#EE2737] font-bold">{stopMinutes} menit</strong>.
            </>
          ) : isManualSos ? (
            <>
              Satgas GoSafe 24/7 dan kontak darurat akan segera menerima tautan{' '}
              <strong className="text-zinc-900">Live Guardian</strong> serta rekaman audio AES-256.
            </>
          ) : (
            <>
              Terdeteksi penyimpangan{' '}
              <strong className="text-[#EE2737] font-bold">+{deviationDistanceKm.toFixed(1)} km</strong> dari
              jalur rencana.
            </>
          )}{' '}
          Otomatis tereskalasi dalam{' '}
          <span className="font-bold text-[#EE2737] tabular-nums">{secondsLeft} detik</span>.
        </p>

        <div className="space-y-2.5">
          <button
            type="button"
            disabled={isSubmitting}
            onClick={onConfirmSOS}
            className="w-full h-12 px-4 bg-[#EE2737] hover:bg-red-700 active:scale-[0.98] disabled:opacity-60 text-white font-extrabold text-xs rounded-full shadow-lg transition-all flex items-center justify-center gap-2 cursor-pointer"
          >
            <ShieldAlert className="w-4 h-4" />
            {isSubmitting ? 'Mengirim Tiket Satgas (<3 dtk)...' : 'Aktifkan SOS & Hubungi Satgas Sekarang'}
          </button>

          <button
            type="button"
            disabled={isSubmitting}
            onClick={onSafe}
            className="w-full h-11 px-4 bg-zinc-100 hover:bg-zinc-200 active:scale-[0.98] text-zinc-700 font-bold text-xs rounded-full transition-all cursor-pointer"
          >
            Saya Aman, Lanjutkan Perjalanan
          </button>
        </div>

        <p className="text-[9px] text-zinc-400 mt-3 leading-relaxed">
          Rekaman audio dienkripsi <strong>AES-256-GCM</strong> dan otomatis dihapus setelah 30 hari (UU PDP).
        </p>
      </div>
    </div>
  );
}
