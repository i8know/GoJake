import React, { useEffect, useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { router, useLocalSearchParams } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../src/theme/tokens';
import { RouteVectorMap } from '../src/components/RouteVectorMap';
import { useGojekStore } from '../src/store/useGojekStore';

export default function GoBarengMatchScreen() {
  const params = useLocalSearchParams<{ origin?: string; dest?: string; ev?: string }>();
  const origin = params.origin || 'Lobby Sel. Kasablanka';
  const dest = params.dest || 'SCBD & Equity Tower';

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
        <Text style={styles.headerTitle}>Konfirmasi GoBareng</Text>
        <Pressable style={styles.testChip} onPress={() => setSimulateTimeout((v) => !v)}>
          <Text style={styles.testChipText}>{simulateTimeout ? 'Cocokkan' : 'Tes 45s'}</Text>
        </Pressable>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Mint Status Pill */}
        <View style={styles.matchStatusPill}>
          <View style={styles.tealDot} />
          <Text style={styles.matchStatusText}>
            Pencocokan Cerdas Aktif • Koridor Searah 94% Cocok
          </Text>
        </View>

        <Text style={styles.headline}>Rute Anda Cocok dengan 1 Penumpang Lain</Text>
        <Text style={styles.lead}>
          Hemat biaya {activeCarpool?.discountPct ?? 35}% dengan deviasi waktu maksimal hanya +
          {activeCarpool?.estimatedDetourMin ?? 6} menit.
        </Text>

        {/* Map Card with Eco-Route Corridor Strip */}
        <View style={[styles.mapCard, Shadows.card]}>
          <RouteVectorMap
            mode="carpool"
            driverLabel="Lobby Penumpang 1 (Rian)"
            secondaryLabel={dest}
            bottomPill="Deviasi Jalur Hanya +1.1 km (+6 mnt)"
            height={175}
          />
          <View style={styles.corridorStrip}>
            <Text style={styles.corridorLeft} numberOfLines={1}>
              ➤ Koridor: Kasablanka → Jl. Gatot Subroto
            </Text>
            <Pressable onPress={() => setIsEVOnly(!isEVOnly)}>
              <Text style={styles.ecoRouteLink}>
                {isEVOnly ? '⚡ EV Aktif' : 'Eco-Route'}
              </Text>
            </Pressable>
          </View>
        </View>

        {simulateTimeout ? (
          <View style={styles.timeoutBox}>
            <Text style={styles.timeoutTitle}>
              ⏱ Tidak ditemukan kecocokan koridor dalam 45 detik
            </Text>
            <Text style={styles.timeoutSub}>
              Beralih cepat ke GoCar Reguler agar perjalanan Anda tetap tepat waktu (FR-14).
            </Text>
            <Pressable
              style={styles.ctaBtn}
              onPress={() => {
                startTripBooking({
                  serviceName: 'GoCar Reguler',
                  vehiclePower: 'CARPOOL',
                  origin,
                  destination: dest,
                  fare: 42000,
                  isEVOnly: false,
                });
                router.push('/trip');
              }}
            >
              <Text style={styles.ctaText}>Pindah Cepat ke GoCar Reguler — Rp 42.000</Text>
            </Pressable>
          </View>
        ) : (
          <>
            {/* Kapasitas Kursi Kendaraan (3 Explicit Seat Slots) */}
            <View style={[styles.card, Shadows.card]}>
              <View style={styles.rowBetween}>
                <View style={styles.rowGapSm}>
                  <Ionicons name="people-outline" size={18} color={Colors.dark} />
                  <Text style={styles.cardHeading}>Kapasitas Kursi Kendaraan</Text>
                </View>
                <View style={styles.seatMintBadge}>
                  <Text style={styles.seatMintText}>2/3 Kursi Terisi</Text>
                </View>
              </View>

              {/* Slot 1: Co-rider */}
              <View style={styles.seatSlot}>
                <View style={[styles.seatAvatar, { backgroundColor: '#CBD5E1' }]}>
                  <Text style={[styles.seatAvatarText, { color: Colors.dark }]}>R</Text>
                </View>
                <View style={{ flex: 1 }}>
                  <Text style={styles.seatName}>
                    {activeCarpool?.passengerAlias || 'Rian P.'} ✓ • ★ 4.9
                  </Text>
                  <Text style={styles.seatSub}>Sudah dijemput (Kursi Depan)</Text>
                </View>
                <View style={styles.activeGreenDot} />
              </View>

              {/* Slot 2: Current User */}
              <View style={[styles.seatSlot, { backgroundColor: Colors.primaryTint }]}>
                <View style={[styles.seatAvatar, { backgroundColor: Colors.primary }]}>
                  <Text style={styles.seatAvatarText}>S</Text>
                </View>
                <View style={{ flex: 1 }}>
                  <View style={styles.rowGapXs}>
                    <Text style={[styles.seatName, { color: Colors.primaryDeep }]}>Anda (Siska)</Text>
                    <View style={styles.verifiedTiny}>
                      <Text style={styles.verifiedTinyText}>Verified</Text>
                    </View>
                  </View>
                  <Text style={styles.seatSub}>Titik jemput berikutnya (Kursi Belakang)</Text>
                </View>
                <View style={styles.nextChip}>
                  <Text style={styles.nextChipText}>Next</Text>
                </View>
              </View>

              {/* Slot 3: Empty */}
              <View style={[styles.seatSlot, { opacity: 0.72 }]}>
                <View style={[styles.seatAvatar, { backgroundColor: Colors.surfaceContainer }]}>
                  <Ionicons name="person-outline" size={16} color={Colors.textMuted} />
                </View>
                <View style={{ flex: 1 }}>
                  <Text style={styles.seatName}>1 Kursi Kosong Tersedia</Text>
                  <Text style={styles.seatSub}>Tidak menambah deviasi &gt;10 mnt</Text>
                </View>
                <Ionicons name="lock-closed-outline" size={16} color={Colors.textMuted} />
              </View>
            </View>

            {/* Rincian Tarif Hemat Berbagi + Garansi Tepat Waktu */}
            <View style={[styles.card, Shadows.card]}>
              <View style={styles.rowBetween}>
                <Text style={styles.cardHeading}>Rincian Tarif Hemat Berbagi</Text>
                <View style={styles.hematPill}>
                  <Text style={styles.hematText}>Hemat {activeCarpool?.discountPct ?? 35}%</Text>
                </View>
              </View>

              <View style={styles.rowBetween}>
                <Text style={styles.feeLabel}>Tarif Normal GoCar Reguler</Text>
                <Text style={styles.feeStrike}>
                  Rp {(activeCarpool?.regularFare ?? 42000).toLocaleString('id-ID')}
                </Text>
              </View>

              <View style={styles.rowBetween}>
                <Text style={[styles.feeLabel, { color: Colors.primaryDeep, fontFamily: Fonts.headingSemiBold }]}>
                  Diskon Berbagi Rute (-{activeCarpool?.discountPct ?? 35}%)
                </Text>
                <Text style={[styles.feeLabel, { color: Colors.primaryDeep, fontFamily: Fonts.headingBold }]}>
                  - Rp {((activeCarpool?.regularFare ?? 42000) - (activeCarpool?.splitFare ?? 27000)).toLocaleString('id-ID')}
                </Text>
              </View>

              <View style={styles.divider} />

              <View style={styles.rowBetween}>
                <View>
                  <Text style={styles.totalLabel}>Total Tarif GoBareng</Text>
                  <Text style={styles.totalSub}>Termasuk asuransi perjalanan &amp; PPN</Text>
                </View>
                <Text style={styles.totalAmount}>
                  Rp {(activeCarpool?.splitFare ?? 27000).toLocaleString('id-ID')}
                </Text>
              </View>

              <View style={styles.guaranteeBox}>
                <Ionicons name="shield-checkmark-outline" size={18} color={Colors.ecoTeal} />
                <View style={{ flex: 1 }}>
                  <Text style={styles.guaranteeTitle}>Garansi Tepat Waktu GoBareng</Text>
                  <Text style={styles.guaranteeDesc}>
                    Maks. deviasi tiba +10 menit dari estimasi awal, atau otomatis terima cashback voucher 50%.
                  </Text>
                </View>
              </View>
            </View>

            {/* Kendaraan & Driver Card */}
            <View style={[styles.card, Shadows.card]}>
              <View style={styles.rowBetween}>
                <Text style={styles.kicker}>KENDARAAN &amp; DRIVER ANDA</Text>
                <View style={styles.etaChip}>
                  <Text style={styles.etaChipText}>⏱ Tiba dlm 4 menit</Text>
                </View>
              </View>

              <View style={styles.rowBetween}>
                <View style={styles.rowGapSm}>
                  <View style={styles.driverAvatar}>
                    <Text style={styles.driverAvatarText}>{activeTrip.driver.initials}</Text>
                  </View>
                  <View>
                    <Text style={styles.driverName}>Pak {activeTrip.driver.name}</Text>
                    <Text style={styles.seatSub}>
                      {activeTrip.driver.vehicleModel} • ★ {activeTrip.driver.rating.toFixed(1)}
                    </Text>
                  </View>
                </View>
                <View style={styles.plateChip}>
                  <Text style={styles.plateText}>{activeTrip.driver.vehiclePlate}</Text>
                </View>
              </View>

              <View style={styles.driverFooterStrip}>
                <Text style={styles.protocolOk}>✓ GoSafe Protocol Terverifikasi</Text>
                <Text style={styles.chatLink}>Chat Driver &gt;</Text>
              </View>
            </View>

            <Pressable style={styles.ctaBtn} onPress={() => router.push('/gobareng-tracking')}>
              <Ionicons name="people" size={18} color="#FFFFFF" />
              <Text style={styles.ctaText}>
                Konfirmasi &amp; Gabung Perjalanan — Rp {(activeCarpool?.splitFare ?? 27000).toLocaleString('id-ID')}
              </Text>
            </Pressable>

            <Text style={styles.bottomCaption}>
              💳 Pembayaran otomatis via GoPay. Pembatalan gratis sebelum driver tiba.
            </Text>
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
    height: 56,
    backgroundColor: Colors.surfaceLowest,
  },
  backBtn: { width: 36, height: 36, borderRadius: 18, alignItems: 'center', justifyContent: 'center' },
  headerTitle: { fontSize: 16, fontFamily: Fonts.headingBold, color: Colors.dark },
  testChip: { backgroundColor: Colors.surfaceContainer, paddingHorizontal: 10, paddingVertical: 6, borderRadius: 999 },
  testChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.dark },
  scroll: { padding: 16, gap: 12, paddingBottom: 32 },
  matchStatusPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    backgroundColor: Colors.secondaryFixed,
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 999,
  },
  tealDot: { width: 8, height: 8, borderRadius: 4, backgroundColor: Colors.ecoTeal },
  matchStatusText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  headline: { fontSize: 21, fontFamily: Fonts.headingBold, color: Colors.dark, lineHeight: 28 },
  lead: { fontSize: 13, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, lineHeight: 19 },
  mapCard: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 10, gap: 8 },
  corridorStrip: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', paddingHorizontal: 4 },
  corridorLeft: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.textSecondary, flex: 1 },
  ecoRouteLink: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.ecoTeal },
  timeoutBox: {
    backgroundColor: Colors.warningAmberTint,
    borderRadius: 18,
    padding: 16,
    gap: 10,
    borderWidth: 1,
    borderColor: Colors.warningAmber,
  },
  timeoutTitle: { fontSize: 14, fontFamily: Fonts.headingBold, color: Colors.warningAmberDark },
  timeoutSub: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.warningAmberDark },
  card: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 15, gap: 10 },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  rowGapXs: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  cardHeading: { fontSize: 14, fontFamily: Fonts.headingBold, color: Colors.dark },
  seatMintBadge: { backgroundColor: Colors.secondaryFixed, paddingHorizontal: 10, paddingVertical: 4, borderRadius: 999 },
  seatMintText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  seatSlot: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 10,
  },
  seatAvatar: { width: 34, height: 34, borderRadius: 17, alignItems: 'center', justifyContent: 'center' },
  seatAvatarText: { color: '#FFFFFF', fontSize: 13, fontFamily: Fonts.headingBold },
  seatName: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  seatSub: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, marginTop: 1 },
  activeGreenDot: { width: 8, height: 8, borderRadius: 4, backgroundColor: Colors.primary },
  verifiedTiny: { backgroundColor: '#DCFCE7', paddingHorizontal: 6, paddingVertical: 1, borderRadius: 6 },
  verifiedTinyText: { fontSize: 9, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  nextChip: { backgroundColor: Colors.primaryFixed, paddingHorizontal: 8, paddingVertical: 3, borderRadius: 8 },
  nextChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onPrimaryFixed },
  hematPill: { backgroundColor: '#DCFCE7', paddingHorizontal: 9, paddingVertical: 4, borderRadius: 999 },
  hematText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  feeLabel: { fontSize: 13, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  feeStrike: { fontSize: 13, fontFamily: Fonts.bodyRegular, color: Colors.textMuted, textDecorationLine: 'line-through' },
  divider: { height: 1, backgroundColor: Colors.surfaceContainer, marginVertical: 2 },
  totalLabel: { fontSize: 14, fontFamily: Fonts.headingBold, color: Colors.dark },
  totalSub: { fontSize: 10, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  totalAmount: { fontSize: 22, fontFamily: Fonts.headingExtraBold, color: Colors.dark },
  guaranteeBox: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: 8,
    backgroundColor: Colors.ecoTealTint,
    borderRadius: 12,
    padding: 11,
  },
  guaranteeTitle: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.ecoTeal },
  guaranteeDesc: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.onSecondaryContainer, marginTop: 2, lineHeight: 16 },
  kicker: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.textMuted },
  etaChip: { backgroundColor: Colors.primaryTint, paddingHorizontal: 8, paddingVertical: 3, borderRadius: 999 },
  etaChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  driverAvatar: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: Colors.inverseSurface,
    alignItems: 'center',
    justifyContent: 'center',
  },
  driverAvatarText: { color: '#FFFFFF', fontSize: 14, fontFamily: Fonts.headingBold },
  driverName: { fontSize: 14, fontFamily: Fonts.headingBold, color: Colors.dark },
  plateChip: { backgroundColor: Colors.surfaceContainer, paddingHorizontal: 8, paddingVertical: 4, borderRadius: 8 },
  plateText: { fontSize: 11, fontFamily: Fonts.headingExtraBold, color: Colors.dark },
  driverFooterStrip: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 12,
    paddingHorizontal: 12,
    paddingVertical: 9,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  protocolOk: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.dark },
  chatLink: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.ecoTeal },
  ctaBtn: {
    height: 52,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  ctaText: { color: '#FFFFFF', fontSize: 14, fontFamily: Fonts.headingBold },
  bottomCaption: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, textAlign: 'center' },
});
