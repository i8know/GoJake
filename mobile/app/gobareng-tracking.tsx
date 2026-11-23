import React, { useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../src/theme/tokens';
import { RouteVectorMap } from '../src/components/RouteVectorMap';
import { useGojekStore } from '../src/store/useGojekStore';

export default function GoBarengTrackingScreen() {
  const activeCarpool = useGojekStore((s) => s.activeCarpool);
  const activeTrip = useGojekStore((s) => s.activeTrip);
  const completeActiveTrip = useGojekStore((s) => s.completeActiveTrip);

  const [step, setStep] = useState<1 | 2 | 3>(2);

  return (
    <SafeAreaView style={styles.safe}>
      {/* Top Bar */}
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <Text style={styles.headerTitle}>Pelacakan Rute GoBareng</Text>
        <Pressable style={styles.backBtn} onPress={() => router.push('/trip')}>
          <Ionicons name="help-circle-outline" size={22} color={Colors.dark} />
        </Pressable>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Ambient Carpool Map */}
        <RouteVectorMap
          mode="tracking"
          topLeftBadge="Jalur Koridor Cepat • Bebas Ganjil Genap"
          topRightBadge="GPS Akurat"
          driverLabel={`${activeTrip.driver.vehiclePlate} • Tahap ${step}/3`}
          secondaryLabel="Tujuan Anda • SCBD Tower 2 (12 mnt)"
          height={220}
        />

        {/* Stitch SCR-07 Vibrant Green Status Banner */}
        <Pressable
          style={styles.greenBanner}
          onPress={() => setStep((s) => (s >= 3 ? 1 : ((s + 1) as 1 | 2 | 3)))}
        >
          <View style={styles.rowBetween}>
            <View style={styles.rowGapSm}>
              <Ionicons name="navigate" size={18} color="#FFFFFF" />
              <Text style={styles.bannerTitle}>Menuju Lokasi Penurunan...</Text>
            </View>
            <View style={styles.timeWhitePill}>
              <Text style={styles.timeWhiteText}>08:38 WIB</Text>
            </View>
          </View>
          <Text style={styles.bannerSub}>
            ✓ Deviasi Waktu Aktual: +5 mnt (Sesuai Garansi &lt; 10 mnt) • Ketuk untuk simulasi tahap {step}/3
          </Text>
        </Pressable>

        {/* Urutan Rute Berbagi Card */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View style={styles.rowGapSm}>
              <Ionicons name="git-branch-outline" size={18} color={Colors.dark} />
              <Text style={styles.cardHeading}>Urutan Rute Berbagi</Text>
            </View>
            <View style={styles.aquaPill}>
              <Text style={styles.aquaPillText}>Carpool 2 Orang</Text>
            </View>
          </View>

          {/* Stop 1: Done */}
          <View style={styles.stopRow}>
            <View style={styles.doneCircle}>
              <Ionicons name="checkmark" size={13} color="#FFFFFF" />
            </View>
            <View style={{ flex: 1 }}>
              <View style={styles.rowBetween}>
                <Text style={styles.stopTitle}>Jemput Siska (Anda)</Text>
                <Text style={styles.stopTime}>08:18 WIB</Text>
              </View>
              <Text style={styles.stopSub}>Lobi Selatan Casablanca • Selesai</Text>
            </View>
          </View>

          {/* Stop 2: Highlighted Active Drop-Off */}
          <View style={styles.activeDropCard}>
            <View style={styles.rowGapSm}>
              <View style={styles.activeCarCircle}>
                <Ionicons name="car" size={14} color="#FFFFFF" />
              </View>
              <View style={{ flex: 1 }}>
                <View style={styles.rowBetween}>
                  <View style={styles.rowGapXs}>
                    <Text style={styles.stopTitle}>Turun di SCBD Tower 2</Text>
                    <View style={styles.andaChip}>
                      <Text style={styles.andaChipText}>Anda</Text>
                    </View>
                  </View>
                  <Text style={styles.etaGreen}>~12 mnt lagi</Text>
                </View>
                <Text style={styles.stopSub}>Estimasi kedatangan pukul 08:38 WIB</Text>
              </View>
            </View>

            <View style={styles.dropTipBox}>
              <Ionicons name="information-circle-outline" size={15} color={Colors.commuteBlue} />
              <Text style={styles.dropTipText}>
                Driver akan berhenti di <Text style={{ fontFamily: Fonts.headingBold, color: Colors.primaryDeep }}>Drop-Off Lobby Barat</Text>
              </Text>
            </View>
          </View>

          {/* Stop 3: Co-rider drop-off */}
          <View style={styles.stopRow}>
            <View style={styles.nextCircle}>
              <Ionicons name="person-outline" size={13} color={Colors.dark} />
            </View>
            <View style={{ flex: 1 }}>
              <View style={styles.rowBetween}>
                <Text style={styles.stopTitle}>Turun di Gedung IDX</Text>
                <Text style={styles.stopTime}>08:44 WIB</Text>
              </View>
              <Text style={styles.stopSub}>
                Penumpang 1 ({activeCarpool?.passengerAlias || 'Rian P.'}) • Estimasi 16 mnt lagi
              </Text>
            </View>
          </View>

          <View style={styles.privacyStrip}>
            <Ionicons name="lock-closed-outline" size={15} color={Colors.ecoTeal} />
            <Text style={styles.privacyText}>
              Privasi terjaga: Kontak &amp; identitas lengkap penumpang lain dienkripsi secara penuh.
            </Text>
          </View>
        </View>

        {/* Driver & GoSafe Protocol Card */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View style={styles.rowGapSm}>
              <View style={styles.driverAvatar}>
                <Text style={styles.driverAvatarText}>{activeTrip.driver.initials}</Text>
              </View>
              <View>
                <Text style={styles.stopTitle}>
                  Pak {activeTrip.driver.name}{' '}
                  <Text style={{ color: Colors.primaryDeep }}>★ {activeTrip.driver.rating.toFixed(1)}</Text>
                </Text>
                <Text style={styles.stopSub}>
                  {activeTrip.driver.vehicleModel} • {activeTrip.driver.vehiclePlate}
                </Text>
              </View>
            </View>

            <View style={styles.rowGapXs}>
              <View style={styles.roundAction}>
                <Ionicons name="call-outline" size={17} color={Colors.primaryDeep} />
              </View>
              <View style={styles.roundAction}>
                <Ionicons name="chatbubble-outline" size={17} color={Colors.primaryDeep} />
              </View>
            </View>
          </View>

          <View style={styles.gosafeStrip}>
            <Ionicons name="shield-checkmark" size={18} color={Colors.primaryDeep} />
            <View style={{ flex: 1 }}>
              <Text style={styles.stopTitle}>Protokol GoSafe Aktif</Text>
              <Text style={styles.stopSub}>Audio AES-256 merekam otomatis selama trip</Text>
            </View>
            <Pressable onPress={() => router.push('/trip')}>
              <Text style={styles.detailLink}>Detail</Text>
            </Pressable>
          </View>
        </View>

        {/* Locked Fare & Joint Carbon Impact Card */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View>
              <Text style={styles.kicker}>TARIF TERKUNCI GOBARENG</Text>
              <View style={styles.rowGapXs}>
                <Text style={styles.lockedFare}>
                  Rp {(activeCarpool?.splitFare ?? 27000).toLocaleString('id-ID')}
                </Text>
                <Text style={styles.hematSub}>/ hemat {activeCarpool?.discountPct ?? 35}%</Text>
              </View>
            </View>
            <View style={styles.gopayPill}>
              <Ionicons name="wallet-outline" size={13} color={Colors.commuteBlue} />
              <Text style={styles.gopayPillText}>GoPay Terpotong</Text>
            </View>
          </View>

          <View style={styles.ecoJointBox}>
            <View style={styles.ecoLeafCircle}>
              <Ionicons name="leaf-outline" size={18} color={Colors.onSecondaryFixed} />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={styles.ecoJointTitle}>Kontribusi Bersama Lingkungan</Text>
              <Text style={styles.ecoJointDesc}>
                2 penumpang berbagi 1 mobil memotong <Text style={{ fontFamily: Fonts.headingBold }}>380g emisi CO₂</Text> pada koridor Gatot Subroto pagi ini!
              </Text>
            </View>
          </View>

          <Pressable
            style={styles.completeTripBtn}
            onPress={() => {
              completeActiveTrip();
              router.push('/trip-summary');
            }}
          >
            <Text style={styles.completeTripText}>Selesaikan Perjalanan &amp; Lihat Eco-Receipt (SCR-10)</Text>
          </Pressable>
        </View>
      </ScrollView>

      {/* Stitch SCR-07 Sticky Bottom Bar with Crimson SOS 1-Ketuk Pill */}
      <View style={styles.stickyBar}>
        <View style={styles.rowGapSm}>
          <View style={styles.etaClockCircle}>
            <Ionicons name="time-outline" size={18} color={Colors.primaryDeep} />
          </View>
          <View>
            <Text style={styles.stickyKicker}>Estimasi Tujuan Anda</Text>
            <Text style={styles.stickyEta}>Tiba dlm 12 mnt</Text>
          </View>
        </View>

        <Pressable style={styles.sos1TapBtn} onPress={() => router.push('/trip')}>
          <Ionicons name="alert-circle" size={16} color="#FFFFFF" />
          <Text style={styles.sos1TapText}>SOS 1-Ketuk</Text>
        </Pressable>
      </View>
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
  scroll: { padding: 14, gap: 12, paddingBottom: 96 },
  greenBanner: {
    backgroundColor: Colors.primary,
    borderRadius: 18,
    padding: 14,
    gap: 8,
  },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  rowGapXs: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  bannerTitle: { color: '#FFFFFF', fontSize: 15, fontFamily: Fonts.headingBold },
  timeWhitePill: { backgroundColor: '#FFFFFF', paddingHorizontal: 10, paddingVertical: 4, borderRadius: 999 },
  timeWhiteText: { color: Colors.primaryDeep, fontSize: 11, fontFamily: Fonts.headingExtraBold },
  bannerSub: { color: '#DCFCE7', fontSize: 11, fontFamily: Fonts.bodyMedium },
  card: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 15, gap: 12 },
  cardHeading: { fontSize: 15, fontFamily: Fonts.headingBold, color: Colors.dark },
  aquaPill: { backgroundColor: Colors.secondaryFixed, paddingHorizontal: 10, paddingVertical: 4, borderRadius: 999 },
  aquaPillText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  stopRow: { flexDirection: 'row', alignItems: 'flex-start', gap: 10 },
  doneCircle: {
    width: 24,
    height: 24,
    borderRadius: 12,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  nextCircle: {
    width: 24,
    height: 24,
    borderRadius: 12,
    backgroundColor: Colors.surfaceContainer,
    alignItems: 'center',
    justifyContent: 'center',
  },
  stopTitle: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  stopSub: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, marginTop: 2 },
  stopTime: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.textMuted },
  activeDropCard: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 12,
    gap: 10,
  },
  activeCarCircle: {
    width: 26,
    height: 26,
    borderRadius: 13,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  andaChip: { backgroundColor: Colors.primary, paddingHorizontal: 7, paddingVertical: 2, borderRadius: 6 },
  andaChipText: { color: '#FFFFFF', fontSize: 9, fontFamily: Fonts.headingBold },
  etaGreen: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  dropTipBox: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 10,
    padding: 9,
  },
  dropTipText: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, flex: 1 },
  privacyStrip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 12,
    padding: 10,
  },
  privacyText: { flex: 1, fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  driverAvatar: {
    width: 44,
    height: 44,
    borderRadius: 12,
    backgroundColor: Colors.inverseSurface,
    alignItems: 'center',
    justifyContent: 'center',
  },
  driverAvatarText: { color: '#FFFFFF', fontSize: 14, fontFamily: Fonts.headingBold },
  roundAction: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.surfaceLow,
    alignItems: 'center',
    justifyContent: 'center',
  },
  gosafeStrip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 12,
    padding: 10,
  },
  detailLink: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.commuteBlue },
  kicker: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.textMuted },
  lockedFare: { fontSize: 20, fontFamily: Fonts.headingExtraBold, color: Colors.dark },
  hematSub: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.textSecondary },
  gopayPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 5,
    backgroundColor: Colors.surfaceLow,
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 10,
  },
  gopayPillText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.commuteBlue },
  ecoJointBox: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    backgroundColor: Colors.ecoTealTint,
    borderRadius: 14,
    padding: 12,
  },
  ecoLeafCircle: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.secondaryFixed,
    alignItems: 'center',
    justifyContent: 'center',
  },
  ecoJointTitle: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.ecoTeal },
  ecoJointDesc: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.onSecondaryContainer, marginTop: 2, lineHeight: 16 },
  completeTripBtn: {
    height: 44,
    borderRadius: 999,
    backgroundColor: Colors.primaryTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  completeTripText: { color: Colors.primaryDeep, fontSize: 12, fontFamily: Fonts.headingBold },
  stickyBar: {
    position: 'absolute',
    bottom: 0,
    left: 0,
    right: 0,
    backgroundColor: Colors.surfaceLowest,
    borderTopWidth: 1,
    borderTopColor: '#E9EDFF',
    paddingHorizontal: 16,
    paddingVertical: 12,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  etaClockCircle: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.primaryTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  stickyKicker: { fontSize: 10, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  stickyEta: { fontSize: 14, fontFamily: Fonts.headingBold, color: Colors.dark },
  sos1TapBtn: {
    backgroundColor: Colors.alertRed,
    paddingHorizontal: 18,
    paddingVertical: 12,
    borderRadius: 999,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
  },
  sos1TapText: { color: '#FFFFFF', fontSize: 13, fontFamily: Fonts.headingExtraBold },
});
