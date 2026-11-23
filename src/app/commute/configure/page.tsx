'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import {
  ArrowLeft,
  CheckCircle2,
  Clock,
  Plus,
  Route,
  Save,
  Star,
  Trash2,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';
import type { CommuteSubscriptionRecord, DriverRecord } from '@/lib/types';

interface WaypointForm {
  addressLabel: string;
  waitLimitSec: number;
}

export default function CommuteConfigurePage() {
  const router = useRouter();
  const [subId, setSubId] = useState<string>('sub-commute-001');
  const [scheduleCron, setScheduleCron] = useState('30 7 * * 1-5');
  const [fixedFareCap, setFixedFareCap] = useState(22000);
  const [waypoints, setWaypoints] = useState<WaypointForm[]>([
    { addressLabel: 'Jl. Fatmawati Raya No. 42 (Rumah)', waitLimitSec: 300 },
    { addressLabel: 'Daycare Bintang Kecil, Cilandak', waitLimitSec: 300 },
    { addressLabel: 'SCBD Tower 2, Sudirman (Kantor)', waitLimitSec: 300 },
  ]);
  const [drivers, setDrivers] = useState<DriverRecord[]>([]);
  const [selectedDriverId, setSelectedDriverId] = useState<string | null>('drv-bambang-001');
  const [isSaving, setIsSaving] = useState(false);
  const [savedBanner, setSavedBanner] = useState<string | null>(null);

  useEffect(() => {
    fetch('/api/v2/commute/subscriptions')
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data?.drivers) setDrivers(data.drivers);
        const first: CommuteSubscriptionRecord | undefined = data?.subscriptions?.[0];
        if (first) {
          setSubId(first.sub_id);
          setScheduleCron(first.schedule_cron);
          setFixedFareCap(first.fixed_fare_cap);
          setSelectedDriverId(first.preferred_driver_id);
          if (first.waypoints && first.waypoints.length > 0) {
            setWaypoints(
              first.waypoints.map((w) => ({
                addressLabel: w.address_label,
                waitLimitSec: w.wait_limit_sec,
              }))
            );
          }
        }
      })
      .catch(() => {});
  }, []);

  const handleAddStop = () => {
    if (waypoints.length >= 3) return;
    setWaypoints((prev) => [
      ...prev,
      { addressLabel: 'Stasiun MRT Senayan', waitLimitSec: 300 },
    ]);
  };

  const handleRemoveStop = (index: number) => {
    if (waypoints.length <= 1) return;
    setWaypoints((prev) => prev.filter((_, idx) => idx !== index));
  };

  const handleSave = async () => {
    setIsSaving(true);
    setSavedBanner(null);
    try {
      const res = await fetch(`/api/v2/commute/subscriptions/${subId}`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          scheduleCron,
          fixedFareCap,
          preferredDriverId: selectedDriverId,
          waypoints: waypoints.map((wp, idx) => ({
            sequenceOrder: idx + 1,
            addressLabel: wp.addressLabel.trim() || `Titik ${idx + 1}`,
            waitLimitSec: wp.waitLimitSec,
          })),
        }),
      });
      if (res.ok) {
        setSavedBanner('Konfigurasi rute Multi-Stop & Driver Favorit tersimpan ke database!');
        setTimeout(() => router.push('/commute'), 850);
      }
    } finally {
      setIsSaving(false);
    }
  };

  const stopLabels = ['A', 'B', 'C'];
  const stopColors = ['bg-[#00AA13]', 'bg-[#F59E0B]', 'bg-[#141B2B]'];

  return (
    <MobileShell activeScreenId="SCR-09">
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 h-14 border-b border-zinc-200/70 flex items-center justify-between">
        <button
          type="button"
          onClick={() => router.push('/commute')}
          className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 flex items-center justify-center text-zinc-700 cursor-pointer"
        >
          <ArrowLeft className="w-4 h-4" />
        </button>

        <div className="text-center">
          <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
            SCR-09 • FR-15 Multi-Stop
          </span>
          <h1 className="text-xs font-black text-[#141B2B] mt-0.5">
            Rute Multi-Stop &amp; Driver Favorit
          </h1>
        </div>

        <div className="w-8 h-8 rounded-full bg-sky-50 text-[#0081A0] flex items-center justify-center">
          <Route className="w-4 h-4" />
        </div>
      </header>

      <div className="flex-1 p-4 space-y-4 overflow-y-auto">
        {/* Multi-Stop Form (1 to 3 stops strictly enforced) */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-3">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-xs font-black text-[#141B2B] uppercase tracking-wider">
                Titik Singgah Komuter (1–3 Titik)
              </h2>
              <p className="text-[10px] text-zinc-500">
                Batas tunggu standar 5 menit (300 dtk) per titik singgah
              </p>
            </div>
            <span className="text-[10px] font-extrabold text-[#0081A0] bg-sky-50 px-2 py-0.5 rounded-full">
              {waypoints.length} / 3 Titik
            </span>
          </div>

          <div className="space-y-3">
            {waypoints.map((wp, idx) => (
              <div key={idx} className="flex items-start gap-2.5">
                <div className="flex flex-col items-center mt-2">
                  <span
                    className={`w-5 h-5 rounded-full text-white text-[10px] font-black flex items-center justify-center ${
                      stopColors[idx] || 'bg-zinc-700'
                    }`}
                  >
                    {stopLabels[idx]}
                  </span>
                  {idx < waypoints.length - 1 && <span className="w-0.5 h-8 bg-zinc-200 mt-1" />}
                </div>

                <div className="flex-1 space-y-1">
                  <div className="flex items-center justify-between">
                    <label className="text-[10px] font-bold text-zinc-500">
                      {idx === 0
                        ? 'Titik 1 — Jemput Awal'
                        : idx === waypoints.length - 1
                          ? `Titik ${idx + 1} — Tujuan Akhir`
                          : `Titik ${idx + 1} — Singgah Antara`}
                    </label>
                    <span className="text-[9px] font-mono text-zinc-400 inline-flex items-center gap-0.5">
                      <Clock className="w-2.5 h-2.5" /> {wp.waitLimitSec}s
                    </span>
                  </div>
                  <div className="flex items-center gap-1.5">
                    <input
                      type="text"
                      value={wp.addressLabel}
                      onChange={(e) => {
                        const val = e.target.value;
                        setWaypoints((prev) =>
                          prev.map((item, i) => (i === idx ? { ...item, addressLabel: val } : item))
                        );
                      }}
                      className="flex-1 bg-[#F7F9FA] border border-zinc-200 rounded-xl px-3 py-2 text-xs font-semibold text-zinc-900 focus:outline-none focus:border-[#0081A0]"
                    />
                    {waypoints.length > 1 && (
                      <button
                        type="button"
                        onClick={() => handleRemoveStop(idx)}
                        className="w-8 h-8 rounded-xl bg-red-50 text-[#EE2737] flex items-center justify-center shrink-0 cursor-pointer"
                        title="Hapus titik"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>

          {waypoints.length < 3 && (
            <button
              type="button"
              onClick={handleAddStop}
              className="w-full py-2 border border-dashed border-sky-300 bg-sky-50/50 hover:bg-sky-50 text-[#0081A0] rounded-xl text-xs font-extrabold flex items-center justify-center gap-1 cursor-pointer"
            >
              <Plus className="w-4 h-4" /> Tambah Titik Singgah (Maks 3)
            </button>
          )}
        </section>

        {/* Anti-Surge Fare Cap & Schedule */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-3">
          <h2 className="text-xs font-black text-[#141B2B] uppercase tracking-wider">
            Jadwal &amp; Kunci Tarif Anti-Surge
          </h2>

          <div className="grid grid-cols-2 gap-2.5">
            <div>
              <label className="text-[10px] font-bold text-zinc-500 block mb-1">
                Jadwal Cron Rutin
              </label>
              <select
                value={scheduleCron}
                onChange={(e) => setScheduleCron(e.target.value)}
                className="w-full bg-[#F7F9FA] border border-zinc-200 rounded-xl px-2.5 py-2 text-xs font-bold text-zinc-800"
              >
                <option value="30 7 * * 1-5">07:30 WIB (Sen–Jum)</option>
                <option value="0 7 * * 1-5">07:00 WIB (Sen–Jum)</option>
                <option value="45 17 * * 1-5">17:45 WIB (Sen–Jum)</option>
              </select>
            </div>

            <div>
              <label className="text-[10px] font-bold text-zinc-500 block mb-1">
                Batas Tarif (Fixed Cap)
              </label>
              <select
                value={fixedFareCap}
                onChange={(e) => setFixedFareCap(Number(e.target.value))}
                className="w-full bg-[#F7F9FA] border border-zinc-200 rounded-xl px-2.5 py-2 text-xs font-bold text-zinc-800 tabular-nums"
              >
                <option value={18000}>Rp 18.000 (GoRide/Bareng)</option>
                <option value={22000}>Rp 22.000 (SCBD Pass)</option>
                <option value={42000}>Rp 42.000 (GoCar Multi-Stop)</option>
              </select>
            </div>
          </div>
        </section>

        {/* Favorite 5.0 Driver Priority */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-2.5">
          <div>
            <h2 className="text-xs font-black text-[#141B2B] uppercase tracking-wider flex items-center gap-1.5">
              <Star className="w-3.5 h-3.5 text-amber-500 fill-amber-400" />
              Prioritaskan Driver Favorit
            </h2>
            <p className="text-[10px] text-zinc-500 mt-0.5">
              Jendela penawaran eksklusif 10 detik pertama untuk driver rating 5.0 dalam radius 3 km.
            </p>
          </div>

          <div className="space-y-2">
            {drivers.map((drv) => {
              const selected = selectedDriverId === drv.driver_id;
              return (
                <button
                  key={drv.driver_id}
                  type="button"
                  onClick={() => setSelectedDriverId(selected ? null : drv.driver_id)}
                  className={`w-full text-left p-2.5 rounded-xl border flex items-center justify-between transition-all cursor-pointer ${
                    selected
                      ? 'bg-sky-50 border-[#0081A0] ring-1 ring-[#0081A0]'
                      : 'bg-[#F7F9FA] border-zinc-200 hover:border-zinc-300'
                  }`}
                >
                  <div className="flex items-center gap-2.5">
                    <div className="w-9 h-9 rounded-full bg-[#141B2B] text-white font-black text-xs flex items-center justify-center">
                      {drv.initials}
                    </div>
                    <div>
                      <div className="text-xs font-extrabold text-[#141B2B] flex items-center gap-1.5">
                        {drv.name}
                        {drv.vehicle_type === 'EV' && (
                          <span className="text-[8px] font-black bg-[#E6F6F4] text-[#00A88F] px-1.5 py-0.5 rounded">
                            EV
                          </span>
                        )}
                      </div>
                      <div className="text-[10px] text-zinc-500">
                        ★ {drv.rating.toFixed(2)} • {drv.vehicle_model} • {drv.distance_km} km
                      </div>
                    </div>
                  </div>
                  <span
                    className={`w-5 h-5 rounded-full border-2 flex items-center justify-center ${
                      selected ? 'bg-[#0081A0] border-[#0081A0] text-white' : 'border-zinc-300'
                    }`}
                  >
                    {selected && <CheckCircle2 className="w-3.5 h-3.5" />}
                  </span>
                </button>
              );
            })}
          </div>
        </section>
      </div>

      <footer className="sticky bottom-0 bg-white border-t border-zinc-200/80 p-4 space-y-2 shadow-[0_-8px_24px_rgba(17,24,39,0.08)]">
        {savedBanner && (
          <div className="bg-[#E8F7EA] border border-emerald-200 text-[#006E08] text-[11px] font-bold px-3 py-2 rounded-xl text-center">
            ✓ {savedBanner}
          </div>
        )}
        <button
          type="button"
          disabled={isSaving}
          onClick={handleSave}
          className="w-full h-12 bg-[#0081A0] hover:bg-sky-800 disabled:opacity-60 text-white font-extrabold text-xs rounded-full shadow-lg flex items-center justify-center gap-2 cursor-pointer"
        >
          <Save className="w-4 h-4" />
          {isSaving ? 'Menyimpan...' : 'Simpan Konfigurasi Jadwal Komuter'}
        </button>
      </footer>
    </MobileShell>
  );
}
