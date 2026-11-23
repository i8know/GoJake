import React, { useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Switch, Text, View } from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../src/theme/tokens';
import { useGojekStore } from '../src/store/useGojekStore';

const COMPLIMENTS = [
  'Pelayanan Ramah',
  'Armada Bersih',
  'Mengemudi Nyaman',
  'AC Sejuk',
  'Peduli Lingkungan',
];

export default function TripSummaryEcoReceiptScreen() {
  const activeTrip = useGojekStore((s) => s.activeTrip);
  const gopayBalance = useGojekStore((s) => s.gopayBalance);
  const updateSubscriptionConfig = useGojekStore((s) => s.updateSubscriptionConfig);

  const [rating, setRating] = useState(5);
  const [selectedTags, setSelectedTags] = useState<string[]>([
    'Pelayanan Ramah',
    'Armada Bersih',
    'Peduli Lingkungan',
  ]);
  const [saveFav, setSaveFav] = useState(true);
  const [sharedMsg, setSharedMsg] = useState(false);

  const toggleTag = (tag: string) => {
    setSelectedTags((prev) =>
      prev.includes(tag) ? prev.filter((t) => t !== tag) : [...prev, tag]
    );
  };

  return (
    <SafeAreaView style={styles.safe}>
      {/* Top Bar */}
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.replace('/(tabs)')}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <Text style={styles.headerTitle}>Ringkasan Perjalanan</Text>
        <Pressable style={styles.backBtn} onPress={() => router.replace('/(tabs)/gogreen')}>
          <Ionicons name="leaf" size={20} color={Colors.primaryDeep} />
        </Pressable>
      </View>

      {/* Top Sync Banner */}
      <View style={styles.syncStrip}>
        <Text style={styles.syncLeft}>✓ Sinkronisasi EcoTripRecord &amp; GoPay Selesai</Text>
        <Text style={styles.syncRight}>ID: #GK-499120</Text>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Celebration Card */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowGapMd}>
            <View style={styles.checkBadge}>
              <Ionicons name="checkmark" size={26} color="#FFFFFF" />
            </View>
            <View style={{ flex: 1 }}>
              <View style={styles.tibaChip}>
                <Text style={styles.tibaChipText}>Tiba di Tujuan</Text>
              </View>
              <Text style={styles.doneTitle}>Perjalanan Selesai!</Text>
              <Text style={styles.subMuted}>Terima kasih telah berkendara, Siska</Text>
            </View>
          </View>

          <View style={styles.locPill}>
            <Ionicons name="location" size={14} color={Colors.primaryDeep} />
            <Text style={styles.locText}>Lobi SCBD Tower 2  •  Hari ini, 08:42 WIB</Text>
          </View>
        </View>

        {/* Carbon Impact Hero Banner */}
        <View style={styles.ecoHero}>
          <View style={styles.rowBetween}>
            <Text style={styles.ecoKicker}>GOGREEN CARBON TRACKER</Text>
            <View style={styles.ptsPill}>
              <Text style={styles.ptsPillText}>+{activeTrip.lastPointsEarned} Eco-Points</Text>
            </View>
          </View>
          <Text style={styles.co2Value}>-{activeTrip.lastCo2SavedGram}g CO₂ Dihemat</Text>
          <Text style={styles.ecoSub}>
            Otomatis dikreditkan 1× (idempoten via trip_id) ke dompet Eco-Points Anda.
          </Text>
        </View>

        {/* Rincian Pembayaran */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View>
              <Text style={styles.cardHeading}>Rincian Pembayaran</Text>
              <Text style={styles.subMuted}>{activeTrip.serviceName} (Armada Ramah Lingkungan)</Text>
            </View>
            <View style={styles.receiptIcon}>
              <Ionicons name="receipt-outline" size={18} color={Colors.primaryDeep} />
            </View>
          </View>

          <View style={styles.rowBetween}>
            <Text style={styles.feeLabel}>Tarif Dasar ({activeTrip.distanceKm} km)</Text>
            <Text style={styles.feeVal}>Rp 38.000</Text>
          </View>
          <View style={styles.rowBetween}>
            <Text style={styles.feeLabel}>Biaya Layanan &amp; Asuransi GoSafe</Text>
            <Text style={styles.feeVal}>Rp 4.000</Text>
          </View>
          <View style={styles.rowBetween}>
            <Text style={[styles.feeLabel, { color: Colors.primaryDeep, fontFamily: Fonts.headingSemiBold }]}>
              🏷 Diskon Promo Eco-Green
            </Text>
            <Text style={[styles.feeVal, { color: Colors.primaryDeep }]}>- Rp 15.000</Text>
          </View>

          <View style={styles.gopayBox}>
            <View style={styles.rowGapSm}>
              <View style={styles.gpIcon}>
                <Text style={styles.gpText}>GP</Text>
              </View>
              <View>
                <Text style={styles.subMuted}>Metode Pembayaran</Text>
                <Text style={styles.cardHeading}>GoPay Digital</Text>
              </View>
            </View>
            <View style={{ alignItems: 'flex-end' }}>
              <Text style={styles.totalAmount}>
                Rp {activeTrip.fare.toLocaleString('id-ID')}
              </Text>
              <Text style={styles.lunasText}>Lunas</Text>
            </View>
          </View>

          <View style={styles.txOkStrip}>
            <Text style={styles.txOkText}>
              ✓ Transaksi Berhasil • Sisa Saldo GoPay: Rp {(gopayBalance - activeTrip.fare).toLocaleString('id-ID')}
            </Text>
          </View>
        </View>

        {/* Driver Rating + Compliment Chips + Save Favorite Switch */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View style={styles.rowGapSm}>
              <View style={styles.driverAvatar}>
                <Text style={styles.driverAvatarText}>{activeTrip.driver.initials}</Text>
              </View>
              <View>
                <Text style={styles.cardHeading}>Pak {activeTrip.driver.name}</Text>
                <Text style={styles.subMuted}>
                  {activeTrip.driver.vehicleModel} • {activeTrip.driver.vehiclePlate}
                </Text>
              </View>
            </View>
            <View style={styles.ratingBadge}>
              <Text style={styles.ratingBadgeText}>★ {activeTrip.driver.rating.toFixed(1)}</Text>
            </View>
          </View>

          <View style={styles.ratingBox}>
            <Text style={styles.subMuted}>Beri apresiasi untuk pengemudi</Text>
            <View style={styles.starsRow}>
              {[1, 2, 3, 4, 5].map((s) => (
                <Pressable key={s} onPress={() => setRating(s)}>
                  <Ionicons
                    name={s <= rating ? 'star' : 'star-outline'}
                    size={28}
                    color={s <= rating ? Colors.warningAmber : '#CBD5E1'}
                  />
                </Pressable>
              ))}
            </View>
            <Text style={styles.perfectText}>Sempurna! Perjalanan Sangat Memuaskan</Text>
          </View>

          <Text style={styles.subMuted}>Komentar Singkat Pengalaman Anda:</Text>
          <View style={styles.tagsWrap}>
            {COMPLIMENTS.map((tag) => {
              const active = selectedTags.includes(tag);
              return (
                <Pressable
                  key={tag}
                  onPress={() => toggleTag(tag)}
                  style={[styles.tagChip, active && styles.tagChipActive]}
                >
                  <Text style={[styles.tagText, active && styles.tagTextActive]}>{tag}</Text>
                </Pressable>
              );
            })}
          </View>

          {/* TC-COMM-04 Save as Favorite Driver Switch */}
          <View style={styles.favBox}>
            <View style={styles.favHeart}>
              <Ionicons name="heart" size={16} color={Colors.primaryDeep} />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={styles.favTitle}>Simpan sebagai Driver Favorit GoCommute</Text>
              <Text style={styles.subMuted}>
                Pak {activeTrip.driver.name} akan diprioritaskan untuk rute komuter rutin Anda.
              </Text>
            </View>
            <Switch
              value={saveFav}
              onValueChange={(v) => {
                setSaveFav(v);
                updateSubscriptionConfig({
                  preferredDriverId: v ? activeTrip.driver.driverId : null,
                });
              }}
              trackColor={{ false: '#CBD5E1', true: Colors.primaryDeep }}
              thumbColor="#FFFFFF"
            />
          </View>
        </View>

        {/* Shareable Green Commuter Badge */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowGapSm}>
            <View style={styles.shareIconCircle}>
              <Ionicons name="share-social" size={16} color="#FFFFFF" />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={styles.cardHeading}>Bagikan Aksi Peduli Bumi</Text>
              <Text style={styles.subMuted}>Dapatkan +10 bonus Eco-Points saat berbagi ke Instagram Story</Text>
            </View>
          </View>

          <View style={styles.storyPreview}>
            <Text style={styles.storyKicker}>BADGE KOMUTER HIJAU</Text>
            <Text style={styles.storyQuote}>
              &quot;Saya Menghemat {activeTrip.lastCo2SavedGram}g CO₂ bersama Gojek EV&quot;
            </Text>
            <Text style={styles.storyTags}>#GojekGoGreen • Jakarta Biru Bersih</Text>
          </View>

          <Pressable
            style={styles.storyBtn}
            onPress={() => {
              setSharedMsg(true);
              setTimeout(() => setSharedMsg(false), 2500);
            }}
          >
            <Ionicons name="camera-outline" size={16} color={Colors.alertRed} />
            <Text style={styles.storyBtnText}>Bagikan Cerita ke Instagram Story</Text>
          </Pressable>
          {sharedMsg && (
            <Text style={styles.sharedOk}>✓ Kartu Eco-Story berhasil disiapkan!</Text>
          )}
        </View>

        <Pressable style={styles.homeBtn} onPress={() => router.replace('/(tabs)')}>
          <Text style={styles.homeBtnText}>Kembali ke Beranda</Text>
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
    height: 56,
    backgroundColor: Colors.surfaceLowest,
  },
  backBtn: { width: 36, height: 36, borderRadius: 18, alignItems: 'center', justifyContent: 'center' },
  headerTitle: { fontSize: 16, fontFamily: Fonts.headingBold, color: Colors.dark },
  syncStrip: {
    backgroundColor: Colors.surfaceLow,
    paddingHorizontal: 16,
    paddingVertical: 8,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  syncLeft: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.dark },
  syncRight: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  scroll: { padding: 16, gap: 14, paddingBottom: 32 },
  card: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 15, gap: 12 },
  rowGapMd: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 },
  checkBadge: {
    width: 50,
    height: 50,
    borderRadius: 25,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  tibaChip: { alignSelf: 'flex-start', backgroundColor: Colors.surfaceLow, paddingHorizontal: 9, paddingVertical: 2, borderRadius: 999 },
  tibaChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  doneTitle: { fontSize: 18, fontFamily: Fonts.headingBold, color: Colors.dark, marginTop: 2 },
  subMuted: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  locPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 10,
    padding: 10,
  },
  locText: { fontSize: 12, fontFamily: Fonts.bodyMedium, color: Colors.dark },
  ecoHero: { backgroundColor: Colors.primaryDeep, borderRadius: 20, padding: 16, gap: 6 },
  ecoKicker: { color: '#DCFCE7', fontSize: 10, fontFamily: Fonts.headingExtraBold },
  ptsPill: { backgroundColor: 'rgba(255,255,255,0.2)', paddingHorizontal: 10, paddingVertical: 3, borderRadius: 999 },
  ptsPillText: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingBold },
  co2Value: { color: '#FFFFFF', fontSize: 26, fontFamily: Fonts.headingExtraBold },
  ecoSub: { color: '#DCFCE7', fontSize: 11, fontFamily: Fonts.bodyRegular },
  cardHeading: { fontSize: 15, fontFamily: Fonts.headingBold, color: Colors.dark },
  receiptIcon: {
    width: 34,
    height: 34,
    borderRadius: 10,
    backgroundColor: Colors.primaryTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  feeLabel: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  feeVal: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
  gopayBox: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 12,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  gpIcon: {
    width: 36,
    height: 36,
    borderRadius: 10,
    backgroundColor: Colors.surfaceContainer,
    alignItems: 'center',
    justifyContent: 'center',
  },
  gpText: { fontSize: 12, fontFamily: Fonts.headingExtraBold, color: Colors.commuteBlue },
  totalAmount: { fontSize: 18, fontFamily: Fonts.headingExtraBold, color: Colors.primaryDeep },
  lunasText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.ecoTeal },
  txOkStrip: { backgroundColor: Colors.primaryTint, borderRadius: 10, padding: 9, alignItems: 'center' },
  txOkText: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.primaryDeep },
  driverAvatar: {
    width: 44,
    height: 44,
    borderRadius: 12,
    backgroundColor: Colors.inverseSurface,
    alignItems: 'center',
    justifyContent: 'center',
  },
  driverAvatarText: { color: '#FFFFFF', fontSize: 14, fontFamily: Fonts.headingBold },
  ratingBadge: { backgroundColor: Colors.surfaceLow, paddingHorizontal: 9, paddingVertical: 4, borderRadius: 999 },
  ratingBadgeText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.dark },
  ratingBox: { backgroundColor: Colors.surfaceLow, borderRadius: 14, padding: 14, alignItems: 'center', gap: 8 },
  starsRow: { flexDirection: 'row', gap: 8 },
  perfectText: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  tagsWrap: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  tagChip: {
    backgroundColor: Colors.surfaceLow,
    paddingHorizontal: 11,
    paddingVertical: 6,
    borderRadius: 999,
  },
  tagChipActive: { backgroundColor: '#DCFCE7' },
  tagText: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.dark },
  tagTextActive: { color: Colors.primaryDeep },
  favBox: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 12,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  favHeart: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: '#DCFCE7',
    alignItems: 'center',
    justifyContent: 'center',
  },
  favTitle: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
  shareIconCircle: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.alertRedBright,
    alignItems: 'center',
    justifyContent: 'center',
  },
  storyPreview: {
    backgroundColor: Colors.ecoTeal,
    borderRadius: 16,
    padding: 16,
    gap: 5,
  },
  storyKicker: { color: Colors.secondaryFixed, fontSize: 9, fontFamily: Fonts.headingExtraBold, letterSpacing: 0.7 },
  storyQuote: { color: '#FFFFFF', fontSize: 15, fontFamily: Fonts.headingBold, lineHeight: 22 },
  storyTags: { color: '#CCFBF1', fontSize: 10, fontFamily: Fonts.bodyMedium, marginTop: 2 },
  storyBtn: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 999,
    paddingVertical: 12,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  storyBtnText: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
  sharedOk: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep, textAlign: 'center' },
  homeBtn: {
    height: 52,
    borderRadius: 999,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  homeBtnText: { color: '#FFFFFF', fontSize: 14, fontFamily: Fonts.headingBold },
});
