import React, { useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { Colors } from '../../src/theme/tokens';
import { ECO_REWARDS, useGojekStore } from '../../src/store/useGojekStore';

const WEEKLY_BARS = [
  { label: 'Mgg 1', kg: 3.4 },
  { label: 'Mgg 2', kg: 4.8 },
  { label: 'Mgg 3', kg: 5.1 },
  { label: 'Mgg 4', kg: 5.4 },
];

export default function GoGreenTabScreen() {
  const ecoWallet = useGojekStore((s) => s.ecoWallet);
  const ecoRecords = useGojekStore((s) => s.ecoRecords);
  const ecoRedemptions = useGojekStore((s) => s.ecoRedemptions);
  const redeemEcoReward = useGojekStore((s) => s.redeemEcoReward);

  const [tab, setTab] = useState<'rewards' | 'history'>('rewards');
  const [notice, setNotice] = useState<{ ok: boolean; text: string } | null>(null);

  const progress = Math.min(100, Math.round((ecoWallet.pointBalance / 2000) * 100));
  const trees = (ecoWallet.totalCo2Kg / 2).toFixed(1);

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <View>
          <Text style={styles.subLabel}>SCR-11 • FR-16 GOGREEN</Text>
          <Text style={styles.title}>Carbon Tracker &amp; Eco-Points</Text>
        </View>
        <Text style={styles.versionBadge}>Lock v{ecoWallet.version}</Text>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        {/* Wallet Hero */}
        <View style={styles.hero}>
          <View style={styles.rowBetween}>
            <Text style={styles.levelPill}>🌱 LEVEL 3: PEJUANG HIJAU</Text>
            <Text style={styles.smallLight}>Atomik (saldo ≥ 0)</Text>
          </View>
          <Text style={styles.bigPts}>
            {ecoWallet.pointBalance.toLocaleString('id-ID')}{' '}
            <Text style={{ fontSize: 14 }}>Poin</Text>
          </Text>
          <View style={styles.track}>
            <View style={[styles.fill, { width: `${progress}%` }]} />
          </View>
          <Text style={styles.smallLight}>
            {ecoWallet.pointBalance} / 2.000 Pts menuju Level 4 (Pahlawan Lestari)
          </Text>
        </View>

        {/* Stats Grid */}
        <View style={styles.statsRow}>
          <View style={styles.statCard}>
            <Text style={styles.statLabel}>TOTAL CO₂ HEMAT</Text>
            <Text style={styles.statVal}>{ecoWallet.totalCo2Kg.toFixed(2)} kg</Text>
            <Text style={styles.statSub}>EV &amp; Carpool</Text>
          </View>
          <View style={styles.statCard}>
            <Text style={styles.statLabel}>EKUIVALEN POHON</Text>
            <Text style={styles.statVal}>{trees} Bibit</Text>
            <Text style={styles.statSub}>Mangrove Jabar</Text>
          </View>
        </View>

        {/* 4-Week Carbon Bar Chart */}
        <View style={styles.card}>
          <Text style={styles.sectionTitle}>Tren Penghematan CO₂ (4 Minggu)</Text>
          <View style={styles.chartRow}>
            {WEEKLY_BARS.map((b) => {
              const h = Math.round((b.kg / 6) * 76);
              return (
                <View key={b.label} style={styles.barCol}>
                  <Text style={styles.barVal}>{b.kg}kg</Text>
                  <View style={styles.barTrack}>
                    <View style={[styles.barFill, { height: h }]} />
                  </View>
                  <Text style={styles.barLabel}>{b.label}</Text>
                </View>
              );
            })}
          </View>
        </View>

        {/* Tab Switcher */}
        <View style={styles.tabs}>
          <Pressable
            style={[styles.tabBtn, tab === 'rewards' && styles.tabBtnActive]}
            onPress={() => setTab('rewards')}
          >
            <Text style={[styles.tabText, tab === 'rewards' && styles.tabTextActive]}>
              Tukar Eco-Points
            </Text>
          </Pressable>
          <Pressable
            style={[styles.tabBtn, tab === 'history' && styles.tabBtnActive]}
            onPress={() => setTab('history')}
          >
            <Text style={[styles.tabText, tab === 'history' && styles.tabTextActive]}>
              Riwayat ({ecoRecords.length + ecoRedemptions.length})
            </Text>
          </Pressable>
        </View>

        {notice && (
          <View style={[styles.noticeBox, !notice.ok && styles.noticeErr]}>
            <Text style={[styles.noticeText, !notice.ok && { color: Colors.alertRed }]}>
              {notice.text}
            </Text>
          </View>
        )}

        {tab === 'rewards' ? (
          ECO_REWARDS.map((rwd) => {
            const canAfford = ecoWallet.pointBalance >= rwd.pointsRequired;
            return (
              <View key={rwd.rewardId} style={styles.rewardCard}>
                <Text style={styles.rewardIcon}>{rwd.icon}</Text>
                <View style={{ flex: 1 }}>
                  <Text style={styles.rewardTitle}>{rwd.title}</Text>
                  <Text style={styles.rewardPartner}>{rwd.partner}</Text>
                  <Text style={styles.rewardDesc} numberOfLines={2}>
                    {rwd.description}
                  </Text>
                </View>
                <Pressable
                  disabled={!canAfford}
                  style={[styles.redeemBtn, !canAfford && styles.redeemDisabled]}
                  onPress={() => {
                    const res = redeemEcoReward(rwd, `rdm-${rwd.rewardId}-${Date.now()}`);
                    if (res.ok) {
                      setNotice({
                        ok: true,
                        text: `✓ Voucher ${res.voucherCode} diterbitkan! Sisa saldo: ${res.remainingPoints} Pts.`,
                      });
                    } else {
                      setNotice({ ok: false, text: res.error || 'Penukaran gagal.' });
                    }
                  }}
                >
                  <Text style={styles.redeemText}>Tukar</Text>
                  <Text style={styles.redeemText}>{rwd.pointsRequired} Pts</Text>
                </Pressable>
              </View>
            );
          })
        ) : (
          <View style={styles.card}>
            {ecoRedemptions.map((rdm) => (
              <View key={rdm.redemptionId} style={styles.histRow}>
                <View style={{ flex: 1 }}>
                  <Text style={styles.rewardTitle}>🎁 {rdm.rewardTitle}</Text>
                  <Text style={styles.rewardDesc}>Kode: {rdm.voucherCode}</Text>
                </View>
                <Text style={styles.minusPts}>-{rdm.pointsSpent} Pts</Text>
              </View>
            ))}
            {ecoRecords.map((rec) => (
              <View key={rec.recordId} style={styles.histRow}>
                <View style={{ flex: 1 }}>
                  <Text style={styles.rewardTitle}>{rec.routeLabel}</Text>
                  <Text style={styles.rewardDesc}>
                    {rec.vehiclePower} • {rec.distanceKm} km • -{rec.co2SavedGram}g CO₂
                  </Text>
                </View>
                <Text style={styles.plusPts}>+{rec.pointsEarned} Pts</Text>
              </View>
            ))}
          </View>
        )}
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1, backgroundColor: Colors.surface },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 12,
    backgroundColor: '#FFFFFF',
    borderBottomWidth: 1,
    borderBottomColor: Colors.border,
  },
  subLabel: { fontSize: 10, fontWeight: '800', color: Colors.textMuted },
  title: { fontSize: 16, fontWeight: '900', color: Colors.dark },
  versionBadge: {
    fontSize: 10,
    fontWeight: '900',
    color: Colors.primaryDark,
    backgroundColor: Colors.primaryTint,
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 999,
    overflow: 'hidden',
  },
  scroll: { padding: 16, gap: 14, paddingBottom: 28 },
  hero: { backgroundColor: Colors.primaryDark, borderRadius: 22, padding: 16, gap: 8 },
  rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  levelPill: {
    fontSize: 10,
    fontWeight: '900',
    color: '#DCFCE7',
    backgroundColor: 'rgba(255,255,255,0.2)',
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
    overflow: 'hidden',
  },
  smallLight: { fontSize: 10, color: '#DCFCE7', fontWeight: '600' },
  bigPts: { fontSize: 32, fontWeight: '900', color: '#FFFFFF', marginTop: 2 },
  track: { height: 8, backgroundColor: 'rgba(255,255,255,0.2)', borderRadius: 999, overflow: 'hidden' },
  fill: { height: '100%', backgroundColor: '#6EE7B7', borderRadius: 999 },
  statsRow: { flexDirection: 'row', gap: 10 },
  statCard: {
    flex: 1,
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  statLabel: { fontSize: 9, fontWeight: '900', color: Colors.textMuted },
  statVal: { fontSize: 20, fontWeight: '900', color: Colors.dark, marginTop: 4 },
  statSub: { fontSize: 10, fontWeight: '700', color: Colors.ecoTeal, marginTop: 2 },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
    gap: 10,
  },
  sectionTitle: { fontSize: 12, fontWeight: '900', color: Colors.dark },
  chartRow: { flexDirection: 'row', justifyContent: 'space-around', alignItems: 'flex-end', height: 112 },
  barCol: { alignItems: 'center', gap: 4 },
  barVal: { fontSize: 10, fontWeight: '800', color: Colors.primaryDark },
  barTrack: {
    width: 34,
    height: 76,
    backgroundColor: Colors.primaryTint,
    borderRadius: 10,
    justifyContent: 'flex-end',
    overflow: 'hidden',
  },
  barFill: { width: '100%', backgroundColor: Colors.primary, borderRadius: 10 },
  barLabel: { fontSize: 10, fontWeight: '700', color: Colors.textSecondary },
  tabs: {
    flexDirection: 'row',
    backgroundColor: '#E5E7EB',
    padding: 4,
    borderRadius: 14,
  },
  tabBtn: { flex: 1, paddingVertical: 8, borderRadius: 10, alignItems: 'center' },
  tabBtnActive: { backgroundColor: '#FFFFFF' },
  tabText: { fontSize: 12, fontWeight: '700', color: Colors.textSecondary },
  tabTextActive: { color: Colors.dark, fontWeight: '900' },
  noticeBox: {
    backgroundColor: Colors.primaryTint,
    padding: 12,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: '#BBF7D0',
  },
  noticeErr: { backgroundColor: Colors.alertRedTint, borderColor: Colors.alertRed },
  noticeText: { fontSize: 12, fontWeight: '800', color: Colors.primaryDark },
  rewardCard: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 12,
    borderWidth: 1,
    borderColor: Colors.border,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  rewardIcon: { fontSize: 26 },
  rewardTitle: { fontSize: 12, fontWeight: '900', color: Colors.dark },
  rewardPartner: { fontSize: 10, fontWeight: '800', color: Colors.ecoTeal },
  rewardDesc: { fontSize: 10, color: Colors.textSecondary, marginTop: 2 },
  redeemBtn: {
    backgroundColor: Colors.primary,
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: 12,
    alignItems: 'center',
  },
  redeemDisabled: { backgroundColor: '#CBD5E1' },
  redeemText: { color: '#FFFFFF', fontSize: 10, fontWeight: '900' },
  histRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomColor: Colors.border,
  },
  plusPts: { fontSize: 12, fontWeight: '900', color: Colors.primaryDark },
  minusPts: { fontSize: 12, fontWeight: '900', color: Colors.textSecondary },
});
