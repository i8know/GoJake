import React, { useEffect, useState } from 'react';
import { Linking, Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { router, useLocalSearchParams } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../../src/theme/tokens';
import { RouteVectorMap } from '../../src/components/RouteVectorMap';
import { subscribeToGuardianRealtime } from '../../src/core/supabase/client';
import { useGojekStore } from '../../src/store/useGojekStore';

export default function LiveGuardianScreen() {
  const { shareToken } = useLocalSearchParams<{ shareToken: string }>();
  const safetyAlerts = useGojekStore((s) => s.safetyAlerts);
  const activeTrip = useGojekStore((s) => s.activeTrip);
  const resolveSosAlert = useGojekStore((s) => s.resolveSosAlert);

  const [elapsedSec, setElapsedSec] = useState(21);
  const [resolvedMsg, setResolvedMsg] = useState<string | null>(null);

  const matchedAlert =
    safetyAlerts.find((a) => a.shareToken === shareToken) || safetyAlerts[0] || null;
  const isSosOpen = matchedAlert ? matchedAlert.status === 'OPEN' : true;

  useEffect(() => {
    const timer = setInterval(() => setElapsedSec((p) => p + 1), 1000);
    const unsubRealtime = subscribeToGuardianRealtime(shareToken || '', () => {
      setElapsedSec(1);
    });
    return () => {
      clearInterval(timer);
      unsubRealtime();
    };
  }, [shareToken]);

  return (
    <SafeAreaView style={styles.safe}>
      {/* Top Bar */}
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <Text style={styles.headerTitle}>Emergency Guardian</Text>
        <View style={styles.avatarCircle}>
          <Text style={styles.avatarText}>SS</Text>
        </View>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Stitch SCR-05 Full-Bleed Crimson Alert Hero */}
        <View style={[styles.alertHero, !isSosOpen && { backgroundColor: Colors.primaryDeep }]}>
          <View style={styles.heroTopRow}>
            <View style={styles.heroBadgeCircle}>
              <Ionicons
                name={isSosOpen ? 'radio' : 'shield-checkmark'}
                size={22}
                color="#FFFFFF"
              />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={styles.heroKicker}>
                {isSosOpen ? '● SIAGA DARURAT AKTIF' : '● STATUS PERJALANAN AMAN'}
              </Text>
              <Text style={styles.heroTitle}>
                {isSosOpen
                  ? 'Siska Safitri Mengaktifkan GoSafe SOS'
                  : 'Siska Safitri Dikonfirmasi Aman'}
              </Text>
              <Text style={styles.heroSub}>
                Tautan darurat otomatis dibagikan kepada Anda sebagai Kontak Prioritas Keluarga.
              </Text>
            </View>
          </View>

          <View style={styles.satgasDarkBar}>
            <View style={styles.rowGapSm}>
              <Ionicons name="shield-checkmark" size={18} color={Colors.primaryFixed} />
              <View>
                <Text style={styles.satgasTicketLabel}>
                  TIKET SATGAS #{matchedAlert?.satgasTicketId || 'GS-88219'}
                </Text>
                <Text style={styles.satgasStatusText}>
                  Respons Satgas: {isSosOpen ? 'Terhubung' : 'Selesai'}
                </Text>
              </View>
            </View>
            <View style={styles.elapsedPill}>
              <Text style={styles.elapsedText}>● {elapsedSec} dtk lalu</Text>
            </View>
          </View>
        </View>

        <View style={styles.body}>
          {/* Live Guardian Map Card */}
          <RouteVectorMap
            mode="guardian"
            alertActive={isSosOpen}
            topLeftBadge="GPS Akurasi Tinggi (±2m)"
            topRightBadge={isSosOpen ? 'DEVIASI TERDETEKSI' : 'KORIDOR AMAN'}
            driverLabel={
              isSosOpen
                ? `Menyimpang ${(matchedAlert?.deviationKm ?? 1.2).toFixed(1)} km • 38 km/jam`
                : 'Rute Normal • 38 km/jam'
            }
            secondaryLabel="Jl. Gatot Subroto Barat"
            bottomPill="Titik Jemput: Lobi Selatan Kota Kasablanka → Penyimpangan: Kuningan Barat"
            height={235}
          />

          {/* 2-Column Telemetry Cards (Aqua-Mint Audio + Lavender Battery) */}
          <View style={styles.dualCards}>
            <View style={styles.audioTile}>
              <View style={styles.rowBetween}>
                <Ionicons name="mic-outline" size={20} color={Colors.onSecondaryFixed} />
                <View style={styles.aktifPill}>
                  <Text style={styles.aktifText}>AKTIF</Text>
                </View>
              </View>
              <Text style={styles.audioTitle}>Enkripsi Audio Kabin</Text>
              <Text style={styles.audioDesc}>
                Streaming langsung aman AES-256 ke pusat Satgas
              </Text>
            </View>

            <View style={styles.batteryTile}>
              <View style={styles.rowBetween}>
                <Ionicons name="battery-charging-outline" size={20} color={Colors.primaryDeep} />
                <Text style={styles.signal4G}>▲ 4G Kuat</Text>
              </View>
              <Text style={styles.batteryBig}>
                68% <Text style={styles.batteryUnit}>Baterai HP Siska</Text>
              </Text>
              <Text style={styles.batteryDesc}>Telemetri sensor aktif normal</Text>
            </View>
          </View>

          {/* Vehicle & Driver Card */}
          <View style={[styles.driverCard, Shadows.card]}>
            <View style={styles.rowBetween}>
              <Text style={styles.driverKicker}>DATA KENDARAAN &amp; PENGEMUDI</Text>
              <View style={styles.orderChip}>
                <Text style={styles.orderChipText}>Order #GK-499120</Text>
              </View>
            </View>

            <View style={styles.driverMainRow}>
              <View style={styles.driverAvatar}>
                <Text style={styles.driverAvatarText}>{activeTrip.driver.initials}</Text>
              </View>
              <View style={{ flex: 1 }}>
                <View style={styles.rowGapSm}>
                  <Text style={styles.driverName}>{activeTrip.driver.name}</Text>
                  <View style={styles.ratingChip}>
                    <Text style={styles.ratingText}>★ {activeTrip.driver.rating.toFixed(1)}</Text>
                  </View>
                </View>
                <Text style={styles.driverVehicle}>{activeTrip.driver.vehicleModel}</Text>
                <View style={[styles.rowGapSm, { marginTop: 6 }]}>
                  <View style={styles.plateChip}>
                    <Text style={styles.plateText}>{activeTrip.driver.vehiclePlate}</Text>
                  </View>
                  <Text style={styles.speedText}>⚡ 38 km/jam</Text>
                </View>
              </View>
            </View>
          </View>

          {matchedAlert && (
            <View style={styles.hashStrip}>
              <Text style={styles.hashLabel}>SHA-256 AUDIO EVIDENCE (UU PDP 30 HARI)</Text>
              <Text style={styles.hashCode} numberOfLines={1}>
                {matchedAlert.encryptedAudioHash}
              </Text>
            </View>
          )}

          {resolvedMsg && (
            <View style={styles.resolvedBanner}>
              <Text style={styles.resolvedText}>✓ {resolvedMsg}</Text>
            </View>
          )}

          {/* 3 Stacked Quick Response CTAs */}
          <View style={styles.rowBetween}>
            <Text style={styles.respHeading}>Tindakan Respons Cepat</Text>
            <Text style={styles.respSub}>Jalur Prioritas Bebas Pulsa</Text>
          </View>

          <Pressable
            style={styles.callSiskaBtn}
            onPress={() => void Linking.openURL('tel:+6281288219000')}
          >
            <Ionicons name="call" size={18} color="#FFFFFF" />
            <Text style={styles.callSiskaText}>Telepon Siska Langsung</Text>
          </Pressable>

          <Pressable
            style={[styles.hotlineBtn, Shadows.card]}
            onPress={() => void Linking.openURL('tel:021500888')}
          >
            <View style={styles.rowGapSm}>
              <Ionicons name="shield-outline" size={18} color={Colors.alertRed} />
              <Text style={styles.hotlineTitle}>Hubungi Hotline Satgas GoSafe</Text>
            </View>
            <View style={styles.hotlineNumPill}>
              <Text style={styles.hotlineNumText}>021-500-888</Text>
            </View>
          </Pressable>

          <Pressable
            style={styles.policeBtn}
            onPress={() => void Linking.openURL('tel:110')}
          >
            <Ionicons name="shield-half" size={18} color="#FFFFFF" />
            <Text style={styles.policeBtnText}>Teruskan Titik Koordinat ke Polisi (110)</Text>
          </Pressable>

          {isSosOpen && matchedAlert && (
            <Pressable
              style={styles.resolveBtn}
              onPress={() => {
                resolveSosAlert(matchedAlert.shareToken);
                setResolvedMsg('Tiket SOS berhasil ditandai RESOLVED.');
              }}
            >
              <Text style={styles.resolveBtnText}>Tandai Penumpang Aman (Selesaikan SOS)</Text>
            </Pressable>
          )}
        </View>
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
    height: 56,
    backgroundColor: Colors.surfaceLowest,
  },
  backBtn: { width: 36, height: 36, borderRadius: 18, alignItems: 'center', justifyContent: 'center' },
  headerTitle: { fontSize: 16, fontFamily: Fonts.headingBold, color: Colors.dark },
  avatarCircle: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingBold },
  scroll: { paddingBottom: 32 },
  alertHero: {
    backgroundColor: Colors.alertRed,
    padding: 16,
    gap: 14,
  },
  heroTopRow: { flexDirection: 'row', alignItems: 'flex-start', gap: 12 },
  heroBadgeCircle: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: 'rgba(255,255,255,0.2)',
    alignItems: 'center',
    justifyContent: 'center',
  },
  heroKicker: { color: '#FFDAD6', fontSize: 10, fontFamily: Fonts.headingExtraBold, letterSpacing: 0.7 },
  heroTitle: { color: '#FFFFFF', fontSize: 18, fontFamily: Fonts.headingBold, marginTop: 2 },
  heroSub: { color: '#FEE2E2', fontSize: 12, fontFamily: Fonts.bodyRegular, marginTop: 4, lineHeight: 17 },
  satgasDarkBar: {
    backgroundColor: Colors.inverseSurface,
    borderRadius: 14,
    padding: 12,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' },
  satgasTicketLabel: { color: '#94A3B8', fontSize: 10, fontFamily: Fonts.headingBold },
  satgasStatusText: { color: '#FFFFFF', fontSize: 13, fontFamily: Fonts.headingBold },
  elapsedPill: { backgroundColor: Colors.primary, paddingHorizontal: 10, paddingVertical: 5, borderRadius: 999 },
  elapsedText: { color: '#FFFFFF', fontSize: 10, fontFamily: Fonts.headingBold },
  body: { padding: 16, gap: 12 },
  dualCards: { flexDirection: 'row', gap: 10 },
  audioTile: {
    flex: 1,
    backgroundColor: Colors.secondaryFixed,
    borderRadius: 16,
    padding: 14,
    gap: 6,
  },
  aktifPill: { backgroundColor: 'rgba(0,107,90,0.16)', paddingHorizontal: 8, paddingVertical: 3, borderRadius: 999 },
  aktifText: { fontSize: 9, fontFamily: Fonts.headingExtraBold, color: Colors.onSecondaryFixed },
  audioTitle: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed, marginTop: 4 },
  audioDesc: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.onSecondaryContainer, lineHeight: 15 },
  batteryTile: {
    flex: 1,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 16,
    padding: 14,
    gap: 6,
  },
  signal4G: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  batteryBig: { fontSize: 20, fontFamily: Fonts.headingExtraBold, color: Colors.dark, marginTop: 2 },
  batteryUnit: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  batteryDesc: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, lineHeight: 15 },
  driverCard: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 14, gap: 12 },
  driverKicker: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.textMuted, letterSpacing: 0.5 },
  orderChip: { backgroundColor: Colors.surfaceContainer, paddingHorizontal: 8, paddingVertical: 3, borderRadius: 999 },
  orderChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.dark },
  driverMainRow: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  driverAvatar: {
    width: 52,
    height: 52,
    borderRadius: 26,
    backgroundColor: Colors.inverseSurface,
    alignItems: 'center',
    justifyContent: 'center',
  },
  driverAvatarText: { color: '#FFFFFF', fontSize: 16, fontFamily: Fonts.headingBold },
  driverName: { fontSize: 15, fontFamily: Fonts.headingBold, color: Colors.dark },
  ratingChip: { backgroundColor: Colors.surfaceLow, paddingHorizontal: 7, paddingVertical: 2, borderRadius: 8 },
  ratingText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  driverVehicle: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, marginTop: 2 },
  plateChip: { backgroundColor: Colors.surfaceContainer, paddingHorizontal: 9, paddingVertical: 4, borderRadius: 8 },
  plateText: { fontSize: 12, fontFamily: Fonts.headingExtraBold, color: Colors.dark },
  speedText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  hashStrip: { backgroundColor: Colors.inverseSurface, borderRadius: 12, padding: 10, gap: 3 },
  hashLabel: { color: Colors.primaryFixed, fontSize: 9, fontFamily: Fonts.headingBold },
  hashCode: { color: '#E2E8F0', fontSize: 10, fontFamily: 'monospace' },
  resolvedBanner: { backgroundColor: Colors.primaryTint, padding: 10, borderRadius: 12 },
  resolvedText: { color: Colors.primaryDeep, fontSize: 12, fontFamily: Fonts.headingBold },
  respHeading: { fontSize: 14, fontFamily: Fonts.headingBold, color: Colors.dark, marginTop: 4 },
  respSub: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.textSecondary, marginTop: 4 },
  callSiskaBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  callSiskaText: { color: '#FFFFFF', fontSize: 14, fontFamily: Fonts.headingBold },
  hotlineBtn: {
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 999,
    paddingVertical: 12,
    paddingHorizontal: 16,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    borderWidth: 1,
    borderColor: '#FEE2E2',
  },
  hotlineTitle: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.alertRed },
  hotlineNumPill: { backgroundColor: Colors.errorContainer, paddingHorizontal: 10, paddingVertical: 5, borderRadius: 999 },
  hotlineNumText: { fontSize: 11, fontFamily: Fonts.headingExtraBold, color: Colors.onErrorContainer },
  policeBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.inverseSurface,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  policeBtnText: { color: '#FFFFFF', fontSize: 13, fontFamily: Fonts.headingBold },
  resolveBtn: {
    height: 44,
    borderRadius: 999,
    backgroundColor: Colors.primaryTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  resolveBtnText: { color: Colors.primaryDeep, fontSize: 12, fontFamily: Fonts.headingBold },
});
