'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import {
  ArrowLeft,
  CheckCircle2,
  Gift,
  Leaf,
  Trees,
  TrendingDown,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';
import { BottomNavbar } from '@/components/BottomNavbar';
import type { EcoRewardItem, EcoTripRecord } from '@/lib/types';

interface WalletPayload {
  walletId: string;
  pointBalance: number;
  totalCo2Kg: number;
  version: number;
  treesEquivalent: number;
  level: number;
  levelTitle: string;
  nextLevelTarget: number;
  weeklyTrend: Array<{ week: string; co2Kg: number; points: number }>;
  recentRecords: EcoTripRecord[];
  redemptions: Array<{
    redemption_id: string;
    reward_title: string;
    points_spent: number;
    voucher_code: string;
    created_at: string;
  }>;
  rewards: EcoRewardItem[];
}

export default function GoGreenDashboardPage() {
  const router = useRouter();
  const [wallet, setWallet] = useState<WalletPayload | null>(null);
  const [activeTab, setActiveTab] = useState<'rewards' | 'history'>('rewards');
  const [redeemingId, setRedeemingId] = useState<string | null>(null);
  const [redeemNotice, setRedeemNotice] = useState<{
    type: 'ok' | 'err';
    text: string;
    voucherCode?: string;
  } | null>(null);

  const loadWallet = () => {
    fetch('/api/v2/eco/wallet')
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data) setWallet(data);
      })
      .catch(() => {});
  };

  useEffect(() => {
    loadWallet();
  }, []);

  const handleRedeem = async (reward: EcoRewardItem) => {
    setRedeemingId(reward.rewardId);
    setRedeemNotice(null);
    const idempotencyKey = `rdm-${reward.rewardId}-${Date.now()}`;
    try {
      const res = await fetch('/api/v2/eco/wallet/redeem', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Idempotency-Key': idempotencyKey,
        },
        body: JSON.stringify({
          rewardId: reward.rewardId,
          pointsRequired: reward.pointsRequired,
        }),
      });
      const data = await res.json();
      if (!res.ok) {
        setRedeemNotice({ type: 'err', text: data.error || 'Penukaran gagal.' });
      } else {
        setRedeemNotice({
          type: 'ok',
          text: `Berhasil tukar "${reward.title}"! Sisa saldo: ${data.remainingPoints.toLocaleString('id-ID')} poin.`,
          voucherCode: data.voucherCode,
        });
        loadWallet();
      }
    } finally {
      setRedeemingId(null);
    }
  };

  const points = wallet?.pointBalance ?? 1450;
  const target = wallet?.nextLevelTarget ?? 2000;
  const pct = Math.min(100, Math.round((points / target) * 100));
  const maxTrendCo2 = Math.max(
    1,
    ...(wallet?.weeklyTrend.map((w) => w.co2Kg) || [5.5])
  );

  return (
    <MobileShell activeScreenId="SCR-11">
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
            SCR-11 • FR-16 GoGreen
          </span>
          <h1 className="text-xs font-black text-[#141B2B] mt-0.5">
            Dasbor GoGreen &amp; Eco-Points
          </h1>
        </div>

        <span className="text-[10px] font-mono font-bold bg-[#E8F7EA] text-[#006E08] px-2 py-0.5 rounded-full">
          v{wallet?.version ?? 1}
        </span>
      </header>

      <div className="flex-1 p-4 space-y-4 pb-6">
        {/* Hero Wallet Card */}
        <section className="bg-gradient-to-br from-[#00AA13] via-emerald-700 to-[#006B5A] text-white rounded-3xl p-4 shadow-xl relative overflow-hidden space-y-3">
          <div className="absolute -right-8 -bottom-8 w-36 h-36 rounded-full bg-white/10 pointer-events-none" />

          <div className="flex items-center justify-between">
            <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-white/20 text-[10px] font-black uppercase tracking-wider border border-white/20">
              <Leaf className="w-3 h-3" /> Level {wallet?.level ?? 3}:{' '}
              {wallet?.levelTitle ?? 'Pejuang Hijau'}
            </span>
            <span className="text-[10px] font-bold text-emerald-100">
              Optimistic Lock v{wallet?.version ?? 1}
            </span>
          </div>

          <div>
            <span className="text-[10px] text-emerald-100 uppercase font-bold tracking-wider">
              Saldo Eco-Points Aktif
            </span>
            <div className="text-3xl font-black mt-0.5 flex items-baseline gap-2 tabular-nums">
              <span>{points.toLocaleString('id-ID')}</span>
              <span className="text-sm font-bold text-emerald-200">Poin</span>
            </div>
          </div>

          <div className="bg-black/20 rounded-2xl p-3 border border-white/10 space-y-1.5">
            <div className="flex items-center justify-between text-xs tabular-nums">
              <span className="font-semibold text-emerald-100">
                Menuju Level {(wallet?.level ?? 3) + 1}
              </span>
              <span className="font-black text-white text-[11px]">
                {points.toLocaleString('id-ID')} / {target.toLocaleString('id-ID')} Pts
              </span>
            </div>
            <div className="w-full bg-white/20 rounded-full h-2.5 overflow-hidden">
              <div
                className="bg-emerald-300 h-full rounded-full transition-all duration-500"
                style={{ width: `${pct}%` }}
              />
            </div>
            <div className="flex items-center justify-between text-[10px] text-emerald-100">
              <span>Kurang {Math.max(0, target - points).toLocaleString('id-ID')} poin lagi</span>
              <span className="font-bold text-emerald-200">Saldo dijamin ≥ 0 (Atomik)</span>
            </div>
          </div>
        </section>

        {/* Cumulative Impact Stats */}
        <section className="grid grid-cols-2 gap-2.5">
          <div className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs">
            <div className="flex items-center justify-between text-zinc-400">
              <span className="text-[10px] font-bold uppercase">Total CO₂ Hemat</span>
              <TrendingDown className="w-4 h-4 text-[#00AA13]" />
            </div>
            <div className="text-xl font-black text-[#141B2B] mt-1 tabular-nums">
              {(wallet?.totalCo2Kg ?? 18.4).toFixed(2)} kg
            </div>
            <p className="text-[10px] text-[#00880C] font-bold mt-0.5">
              Akumulasi EV &amp; Carpool
            </p>
          </div>

          <div className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs">
            <div className="flex items-center justify-between text-zinc-400">
              <span className="text-[10px] font-bold uppercase">Ekuivalen Pohon</span>
              <Trees className="w-4 h-4 text-[#00A88F]" />
            </div>
            <div className="text-xl font-black text-[#141B2B] mt-1 tabular-nums">
              {wallet?.treesEquivalent ?? 9.2} Bibit
            </div>
            <p className="text-[10px] text-[#00A88F] font-bold mt-0.5">
              Mangrove Muara Gembong
            </p>
          </div>
        </section>

        {/* 4-Week Carbon Trend Bar Chart (TC-GREEN-03) */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="text-xs font-black text-[#141B2B]">
              Tren Penghematan CO₂ (4 Minggu)
            </h2>
            <span className="text-[10px] font-bold text-[#00A88F] bg-[#E6F6F4] px-2 py-0.5 rounded-full">
              kg CO₂
            </span>
          </div>

          <div className="grid grid-cols-4 gap-3 items-end h-28 pt-2">
            {(wallet?.weeklyTrend || []).map((bar) => {
              const barHeightPct = Math.max(18, Math.round((bar.co2Kg / maxTrendCo2) * 100));
              return (
                <div key={bar.week} className="flex flex-col items-center h-full justify-end gap-1">
                  <span className="text-[10px] font-extrabold text-[#006E08] tabular-nums">
                    {bar.co2Kg}kg
                  </span>
                  <div className="w-full bg-[#E8F7EA] rounded-xl h-16 flex items-end overflow-hidden p-1">
                    <div
                      className="w-full bg-gradient-to-t from-[#00AA13] to-[#00A88F] rounded-lg transition-all duration-500"
                      style={{ height: `${barHeightPct}%` }}
                    />
                  </div>
                  <span className="text-[10px] font-bold text-zinc-500">{bar.week}</span>
                </div>
              );
            })}
          </div>
        </section>

        {/* Tabs: Reward Catalog & Carbon History */}
        <section className="space-y-3">
          <div className="flex bg-zinc-100 p-1 rounded-2xl border border-zinc-200/70">
            <button
              type="button"
              onClick={() => setActiveTab('rewards')}
              className={`flex-1 py-2 rounded-xl text-xs font-extrabold transition-all cursor-pointer ${
                activeTab === 'rewards'
                  ? 'bg-white text-[#141B2B] shadow-xs'
                  : 'text-zinc-500 hover:text-zinc-800'
              }`}
            >
              Tukar Eco-Points
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('history')}
              className={`flex-1 py-2 rounded-xl text-xs font-extrabold transition-all cursor-pointer ${
                activeTab === 'history'
                  ? 'bg-white text-[#141B2B] shadow-xs'
                  : 'text-zinc-500 hover:text-zinc-800'
              }`}
            >
              Riwayat ({(wallet?.recentRecords.length ?? 0) + (wallet?.redemptions.length ?? 0)})
            </button>
          </div>

          {redeemNotice && (
            <div
              className={`rounded-2xl p-3 text-xs font-bold border space-y-1 ${
                redeemNotice.type === 'ok'
                  ? 'bg-[#E8F7EA] border-emerald-200 text-[#006E08]'
                  : 'bg-red-50 border-red-200 text-[#EE2737]'
              }`}
            >
              <div className="flex items-center gap-1.5">
                <CheckCircle2 className="w-4 h-4 shrink-0" />
                <span>{redeemNotice.text}</span>
              </div>
              {redeemNotice.voucherCode && (
                <div className="font-mono text-[11px] bg-white px-2.5 py-1 rounded-lg border border-emerald-200 inline-block">
                  Kode Voucher: <strong>{redeemNotice.voucherCode}</strong>
                </div>
              )}
            </div>
          )}

          {activeTab === 'rewards' ? (
            <div className="space-y-2.5">
              {(wallet?.rewards || []).map((reward) => {
                const canAfford = points >= reward.pointsRequired;
                const isBusy = redeemingId === reward.rewardId;
                return (
                  <div
                    key={reward.rewardId}
                    className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs flex items-center justify-between gap-3"
                  >
                    <div className="w-11 h-11 rounded-2xl bg-[#E8F7EA] border border-emerald-100 flex items-center justify-center text-xl shrink-0">
                      {reward.icon}
                    </div>
                    <div className="flex-1 min-w-0">
                      <h4 className="text-xs font-black text-[#141B2B] leading-snug">
                        {reward.title}
                      </h4>
                      <p className="text-[10px] font-bold text-[#00A88F] mt-0.5">
                        {reward.partner}
                      </p>
                      <p className="text-[10px] text-zinc-500 line-clamp-1 mt-0.5">
                        {reward.description}
                      </p>
                    </div>
                    <button
                      type="button"
                      disabled={!canAfford || isBusy}
                      onClick={() => handleRedeem(reward)}
                      className={`px-3 py-2 rounded-xl text-[10px] font-black flex flex-col items-center shrink-0 tabular-nums cursor-pointer ${
                        canAfford
                          ? 'bg-[#00AA13] hover:bg-[#00880C] text-white shadow-xs'
                          : 'bg-zinc-200 text-zinc-400 cursor-not-allowed'
                      }`}
                    >
                      <span>{isBusy ? '...' : 'Tukar'}</span>
                      <span>{reward.pointsRequired} Pts</span>
                    </button>
                  </div>
                );
              })}
            </div>
          ) : (
            <div className="bg-white rounded-2xl p-3.5 border border-zinc-200/80 shadow-xs divide-y divide-zinc-100">
              {(wallet?.redemptions || []).map((rdm) => (
                <div key={rdm.redemption_id} className="py-2.5 flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <div className="text-xs font-bold text-[#141B2B] truncate flex items-center gap-1">
                      <Gift className="w-3.5 h-3.5 text-amber-500 shrink-0" />
                      {rdm.reward_title}
                    </div>
                    <div className="text-[10px] font-mono text-zinc-500">
                      Voucher: {rdm.voucher_code}
                    </div>
                  </div>
                  <span className="text-xs font-black text-zinc-600 bg-zinc-100 px-2 py-0.5 rounded-full shrink-0 tabular-nums">
                    -{rdm.points_spent} Pts
                  </span>
                </div>
              ))}
              {(wallet?.recentRecords || []).map((rec) => (
                <div key={rec.record_id} className="py-2.5 flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <div className="text-xs font-bold text-[#141B2B] truncate">
                      {rec.route_label}
                    </div>
                    <div className="text-[10px] text-zinc-500">
                      {rec.vehicle_power} • {rec.distance_km} km • -{rec.co2_saved_gram}g CO₂
                    </div>
                  </div>
                  <span className="text-xs font-black text-[#00880C] bg-[#E8F7EA] px-2 py-0.5 rounded-full shrink-0 tabular-nums">
                    +{rec.points_earned} Pts
                  </span>
                </div>
              ))}
            </div>
          )}
        </section>
      </div>

      <BottomNavbar activeTab="green" />
    </MobileShell>
  );
}
