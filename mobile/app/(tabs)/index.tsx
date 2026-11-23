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
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../../src/theme/tokens';
import { useGojekStore } from '../../src/store/useGojekStore';

export default function HomeHubScreen() {
  const [search, setSearch] = useState('');
  const gopayBalance = useGojekStore((s) => s.gopayBalance);
  const ecoWallet = useGojekStore((s) => s.ecoWallet);
  const latencyMs = useGojekStore((s) => s.latencyMs);
  const networkQuality = useGojekStore((s) => s.networkQuality);
  const setNetworkSimulation = useGojekStore((s) => s.setNetworkSimulation);

  const isLowSignal = latencyMs > 1500 || networkQuality !== '4G';
  const levelProgress = Math.min(100, Math.round((ecoWallet.pointBalance / 2000) * 100));

  const goBooking = (dest?: string, ev = false) => {
    router.push({
      pathname: '/booking',
      params: {
        dest: dest || search.trim() || 'Equity Tower, SCBD Sudirman',
        ev: ev ? '1' : '0',
      },
    });
  };

  return (
    <SafeAreaView style={styles.safe}>
      {/* Stitch SCR-01 Top App Bar */}
      <View style={styles.header}>
        <View style={styles.brandRow}>
          <View style={styles.logoMark}>
            <View style={styles.logoDot} />
          </View>
          <Text style={styles.headerTitle}>Beranda</Text>
        </View>

        <View style={styles.headerRight}>
          <Pressable
            onPress={() =>
              isLowSignal
                ? setNetworkSimulation('4G', 42)
                : setNetworkSimulation('2G_SLOW', 1850)
            }
            style={[styles.iconCircle, isLowSignal && styles.iconCircleWarn]}
            accessibilityLabel="Toggle simulasi sinyal lemah"
          >
            <Ionicons
              name={isLowSignal ? 'warning' : 'wifi-outline'}
              size={20}
              color={isLowSignal ? Colors.warningAmberDark : Colors.textSecondary}
            />
          </Pressable>

          <Pressable style={styles.avatarCircle} onPress={() => router.push('/(tabs)/profile')}>
            <Text style={styles.avatarInitials}>SS</Text>
          </Pressable>
        </View>
      </View>

      {isLowSignal && (
        <View style={styles.autoLowBanner}>
          <Text style={styles.autoLowText}>
            ⚠️ Latensi {latencyMs} ms terdeteksi (2G/EDGE). Pindah ke Mode Ringan &lt;50KB?
          </Text>
          <Pressable style={styles.autoLowBtn} onPress={() => router.push('/offline-mode')}>
            <Text style={styles.autoLowBtnText}>Aktifkan</Text>
          </Pressable>
        </View>
      )}

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* 1. Search & Quick Favorites Pod */}
        <View style={[styles.surfaceCard, Shadows.card]}>
          <View style={styles.searchPill}>
            <Ionicons name="search" size={20} color={Colors.primaryDeep} />
            <TextInput
              value={search}
              onChangeText={setSearch}
              placeholder="Mau ke mana hari ini, Siska?"
              placeholderTextColor={Colors.textMuted}
              style={styles.searchInput}
              returnKeyType="search"
              onSubmitEditing={() => goBooking()}
            />
            <Pressable style={styles.searchArrowBtn} onPress={() => goBooking()}>
              <Ionicons name="arrow-forward" size={16} color="#FFFFFF" />
            </Pressable>
          </View>

          <ScrollView horizontal showsHorizontalScrollIndicator={false} style={styles.chipsRow}>
            {[
              { label: 'Kantor (SCBD)', icon: 'briefcase' as const, color: Colors.commuteBlue, dest: 'Equity Tower, SCBD Sudirman' },
              { label: 'Rumah', icon: 'home' as const, color: Colors.primaryDeep, dest: 'Jl. Salemba Tengah No. 42' },
              { label: 'MRT Fatmawati', icon: 'train' as const, color: Colors.ecoTeal, dest: 'Stasiun MRT Fatmawati' },
            ].map((chip) => (
              <Pressable key={chip.label} style={styles.quickChip} onPress={() => goBooking(chip.dest)}>
                <Ionicons name={chip.icon} size={14} color={chip.color} />
                <Text style={styles.quickChipText}>{chip.label}</Text>
              </Pressable>
            ))}
          </ScrollView>
        </View>

        {/* 2. Dual Balance Pod: GoPay + Eco-Points + 4 Quick Action Tiles */}
        <View style={[styles.surfaceCard, Shadows.card, { gap: 14 }]}>
          <View style={styles.dualRow}>
            <View style={{ flex: 1, justifyContent: 'space-between' }}>
              <View style={styles.rowGapSm}>
                <Ionicons name="wallet" size={16} color={Colors.commuteBlue} />
                <Text style={styles.gopayLabel}>GOPAY</Text>
              </View>
              <Text style={styles.gopayAmount}>
                Rp {gopayBalance.toLocaleString('id-ID')}
              </Text>
              <Text style={styles.gopayTrend}>↗ Hemat Rp 42rb mgg ini</Text>
            </View>

            <Pressable style={styles.ecoPod} onPress={() => router.push('/(tabs)/gogreen')}>
              <View style={styles.rowBetween}>
                <View style={styles.rowGapXs}>
                  <Ionicons name="leaf" size={15} color={Colors.primaryDeep} />
                  <Text style={styles.ecoPodPts}>
                    {ecoWallet.pointBalance.toLocaleString('id-ID')} Poin
                  </Text>
                </View>
                <View style={styles.levelChip}>
                  <Text style={styles.levelChipText}>Level 3</Text>
                </View>
              </View>
              <Text style={styles.ecoPodTier}>
                Tingkat: <Text style={{ color: Colors.primaryDeep, fontFamily: Fonts.headingBold }}>Pejuang Hijau</Text>
              </Text>
              <View style={styles.ecoBarTrack}>
                <View style={[styles.ecoBarFill, { width: `${levelProgress}%` }]} />
              </View>
            </Pressable>
          </View>

          <View style={styles.actionQuadRow}>
            {[
              { label: 'Top Up', icon: 'add' as const, bg: Colors.tertiaryFixed, fg: Colors.onTertiaryFixed, onPress: () => goBooking() },
              { label: 'Bayar', icon: 'qr-code' as const, bg: Colors.primary, fg: '#FFFFFF', onPress: () => router.push('/offline-mode') },
              { label: 'Riwayat', icon: 'receipt-outline' as const, bg: Colors.secondaryFixed, fg: Colors.onSecondaryContainer, onPress: () => router.push('/trip-summary') },
              { label: 'Klaim', icon: 'gift-outline' as const, bg: Colors.surfaceHigh, fg: Colors.commuteBlue, onPress: () => router.push('/(tabs)/gogreen') },
            ].map((act) => (
              <Pressable key={act.label} style={styles.quadTile} onPress={act.onPress}>
                <View style={[styles.quadCircle, { backgroundColor: act.bg }]}>
                  <Ionicons name={act.icon} size={18} color={act.fg} />
                </View>
                <Text style={styles.quadLabel}>{act.label}</Text>
              </Pressable>
            ))}
          </View>
        </View>

        {/* 3. GoSafe Sentinel Card & Low-Signal Mode Advisory Pill */}
        <Pressable style={[styles.gosafeCard, Shadows.card]} onPress={() => router.push('/trip')}>
          <View style={styles.gosafeIconWrap}>
            <Ionicons name="shield" size={22} color={Colors.primaryDeep} />
            <View style={styles.gosafeLiveDot} />
          </View>
          <View style={{ flex: 1 }}>
            <View style={styles.rowGapSm}>
              <Text style={styles.gosafeTitle}>GoSafe Aktif</Text>
              <View style={styles.aesBadge}>
                <Text style={styles.aesBadgeText}>AES-256</Text>
              </View>
            </View>
            <Text style={styles.gosafeSub} numberOfLines={1}>
              Enkripsi perjalanan audio &amp; deteksi deviasi aktif
            </Text>
          </View>
          <View style={styles.chevCircle}>
            <Ionicons name="chevron-forward" size={18} color={Colors.primaryDeep} />
          </View>
        </Pressable>

        <View style={styles.liteAdvisoryCard}>
          <View style={styles.liteIconCircle}>
            <Ionicons name="cellular-outline" size={18} color={Colors.onSecondaryFixed} />
          </View>
          <View style={{ flex: 1 }}>
            <Text style={styles.liteTitle}>Sinyal Lemah di Sekitar?</Text>
            <Text style={styles.liteSub}>Buka QR tiket &amp; navigasi ultra ringan</Text>
          </View>
          <Pressable style={styles.litePillBtn} onPress={() => router.push('/offline-mode')}>
            <Text style={styles.litePillText}>Mode Lite &lt;50KB</Text>
          </Pressable>
        </View>

        {/* 4. Layanan Super-App 4x2 Grid */}
        <View style={{ gap: 10 }}>
          <View style={styles.rowBetween}>
            <Text style={styles.sectionHeading}>Layanan Super-App</Text>
            <Text style={styles.sectionSubLabel}>Rilis 2.1</Text>
          </View>

          <View style={[styles.serviceGridCard, Shadows.card]}>
            {[
              { label: 'GoRide', icon: 'bicycle' as const, bg: Colors.surfaceLow, fg: Colors.primaryDeep, onPress: () => goBooking() },
              { label: 'GoCar', icon: 'car' as const, bg: Colors.surfaceLow, fg: Colors.primaryDeep, onPress: () => goBooking() },
              { label: 'GoBareng', icon: 'people' as const, bg: Colors.secondaryFixed, fg: Colors.ecoTeal, badge: 'Hemat 40%', badgeBg: Colors.alertRed, onPress: () => router.push('/gobareng') },
              { label: 'GoCommute', icon: 'bus' as const, bg: Colors.tertiaryFixed, fg: Colors.commuteBlue, badge: 'Anti-Surge', badgeBg: Colors.primary, onPress: () => router.push('/(tabs)/commute') },
              { label: 'GoFood', icon: 'restaurant' as const, bg: Colors.surfaceLow, fg: Colors.alertRed, onPress: () => goBooking() },
              { label: 'GoSend', icon: 'cube' as const, bg: Colors.surfaceLow, fg: Colors.commuteBlue, onPress: () => goBooking() },
              { label: 'GoGreen', icon: 'leaf' as const, bg: Colors.primaryFixed, fg: Colors.primaryDeep, dot: true, onPress: () => router.push('/(tabs)/gogreen') },
              { label: 'Lainnya', icon: 'apps' as const, bg: Colors.surfaceContainer, fg: Colors.textMuted, onPress: () => router.push('/(tabs)/profile') },
            ].map((svc) => (
              <Pressable key={svc.label} style={styles.gridSlot} onPress={svc.onPress}>
                {svc.badge && (
                  <View style={[styles.gridBadge, { backgroundColor: svc.badgeBg }]}>
                    <Text style={styles.gridBadgeText}>{svc.badge}</Text>
                  </View>
                )}
                {svc.dot && <View style={styles.greenCornerDot} />}
                <View style={[styles.gridIconBox, { backgroundColor: svc.bg }]}>
                  <Ionicons name={svc.icon} size={26} color={svc.fg} />
                </View>
                <Text style={styles.gridLabel}>{svc.label}</Text>
              </Pressable>
            ))}
          </View>
        </View>

        {/* 5. Rute Komuter Cepat */}
        <View style={{ gap: 10 }}>
          <View style={styles.rowBetween}>
            <View>
              <Text style={styles.sectionHeading}>Rute Komuter Cepat</Text>
              <Text style={styles.sectionSubLabel}>Prediksi cerdas waktu keberangkatan Anda</Text>
            </View>
            <Pressable onPress={() => router.push('/commute-configure')}>
              <Text style={styles.actionLink}>Atur Jadwal</Text>
            </Pressable>
          </View>

          <Pressable style={[styles.commuteRowCard, Shadows.card]} onPress={() => router.push('/gobareng')}>
            <View style={[styles.commuteTileIcon, { backgroundColor: Colors.tertiaryFixed }]}>
              <Ionicons name="business" size={20} color={Colors.commuteBlue} />
            </View>
            <View style={{ flex: 1 }}>
              <View style={styles.rowGapSm}>
                <Text style={styles.commuteTitle}>Kantor - SCBD Tower 2</Text>
                <View style={styles.mintPill}>
                  <Text style={styles.mintPillText}>GoBareng</Text>
                </View>
              </View>
              <Text style={styles.commuteMeta}>
                <Text style={{ color: Colors.primaryDeep, fontFamily: Fonts.bodySemiBold }}>⏱ 18 mnt</Text>
                {'  •  '}
                <Text style={{ color: Colors.dark, fontFamily: Fonts.headingBold }}>Rp 24.000</Text>
                {'  '}
                <Text style={{ textDecorationLine: 'line-through', color: Colors.textMuted }}>Rp 40.000</Text>
              </Text>
            </View>
            <View style={styles.circleGoBtn}>
              <Ionicons name="hand-left" size={18} color="#FFFFFF" />
            </View>
          </Pressable>

          <Pressable
            style={[styles.commuteRowCard, Shadows.card]}
            onPress={() => goBooking('Stasiun MRT Fatmawati', true)}
          >
            <View style={[styles.commuteTileIcon, { backgroundColor: Colors.secondaryFixed }]}>
              <Ionicons name="flash" size={20} color={Colors.onSecondaryContainer} />
            </View>
            <View style={{ flex: 1 }}>
              <View style={styles.rowGapSm}>
                <Text style={styles.commuteTitle}>Stasiun MRT Fatmawati</Text>
                <View style={styles.neonMintPill}>
                  <Text style={styles.neonMintPillText}>EV Netral</Text>
                </View>
              </View>
              <Text style={styles.commuteMeta}>
                <Text style={{ color: Colors.primaryDeep, fontFamily: Fonts.bodySemiBold }}>⏱ 9 mnt</Text>
                {'  •  '}
                <Text style={{ color: Colors.dark, fontFamily: Fonts.headingBold }}>Rp 11.000</Text>
                {'  '}
                <Text style={{ color: Colors.primaryDeep, fontFamily: Fonts.bodySemiBold }}>🌱 +15 pts</Text>
              </Text>
            </View>
            <View style={styles.circleGoBtn}>
              <Ionicons name="bicycle" size={18} color="#FFFFFF" />
            </View>
          </Pressable>
        </View>

        {/* 6. Dark Hero Promo Banner (GOJEK R2.1 EMPOWER) */}
        <View style={styles.empowerCard}>
          <View style={styles.empowerGlow} />
          <View style={styles.empowerBadge}>
            <Ionicons name="flash" size={11} color="#FFFFFF" />
            <Text style={styles.empowerBadgeText}>GOJEK R2.1 EMPOWER</Text>
          </View>
          <Text style={styles.empowerTitle}>Perjalanan Cerdas, Nol Emisi</Text>
          <Text style={styles.empowerDesc}>
            Kumpulkan Eco-Points harian &amp; tukarkan dengan voucher kopi keliling atau adopsi mangrove.
          </Text>
          <Pressable style={styles.empowerBtn} onPress={() => router.push('/(tabs)/gogreen')}>
            <Text style={styles.empowerBtnText}>Lihat Progres Saya</Text>
            <Ionicons name="arrow-forward" size={14} color={Colors.dark} />
          </Pressable>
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
    height: 60,
    backgroundColor: 'rgba(249,249,255,0.92)',
    borderBottomWidth: 1,
    borderBottomColor: '#E9EDFF',
  },
  brandRow: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  logoMark: {
    width: 30,
    height: 30,
    borderRadius: 15,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  logoDot: { width: 12, height: 12, borderRadius: 6, backgroundColor: '#FFFFFF' },
  headerTitle: { fontSize: 18, fontFamily: Fonts.headingBold, color: Colors.dark },
  headerRight: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  iconCircle: {
    width: 38,
    height: 38,
    borderRadius: 19,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: Colors.surfaceLow,
  },
  iconCircleWarn: {
    backgroundColor: Colors.warningAmberTint,
    borderWidth: 1,
    borderColor: Colors.warningAmber,
  },
  avatarCircle: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarInitials: { color: '#FFFFFF', fontSize: 12, fontFamily: Fonts.headingBold },
  autoLowBanner: {
    backgroundColor: Colors.warningAmberTint,
    borderBottomWidth: 1,
    borderBottomColor: Colors.warningAmber,
    paddingHorizontal: 16,
    paddingVertical: 8,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: 8,
  },
  autoLowText: { flex: 1, fontSize: 11, fontFamily: Fonts.bodySemiBold, color: Colors.warningAmberDark },
  autoLowBtn: { backgroundColor: Colors.warningAmberDark, paddingHorizontal: 10, paddingVertical: 5, borderRadius: 999 },
  autoLowBtnText: { color: '#FFFFFF', fontSize: 10, fontFamily: Fonts.headingBold },
  scroll: { padding: 16, gap: 14, paddingBottom: 28 },
  surfaceCard: {
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 18,
    padding: 14,
  },
  searchPill: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: Colors.surfaceLow,
    borderRadius: 999,
    paddingLeft: 14,
    paddingRight: 6,
    height: 46,
    gap: 8,
  },
  searchInput: {
    flex: 1,
    fontSize: 14,
    fontFamily: Fonts.bodyRegular,
    color: Colors.dark,
  },
  searchArrowBtn: {
    width: 32,
    height: 32,
    borderRadius: 16,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  chipsRow: { marginTop: 10 },
  quickChip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: Colors.surfaceContainer,
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 999,
    marginRight: 8,
  },
  quickChipText: { fontSize: 12, fontFamily: Fonts.headingMedium, color: Colors.dark },
  dualRow: { flexDirection: 'row', gap: 12 },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  rowGapXs: { flexDirection: 'row', alignItems: 'center', gap: 4 },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' },
  gopayLabel: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.textSecondary, letterSpacing: 0.6 },
  gopayAmount: { fontSize: 19, fontFamily: Fonts.headingBold, color: Colors.dark, marginTop: 2 },
  gopayTrend: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.primaryDeep, marginTop: 4 },
  ecoPod: {
    flex: 1.08,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 12,
    padding: 10,
    gap: 5,
  },
  ecoPodPts: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  levelChip: { backgroundColor: Colors.primaryFixed, paddingHorizontal: 7, paddingVertical: 2, borderRadius: 999 },
  levelChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onPrimaryFixed },
  ecoPodTier: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  ecoBarTrack: { height: 6, borderRadius: 999, backgroundColor: Colors.surfaceContainer, overflow: 'hidden', marginTop: 2 },
  ecoBarFill: { height: '100%', backgroundColor: Colors.primaryDeep, borderRadius: 999 },
  actionQuadRow: { flexDirection: 'row', gap: 8 },
  quadTile: {
    flex: 1,
    alignItems: 'center',
    backgroundColor: Colors.surfaceLow,
    borderRadius: 12,
    paddingVertical: 10,
    gap: 6,
  },
  quadCircle: { width: 36, height: 36, borderRadius: 18, alignItems: 'center', justifyContent: 'center' },
  quadLabel: { fontSize: 12, fontFamily: Fonts.headingMedium, color: Colors.dark },
  gosafeCard: {
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 16,
    padding: 14,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  gosafeIconWrap: {
    width: 42,
    height: 42,
    borderRadius: 21,
    backgroundColor: Colors.primaryFixed,
    alignItems: 'center',
    justifyContent: 'center',
    position: 'relative',
  },
  gosafeLiveDot: {
    position: 'absolute',
    top: 0,
    right: 0,
    width: 11,
    height: 11,
    borderRadius: 6,
    backgroundColor: Colors.primary,
    borderWidth: 2,
    borderColor: '#FFFFFF',
  },
  gosafeTitle: { fontSize: 14, fontFamily: Fonts.headingSemiBold, color: Colors.dark },
  aesBadge: { backgroundColor: Colors.primaryFixed, paddingHorizontal: 6, paddingVertical: 2, borderRadius: 6 },
  aesBadgeText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onPrimaryFixed },
  gosafeSub: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, marginTop: 2 },
  chevCircle: {
    width: 30,
    height: 30,
    borderRadius: 15,
    backgroundColor: Colors.surfaceLow,
    alignItems: 'center',
    justifyContent: 'center',
  },
  liteAdvisoryCard: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 16,
    padding: 14,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  liteIconCircle: {
    width: 38,
    height: 38,
    borderRadius: 19,
    backgroundColor: Colors.secondaryFixed,
    alignItems: 'center',
    justifyContent: 'center',
  },
  liteTitle: { fontSize: 13, fontFamily: Fonts.headingSemiBold, color: Colors.dark },
  liteSub: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, marginTop: 1 },
  litePillBtn: {
    backgroundColor: Colors.ecoTeal,
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: 999,
  },
  litePillText: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingSemiBold },
  sectionHeading: { fontSize: 18, fontFamily: Fonts.headingBold, color: Colors.dark },
  sectionSubLabel: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  actionLink: { fontSize: 13, fontFamily: Fonts.headingSemiBold, color: Colors.primaryDeep },
  serviceGridCard: {
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 18,
    paddingVertical: 18,
    paddingHorizontal: 10,
    flexDirection: 'row',
    flexWrap: 'wrap',
    rowGap: 18,
  },
  gridSlot: { width: '25%', alignItems: 'center', position: 'relative' },
  gridBadge: {
    position: 'absolute',
    top: -8,
    zIndex: 2,
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 999,
  },
  gridBadgeText: { color: '#FFFFFF', fontSize: 9, fontFamily: Fonts.headingBold },
  greenCornerDot: {
    position: 'absolute',
    top: -2,
    right: 12,
    width: 8,
    height: 8,
    borderRadius: 4,
    backgroundColor: Colors.primaryDeep,
    zIndex: 2,
  },
  gridIconBox: {
    width: 56,
    height: 56,
    borderRadius: 16,
    alignItems: 'center',
    justifyContent: 'center',
  },
  gridLabel: { fontSize: 12, fontFamily: Fonts.headingSemiBold, color: Colors.dark, marginTop: 6 },
  commuteRowCard: {
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 16,
    padding: 14,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  commuteTileIcon: {
    width: 42,
    height: 42,
    borderRadius: 12,
    alignItems: 'center',
    justifyContent: 'center',
  },
  commuteTitle: { fontSize: 14, fontFamily: Fonts.headingSemiBold, color: Colors.dark, flexShrink: 1 },
  commuteMeta: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, marginTop: 3 },
  mintPill: { backgroundColor: Colors.secondaryFixed, paddingHorizontal: 7, paddingVertical: 2, borderRadius: 999 },
  mintPillText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  neonMintPill: { backgroundColor: Colors.primaryFixed, paddingHorizontal: 7, paddingVertical: 2, borderRadius: 999 },
  neonMintPillText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onPrimaryFixed },
  circleGoBtn: {
    width: 40,
    height: 40,
    borderRadius: 20,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  empowerCard: {
    backgroundColor: Colors.inverseSurface,
    borderRadius: 18,
    padding: 18,
    gap: 8,
    overflow: 'hidden',
    position: 'relative',
  },
  empowerGlow: {
    position: 'absolute',
    right: -30,
    bottom: -30,
    width: 140,
    height: 140,
    borderRadius: 70,
    backgroundColor: 'rgba(0, 170, 19, 0.28)',
  },
  empowerBadge: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 4,
    alignSelf: 'flex-start',
    backgroundColor: Colors.primaryDeep,
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
  },
  empowerBadgeText: { color: '#FFFFFF', fontSize: 10, fontFamily: Fonts.headingBold },
  empowerTitle: { fontSize: 18, fontFamily: Fonts.headingBold, color: Colors.inverseOnSurface },
  empowerDesc: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: '#CBD5E1', lineHeight: 18 },
  empowerBtn: {
    marginTop: 4,
    alignSelf: 'flex-start',
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: Colors.surface,
    paddingHorizontal: 14,
    paddingVertical: 9,
    borderRadius: 10,
  },
  empowerBtnText: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
});
