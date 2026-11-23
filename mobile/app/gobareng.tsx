import React, { useEffect, useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Switch, Text, View } from 'react-native';
import { router, useLocalSearchParams } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../src/theme/tokens';
import { RouteVectorMap } from '../src/components/RouteVectorMap';
import { useGojekStore } from '../src/store/useGojekStore';

export default function GoBarengMatchScreen() {
  const params = useLocalSearchParams<{ origin?: string; dest?: string; ev?: string }>();
  const origin = params.origin || 'Jl. Fatmawati Raya No. 42 (Rumah)';
  const dest = params.dest || 'SCBD Tower 2, Sudirman (Kantor)';

  const matchCarpoolTrip = useGojekStore((s) => s.matchCarpoolTrip);
  const activeCarpool = useGojekStore((s) => s.activeCarpool);
  const activeTrip = useGojekStore((s) => s.activeTrip);
  const startTripBooking = useGojekStore((s) => s.startTripBooking);

  const [isEVOnly, setIsEVOnly] = useState(params.ev === '1');
  const [simulateTimeout, setSimulateTimeout] = useState(false);

  useEffect(() => {
    if (!simulateTimeout) {
      matchCarpoolTrip({ origin, destination: dest, isEVOnly });
    }
  }, [dest, isEVOnly, matchCarpoolTrip, origin, simulateTimeout]);

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <View style={{ alignItems: 'center' }}>
          <Text style={styles.subLabel}>SCR-06 • FR-14 CARPOOL</Text>
          <Text style={styles.title}>Konfirmasi GoBareng</Text>
        </View>
        <Pressable
          style={styles.timeoutChip}
          onPress={() => setSimulateTimeout((v) => !v)}
        >
          <Text style={styles.timeoutChipText}>{simulateTimeout ? 'Cari Lagi' : 'Tes 45s'}</Text>
        </Pressable>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        <RouteVectorMap
          mode="carpool"
          driverLabel={`${activeCarpool?.passengerAlias || 'Rian P.'} (+1.1 km)`}
          secondaryLabel={dest}
          height={200}
        />

        <View style={styles.evToggleRow}>
          <Text style={styles.evToggleText}>⚡ Prioritaskan GoBareng Armada EV</Text>
          <Switch
            value={isEVOnly}
            onValueChange={setIsEVOnly}
            trackColor={{ false: '#CBD5E1', true: Colors.ecoTeal }}
            thumbColor="#FFFFFF"
          />
        </View>

        {simulateTimeout ? (
          <View style={styles.fallbackCard}>
            <Text style={styles.fallbackTitle}>
              ⏱ Belum Ditemukan Rekan Searah dalam 45 Detik
            </Text>
            <Text style={styles.fallbackDesc}>
              Anda dapat langsung beralih ke GoCar Reguler tanpa menunggu lebih lama (FR-14).
            </Text>
            <Pressable
              style={styles.fallbackBtn}
              onPress={() => {
                startTripBooking({
                  serviceName: isEVOnly ? 'GoCar EV Reguler' : 'GoCar Reguler',
                  vehiclePower: isEVOnly ? 'EV' : 'CARPOOL',
                  origin,
                  destination: dest,
                  fare: isEVOnly ? 45000 : 40000,
                  isEVOnly,
                });
                router.push('/trip');
              }}
            >
              <Text style={styles.fallbackBtnText}>
                Pindah Cepat ke GoCar Reguler (Rp {isEVOnly ? '45.000' : '40.000'})
              </Text>
            </Pressable>
          </View>
        ) : (
          <>
            <View style={styles.savingsCard}>
              <View>
                <Text style={styles.savingsLabel}>TARIF BERBAGI HEMAT</Text>
                <View style={styles.priceRow}>
                  <Text style={styles.splitPrice}>
                    Rp {(activeCarpool?.splitFare ?? 24000).toLocaleString('id-ID')}
                  </Text>
                  <Text style={styles.regularPrice}>
                    Rp {(activeCarpool?.regularFare ?? 40000).toLocaleString('id-ID')}
                  </Text>
                </View>
              </View>
              <Text style={styles.discountBadge}>
                HEMAT {activeCarpool?.discountPct ?? 40}%
              </Text>
            </View>

            <View style={styles.card}>
              <View style={styles.rowBetween}>
                <View>
                  <Text style={styles.riderName}>
                    Rekan: {activeCarpool?.passengerAlias || 'Rian P.'}
                  </Text>
                  <Text style={styles.privacyNote}>
                    🔒 Privasi terjaga (nama lengkap &amp; HP disembunyikan)
                  </Text>
                </View>
                <Text style={styles.detourPill}>
                  +{activeCarpool?.estimatedDetourMin ?? 6} mnt (≤10)
                </Text>
              </View>

              <View style={styles.divider} />

              <View style={styles.rowBetween}>
                <Text style={styles.vehicleText}>
                  🚗 {activeTrip.driver.vehicleModel} ({activeTrip.driver.vehiclePlate})
                </Text>
                <Text style={styles.seatBadge}>2/3 Kursi</Text>
              </View>
            </View>

            <View style={styles.policyBox}>
              <Text style={styles.policyText}>
                ⏳ <Text style={{ fontWeight: '900' }}>Toleransi Jemput 3 Menit:</Text> Pengemudi akan melanjutkan perjalanan jika penumpang belum siap setelah 3 menit.
              </Text>
            </View>

            <Pressable
              style={styles.confirmBtn}
              onPress={() => router.push('/gobareng-tracking')}
            >
              <Text style={styles.confirmBtnText}>
                👥 Pesan GoBareng Sekarang (Rp {(activeCarpool?.splitFare ?? 24000).toLocaleString('id-ID')})
              </Text>
            </Pressable>
          </>
        )}
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1, backgroundColor: Colors.surface },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
    paddingVertical: 12,
    backgroundColor: '#FFFFFF',
    borderBottomWidth: 1,
    borderBottomColor: Colors.border,
  },
  backBtn: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.surfaceMuted,
    alignItems: 'center',
    justifyContent: 'center',
  },
  subLabel: { fontSize: 10, fontWeight: '800', color: Colors.textMuted },
  title: { fontSize: 14, fontWeight: '900', color: Colors.dark },
  timeoutChip: {
    backgroundColor: Colors.dark,
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 999,
  },
  timeoutChipText: { color: '#FFFFFF', fontSize: 10, fontWeight: '800' },
  scroll: { padding: 16, gap: 12, paddingBottom: 30 },
  evToggleRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    backgroundColor: '#FFFFFF',
    padding: 12,
    borderRadius: 14,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  evToggleText: { fontSize: 12, fontWeight: '800', color: Colors.dark },
  fallbackCard: {
    backgroundColor: Colors.warningAmberTint,
    borderRadius: 18,
    padding: 16,
    borderWidth: 1,
    borderColor: Colors.warningAmber,
    gap: 10,
  },
  fallbackTitle: { fontSize: 14, fontWeight: '900', color: Colors.warningAmberDark },
  fallbackDesc: { fontSize: 12, color: Colors.warningAmberDark, lineHeight: 18 },
  fallbackBtn: {
    height: 46,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  fallbackBtnText: { color: '#FFFFFF', fontWeight: '900', fontSize: 12 },
  savingsCard: {
    backgroundColor: Colors.ecoTealTint,
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: '#99F6E4',
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  savingsLabel: { fontSize: 10, fontWeight: '800', color: Colors.ecoTeal },
  priceRow: { flexDirection: 'row', alignItems: 'baseline', gap: 8, marginTop: 2 },
  splitPrice: { fontSize: 22, fontWeight: '900', color: Colors.dark },
  regularPrice: { fontSize: 12, color: Colors.textMuted, textDecorationLine: 'line-through', fontWeight: '700' },
  discountBadge: {
    backgroundColor: Colors.alertRed,
    color: '#FFFFFF',
    fontSize: 10,
    fontWeight: '900',
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 999,
    overflow: 'hidden',
  },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', gap: 8 },
  riderName: { fontSize: 13, fontWeight: '900', color: Colors.dark },
  privacyNote: { fontSize: 10, color: Colors.textSecondary, marginTop: 2 },
  detourPill: {
    fontSize: 10,
    fontWeight: '900',
    color: Colors.ecoTeal,
    backgroundColor: Colors.ecoTealTint,
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 999,
    overflow: 'hidden',
  },
  divider: { height: 1, backgroundColor: Colors.border, marginVertical: 10 },
  vehicleText: { fontSize: 11, fontWeight: '700', color: Colors.textSecondary, flex: 1 },
  seatBadge: {
    fontSize: 11,
    fontWeight: '900',
    color: Colors.primaryDark,
    backgroundColor: Colors.primaryTint,
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 6,
    overflow: 'hidden',
  },
  policyBox: {
    backgroundColor: Colors.warningAmberTint,
    borderRadius: 12,
    padding: 12,
    borderWidth: 1,
    borderColor: '#FDE68A',
  },
  policyText: { fontSize: 11, color: Colors.warningAmberDark, lineHeight: 16 },
  confirmBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.ecoTeal,
    alignItems: 'center',
    justifyContent: 'center',
  },
  confirmBtnText: { color: '#FFFFFF', fontWeight: '900', fontSize: 13 },
});
