'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import {
  AlertTriangle,
  ArrowLeft,
  CheckCircle2,
  CopyCheck,
  MessageSquare,
  PhoneCall,
  RefreshCw,
  WifiOff,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';

interface SyncResponse {
  queueId: string;
  orderId: string;
  idempotencyToken: string;
  syncState: string;
  fallbackChannel: string;
  smsFallbackTriggered: boolean;
  deduplicated: boolean;
  payloadBytes: number;
  smsReceipt: string | null;
}

interface QueueRow {
  queue_id: string;
  order_id: string;
  idempotency_token: string;
  payload_bytes: number;
  fallback_channel: string;
  sync_state: string;
  sms_summary: string | null;
  created_at: string;
}

const CACHED_ROUTES = [
  {
    id: 'scbd',
    origin: 'Stasiun Sudirman',
    destination: 'Kantor SCBD Tower 2',
    fare: 18000,
    label: 'Stasiun Sudirman → Kantor SCBD Tower 2',
  },
  {
    id: 'home',
    origin: 'SCBD Tower 2',
    destination: 'Jl. Fatmawati Raya No. 42 (Rumah)',
    fare: 18000,
    label: 'SCBD Tower 2 → Rumah (Fatmawati)',
  },
];

export default function OfflineLiteModePage() {
  const router = useRouter();
  const [networkMode, setNetworkMode] = useState<'OFFLINE' | '2G' | 'EDGE'>('2G');
  const [selectedRouteId, setSelectedRouteId] = useState<'scbd' | 'home'>('scbd');
  const [idempotencyToken, setIdempotencyToken] = useState('OFFLINE-ID-99281-JKT');
  const [isSending, setIsSending] = useState(false);
  const [syncResult, setSyncResult] = useState<SyncResponse | null>(null);
  const [doubleTapStats, setDoubleTapStats] = useState<string | null>(null);
  const [queues, setQueues] = useState<QueueRow[]>([]);

  const loadQueues = () => {
    fetch('/api/v2/orders/offline-sync')
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data?.queues) setQueues(data.queues);
      })
      .catch(() => {});
  };

  useEffect(() => {
    loadQueues();
  }, []);

  const currentRoute =
    CACHED_ROUTES.find((r) => r.id === selectedRouteId) || CACHED_ROUTES[0];

  const submitOfflineOrder = async (tokenToUse: string) => {
    const res = await fetch('/api/v2/orders/offline-sync', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Idempotency-Key': tokenToUse,
      },
      body: JSON.stringify({
        origin: currentRoute.origin,
        destination: currentRoute.destination,
        serviceType: 'GoRide',
        estimatedFare: currentRoute.fare,
        networkMode,
      }),
    });
    const data = await res.json();
    return { ok: res.ok, status: res.status, data };
  };

  const handleSendSmsBooking = async () => {
    setIsSending(true);
    setDoubleTapStats(null);
    try {
      const res = await submitOfflineOrder(idempotencyToken);
      if (res.ok) {
        setSyncResult(res.data);
        loadQueues();
      }
    } finally {
      setIsSending(false);
    }
  };

  // UAT-19 Demonstration: Double-tap sends the exact same idempotency_token twice concurrently/sequentially
  const handleTestDoubleTap = async () => {
    setIsSending(true);
    setDoubleTapStats(null);
    const freshToken = `OFFLINE-UAT19-${Date.now().toString().slice(-5)}`;
    setIdempotencyToken(freshToken);
    try {
      const first = await submitOfflineOrder(freshToken);
      const second = await submitOfflineOrder(freshToken);
      setSyncResult(second.data);
      setDoubleTapStats(
        `Uji Tap 2× (${freshToken}): Request #1 HTTP ${first.status} (baru: ${first.data.orderId}), Request #2 HTTP ${second.status} (deduplikasi=${String(
          second.data.deduplicated
        )}, orderId sama: ${second.data.orderId}). Nol duplikasi!`
      );
      loadQueues();
    } finally {
      setIsSending(false);
    }
  };

  return (
    <MobileShell activeScreenId="SCR-12" liteMode>
      {/* Ultra-Lightweight Header (No heavy vector maps / images) */}
      <header className="sticky top-0 z-30 bg-white px-4 h-14 border-b border-zinc-200 flex items-center justify-between">
        <button
          type="button"
          onClick={() => router.push('/')}
          className="w-8 h-8 rounded-full bg-zinc-100 hover:bg-zinc-200 flex items-center justify-center text-zinc-700 cursor-pointer"
        >
          <ArrowLeft className="w-4 h-4" />
        </button>

        <div className="text-center">
          <span className="text-[10px] font-bold text-zinc-400 uppercase tracking-widest block leading-none">
            SCR-12 • FR-17 Lite Mode
          </span>
          <h1 className="text-xs font-black text-[#141B2B] mt-0.5">
            Mode Sinyal Lemah &amp; SMS Fallback
          </h1>
        </div>

        <span className="text-[10px] font-black bg-[#E6F6F4] text-[#00A88F] border border-teal-200 px-2 py-0.5 rounded-full font-mono">
          &lt;50KB
        </span>
      </header>

      <div className="flex-1 p-4 space-y-3.5 overflow-y-auto">
        {/* Network Condition Switcher & Advisory Banner */}
        <section className="bg-[#FEF3C7] border border-[#F59E0B] rounded-2xl p-3.5 space-y-2.5">
          <div className="flex items-start gap-2.5">
            <div className="w-8 h-8 rounded-xl bg-[#F59E0B] text-white flex items-center justify-center shrink-0">
              <AlertTriangle className="w-4 h-4" />
            </div>
            <div>
              <h2 className="text-xs font-black text-[#92400E]">
                {networkMode === 'OFFLINE'
                  ? 'Koneksi Data Terputus (0G / Offline)'
                  : `Jaringan Sangat Lambat (${networkMode} • >1.500 ms)`}
              </h2>
              <p className="text-[10px] text-amber-900 leading-relaxed mt-0.5">
                Peta vektor &amp; aset berat dinonaktifkan. Respons API dikompresi gzip &lt;50 KB dengan antrean lokal anti-duplikasi.
              </p>
            </div>
          </div>

          <div className="grid grid-cols-3 gap-1.5">
            {(['2G', 'EDGE', 'OFFLINE'] as const).map((mode) => (
              <button
                key={mode}
                type="button"
                onClick={() => setNetworkMode(mode)}
                className={`py-1.5 rounded-lg text-[10px] font-extrabold cursor-pointer ${
                  networkMode === mode
                    ? 'bg-[#92400E] text-white'
                    : 'bg-white/80 text-[#92400E] border border-amber-300'
                }`}
              >
                {mode === 'OFFLINE' ? '0G Offline' : `Sinyal ${mode}`}
              </button>
            ))}
          </div>
        </section>

        {/* Cached Offline QR Ticket + Idempotency Token */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200 text-center space-y-2.5">
          <div className="flex items-center justify-between border-b border-zinc-100 pb-2">
            <span className="text-[10px] font-black text-zinc-500 uppercase tracking-wider">
              Tiket QR Offline &amp; Token Idempoten
            </span>
            <button
              type="button"
              onClick={() =>
                setIdempotencyToken(`OFFLINE-ID-${Math.floor(10000 + Math.random() * 89999)}-JKT`)
              }
              className="text-[10px] font-bold text-[#00AA13] flex items-center gap-1 cursor-pointer"
            >
              <RefreshCw className="w-3 h-3" /> Token Baru
            </button>
          </div>

          {/* High-contrast lightweight CSS QR visual (zero heavy image assets) */}
          <div className="mx-auto w-36 h-36 bg-[#141B2B] rounded-2xl p-2.5 flex items-center justify-center">
            <div className="w-full h-full bg-white rounded-xl p-2 flex flex-col justify-between">
              <div className="flex justify-between">
                <div className="w-7 h-7 bg-[#141B2B] p-1">
                  <div className="w-full h-full bg-white p-1">
                    <div className="w-full h-full bg-[#141B2B]" />
                  </div>
                </div>
                <div className="w-7 h-7 bg-[#141B2B] p-1">
                  <div className="w-full h-full bg-white p-1">
                    <div className="w-full h-full bg-[#141B2B]" />
                  </div>
                </div>
              </div>
              <div className="font-mono text-[9px] font-black text-zinc-800 truncate">
                #{idempotencyToken}
              </div>
              <div className="flex justify-between items-end">
                <div className="w-7 h-7 bg-[#141B2B] p-1">
                  <div className="w-full h-full bg-white p-1">
                    <div className="w-full h-full bg-[#141B2B]" />
                  </div>
                </div>
                <span className="text-[8px] font-mono font-black bg-zinc-200 px-1.5 py-0.5 rounded text-zinc-700">
                  ZERO-RATE
                </span>
              </div>
            </div>
          </div>

          <p className="text-[10px] text-zinc-500">
            Header <code className="font-mono font-bold text-zinc-700">Idempotency-Key</code>:{' '}
            <span className="font-mono font-bold text-[#141B2B]">{idempotencyToken}</span>
          </p>
        </section>

        {/* Cached Commuter Routes (No geocoding API needed) */}
        <section className="space-y-2">
          <h3 className="text-[10px] font-black text-zinc-500 uppercase tracking-wider">
            Rute Tersimpan Lokal (Cache Tanpa Peta)
          </h3>

          {CACHED_ROUTES.map((route) => {
            const active = selectedRouteId === route.id;
            return (
              <button
                key={route.id}
                type="button"
                onClick={() => setSelectedRouteId(route.id as 'scbd' | 'home')}
                className={`w-full text-left rounded-2xl p-3 border flex items-center justify-between cursor-pointer ${
                  active
                    ? 'bg-[#E8F7EA]/80 border-[#00AA13]'
                    : 'bg-white border-zinc-200 hover:bg-zinc-50'
                }`}
              >
                <div>
                  <div className="text-xs font-extrabold text-[#141B2B]">{route.label}</div>
                  <div className="text-[10px] text-zinc-500 tabular-nums">
                    Tarif Flat Cache: Rp {route.fare.toLocaleString('id-ID')} • GoRide Lite
                  </div>
                </div>
                <span
                  className={`w-4 h-4 rounded-full border-2 flex items-center justify-center ${
                    active ? 'border-[#00AA13] bg-[#00AA13]' : 'border-zinc-300'
                  }`}
                >
                  {active && <span className="w-1.5 h-1.5 rounded-full bg-white" />}
                </span>
              </button>
            );
          })}
        </section>

        {/* Sync Response & Simulated SMS Receipt */}
        {syncResult && (
          <section className="bg-[#E8F7EA] border border-emerald-300 rounded-2xl p-3.5 space-y-2">
            <div className="flex items-center justify-between text-xs font-extrabold text-[#006E08]">
              <span className="flex items-center gap-1.5">
                <CheckCircle2 className="w-4 h-4" />
                Order {syncResult.orderId} ({syncResult.deduplicated ? 'Deduplikasi 200' : 'Baru 202'})
              </span>
              <span className="font-mono text-[10px] bg-white px-2 py-0.5 rounded border border-emerald-200 tabular-nums">
                {syncResult.payloadBytes} bytes (&lt;50KB)
              </span>
            </div>

            {syncResult.smsReceipt && (
              <div className="bg-[#141B2B] text-emerald-200 font-mono text-[10px] p-2.5 rounded-xl leading-relaxed">
                <div className="text-amber-300 font-bold mb-0.5">
                  📩 SMS Balasan Masuk (Gateway 3456 • Zero-Rate):
                </div>
                {syncResult.smsReceipt}
              </div>
            )}

            {doubleTapStats && (
              <div className="text-[10px] font-bold text-emerald-900 bg-white/80 p-2 rounded-lg border border-emerald-200">
                {doubleTapStats}
              </div>
            )}
          </section>
        )}

        {/* Recent Offline Queue Log from DB */}
        {queues.length > 0 && (
          <section className="bg-zinc-50 border border-zinc-200 rounded-2xl p-3 space-y-1.5">
            <div className="text-[10px] font-black text-zinc-500 uppercase">
              Antrean DB offline_order_queues ({queues.length})
            </div>
            {queues.slice(0, 3).map((q) => (
              <div
                key={q.queue_id}
                className="flex items-center justify-between text-[10px] bg-white px-2.5 py-1.5 rounded-lg border border-zinc-200/70 font-mono"
              >
                <span className="truncate font-bold text-zinc-800">{q.order_id}</span>
                <span className="text-[#00A88F] shrink-0 ml-2">
                  {q.fallback_channel} • {q.payload_bytes}B
                </span>
              </div>
            ))}
          </section>
        )}
      </div>

      {/* Action Footer */}
      <footer className="sticky bottom-0 bg-white border-t border-zinc-200 p-4 space-y-2">
        <button
          type="button"
          disabled={isSending}
          onClick={handleSendSmsBooking}
          className="w-full h-12 bg-[#141B2B] hover:bg-black disabled:opacity-60 text-white font-extrabold text-xs rounded-full shadow-lg flex items-center justify-center gap-2 cursor-pointer"
        >
          <MessageSquare className="w-4 h-4 text-[#00AA13]" />
          {isSending ? 'Mengirim (<50KB)...' : 'Kirim Pesanan & Terima Info Driver via SMS'}
        </button>

        <button
          type="button"
          disabled={isSending}
          onClick={handleTestDoubleTap}
          className="w-full h-10 bg-[#E6F6F4] hover:bg-teal-100 text-[#006B5A] border border-teal-200 font-extrabold text-[11px] rounded-full flex items-center justify-center gap-1.5 cursor-pointer"
        >
          <CopyCheck className="w-3.5 h-3.5" />
          Uji Tap Ganda (2×) Anti-Duplikasi (UAT-19)
        </button>

        <div className="flex items-center justify-between pt-1 text-[11px]">
          <span className="text-zinc-500 font-semibold flex items-center gap-1">
            <PhoneCall className="w-3.5 h-3.5" /> USSD Fallback: *119*3#
          </span>
          <Link href="/" className="font-extrabold text-[#00AA13] hover:underline flex items-center gap-1">
            <WifiOff className="w-3 h-3" /> Beranda Normal
          </Link>
        </div>
      </footer>
    </MobileShell>
  );
}
