import React, { useState } from 'react';
import {
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { router, useLocalSearchParams } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../src/theme/tokens';
import { RouteVectorMap } from '../src/components/RouteVectorMap';
import { filterDriversByEV } from '../src/core/domain/rules';
import { useGojekStore } from '../src/store/useGojekStore';

const RIDE_OPTIONS = [
  {
    id: 'gobareng',
    name: 'GoBareng',
    topBadge: 'Rekomendasi Hemat',
    secondBadge: '2/3 Kursi Terisi',
    eta: '24 menit ETA',
    desc: '1 Mobil berbagi rute searah (maks. +6 mnt)',
    regularPrice: 42000,
    finalPrice: 27000,
    discountTag: 'Hemat 35%',
    isEV: false,
    isCarpool: true,
    icon: 'people' as const,
  },
  {
    id: 'gocar_ev',
    name: 'GoCar EV',
    topBadge: 'Zero Emission EV',
    eta: '18 menit ETA',
    desc: 'Hyundai Ioniq 5 / Wuling Air EV',
    regularPrice: 42000,
    finalPrice: 42000,
    subRight: 'Ramah Lingkungan',
    isEV: true,
    isCarpool: false,
    icon: 'flash' as const,
  },
  {
    id: 'gocar',
    name: 'GoCar Reguler',
    topBadge: '1-4 Penumpang',
    eta: '18 menit ETA',
    desc: 'Perjalanan privat tanpa singgah',
    regularPrice: 42000,
    finalPrice: 42000,
    subRight: 'Tarif Tetap',
    isEV: false,
    isCarpool: false,
    icon: 'car' as const,
  },
];

export default function RideBookingScreen() {
  const params = useLocalSearchParams<{ dest?: string; ev?: string }>();
  const drivers = useGojekStore((s) => s.drivers);
  const gopayBalance = useGojekStore((s) => s.gopayBalance);
  const startTripBooking = useGojekStore((s) => s.startTripBooking);

  const [origin, setOrigin] = useState('Lobby Selatan, Mall Kota Kasablanka');
  const [extraStop, setExtraStop] = useState<string | null>(null);
  const [destination, setDestination] = useState(
    params.dest || 'Equity Tower, SCBD Sudirman'
  );
  const [evOnly, setEvOnly] = useState(params.ev === '1');
  const [oddEvenFree, setOddEvenFree] = useState(false);
  const [selectedId, setSelectedId] = useState(params.ev === '1' ? 'gocar_ev' : 'gobareng');
  const [promoActive, setPromoActive] = useState(true);

  const evDrivers = filterDriversByEV(drivers, evOnly);
  const visibleOptions = evOnly
    ? RIDE_OPTIONS.filter((o) => o.isEV || o.isCarpool)
    : RIDE_OPTIONS;
  const current = visibleOptions.find((o) => o.id === selectedId) || visibleOptions[0];

  const handleBook = () => {
    if (current.id === 'gobareng') {
      router.push({
        pathname: '/gobareng',
        params: { origin, dest: destination, ev: evOnly ? '1' : '0' },
      });
      return;
    }

    startTripBooking({
      serviceName: current.name,
      vehiclePower: current.isEV ? 'EV' : 'CARPOOL',
      origin,
      destination,
      fare: current.finalPrice,
      isEVOnly: evOnly || current.isEV,
    });
    router.push('/trip');
  };

  return (
    <SafeAreaView style={styles.safe}>
      {/* Top Bar */}
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <Text style={styles.headerTitle}>Ride Booking</Text>
        <Pressable style={styles.avatarCircle} onPress={() => router.push('/(tabs)/profile')}>
          <Text style={styles.avatarText}>SS</Text>
        </Pressable>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Ambient Route Map Header */}
        <View style={{ paddingHorizontal: 14, paddingTop: 6 }}>
          <RouteVectorMap
            mode="booking"
            topLeftBadge="Trafik Lancar • Est. 18–24 mnt"
            driverLabel={evOnly ? `${evDrivers.length} Armada EV Aktif` : 'Koridor Sudirman'}
            secondaryLabel={destination}
            height={185}
          />
        </View>

        {/* Bottom Sheet Surface */}
        <View style={[styles.sheet, Shadows.sheet]}>
          <View style={styles.dragHandle} />

          {/* Soft Lavender Route Container */}
          <View style={styles.routeBox}>
            <View style={styles.routeRow}>
              <View style={styles.greenPinOuter}>
                <View style={styles.greenPinInner} />
              </View>
              <View style={{ flex: 1 }}>
                <Text style={styles.routeCaption}>TITIK JEMPUT</Text>
                <TextInput value={origin} onChangeText={setOrigin} style={styles.routeInput} />
              </View>
              <Text style={styles.ubahText}>Ubah</Text>
            </View>

            {extraStop !== null && (
              <View style={styles.routeRow}>
                <View style={[styles.greenPinOuter, { backgroundColor: Colors.warningAmberTint }]}>
                  <View style={[styles.greenPinInner, { backgroundColor: Colors.warningAmber }]} />
                </View>
                <View style={{ flex: 1 }}>
                  <Text style={styles.routeCaption}>TITIK SINGGAH (MAKS 5 MNT)</Text>
                  <TextInput value={extraStop} onChangeText={setExtraStop} style={styles.routeInput} />
                </View>
                <Pressable onPress={() => setExtraStop(null)}>
                  <Text style={[styles.ubahText, { color: Colors.alertRed }]}>Hapus</Text>
                </Pressable>
              </View>
            )}

            <View style={styles.routeRow}>
              <View style={styles.redPinWrap}>
                <Ionicons name="location" size={16} color={Colors.alertRed} />
              </View>
              <View style={{ flex: 1 }}>
                <Text style={styles.routeCaption}>TUJUAN AKHIR</Text>
                <TextInput
                  value={destination}
                  onChangeText={setDestination}
                  style={styles.routeInput}
                />
              </View>
              <Text style={styles.ubahText}>Ubah</Text>
            </View>

            {extraStop === null && (
              <Pressable
                style={styles.addStopPill}
                onPress={() => setExtraStop('SD Menteng 01 (Singgah 1)')}
              >
                <Ionicons name="add-circle-outline" size={16} color={Colors.primaryDeep} />
                <Text style={styles.addStopText}>+ Tambah Titik Singgah (Maks. 3)</Text>
              </Pressable>
            )}
          </View>

          {/* Filter Rute & Armada */}
          <View style={styles.filterHeader}>
            <Text style={styles.filterTitle}>Filter Rute &amp; Armada</Text>
            <Text style={styles.netZeroText}>🌱 Mendukung Target Net Zero 2030</Text>
          </View>

          <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginVertical: 2 }}>
            <Pressable
              onPress={() => setEvOnly(!evOnly)}
              style={[styles.evFilterPill, evOnly && styles.evFilterPillActive]}
            >
              <Ionicons
                name="flash"
                size={15}
                color={evOnly ? '#FFFFFF' : Colors.onSecondaryFixed}
              />
              <Text style={[styles.evFilterText, evOnly && { color: '#FFFFFF' }]}>
                Armada Listrik (EV)
              </Text>
              <View style={styles.co2Chip}>
                <Text style={styles.co2ChipText}>-420g CO₂</Text>
              </View>
            </Pressable>

            <Pressable
              onPress={() => setOddEvenFree(!oddEvenFree)}
              style={[styles.secondaryFilterPill, oddEvenFree && styles.evFilterPillActive]}
            >
              <Ionicons
                name="calendar-outline"
                size={14}
                color={oddEvenFree ? '#FFFFFF' : Colors.dark}
              />
              <Text style={[styles.secondaryFilterText, oddEvenFree && { color: '#FFFFFF' }]}>
                Bebas Ganjil Genap
              </Text>
            </Pressable>
          </ScrollView>

          {/* Service Selection Cards */}
          <View style={{ gap: 10 }}>
            {visibleOptions.map((opt) => {
              const selected = current.id === opt.id;
              return (
                <Pressable
                  key={opt.id}
                  onPress={() => setSelectedId(opt.id)}
                  style={[
                    styles.rideCard,
                    Shadows.card,
                    selected && styles.rideCardSelected,
                  ]}
                >
                  <View style={styles.rideTopRow}>
                    <View style={styles.rowGapXs}>
                      <View
                        style={[
                          styles.topBadge,
                          opt.isEV && { backgroundColor: Colors.secondaryFixed },
                        ]}
                      >
                        <Text
                          style={[
                            styles.topBadgeText,
                            opt.isEV && { color: Colors.onSecondaryFixed },
                          ]}
                        >
                          {opt.topBadge}
                        </Text>
                      </View>
                      {opt.secondBadge && (
                        <View style={styles.seatPill}>
                          <Text style={styles.seatPillText}>{opt.secondBadge}</Text>
                        </View>
                      )}
                    </View>
                    <Text style={styles.etaLabel}>{opt.eta}</Text>
                  </View>

                  <View style={styles.rideBodyRow}>
                    <View
                      style={[
                        styles.vehicleIconBox,
                        opt.isCarpool && { backgroundColor: Colors.primaryTint },
                        opt.isEV && { backgroundColor: Colors.ecoTealTint },
                      ]}
                    >
                      <Ionicons
                        name={opt.icon}
                        size={24}
                        color={opt.isEV ? Colors.ecoTeal : Colors.primaryDeep}
                      />
                    </View>

                    <View style={{ flex: 1 }}>
                      <Text style={styles.rideName}>
                        {opt.isCarpool && evOnly ? 'GoBareng EV' : opt.name}
                      </Text>
                      <Text style={styles.rideDesc} numberOfLines={1}>
                        {opt.desc}
                      </Text>
                    </View>

                    <View style={{ alignItems: 'flex-end' }}>
                      {opt.discountTag && (
                        <View style={styles.rowGapXs}>
                          <Text style={styles.strikeText}>
                            Rp {opt.regularPrice.toLocaleString('id-ID')}
                          </Text>
                          <View style={styles.hematBadge}>
                            <Text style={styles.hematBadgeText}>{opt.discountTag}</Text>
                          </View>
                        </View>
                      )}
                      <Text
                        style={[
                          styles.ridePrice,
                          opt.discountTag && { color: Colors.primaryDeep },
                        ]}
                      >
                        Rp {opt.finalPrice.toLocaleString('id-ID')}
                      </Text>
                      {opt.subRight && (
                        <Text
                          style={[
                            styles.subRight,
                            opt.isEV && { color: Colors.ecoTeal },
                          ]}
                        >
                          {opt.subRight}
                        </Text>
                      )}
                    </View>
                  </View>
                </Pressable>
              );
            })}
          </View>

          {/* Payment Bar */}
          <View style={styles.paymentRow}>
            <View style={styles.rowGapSm}>
              <View style={styles.payIconBox}>
                <Ionicons name="wallet-outline" size={18} color={Colors.dark} />
              </View>
              <View>
                <Text style={styles.payLabel}>Metode Pembayaran</Text>
                <Text style={styles.payValue}>
                  GoPay <Text style={{ fontFamily: Fonts.bodyRegular }}>(Rp {gopayBalance.toLocaleString('id-ID')})</Text>
                </Text>
              </View>
            </View>

            <Pressable
              style={[styles.promoPill, !promoActive && { backgroundColor: Colors.surfaceContainer }]}
              onPress={() => setPromoActive(!promoActive)}
            >
              <Ionicons name="pricetag-outline" size={13} color={Colors.onSecondaryFixed} />
              <Text style={styles.promoPillText}>
                {promoActive ? '1 Promo Dipakai' : '+ Pakai Promo'}
              </Text>
            </Pressable>
          </View>

          {/* Primary Booking CTA */}
          <Pressable style={styles.ctaPill} onPress={handleBook}>
            <Ionicons name="car" size={18} color="#FFFFFF" />
            <Text style={styles.ctaText}>
              Pesan {current.name} — Rp {current.finalPrice.toLocaleString('id-ID')}
            </Text>
          </Pressable>

          <Text style={styles.trustFootnote}>
            🛡 Perjalanan dilindungi Asuransi Jiwa &amp; Protokol Keamanan GoSafe 24/7
          </Text>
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
  scroll: { paddingBottom: 24 },
  sheet: {
    marginTop: 12,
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
    marginBottom: 4,
  },
  routeBox: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 18,
    padding: 14,
    gap: 12,
  },
  routeRow: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  greenPinOuter: {
    width: 24,
    height: 24,
    borderRadius: 12,
    backgroundColor: '#DCFCE7',
    alignItems: 'center',
    justifyContent: 'center',
  },
  greenPinInner: { width: 10, height: 10, borderRadius: 5, backgroundColor: Colors.primary },
  redPinWrap: {
    width: 24,
    height: 24,
    borderRadius: 12,
    backgroundColor: Colors.errorContainer,
    alignItems: 'center',
    justifyContent: 'center',
  },
  routeCaption: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.textMuted, letterSpacing: 0.4 },
  routeInput: { fontSize: 13, fontFamily: Fonts.headingSemiBold, color: Colors.dark, paddingVertical: 2 },
  ubahText: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  addStopPill: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 6,
    backgroundColor: Colors.surfaceContainer,
    borderRadius: 999,
    paddingVertical: 9,
  },
  addStopText: { fontSize: 12, fontFamily: Fonts.headingSemiBold, color: Colors.primaryDeep },
  filterHeader: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  filterTitle: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  netZeroText: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.ecoTeal },
  evFilterPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: Colors.secondaryFixed,
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: 999,
    marginRight: 8,
  },
  evFilterPillActive: { backgroundColor: Colors.ecoTeal },
  evFilterText: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  co2Chip: { backgroundColor: Colors.ecoTeal, paddingHorizontal: 7, paddingVertical: 2, borderRadius: 999 },
  co2ChipText: { color: '#FFFFFF', fontSize: 10, fontFamily: Fonts.headingBold },
  secondaryFilterPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: Colors.surfaceLow,
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: 999,
  },
  secondaryFilterText: { fontSize: 12, fontFamily: Fonts.headingSemiBold, color: Colors.dark },
  rideCard: {
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 18,
    padding: 14,
    borderWidth: 1,
    borderColor: '#E9EDFF',
    gap: 10,
  },
  rideCardSelected: { borderWidth: 2, borderColor: Colors.primary },
  rideTopRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  rowGapXs: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  topBadge: { backgroundColor: Colors.surfaceContainer, paddingHorizontal: 8, paddingVertical: 3, borderRadius: 8 },
  topBadgeText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.dark },
  seatPill: { backgroundColor: Colors.secondaryFixed, paddingHorizontal: 8, paddingVertical: 3, borderRadius: 8 },
  seatPillText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  etaLabel: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.textSecondary },
  rideBodyRow: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  vehicleIconBox: {
    width: 48,
    height: 48,
    borderRadius: 14,
    backgroundColor: Colors.surfaceLow,
    alignItems: 'center',
    justifyContent: 'center',
  },
  rideName: { fontSize: 16, fontFamily: Fonts.headingBold, color: Colors.dark },
  rideDesc: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, marginTop: 2 },
  strikeText: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textMuted, textDecorationLine: 'line-through' },
  hematBadge: { backgroundColor: '#DCFCE7', paddingHorizontal: 6, paddingVertical: 2, borderRadius: 6 },
  hematBadgeText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  ridePrice: { fontSize: 17, fontFamily: Fonts.headingBold, color: Colors.dark, marginTop: 2 },
  subRight: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.textMuted, marginTop: 2 },
  paymentRow: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 16,
    padding: 12,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  payIconBox: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.surfaceHigh,
    alignItems: 'center',
    justifyContent: 'center',
  },
  payLabel: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  payValue: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  promoPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 5,
    backgroundColor: Colors.secondaryFixed,
    paddingHorizontal: 10,
    paddingVertical: 7,
    borderRadius: 999,
  },
  promoPillText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  ctaPill: {
    height: 52,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  ctaText: { color: '#FFFFFF', fontSize: 15, fontFamily: Fonts.headingBold },
  trustFootnote: {
    fontSize: 11,
    fontFamily: Fonts.bodyRegular,
    color: Colors.textSecondary,
    textAlign: 'center',
  },
});
