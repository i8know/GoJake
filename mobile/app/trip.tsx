import React, { useCallback, useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../src/theme/tokens';
import { RouteVectorMap } from '../src/components/RouteVectorMap';
import { RouteDeviationModal } from '../src/components/RouteDeviationModal';
import { evaluateLiveCoordinate, requestLocationPermissionSafe } from '../src/core/location/gpsTracker';
import type { SafetyTriggerType } from '../src/core/models/entities';
import { DEFAULT_SHARE_TOKEN, useGojekStore } from '../src/store/useGojekStore';

export default function ActiveTripGoSafeScreen() {
  const activeTrip = useGojekStore((s) => s.activeTrip);
  const emergencyContacts = useGojekStore((s) => s.emergencyContacts);
  const triggerSosAlert = useGojekStore((s) => s.triggerSosAlert);
  const completeActiveTrip = useGojekStore((s) => s.completeActiveTrip);

  const [modalVisible, setModalVisible] = useState(false);
  const [modalTrigger, setModalTrigger] = useState<SafetyTriggerType>('SOS');
  const [deviationKm, setDeviationKm] = useState(0);
  const [stopMinutes, setStopMinutes] = useState(0);
  const [bannerNote, setBannerNote] = useState<string | null>(null);

  const simulateAnomaly = async (mode: 'DEV' | 'STOP') => {
    await requestLocationPermissionSafe();
    const sample =
      mode === 'DEV'
        ? evaluateLiveCoordinate({ lat: -6.2441, lng: 106.8145 }, 44, 0)
        : evaluateLiveCoordinate({ lat: -6.2441, lng: 106.8005 }, 0, 6);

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
      deviationKm: deviationKm || 1.34,
    });
    router.push(`/guardian/${alert.shareToken}`);
  }, [deviationKm, modalTrigger, triggerSosAlert]);

  return (
    <SafeAreaView style={styles.safe}>
      {/* Top Bar */}
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <Text style={styles.headerTitle}>Active Trip</Text>
        <Pressable style={styles.avatarCircle} onPress={() => router.push('/(tabs)/profile')}>
          <Text style={styles.avatarText}>SS</Text>
        </Pressable>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Ambient Route Map + Dark AES-256 Telemetry Pill */}
        <View style={{ paddingHorizontal: 14, gap: 10 }}>
          <View style={styles.darkAudioPill}>
            <View style={styles.greenPulseDot} />
            <Text style={styles.darkAudioText}>
              Audio Kabin AES-256 Aktif • Monitoring Deviasi &gt;1 km
            </Text>
          </View>

          <RouteVectorMap
            mode="gosafe"
            alertActive={deviationKm > 1}
            driverLabel={`${activeTrip.driver.vehiclePlate} • 38 km/jam`}
            secondaryLabel={activeTrip.destination}
            height={220}
          />

          {/* Floating Bagikan Live Guardian Pill + Anomaly Testers */}
          <View style={styles.rowBetween}>
            <Pressable
              style={[styles.guardianFloatPill, Shadows.floating]}
              onPress={() => router.push(`/guardian/${DEFAULT_SHARE_TOKEN}`)}
            >
              <Ionicons name="share-social" size={16} color={Colors.primaryDeep} />
              <View>
                <Text style={styles.guardianTitle}>Bagikan Live Guardian</Text>
                <Text style={styles.guardianSub}>
                  {emergencyContacts.length} Kontak Aktif: {emergencyContacts.map((c) => c.relation).join(', ')}
                </Text>
              </View>
            </Pressable>

            <Pressable
              style={styles.simDevPill}
              onPress={() => simulateAnomaly('DEV')}
            >
              <Ionicons name="warning" size={14} color="#FFFFFF" />
              <Text style={styles.simDevText}>Tes SCR-04</Text>
            </Pressable>
          </View>

          {/* Stitch SCR-03 Vibrant Green ETA Bar */}
          <View style={styles.etaBar}>
            <View style={styles.rowGapMd}>
              <View style={styles.etaIconCircle}>
                <Ionicons name="car" size={20} color="#FFFFFF" />
              </View>
              <View>
                <Text style={styles.etaKicker}>MENUJU SCBD JAKARTA</Text>
                <Text style={styles.etaHeadline}>Tiba dalam 14 menit</Text>
              </View>
            </View>
            <View style={{ alignItems: 'flex-end' }}>
              <Text style={styles.etaTime}>08:42</Text>
              <Text style={styles.etaZone}>WIB</Text>
            </View>
          </View>
        </View>

        {/* Stitch SCR-03 Elevated Bottom Sheet */}
        <View style={[styles.sheet, Shadows.sheet]}>
          <View style={styles.dragHandle} />

          {/* Driver & Plate Row */}
          <View style={styles.rowBetween}>
            <View style={styles.rowGapMd}>
              <View style={styles.driverAvatar}>
                <Text style={styles.driverAvatarText}>{activeTrip.driver.initials}</Text>
                <View style={styles.verifiedDot}>
                  <Ionicons name="checkmark" size={10} color="#FFFFFF" />
                </View>
              </View>
              <View>
                <Text style={styles.driverName}>Pak {activeTrip.driver.name}</Text>
                <Text style={styles.driverRating}>
                  <Text style={{ color: Colors.warningAmber }}>★ </Text>
                  <Text style={{ fontFamily: Fonts.headingBold, color: Colors.dark }}>
                    {activeTrip.driver.rating.toFixed(1)}
                  </Text>{' '}
                  (1.820 trip)
                </Text>
              </View>
            </View>

            <View style={{ alignItems: 'flex-end' }}>
              <View style={styles.plateChip}>
                <Text style={styles.plateText}>{activeTrip.driver.vehiclePlate}</Text>
              </View>
              <Text style={styles.vehicleSub}>{activeTrip.driver.vehicleModel}</Text>
            </View>
          </View>

          {/* GoSafe Verified Fleet Strip */}
          <View style={styles.verifiedStrip}>
            <View style={styles.rowGapSm}>
              <Ionicons name="shield-checkmark" size={16} color={Colors.ecoTeal} />
              <Text style={styles.verifiedText}>Armada Terverifikasi GoSafe</Text>
            </View>
            <Text style={styles.inspectText}>Inspeksi Rutin • 2025</Text>
          </View>

          {/* 3 Square Action Tiles (Chat Driver / Telepon / GoPay Fare) */}
          <View style={styles.triRow}>
            <Pressable
              style={styles.triTile}
              onPress={() => setBannerNote('Chat bebas pulsa dengan Pak Bambang aktif.')}
            >
              <View style={[styles.triCircle, { backgroundColor: Colors.primaryFixed }]}>
                <Ionicons name="chatbox-ellipses" size={20} color={Colors.onPrimaryFixed} />
              </View>
              <Text style={styles.triTitle}>Chat Driver</Text>
              <Text style={styles.triSub}>Bebas Pulsa</Text>
            </Pressable>

            <Pressable
              style={styles.triTile}
              onPress={() => setBannerNote('Panggilan VoIP masking nomor terhubung.')}
            >
              <View style={[styles.triCircle, { backgroundColor: Colors.primaryFixed }]}>
                <Ionicons name="call" size={20} color={Colors.onPrimaryFixed} />
              </View>
              <Text style={styles.triTitle}>Telepon</Text>
              <Text style={styles.triSub}>Privasi Terjaga</Text>
            </Pressable>

            <Pressable
              style={styles.triTile}
              onPress={() => {
                completeActiveTrip();
                router.push('/trip-summary');
              }}
            >
              <View style={[styles.triCircle, { backgroundColor: Colors.surfaceContainer }]}>
                <Ionicons name="wallet-outline" size={20} color={Colors.dark} />
              </View>
              <Text style={styles.triTitle}>Rp {activeTrip.fare.toLocaleString('id-ID')}</Text>
              <Text style={[styles.triSub, { color: Colors.primaryDeep, fontFamily: Fonts.headingBold }]}>
                GoPay Terhubung
              </Text>
            </Pressable>
          </View>

          {bannerNote && (
            <View style={styles.noteBox}>
              <Text style={styles.noteText}>{bannerNote}</Text>
            </View>
          )}

          {/* Safe Corridor Info + Complete Trip Link */}
          <View style={styles.corridorNote}>
            <Ionicons name="radio-button-on" size={16} color={Colors.primaryDeep} />
            <Text style={styles.corridorText}>
              <Text style={{ fontFamily: Fonts.headingBold, color: Colors.primaryDeep }}>
                Rute sesuai koridor aman.
              </Text>{' '}
              Sistem memantau deviasi rute &amp; laju kendaraan Anda real-time.
            </Text>
          </View>

          <View style={styles.bottomToolsRow}>
            <Pressable style={styles.stopTestBtn} onPress={() => simulateAnomaly('STOP')}>
              <Text style={styles.stopTestText}>⏱ Tes Berhenti &gt;5 mnt</Text>
            </Pressable>
            <Pressable
              style={styles.finishTripBtn}
              onPress={() => {
                completeActiveTrip();
                router.push('/trip-summary');
              }}
            >
              <Text style={styles.finishTripText}>Selesai (SCR-10) →</Text>
            </Pressable>
          </View>
        </View>
      </ScrollView>

      {/* Stitch SCR-03 Floating Circular Red SOS Button */}
      <View style={styles.sosDock}>
        <Pressable
          style={[styles.sosCircleOuter, Shadows.sosGlow]}
          onPress={() => {
            setModalTrigger('SOS');
            setModalVisible(true);
          }}
        >
          <View style={styles.sosCircleInner}>
            <Text style={styles.sosLetters}>SOS</Text>
          </View>
        </Pressable>
        <View style={styles.sosCaptionPill}>
          <Text style={styles.sosCaptionText}>Bantuan 1-Ketuk</Text>
        </View>
      </View>

      <RouteDeviationModal
        visible={modalVisible}
        triggerType={modalTrigger}
        deviationKm={deviationKm || 1.34}
        stopMinutes={stopMinutes || 6}
        onSafe={() => {
          setModalVisible(false);
          setDeviationKm(0);
          setBannerNote('Konfirmasi aman diterima. Monitoring GoSafe tetap berjalan.');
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
    height: 56,
    backgroundColor: Colors.surfaceLowest,
  },
  backBtn: { width: 36, height: 36, borderRadius: 18, alignItems: 'center', justifyContent: 'center' },
  headerTitle: { fontSize: 17, fontFamily: Fonts.headingBold, color: Colors.dark },
  avatarCircle: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingBold },
  scroll: { paddingTop: 8, paddingBottom: 110, gap: 12 },
  darkAudioPill: {
    backgroundColor: Colors.inverseSurface,
    borderRadius: 999,
    paddingHorizontal: 14,
    paddingVertical: 10,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  greenPulseDot: { width: 8, height: 8, borderRadius: 4, backgroundColor: Colors.primaryFixed },
  darkAudioText: { color: Colors.inverseOnSurface, fontSize: 11, fontFamily: Fonts.headingSemiBold },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 },
  rowGapMd: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  guardianFloatPill: {
    flex: 1,
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 16,
    paddingHorizontal: 12,
    paddingVertical: 9,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  guardianTitle: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
  guardianSub: { fontSize: 10, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  simDevPill: {
    backgroundColor: Colors.alertRed,
    paddingHorizontal: 12,
    paddingVertical: 11,
    borderRadius: 14,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 5,
  },
  simDevText: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingBold },
  etaBar: {
    backgroundColor: Colors.primary,
    borderRadius: 18,
    paddingHorizontal: 16,
    paddingVertical: 14,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  etaIconCircle: {
    width: 38,
    height: 38,
    borderRadius: 19,
    backgroundColor: 'rgba(255,255,255,0.2)',
    alignItems: 'center',
    justifyContent: 'center',
  },
  etaKicker: { color: '#DCFCE7', fontSize: 10, fontFamily: Fonts.headingBold, letterSpacing: 0.6 },
  etaHeadline: { color: '#FFFFFF', fontSize: 17, fontFamily: Fonts.headingBold },
  etaTime: { color: '#FFFFFF', fontSize: 20, fontFamily: Fonts.headingExtraBold },
  etaZone: { color: '#DCFCE7', fontSize: 10, fontFamily: Fonts.headingBold },
  sheet: {
    backgroundColor: Colors.surfaceLowest,
    borderTopLeftRadius: 26,
    borderTopRightRadius: 26,
    padding: 16,
    gap: 12,
  },
  dragHandle: {
    width: 38,
    height: 4,
    borderRadius: 2,
    backgroundColor: '#D1D5DB',
    alignSelf: 'center',
  },
  driverAvatar: {
    width: 48,
    height: 48,
    borderRadius: 14,
    backgroundColor: Colors.inverseSurface,
    alignItems: 'center',
    justifyContent: 'center',
    position: 'relative',
  },
  driverAvatarText: { color: '#FFFFFF', fontSize: 15, fontFamily: Fonts.headingBold },
  verifiedDot: {
    position: 'absolute',
    bottom: -3,
    right: -3,
    width: 18,
    height: 18,
    borderRadius: 9,
    backgroundColor: Colors.primaryDeep,
    borderWidth: 2,
    borderColor: '#FFFFFF',
    alignItems: 'center',
    justifyContent: 'center',
  },
  driverName: { fontSize: 15, fontFamily: Fonts.headingBold, color: Colors.dark },
  driverRating: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, marginTop: 2 },
  plateChip: { backgroundColor: Colors.surfaceContainer, paddingHorizontal: 10, paddingVertical: 5, borderRadius: 10 },
  plateText: { fontSize: 14, fontFamily: Fonts.headingExtraBold, color: Colors.dark },
  vehicleSub: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, marginTop: 3 },
  verifiedStrip: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 12,
    paddingHorizontal: 12,
    paddingVertical: 10,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  verifiedText: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.ecoTeal },
  inspectText: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  triRow: { flexDirection: 'row', gap: 10 },
  triTile: {
    flex: 1,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 16,
    paddingVertical: 14,
    paddingHorizontal: 6,
    alignItems: 'center',
    gap: 5,
  },
  triCircle: { width: 40, height: 40, borderRadius: 20, alignItems: 'center', justifyContent: 'center' },
  triTitle: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
  triSub: { fontSize: 10, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  noteBox: { backgroundColor: Colors.primaryTint, borderRadius: 12, padding: 10 },
  noteText: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.primaryDeep },
  corridorNote: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 12,
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: 8,
    paddingRight: 90,
  },
  corridorText: { flex: 1, fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, lineHeight: 16 },
  bottomToolsRow: { flexDirection: 'row', gap: 8, paddingRight: 88 },
  stopTestBtn: {
    flex: 1,
    backgroundColor: Colors.surfaceContainer,
    paddingVertical: 9,
    borderRadius: 10,
    alignItems: 'center',
  },
  stopTestText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.dark },
  finishTripBtn: {
    flex: 1,
    backgroundColor: Colors.primaryDeep,
    paddingVertical: 9,
    borderRadius: 10,
    alignItems: 'center',
  },
  finishTripText: { fontSize: 10, fontFamily: Fonts.headingBold, color: '#FFFFFF' },
  sosDock: {
    position: 'absolute',
    right: 16,
    bottom: 18,
    alignItems: 'center',
  },
  sosCircleOuter: {
    width: 72,
    height: 72,
    borderRadius: 36,
    backgroundColor: 'rgba(238, 39, 55, 0.25)',
    alignItems: 'center',
    justifyContent: 'center',
  },
  sosCircleInner: {
    width: 58,
    height: 58,
    borderRadius: 29,
    backgroundColor: Colors.alertRedBright,
    alignItems: 'center',
    justifyContent: 'center',
  },
  sosLetters: { color: '#FFFFFF', fontSize: 17, fontFamily: Fonts.headingExtraBold, letterSpacing: 0.8 },
  sosCaptionPill: {
    marginTop: -6,
    backgroundColor: Colors.inverseSurface,
    paddingHorizontal: 10,
    paddingVertical: 3,
    borderRadius: 999,
  },
  sosCaptionText: { color: '#FFFFFF', fontSize: 9, fontFamily: Fonts.headingBold },
});
