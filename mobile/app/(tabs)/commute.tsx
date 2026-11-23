import React, { useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Switch, Text, View } from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../../src/theme/tokens';
import { useGojekStore } from '../../src/store/useGojekStore';

export default function GoCommuteTabScreen() {
  const subscription = useGojekStore((s) => s.subscription);
  const drivers = useGojekStore((s) => s.drivers);
  const updateSubscriptionConfig = useGojekStore((s) => s.updateSubscriptionConfig);
  const dispatchCommuteCron = useGojekStore((s) => s.dispatchCommuteCron);

  const [dispatchFeedback, setDispatchFeedback] = useState<string | null>(null);

  const preferredDriver = drivers.find((d) => d.driverId === subscription.preferredDriverId);
  const remaining = Math.max(0, subscription.quotaTotal - subscription.quotaUsed);
  const pct = Math.round((remaining / subscription.quotaTotal) * 100);

  const handleTestCron = () => {
    const res = dispatchCommuteCron('2026-11-24T07:30', 38000);
    if (!res.dispatched) {
      setDispatchFeedback(`🔒 ${res.reason}`);
    } else {
      setDispatchFeedback(
        `✓ Order terjadwal dibuat 1×! Surge Rp 38.000 → Cap Rp ${res.billedFare.toLocaleString(
          'id-ID'
        )} (Hemat Rp ${res.surgeSaved.toLocaleString('id-ID')}). Prioritas 10 dtk: ${
          res.priorityDriver?.name || 'Antrean Reguler'
        }.`
      );
    }
  };

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <View>
          <Text style={styles.subLabel}>SCR-08 • FR-15 GOCOMMUTE</Text>
          <Text style={styles.title}>Langganan Komuter</Text>
        </View>
        <Pressable style={styles.gearBtn} onPress={() => router.push('/commute-configure')}>
          <Ionicons name="settings-outline" size={20} color={Colors.commuteBlue} />
        </Pressable>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        {/* Hero Subscription Card */}
        <View style={styles.heroCard}>
          <View style={styles.rowBetween}>
            <Text style={styles.antiSurgeBadge}>
              {subscription.status === 'PAUSED' ? '⏸ JEDA' : '● ANTI-SURGE 100% AKTIF'}
            </Text>
            <Text style={styles.validText}>s.d. {subscription.validUntil}</Text>
          </View>
          <Text style={styles.heroTitle}>{subscription.packageName}</Text>
          <Text style={styles.heroSub}>
            Batas tarif terkunci maks. Rp {subscription.fixedFareCap.toLocaleString('id-ID')}
          </Text>

          <View style={styles.quotaBox}>
            <View style={styles.rowBetween}>
              <Text style={styles.quotaLabel}>Sisa Kuota</Text>
              <Text style={styles.quotaNum}>
                {remaining} / {subscription.quotaTotal} Trip
              </Text>
            </View>
            <View style={styles.track}>
              <View style={[styles.fill, { width: `${pct}%` }]} />
            </View>
          </View>

          <Pressable
            style={styles.pauseBtn}
            onPress={() =>
              updateSubscriptionConfig({
                status: subscription.status === 'ACTIVE' ? 'PAUSED' : 'ACTIVE',
              })
            }
          >
            <Text style={styles.pauseBtnText}>
              {subscription.status === 'ACTIVE'
                ? 'Jeda Sementara Langganan'
                : 'Aktifkan Kembali Langganan'}
            </Text>
          </Pressable>
        </View>

        {/* Multi-Stop Preview */}
        <View style={styles.card}>
          <View style={styles.rowBetween}>
            <Text style={styles.sectionTitle}>
              Rute Multi-Stop ({subscription.waypoints.length}/3 Titik)
            </Text>
            <Pressable onPress={() => router.push('/commute-configure')}>
              <Text style={styles.link}>Ubah (SCR-09)</Text>
            </Pressable>
          </View>

          {subscription.waypoints.map((wp) => (
            <View key={wp.stopId} style={styles.stopRow}>
              <View style={styles.stopNum}>
                <Text style={styles.stopNumText}>{wp.sequenceOrder}</Text>
              </View>
              <Text style={styles.stopLabel} numberOfLines={1}>
                {wp.addressLabel}
              </Text>
              <Text style={styles.waitBadge}>{wp.waitLimitSec / 60}m</Text>
            </View>
          ))}
        </View>

        {/* Favorite Driver Priority */}
        <View style={styles.card}>
          <Text style={styles.sectionTitle}>⭐ Prioritas Driver Favorit (10 dtk, ≤3 km)</Text>
          {preferredDriver ? (
            <View style={styles.driverRow}>
              <View style={styles.avatar}>
                <Text style={styles.avatarText}>{preferredDriver.initials}</Text>
              </View>
              <View style={{ flex: 1 }}>
                <Text style={styles.driverName}>{preferredDriver.name}</Text>
                <Text style={styles.driverSub}>
                  ★ {preferredDriver.rating.toFixed(1)} • {preferredDriver.vehicleModel} (
                  {preferredDriver.distanceKm} km)
                </Text>
              </View>
            </View>
          ) : (
            <Text style={styles.driverSub}>Belum memilih driver favorit.</Text>
          )}
        </View>

        {/* Distributed Lock Cron Tester */}
        <View style={styles.cronCard}>
          <Text style={styles.cronTitle}>🔒 Tes Cron &amp; Distributed Lock (UAT-17)</Text>
          <Pressable style={styles.cronBtn} onPress={handleTestCron}>
            <Text style={styles.cronBtnText}>Picu Jadwal 07:30 (Klik 2× Uji Anti-Duplikasi)</Text>
          </Pressable>
          {dispatchFeedback && <Text style={styles.cronResult}>{dispatchFeedback}</Text>}
        </View>

        {/* Auto-Renew Switch */}
        <View style={styles.switchCard}>
          <View>
            <Text style={styles.driverName}>Perpanjangan Otomatis Bulanan</Text>
            <Text style={styles.driverSub}>Potong saldo GoPay setiap tanggal 1</Text>
          </View>
          <Switch
            value={subscription.autoRenew}
            onValueChange={(v) => updateSubscriptionConfig({ autoRenew: v })}
            trackColor={{ false: '#CBD5E1', true: Colors.commuteBlue }}
            thumbColor="#FFFFFF"
          />
        </View>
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
  gearBtn: {
    width: 38,
    height: 38,
    borderRadius: 19,
    backgroundColor: Colors.commuteBlueTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  scroll: { padding: 16, gap: 14, paddingBottom: 28 },
  heroCard: {
    backgroundColor: Colors.commuteBlue,
    borderRadius: 22,
    padding: 16,
    gap: 8,
  },
  rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  antiSurgeBadge: {
    fontSize: 10,
    fontWeight: '900',
    color: '#FFFFFF',
    backgroundColor: 'rgba(255,255,255,0.22)',
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
    overflow: 'hidden',
  },
  validText: { fontSize: 10, fontWeight: '700', color: '#E0F2FE' },
  heroTitle: { fontSize: 17, fontWeight: '900', color: '#FFFFFF', marginTop: 4 },
  heroSub: { fontSize: 12, color: '#E0F2FE', fontWeight: '600' },
  quotaBox: {
    backgroundColor: 'rgba(0,0,0,0.22)',
    borderRadius: 14,
    padding: 12,
    marginTop: 6,
    gap: 8,
  },
  quotaLabel: { fontSize: 11, color: '#BAE6FD', fontWeight: '700' },
  quotaNum: { fontSize: 13, color: '#FFFFFF', fontWeight: '900' },
  track: { height: 8, backgroundColor: 'rgba(255,255,255,0.25)', borderRadius: 999, overflow: 'hidden' },
  fill: { height: '100%', backgroundColor: '#FBBF24', borderRadius: 999 },
  pauseBtn: {
    marginTop: 6,
    paddingVertical: 10,
    borderRadius: 999,
    backgroundColor: 'rgba(255,255,255,0.18)',
    alignItems: 'center',
  },
  pauseBtnText: { color: '#FFFFFF', fontWeight: '800', fontSize: 12 },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
    gap: 10,
  },
  sectionTitle: { fontSize: 12, fontWeight: '900', color: Colors.dark },
  link: { fontSize: 12, fontWeight: '800', color: Colors.commuteBlue },
  stopRow: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  stopNum: {
    width: 22,
    height: 22,
    borderRadius: 11,
    backgroundColor: Colors.commuteBlue,
    alignItems: 'center',
    justifyContent: 'center',
  },
  stopNumText: { color: '#FFFFFF', fontSize: 10, fontWeight: '900' },
  stopLabel: { flex: 1, fontSize: 12, fontWeight: '700', color: Colors.dark },
  waitBadge: { fontSize: 10, fontWeight: '700', color: Colors.textMuted },
  driverRow: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  avatar: {
    width: 40,
    height: 40,
    borderRadius: 20,
    backgroundColor: Colors.dark,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: { color: '#FFFFFF', fontWeight: '900', fontSize: 12 },
  driverName: { fontSize: 13, fontWeight: '800', color: Colors.dark },
  driverSub: { fontSize: 11, color: Colors.textSecondary, marginTop: 2 },
  cronCard: {
    backgroundColor: Colors.dark,
    borderRadius: 16,
    padding: 14,
    gap: 10,
  },
  cronTitle: { fontSize: 11, fontWeight: '900', color: '#7DD3FC' },
  cronBtn: {
    height: 42,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  cronBtnText: { color: '#FFFFFF', fontWeight: '800', fontSize: 12 },
  cronResult: { fontSize: 11, color: '#A7F3D0', lineHeight: 17, fontWeight: '600' },
  switchCard: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
});
