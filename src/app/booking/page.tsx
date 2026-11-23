'use client';

import React, { Suspense, useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter, useSearchParams } from 'next/navigation';
import {
  ArrowLeft,
  ArrowUpDown,
  BatteryCharging,
  Check,
  Clock,
  Leaf,
  MapPin,
  Plus,
  Shield,
  Users,
  Wallet,
  WifiOff,
  X,
  Zap,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';
import type { DriverRecord } from '@/lib/types';

interface ServiceOption {
  id: string;
  name: string;
  badge?: { text: string; color: string };
  capacity: string;
  eta: string;
  originalPrice: number;
  finalPrice: number;
  isEV: boolean;
  isCarpool?: boolean;
  co2SavedGram?: number;
  ecoPoints?: number;
  description: string;
}

const ALL_SERVICES: ServiceOption[] = [
  {
    id: 'gobareng',
    name: 'GoBareng Carpool',
    badge: { text: 'Hemat 40%', color: 'bg-[#EE2737] text-white' },
    capacity: '2/3 Kursi',
    eta: '4–6 mnt',
    originalPrice: 40000,
    finalPrice: 24000,
    isEV: false,
    isCarpool: true,
    co2SavedGram: 588,
    ecoPoints: 35,
    description: 'Carpool searah maks. detour ≤10 mnt',
  },
  {
    id: 'gocar_ev',
    name: 'GoCar EV Listrik',
    badge: { text: 'Nol Emisi EV', color: 'bg-[#E6F6F4] text-[#00A88F]' },
    capacity: '4 org',
    eta: '3–5 mnt',
    originalPrice: 46000,
    finalPrice: 42000,
    isEV: true,
    co2SavedGram: 1008,
    ecoPoints: 56,
    description: 'Hyundai Ioniq 5 senyap bebas emisi knalpot',
  },
  {
    id: 'goride_ev',
    name: 'GoRide EV',
    badge: { text: '-420g CO₂', color: 'bg-[#E8F7EA] text-[#006E08]' },
    capacity: '1 org',
    eta: '2–4 mnt',
    originalPrice: 18000,
    finalPrice: 14000,
    isEV: true,
    co2SavedGram: 420,
    ecoPoints: 25,
    description: 'Motor listrik gesit & ramah lingkungan',
  },
  {
    id: 'gocar',
    name: 'GoCar Reguler',
    badge: { text: 'Diskon 6rb', color: 'bg-amber-100 text-amber-800' },
    capacity: '4 org',
    eta: '5–8 mnt',
    originalPrice: 48000,
    finalPrice: 42000,
    isEV: false,
    description: 'Mobil nyaman ber-AC untuk perjalanan pribadi',
  },
  {
    id: 'goride',
    name: 'GoRide',
    capacity: '1 org',
    eta: '2–3 mnt',
    originalPrice: 16000,
    finalPrice: 16000,
    isEV: false,
    description: 'Cepat menembus kemacetan jam sibuk',
  },
];

function BookingContent() {
  const router = useRouter();
  const searchParams = useSearchParams();

  const [pickupLocation, setPickupLocation] = useState('Jl. Fatmawati Raya No. 42 (Rumah)');
  const [dropoffLocation, setDropoffLocation] = useState(
    searchParams.get('dest') || 'SCBD Tower 2, Sudirman (Kantor)'
  );
  const [evFilterOnly, setEvFilterOnly] = useState(searchParams.get('ev') === '1');
  const [extraStop, setExtraStop] = useState<string | null>(null);
  const [selectedService, setSelectedService] = useState<string>(
    searchParams.get('service') || (searchParams.get('ev') === '1' ? 'gocar_ev' : 'gobareng')
  );
  const [promoApplied, setPromoApplied] = useState(true);
  const [matchedDrivers, setMatchedDrivers] = useState<DriverRecord[]>([]);

  useEffect(() => {
    fetch(`/api/v2/drivers?evOnly=${evFilterOnly ? 'true' : 'false'}`)
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data?.drivers) {
          setMatchedDrivers(data.drivers);
        }
      })
      .catch(() => {});
  }, [evFilterOnly]);

  const visibleServices = evFilterOnly
    ? ALL_SERVICES.filter((s) => s.isEV || s.isCarpool)
    : ALL_SERVICES;

  const activeService =
    visibleServices.find((s) => s.id === selectedService) || visibleServices[0];

  const finalDisplayFare = Math.max(
    10000,
    activeService.finalPrice - (promoApplied ? 2000 : 0) + (extraStop ? 4000 : 0)
  );

  const handleConfirm = () => {
    if (activeService.id === 'gobareng') {
      router.push(
        `/gobareng?origin=${encodeURIComponent(pickupLocation)}&dest=${encodeURIComponent(
          dropoffLocation
        )}&ev=${evFilterOnly ? '1' : '0'}`
      );
      return;
    }

    const power = activeService.isEV ? 'EV' : 'CARPOOL';
    router.push(
      `/trip?service=${encodeURIComponent(activeService.name)}&power=${power}&fare=${finalDisplayFare}&dest=${encodeURIComponent(
        dropoffLocation
      )}`
    );
  };

  return (
    <MobileShell activeScreenId="SCR-02">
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
            SCR-02 • FR-14 / FR-16
          </span>
          <h1 className="text-xs font-black text-[#141B2B] mt-0.5">
            Pemesanan &amp; Pilih Layanan
          </h1>
        </div>

        <Link
          href="/offline-mode"
          title="Sinyal Lemah? Pindah ke Mode Lite"
          className="w-8 h-8 rounded-full bg-amber-50 border border-amber-200 text-amber-700 flex items-center justify-center"
        >
          <WifiOff className="w-4 h-4" />
        </Link>
      </header>

      <div className="flex-1 p-4 space-y-3.5 overflow-y-auto">
        {/* Route Card with Multi-Stop (max 3 stops) */}
        <section className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs space-y-3">
          <div className="flex items-start gap-2.5">
            <div className="flex flex-col items-center pt-2">
              <span className="w-3 h-3 rounded-full bg-[#00AA13] border-2 border-white shadow" />
              <span className="w-0.5 h-8 bg-zinc-200 my-0.5" />
              {extraStop !== null && (
                <>
                  <span className="w-3 h-3 rounded-full bg-[#F59E0B] border-2 border-white shadow" />
                  <span className="w-0.5 h-8 bg-zinc-200 my-0.5" />
                </>
              )}
              <span className="w-3 h-3 rounded-full bg-[#EE2737] border-2 border-white shadow" />
            </div>

            <div className="flex-1 space-y-2 min-w-0">
              <div>
                <label className="text-[9px] font-bold text-zinc-400 uppercase tracking-wider block">
                  Titik Jemput
                </label>
                <input
                  type="text"
                  value={pickupLocation}
                  onChange={(e) => setPickupLocation(e.target.value)}
                  className="w-full text-xs font-bold text-zinc-900 bg-transparent border-b border-zinc-100 focus:outline-none focus:border-[#00AA13] pb-1 truncate"
                />
              </div>

              {extraStop !== null && (
                <div className="flex items-center gap-1.5">
                  <div className="flex-1 min-w-0">
                    <label className="text-[9px] font-bold text-amber-600 uppercase tracking-wider block">
                      Singgah Antara (Maks Tunggu 5 Mnt)
                    </label>
                    <input
                      type="text"
                      value={extraStop}
                      onChange={(e) => setExtraStop(e.target.value)}
                      className="w-full text-xs font-bold text-zinc-900 bg-amber-50/50 border-b border-amber-200 focus:outline-none focus:border-amber-500 pb-1 truncate"
                    />
                  </div>
                  <button
                    type="button"
                    onClick={() => setExtraStop(null)}
                    className="w-6 h-6 rounded-full bg-zinc-100 text-zinc-500 flex items-center justify-center shrink-0 cursor-pointer"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                </div>
              )}

              <div>
                <label className="text-[9px] font-bold text-zinc-400 uppercase tracking-wider block">
                  Tujuan Akhir
                </label>
                <input
                  type="text"
                  value={dropoffLocation}
                  onChange={(e) => setDropoffLocation(e.target.value)}
                  className="w-full text-xs font-bold text-zinc-900 bg-transparent focus:outline-none focus:border-[#00AA13] pt-0.5 truncate"
                />
              </div>
            </div>

            <button
              type="button"
              onClick={() => {
                const tmp = pickupLocation;
                setPickupLocation(dropoffLocation);
                setDropoffLocation(tmp);
              }}
              title="Tukar Jemput & Tujuan"
              className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 flex items-center justify-center text-zinc-600 shrink-0 cursor-pointer"
            >
              <ArrowUpDown className="w-4 h-4" />
            </button>
          </div>

          <div className="pt-2 border-t border-zinc-100 flex items-center justify-between gap-2 text-[11px]">
            <span className="inline-flex items-center gap-1 text-zinc-600 font-semibold">
              <MapPin className="w-3.5 h-3.5 text-[#00AA13]" /> 8.4 km • ~18–22 mnt
            </span>
            {extraStop === null ? (
              <button
                type="button"
                onClick={() => setExtraStop('Daycare Bintang Kecil, Cilandak')}
                className="inline-flex items-center gap-1 text-[10px] font-extrabold text-[#0081A0] bg-sky-50 hover:bg-sky-100 px-2.5 py-1 rounded-full cursor-pointer"
              >
                <Plus className="w-3 h-3" /> Tambah Singgah
              </button>
            ) : (
              <Link
                href="/commute/configure"
                className="text-[10px] font-bold text-[#0081A0] hover:underline"
              >
                Simpan ke GoCommute →
              </Link>
            )}
          </div>
        </section>

        {/* FR-16 EV Fleet Filter Switch */}
        <section
          className={`rounded-2xl p-3 border transition-all flex items-center justify-between gap-3 ${
            evFilterOnly
              ? 'bg-[#E6F6F4] border-[#00A88F] shadow-xs'
              : 'bg-white border-zinc-200/80'
          }`}
        >
          <div className="flex items-center gap-2.5 min-w-0">
            <div
              className={`w-9 h-9 rounded-xl flex items-center justify-center shrink-0 ${
                evFilterOnly ? 'bg-[#00A88F] text-white' : 'bg-[#E6F6F4] text-[#00A88F]'
              }`}
            >
              <BatteryCharging className="w-5 h-5" />
            </div>
            <div className="min-w-0">
              <div className="flex items-center gap-1.5">
                <h2 className="text-xs font-extrabold text-[#141B2B]">
                  Filter Armada Listrik (EV)
                </h2>
                <span className="text-[9px] font-black bg-emerald-100 text-emerald-800 px-1.5 py-0.5 rounded">
                  FR-16
                </span>
              </div>
              <p className="text-[10px] text-zinc-600 truncate">
                {evFilterOnly
                  ? `Hanya driver EV tersedia (${matchedDrivers.length} armada EV aktif)`
                  : 'Aktifkan untuk hanya mencocokkan kendaraan listrik EV'}
              </p>
            </div>
          </div>

          <button
            type="button"
            role="switch"
            aria-checked={evFilterOnly}
            onClick={() => {
              const next = !evFilterOnly;
              setEvFilterOnly(next);
              if (next && !['gocar_ev', 'goride_ev', 'gobareng'].includes(selectedService)) {
                setSelectedService('gocar_ev');
              }
            }}
            className={`w-11 h-6 rounded-full p-0.5 transition-colors shrink-0 cursor-pointer ${
              evFilterOnly ? 'bg-[#00A88F]' : 'bg-zinc-300'
            }`}
          >
            <div
              className={`w-5 h-5 rounded-full bg-white shadow transition-transform ${
                evFilterOnly ? 'translate-x-5' : 'translate-x-0'
              }`}
            />
          </button>
        </section>

        {/* Live Matched Driver Preview when EV Filter is ON */}
        {evFilterOnly && matchedDrivers.length > 0 && (
          <div className="bg-emerald-50/90 border border-emerald-200 rounded-xl px-3 py-2 flex items-center justify-between text-[10px]">
            <span className="font-bold text-emerald-900 flex items-center gap-1">
              <Zap className="w-3.5 h-3.5 text-[#00A88F]" />
              Armada EV Terdekat: {matchedDrivers[0].name} ({matchedDrivers[0].vehicle_model})
            </span>
            <span className="font-mono font-bold text-emerald-700">
              {matchedDrivers[0].distance_km} km
            </span>
          </div>
        )}

        {/* Service Option Cards */}
        <section className="space-y-2">
          <div className="flex items-center justify-between">
            <h3 className="text-[11px] font-black text-zinc-600 uppercase tracking-wider">
              Rekomendasi Armada ({visibleServices.length})
            </h3>
            <span className="text-[10px] text-zinc-400 font-semibold">
              Tarif transparan anti-kejutan
            </span>
          </div>

          {visibleServices.map((item) => {
            const isSelected = activeService.id === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setSelectedService(item.id)}
                className={`w-full text-left rounded-2xl p-3.5 border transition-all flex items-center justify-between gap-3 cursor-pointer ${
                  isSelected
                    ? 'bg-[#E8F7EA]/70 border-[#00AA13] ring-1 ring-[#00AA13] shadow-xs'
                    : 'bg-white border-zinc-200/80 hover:border-zinc-300'
                }`}
              >
                <div className="flex items-center gap-3 min-w-0">
                  <div
                    className={`w-11 h-11 rounded-2xl flex items-center justify-center shrink-0 ${
                      item.isCarpool
                        ? 'bg-[#E6F6F4] text-[#00A88F]'
                        : item.isEV
                          ? 'bg-[#E8F7EA] text-[#00AA13]'
                          : 'bg-zinc-100 text-zinc-700'
                    }`}
                  >
                    {item.isCarpool ? (
                      <Users className="w-5 h-5" />
                    ) : item.isEV ? (
                      <Zap className="w-5 h-5" />
                    ) : (
                      <MapPin className="w-5 h-5" />
                    )}
                  </div>

                  <div className="min-w-0">
                    <div className="flex items-center gap-1.5 flex-wrap">
                      <span className="text-xs font-extrabold text-[#141B2B]">
                        {item.isCarpool && evFilterOnly ? 'GoBareng EV Carpool' : item.name}
                      </span>
                      {item.badge && (
                        <span
                          className={`text-[9px] font-extrabold px-1.5 py-0.5 rounded-full ${item.badge.color}`}
                        >
                          {item.badge.text}
                        </span>
                      )}
                    </div>

                    <div className="text-[10px] text-zinc-500 font-medium mt-0.5 flex items-center gap-1.5">
                      <span className="inline-flex items-center gap-0.5">
                        <Clock className="w-3 h-3" /> {item.eta}
                      </span>
                      <span>•</span>
                      <span>{item.capacity}</span>
                    </div>

                    {item.ecoPoints && (
                      <div className="text-[10px] font-bold text-[#00A88F] mt-0.5 inline-flex items-center gap-1">
                        <Leaf className="w-3 h-3" /> -{item.co2SavedGram}g CO₂ • +{item.ecoPoints} Eco-Points
                      </div>
                    )}
                  </div>
                </div>

                <div className="text-right shrink-0 tabular-nums">
                  <div className="text-sm font-black text-[#141B2B]">
                    Rp {item.finalPrice.toLocaleString('id-ID')}
                  </div>
                  {item.originalPrice > item.finalPrice && (
                    <div className="text-[10px] line-through text-zinc-400 font-semibold">
                      Rp {item.originalPrice.toLocaleString('id-ID')}
                    </div>
                  )}
                </div>
              </button>
            );
          })}
        </section>
      </div>

      {/* Sticky Checkout Footer */}
      <footer className="sticky bottom-0 bg-white border-t border-zinc-200/80 p-4 space-y-2.5 shadow-[0_-8px_24px_rgba(17,24,39,0.08)]">
        <div className="flex items-center justify-between text-xs">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-full bg-sky-50 text-[#0081A0] flex items-center justify-center">
              <Wallet className="w-4 h-4" />
            </div>
            <div>
              <div className="font-extrabold text-[#141B2B] flex items-center gap-1.5">
                GoPay
                <span className="text-[9px] font-bold text-[#00880C] bg-[#E8F7EA] px-1.5 py-0.5 rounded">
                  Saldo Cukup
                </span>
              </div>
              <div className="text-[10px] text-zinc-500 tabular-nums">Rp 184.500</div>
            </div>
          </div>

          <button
            type="button"
            onClick={() => setPromoApplied(!promoApplied)}
            className={`text-[10px] font-extrabold px-3 py-1.5 rounded-full flex items-center gap-1 cursor-pointer transition-colors ${
              promoApplied
                ? 'bg-[#E8F7EA] text-[#00880C] border border-emerald-200'
                : 'bg-zinc-100 text-zinc-600'
            }`}
          >
            {promoApplied && <Check className="w-3 h-3" />}
            {promoApplied ? 'Voucher -Rp 2.000' : '+ Pakai Voucher'}
          </button>
        </div>

        <button
          type="button"
          onClick={handleConfirm}
          className="w-full h-12 px-5 bg-[#00AA13] hover:bg-[#00880C] active:scale-[0.98] text-white font-extrabold text-xs rounded-full shadow-lg flex items-center justify-between transition-all cursor-pointer"
        >
          <span>
            Pesan {activeService.isCarpool && evFilterOnly ? 'GoBareng EV' : activeService.name}
          </span>
          <span className="text-sm font-black tabular-nums">
            Rp {finalDisplayFare.toLocaleString('id-ID')}
          </span>
        </button>

        <p className="text-[9px] text-center text-zinc-400 flex items-center justify-center gap-1">
          <Shield className="w-3 h-3 text-[#00AA13]" />
          Dilindungi GoSafe AES-256 &amp; Deteksi Deviasi Rute Otomatis
        </p>
      </footer>
    </MobileShell>
  );
}

export default function BookingPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-slate-950" />}>
      <BookingContent />
    </Suspense>
  );
}
