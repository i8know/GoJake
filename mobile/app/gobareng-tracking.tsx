import React, { useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../src/theme/tokens';
import { RouteVectorMap } from '../src/components/RouteVectorMap';
import { useGojekStore } from '../src/store/useGojekStore';

export default function GoBarengTrackingScreen() {
  const activeCarpool = useGojekStore((s) => s.activeCarpool);
  const activeTrip = useGojekStore((s) => s.activeTrip);
  const completeActiveTrip = useGojekStore((s) => s.completeActiveTrip);

  const [step, setStep] = useState<1 | 2 | 3>(2);

  const waypoints = [
    { seq: 1, title: 'Jemput Anda (Siska)', sub: activeTrip.origin, eta: 'Selesai • 08:24' },
    {
      seq: 2,
      title: `Jemput Rekan (${activeCarpool?.passengerAlias || 'Rian P.'})`,
      sub: 'Lobi Menara Palma • Identitas Anonim',
      eta: step > 2 ? 'Selesai • 08:33' : '~3 mnt lagi',
    },
    { seq: 3, title: `Tujuan Bersama: ${activeTrip.destination}`, sub: 'Pemberhentian Akhir', eta: 'Est. 08:48' },
  ];

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <View style={{ alignItems: 'center' }}>
          <Text style={styles.subLabel}>SCR-07 • MULTI-PENUMPANG</Text>
          <Text style={styles.title}>Pelacakan GoBareng</Text>
        </View>
        <Pressable style={styles.sosIconBtn} onPress={() => router.push('/trip')}>
          <Ionicons name="alert-circle" size={20} color={Colors.alertRed} />
        </Pressable>
      </View>

      <View style={styles.seatBanner}>
        <Text style={styles.seatBannerText}>
          👥 2/3 Kursi Terisi • Tarif Terkunci Rp {(activeCarpool?.splitFare ?? 24000).toLocaleString('id-ID')}
        </Text>
        <Text style={styles.ecoPill}>🌱 -588g CO₂</Text>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        <RouteVectorMap
          mode="carpool"
          driverLabel={`${activeTrip.driver.name} • Tahap ${step}/3`}
          secondaryLabel={activeTrip.destination}
          height={210}
        />

        <Pressable
          style={styles.stepBtn}
          onPress={() => setStep((s) => (s >= 3 ? 1 : ((s + 1) as 1 | 2 | 3)))}
        >
          <Text style={styles.stepBtnText}>🔄 Simulasikan Progres Transit (Tahap {step}/3)</Text>
        </Pressable>

        <View style={styles.card}>
          <Text style={styles.cardHeading}>URUTAN PENJEMPUTAN (PICKUP_SEQ)</Text>
          {waypoints.map((wp) => {
            const done = wp.seq < step;
            const active = wp.seq === step;
            return (
              <View key={wp.seq} style={styles.timelineRow}>
                <View
                  style={[
                    styles.seqDot,
                    done
                      ? { backgroundColor: Colors.primary }
                      : active
                        ? { backgroundColor: Colors.ecoTeal }
                        : { backgroundColor: Colors.dark },
                  ]}
                >
                  <Text style={styles.seqText}>{done ? '✓' : wp.seq}</Text>
                </View>
                <View style={{ flex: 1 }}>
                  <View style={styles.rowBetween}>
                    <Text style={styles.wpTitle}>{wp.title}</Text>
                    <Text style={[styles.wpEta, active && { color: Colors.ecoTeal }]}>{wp.eta}</Text>
                  </View>
                  <Text style={styles.wpSub}>{wp.sub}</Text>
                </View>
              </View>
            );
          })}
        </View>

        <Pressable
          style={styles.finishBtn}
          onPress={() => {
            completeActiveTrip();
            router.push('/trip-summary');
          }}
        >
          <Text style={styles.finishBtnText}>🏁 Selesaikan Trip &amp; Lihat Eco-Receipt (SCR-10)</Text>
        </Pressable>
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
  sosIconBtn: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.alertRedTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  subLabel: { fontSize: 10, fontWeight: '800', color: Colors.textMuted },
  title: { fontSize: 14, fontWeight: '900', color: Colors.dark },
  seatBanner: {
    backgroundColor: Colors.ecoTealTint,
    paddingHorizontal: 16,
    paddingVertical: 8,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    borderBottomWidth: 1,
    borderBottomColor: '#99F6E4',
  },
  seatBannerText: { fontSize: 11, fontWeight: '800', color: '#0F766E' },
  ecoPill: { fontSize: 10, fontWeight: '900', color: Colors.primaryDark },
  scroll: { padding: 16, gap: 12, paddingBottom: 30 },
  stepBtn: {
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    paddingVertical: 10,
    borderWidth: 1,
    borderColor: Colors.border,
    alignItems: 'center',
  },
  stepBtnText: { fontSize: 11, fontWeight: '800', color: Colors.dark },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 18,
    padding: 16,
    borderWidth: 1,
    borderColor: Colors.border,
    gap: 14,
  },
  cardHeading: { fontSize: 10, fontWeight: '900', color: Colors.textMuted },
  timelineRow: { flexDirection: 'row', alignItems: 'flex-start', gap: 12 },
  seqDot: {
    width: 24,
    height: 24,
    borderRadius: 12,
    alignItems: 'center',
    justifyContent: 'center',
  },
  seqText: { color: '#FFFFFF', fontSize: 11, fontWeight: '900' },
  rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  wpTitle: { fontSize: 12, fontWeight: '900', color: Colors.dark, flex: 1 },
  wpEta: { fontSize: 10, fontWeight: '800', color: Colors.textMuted },
  wpSub: { fontSize: 11, color: Colors.textSecondary, marginTop: 2 },
  finishBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  finishBtnText: { color: '#FFFFFF', fontWeight: '900', fontSize: 13 },
});
