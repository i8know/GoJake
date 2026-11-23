import React, { useCallback, useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../src/theme/tokens';
import { RouteVectorMap } from '../src/components/RouteVectorMap';
import { RouteDeviationModal } from '../src/components/RouteDeviationModal';
import { evaluateLiveCoordinate, requestLocationPermissionSafe } from '../src/core/location/gpsTracker';
import type { SafetyTriggerType } from '../src/core/models/entities';
import { DEFAULT_SHARE_TOKEN, useGojekStore } from '../src/store/useGojekStore';

export default function ActiveTripGoSafeScreen() {
  const activeTrip = useGojekStore((s) => s.activeTrip);
  const triggerSosAlert = useGojekStore((s) => s.triggerSosAlert);
  const completeActiveTrip = useGojekStore((s) => s.completeActiveTrip);

  const [modalVisible, setModalVisible] = useState(false);
  const [modalTrigger, setModalTrigger] = useState<SafetyTriggerType>('SOS');
  const [deviationKm, setDeviationKm] = useState(0);
  const [stopMinutes, setStopMinutes] = useState(0);
  const [statusBanner, setStatusBanner] = useState<string | null>(null);

  const simulateAnomaly = async (mode: 'DEV' | 'STOP') => {
    await requestLocationPermissionSafe();
    const sample =
      mode === 'DEV'
        ? evaluateLiveCoordinate({ lat: -6.2441, lng: 106.8145 }, 44, 0) // > 1.5 km off corridor
        : evaluateLiveCoordinate({ lat: -6.2441, lng: 106.8005 }, 0, 6); // > 5 min unplanned stop

    setDeviationKm(sample.deviationKm);
    setStopMinutes(sample.unplannedStopMinutes);
    if (sample.anomalyDetected) {
      setModalTrigger(sample.triggerType || mode);
      setModalVisible(true);
    }
  };

  const handleConfirmSos = useCallback(async () => {
    setModalVisible(false);
    const alert = await triggerSosAlert({
      triggerType: modalTrigger,
      deviationKm: deviationKm || 1.2,
    });
    router.push(`/guardian/${alert.shareToken}`);
  }, [deviationKm, modalTrigger, triggerSosAlert]);

  const handleComplete = () => {
    completeActiveTrip();
    router.push('/trip-summary');
  };

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <View style={{ alignItems: 'center' }}>
          <Text style={styles.subLabel}>SCR-03 • FR-13 GoSafe</Text>
          <Text style={styles.title}>Perjalanan Aktif</Text>
        </View>
        <Pressable style={styles.backBtn} onPress={() => router.push('/(tabs)/profile')}>
          <Ionicons name="shield-checkmark" size={18} color={Colors.primary} />
        </Pressable>
      </View>

      {/* AES-256 Audio Bar */}
      <View style={styles.audioBar}>
        <Ionicons name="mic" size={16} color={Colors.primaryDark} />
        <Text style={styles.audioText}>
          Audio Kabin Terenkripsi <Text style={{ fontWeight: '900' }}>AES-256</Text> • Auto-hapus 30 hari (UU PDP)
        </Text>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        <RouteVectorMap
          mode="gosafe"
          alertActive={deviationKm > 1}
          driverLabel={`${activeTrip.driver.name} • 38 km/h`}
          secondaryLabel={activeTrip.destination}
          height={235}
        />

        {/* Simulation Controls for UAT-15 */}
        <View style={styles.simRow}>
          <Pressable style={styles.simBtnDark} onPress={() => simulateAnomaly('DEV')}>
            <Text style={styles.simBtnDarkText}>⚠️ Tes Deviasi &gt;1 km (SCR-04)</Text>
          </Pressable>
          <Pressable style={styles.simBtnLight} onPress={() => simulateAnomaly('STOP')}>
            <Text style={styles.simBtnLightText}>⏱ Berhenti &gt;5 mnt</Text>
          </Pressable>
        </View>

        {statusBanner && (
          <View style={styles.infoToast}>
            <Text style={styles.infoToastText}>{statusBanner}</Text>
          </View>
        )}

        {/* Active Trip & Driver Card */}
        <View style={styles.card}>
          <View style={styles.rowBetween}>
            <View>
              <Text style={styles.etaLabel}>ESTIMASI TIBA • {activeTrip.serviceName}</Text>
              <Text style={styles.etaBig}>14 menit lagi (08:42 WIB)</Text>
            </View>
            <Text style={styles.onTripPill}>ON_TRIP</Text>
          </View>

          <View style={styles.driverBox}>
            <View style={styles.avatar}>
              <Text style={styles.avatarText}>{activeTrip.driver.initials}</Text>
            </View>
            <View style={{ flex: 1 }}>
              <Text style={styles.driverName}>
                {activeTrip.driver.name} • ★ {activeTrip.driver.rating.toFixed(1)}
              </Text>
              <Text style={styles.driverSub}>
                {activeTrip.driver.vehicleModel} • {activeTrip.driver.vehiclePlate}
              </Text>
            </View>
          </View>

          {/* Floating 1-Tap SOS Button in Thumb-Reach Zone */}
          <Pressable
            style={styles.sosPillBtn}
            onPress={() => {
              setModalTrigger('SOS');
              setModalVisible(true);
            }}
          >
            <Ionicons name="alert-circle" size={20} color="#FFFFFF" />
            <Text style={styles.sosPillText}>SOS BANTUAN DARURAT 1-KETUK</Text>
          </Pressable>

          <View style={styles.actionRow}>
            <Pressable
              style={styles.guardianBtn}
              onPress={() => router.push(`/guardian/${DEFAULT_SHARE_TOKEN}`)}
            >
              <Text style={styles.guardianBtnText}>🛡️ Live Guardian (SCR-05)</Text>
            </Pressable>
            <Pressable style={styles.finishBtn} onPress={handleComplete}>
              <Text style={styles.finishBtnText}>🏁 Selesai (SCR-10)</Text>
            </Pressable>
          </View>
        </View>
      </ScrollView>

      <RouteDeviationModal
        visible={modalVisible}
        triggerType={modalTrigger}
        deviationKm={deviationKm || 1.2}
        stopMinutes={stopMinutes || 6}
        onSafe={() => {
          setModalVisible(false);
          setDeviationKm(0);
          setStatusBanner('Status dikonfirmasi aman. Monitoring GPS GoSafe tetap aktif.');
        }}
        onConfirmSOS={handleConfirmSos}
      />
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
  audioBar: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    backgroundColor: Colors.primaryTint,
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomColor: '#BBF7D0',
  },
  audioText: { fontSize: 11, color: Colors.primaryDark, fontWeight: '600' },
  scroll: { padding: 16, gap: 12, paddingBottom: 30 },
  simRow: { flexDirection: 'row', gap: 8 },
  simBtnDark: {
    flex: 1.3,
    backgroundColor: Colors.dark,
    paddingVertical: 10,
    borderRadius: 12,
    alignItems: 'center',
  },
  simBtnDarkText: { color: '#FFFFFF', fontSize: 11, fontWeight: '800' },
  simBtnLight: {
    flex: 1,
    backgroundColor: '#FFFFFF',
    paddingVertical: 10,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: Colors.border,
    alignItems: 'center',
  },
  simBtnLightText: { color: Colors.alertRed, fontSize: 11, fontWeight: '800' },
  infoToast: {
    backgroundColor: Colors.primaryTint,
    borderRadius: 12,
    padding: 10,
    borderWidth: 1,
    borderColor: '#BBF7D0',
  },
  infoToastText: { fontSize: 11, fontWeight: '700', color: Colors.primaryDark },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
    padding: 16,
    borderWidth: 1,
    borderColor: Colors.border,
    gap: 12,
  },
  rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  etaLabel: { fontSize: 10, fontWeight: '800', color: Colors.textMuted },
  etaBig: { fontSize: 17, fontWeight: '900', color: Colors.dark, marginTop: 2 },
  onTripPill: {
    fontSize: 10,
    fontWeight: '900',
    color: Colors.primaryDark,
    backgroundColor: Colors.primaryTint,
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
    overflow: 'hidden',
  },
  driverBox: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    backgroundColor: Colors.surfaceMuted,
    padding: 12,
    borderRadius: 14,
  },
  avatar: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: Colors.dark,
    borderWidth: 2,
    borderColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: { color: '#FFFFFF', fontWeight: '900', fontSize: 13 },
  driverName: { fontSize: 13, fontWeight: '900', color: Colors.dark },
  driverSub: { fontSize: 11, color: Colors.textSecondary, marginTop: 2 },
  sosPillBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.alertRed,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  sosPillText: { color: '#FFFFFF', fontWeight: '900', fontSize: 13, letterSpacing: 0.4 },
  actionRow: { flexDirection: 'row', gap: 8 },
  guardianBtn: {
    flex: 1,
    paddingVertical: 11,
    borderRadius: 12,
    backgroundColor: Colors.commuteBlueTint,
    alignItems: 'center',
  },
  guardianBtnText: { color: Colors.commuteBlue, fontWeight: '800', fontSize: 11 },
  finishBtn: {
    flex: 1,
    paddingVertical: 11,
    borderRadius: 12,
    backgroundColor: Colors.primary,
    alignItems: 'center',
  },
  finishBtnText: { color: '#FFFFFF', fontWeight: '800', fontSize: 11 },
});
