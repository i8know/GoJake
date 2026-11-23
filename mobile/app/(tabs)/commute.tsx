import React, { useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Switch, Text, View } from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../../src/theme/tokens';
import { useGojekStore } from '../../src/store/useGojekStore';

export default function GoCommuteTabScreen() {
  const subscription = useGojekStore((s) => s.subscription);
  const updateSubscriptionConfig = useGojekStore((s) => s.updateSubscriptionConfig);
  const dispatchCommuteCron = useGojekStore((s) => s.dispatchCommuteCron);

  const [tomorrowActive, setTomorrowActive] = useState(true);
  const [dispatchFeedback, setDispatchFeedback] = useState<string | null>(null);

  const remaining = Math.max(0, subscription.quotaTotal - subscription.quotaUsed);
  const pct = Math.round((remaining / subscription.quotaTotal) * 100);

  const handleTestCron = () => {
    const res = dispatchCommuteCron('2026-11-24T07:15', 55000);
    if (!res.dispatched) {
      setDispatchFeedback(`🔒 ${res.reason}`);
    } else {
      setDispatchFeedback(
        `✓ Order terjadwal dibuat 1× (Lock OK)! Surge Rp 55.000 → Dikunci Rp ${res.billedFare.toLocaleString(
          'id-ID'
        )}. Prioritas 10 dtk: ${res.priorityDriver?.name || 'Reguler'}.`
      );
    }
  };

  return (
    <SafeAreaView style={styles.safe}>
      {/* Top Bar */}
      <View style={styles.header}>
        <View style={styles.rowGapSm}>
          <View style={styles.logoDotWrap}>
            <View style={styles.logoDotInner} />
          </View>
          <Text style={styles.headerTitle}>GoCommute</Text>
        </View>
        <View style={styles.rowGapSm}>
          <Pressable style={styles.iconCircle} onPress={() => router.push('/commute-configure')}>
            <Ionicons name="notifications-outline" size={19} color={Colors.dark} />
          </Pressable>
          <View style={styles.avatarCircle}>
            <Text style={styles.avatarText}>SS</Text>
          </View>
        </View>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Offline Sync Ready Strip */}
        <View style={styles.syncStrip}>
          <View style={styles.rowGapXs}>
            <Ionicons name="cloud-done-outline" size={15} color={Colors.primaryDeep} />
            <Text style={styles.syncText}>Jadwal Offline Tersimpan • Siap Sinkronisasi</Text>
          </View>
          <View style={styles.aktifMintChip}>
            <Text style={styles.aktifMintText}>Aktif</Text>
          </View>
        </View>

        {/* Stitch SCR-08 Deep Forest Green Anti-Surge Hero Card */}
        <View style={styles.heroCard}>
          <View style={styles.antiSurgePill}>
            <Text style={styles.antiSurgeText}>🔥 JAMINAN TARIF ANTI-SURGE</Text>
          </View>
          <Text style={styles.heroTitle}>
            Bebas Pusing Lonjakan Tarif Jam Sibuk Pagi &amp; Sore
          </Text>
          <Text style={styles.heroSub}>
            Kunci tarif tetap perjalanan harian Anda. Hemat hingga 40% setiap bulan dengan jaminan penjemputan tepat waktu.
          </Text>

          <View style={styles.heroBadgesRow}>
            {['✓ Pasti Dijemput', '☔ Bebas Hujan', '⚡ Armada Hijau'].map((b) => (
              <Text key={b} style={styles.heroBadgeItem}>
                {b}
              </Text>
            ))}
          </View>
        </View>

        {/* Langganan Sedang Berjalan */}
        <View style={styles.rowBetween}>
          <Text style={styles.sectionHeading}>Langganan Sedang Berjalan</Text>
          <Text style={styles.sectionLink}>Riwayat Trip</Text>
        </View>

        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View style={styles.activePkgChip}>
              <Text style={styles.activePkgText}>
                {subscription.status === 'PAUSED'
                  ? 'PAKET DIJEDA SEMENTARA'
                  : 'PAKET BULANAN AKTIF • 20 HARI KERJA'}
              </Text>
            </View>
            <View
              style={[
                styles.statusDot,
                subscription.status === 'PAUSED' && { backgroundColor: Colors.warningAmber },
              ]}
            />
          </View>

          {/* Route preview box */}
          <View style={styles.routePreviewBox}>
            <View style={styles.routeLineItem}>
              <View style={[styles.pinDot, { backgroundColor: Colors.primaryDeep }]} />
              <View>
                <Text style={styles.pinCaption}>TITIK JEMPUT</Text>
                <Text style={styles.pinAddr}>
                  {subscription.waypoints[0]?.addressLabel || 'Rumah (Salemba Tengah)'}
                </Text>
              </View>
            </View>
            <View style={styles.routeLineItem}>
              <View style={[styles.pinDot, { backgroundColor: Colors.alertRed }]} />
              <View>
                <Text style={styles.pinCaption}>TUJUAN UTAMA</Text>
                <Text style={styles.pinAddr}>
                  {subscription.waypoints[subscription.waypoints.length - 1]?.addressLabel ||
                    'Kantor (SCBD Tower 2 Lt. 18)'}
                </Text>
              </View>
            </View>

            <View style={styles.scheduleMetaRow}>
              <Text style={styles.scheduleTime}>⏱ Senin – Jumat • 07:15 WIB</Text>
              <View style={styles.modeChip}>
                <Text style={styles.modeChipText}>GoRide EV</Text>
              </View>
            </View>
          </View>

          {/* Locked Fare Strip */}
          <View style={styles.lockedFareRow}>
            <View style={{ flex: 1 }}>
              <Text style={styles.lockedFareTitle}>
                Tarif Terkunci: Rp {subscription.fixedFareCap.toLocaleString('id-ID')} / trip
              </Text>
              <Text style={styles.lockedFareStrike}>Harga normal jam sibuk Rp 55.000</Text>
            </View>
            <View style={styles.hemat36Chip}>
              <Text style={styles.hemat36Text}>Hemat 36%</Text>
            </View>
          </View>

          {/* Quota Progress Bar */}
          <View style={{ gap: 6 }}>
            <View style={styles.rowBetween}>
              <Text style={styles.quotaLabel}>Sisa Kuota Langganan</Text>
              <Text style={styles.quotaValue}>
                {remaining} dari {subscription.quotaTotal} Perjalanan
              </Text>
            </View>
            <View style={styles.quotaTrack}>
              <View style={[styles.quotaFill, { width: `${pct}%` }]} />
            </View>
            <Text style={styles.quotaSub}>Periode aktif hingga {subscription.validUntil}</Text>
          </View>

          {/* Bottom Controls: Jadwal Besok + Jeda Paket */}
          <View style={styles.rowBetween}>
            <View style={styles.rowGapSm}>
              <Switch
                value={tomorrowActive}
                onValueChange={setTomorrowActive}
                trackColor={{ false: '#CBD5E1', true: Colors.primary }}
                thumbColor="#FFFFFF"
              />
              <Text style={styles.toggleLabel}>Jadwal Besok (07:15)</Text>
            </View>

            <Pressable
              style={styles.pausePill}
              onPress={() =>
                updateSubscriptionConfig({
                  status: subscription.status === 'ACTIVE' ? 'PAUSED' : 'ACTIVE',
                })
              }
            >
              <Ionicons
                name={subscription.status === 'ACTIVE' ? 'pause-circle-outline' : 'play-circle-outline'}
                size={15}
                color={Colors.dark}
              />
              <Text style={styles.pausePillText}>
                {subscription.status === 'ACTIVE' ? 'Jeda Paket' : 'Aktifkan'}
              </Text>
            </Pressable>
          </View>
        </View>

        {/* 3 Compact Benefit Tiles */}
        <View style={styles.triRow}>
          {[
            { icon: 'flash-outline' as const, title: '< 2 Menit', sub: 'Alokasi Driver Kilat' },
            { icon: 'shield-checkmark-outline' as const, title: 'Tarif Terkunci', sub: 'Anti Macet & Hujan' },
            { icon: 'leaf-outline' as const, title: '100% Armada EV', sub: 'Nol Emisi Karbon' },
          ].map((b) => (
            <View key={b.title} style={[styles.benefitTile, Shadows.card]}>
              <View style={styles.benefitIcon}>
                <Ionicons name={b.icon} size={18} color={Colors.ecoTeal} />
              </View>
              <Text style={styles.benefitTitle}>{b.title}</Text>
              <Text style={styles.benefitSub}>{b.sub}</Text>
            </View>
          ))}
        </View>

        {/* Pilih Paket Sesuai Rutinitas */}
        <View style={styles.rowBetween}>
          <View>
            <Text style={styles.sectionHeading}>Pilih Paket Sesuai Rutinitas</Text>
            <Text style={styles.quotaSub}>Kustomisasi rute dan durasi perjalanan harian</Text>
          </View>
          <Text style={styles.sectionLink}>Lihat Semua</Text>
        </View>

        {[
          {
            badge: 'PALING POPULER • WFO FLEKSIBEL',
            title: 'Paket Komuter Mingguan (5 Hari)',
            sub: 'Total 10 trip pulang-pergi untuk ritme kerja hybrid',
            price: 'Rp 320.000',
            unit: '/minggu',
            hemat: 'Hemat 25%',
            perks: [
              'Tarif tetap terkunci tanpa kenaikan surge harga sibuk',
              'Prioritas otomatis armada mitra driver bintang 5',
            ],
            cta: 'Pilih Paket Mingguan',
          },
          {
            badge: 'MULTI-STOP • FAMILY COMMUTE',
            title: 'Paket Multi-Stop Bulanan',
            sub: 'Bisa mampir antar anak sekolah sebelum meluncur ke kantor',
            price: 'Rp 1.150.000',
            unit: '/bulan',
            hemat: 'Hemat 35%',
            perks: [
              'Maksimal 3 titik singgah fleksibel setiap kali trip',
              'Laporan emisi karbon bulanan terintegrasi GoGreen',
            ],
            cta: 'Pilih Multi-Stop',
          },
        ].map((pkg) => (
          <View key={pkg.title} style={[styles.card, Shadows.card]}>
            <View style={styles.pkgBadge}>
              <Text style={styles.pkgBadgeText}>{pkg.badge}</Text>
            </View>
            <Text style={styles.pkgTitle}>{pkg.title}</Text>
            <Text style={styles.quotaSub}>{pkg.sub}</Text>
            <View style={styles.rowBetween}>
              <Text style={styles.pkgPrice}>
                {pkg.price} <Text style={styles.quotaSub}>{pkg.unit}</Text>
              </Text>
              <View style={styles.hemat36Chip}>
                <Text style={styles.hemat36Text}>{pkg.hemat}</Text>
              </View>
            </View>
            {pkg.perks.map((p) => (
              <Text key={p} style={styles.perkLine}>
                ✓ {p}
              </Text>
            ))}
            <Pressable style={styles.pkgBtn} onPress={() => router.push('/commute-configure')}>
              <Text style={styles.pkgBtnText}>{pkg.cta}</Text>
            </Pressable>
          </View>
        ))}

        {/* Pengaturan Rute & Rutinitas + Cron Distributed Lock Tester */}
        <Text style={styles.sectionHeading}>Pengaturan Rute &amp; Rutinitas</Text>
        <View style={[styles.card, Shadows.card, { gap: 10 }]}>
          <Pressable style={styles.menuRow} onPress={() => router.push('/commute-configure')}>
            <View style={styles.menuIcon}>
              <Ionicons name="locate-outline" size={18} color={Colors.primaryDeep} />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={styles.menuTitle}>Atur Rute &amp; Titik Singgah</Text>
              <Text style={styles.quotaSub}>
                {subscription.waypoints.length} titik: Rumah → Sekolah/Daycare → SCBD
              </Text>
            </View>
            <Ionicons name="chevron-forward" size={18} color={Colors.textMuted} />
          </Pressable>

          <Pressable style={styles.menuRow} onPress={() => router.push('/commute-configure')}>
            <View style={[styles.menuIcon, { backgroundColor: Colors.ecoTealTint }]}>
              <Ionicons name="person-add-outline" size={18} color={Colors.ecoTeal} />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={styles.menuTitle}>Driver Langganan Terhubung</Text>
              <Text style={[styles.quotaSub, { color: Colors.primaryDeep, fontFamily: Fonts.headingSemiBold }]}>
                ★ Driver Bintang 5 Siap Prioritas (10 dtk)
              </Text>
            </View>
            <Ionicons name="chevron-forward" size={18} color={Colors.textMuted} />
          </Pressable>

          <Pressable style={styles.cronBtn} onPress={handleTestCron}>
            <Text style={styles.cronBtnText}>🔒 Simulasi Cron Terjadwal (Klik 2× Uji Distributed Lock)</Text>
          </Pressable>
          {dispatchFeedback && <Text style={styles.cronFeedback}>{dispatchFeedback}</Text>}
        </View>

        {/* Bottom Primary CTA */}
        <Pressable style={styles.newScheduleBtn} onPress={() => router.push('/commute-configure')}>
          <Ionicons name="add-circle-outline" size={18} color="#FFFFFF" />
          <Text style={styles.newScheduleText}>+ Buat Jadwal Langganan Baru</Text>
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
    height: 58,
    backgroundColor: Colors.surfaceLowest,
    borderBottomWidth: 1,
    borderBottomColor: '#E9EDFF',
  },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  rowGapXs: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 },
  logoDotWrap: {
    width: 28,
    height: 28,
    borderRadius: 14,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  logoDotInner: { width: 11, height: 11, borderRadius: 6, backgroundColor: '#FFFFFF' },
  headerTitle: { fontSize: 17, fontFamily: Fonts.headingBold, color: Colors.dark },
  iconCircle: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.surfaceLow,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarCircle: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingBold },
  scroll: { padding: 16, gap: 14, paddingBottom: 30 },
  syncStrip: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 12,
    paddingHorizontal: 12,
    paddingVertical: 8,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  syncText: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.textSecondary },
  aktifMintChip: { backgroundColor: '#DCFCE7', paddingHorizontal: 8, paddingVertical: 2, borderRadius: 999 },
  aktifMintText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  heroCard: {
    backgroundColor: Colors.primaryDeep,
    borderRadius: 22,
    padding: 18,
    gap: 10,
  },
  antiSurgePill: {
    alignSelf: 'flex-start',
    backgroundColor: 'rgba(255,255,255,0.18)',
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
  },
  antiSurgeText: { color: '#FFFFFF', fontSize: 10, fontFamily: Fonts.headingExtraBold },
  heroTitle: { color: '#FFFFFF', fontSize: 20, fontFamily: Fonts.headingBold, lineHeight: 27 },
  heroSub: { color: '#DCFCE7', fontSize: 12, fontFamily: Fonts.bodyRegular, lineHeight: 18 },
  heroBadgesRow: { flexDirection: 'row', justifyContent: 'space-between', marginTop: 4 },
  heroBadgeItem: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingSemiBold },
  sectionHeading: { fontSize: 16, fontFamily: Fonts.headingBold, color: Colors.dark },
  sectionLink: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  card: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 15, gap: 12 },
  activePkgChip: { backgroundColor: Colors.ecoTealTint, paddingHorizontal: 10, paddingVertical: 4, borderRadius: 999 },
  activePkgText: { fontSize: 10, fontFamily: Fonts.headingExtraBold, color: Colors.ecoTeal },
  statusDot: { width: 9, height: 9, borderRadius: 5, backgroundColor: Colors.primary },
  routePreviewBox: { backgroundColor: Colors.surfaceLow, borderRadius: 14, padding: 12, gap: 10 },
  routeLineItem: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  pinDot: { width: 10, height: 10, borderRadius: 5 },
  pinCaption: { fontSize: 9, fontFamily: Fonts.headingBold, color: Colors.textMuted },
  pinAddr: { fontSize: 13, fontFamily: Fonts.headingSemiBold, color: Colors.dark },
  scheduleMetaRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingTop: 8,
    borderTopWidth: 1,
    borderTopColor: Colors.surfaceContainer,
  },
  scheduleTime: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.textSecondary },
  modeChip: { backgroundColor: Colors.surfaceContainer, paddingHorizontal: 8, paddingVertical: 3, borderRadius: 8 },
  modeChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.dark },
  lockedFareRow: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: Colors.surfaceLow,
    borderRadius: 12,
    padding: 12,
    gap: 8,
  },
  lockedFareTitle: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  lockedFareStrike: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textMuted, textDecorationLine: 'line-through' },
  hemat36Chip: { backgroundColor: '#DCFCE7', paddingHorizontal: 8, paddingVertical: 4, borderRadius: 8 },
  hemat36Text: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  quotaLabel: { fontSize: 12, fontFamily: Fonts.bodyMedium, color: Colors.textSecondary },
  quotaValue: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  quotaTrack: { height: 7, backgroundColor: Colors.surfaceContainer, borderRadius: 999, overflow: 'hidden' },
  quotaFill: { height: '100%', backgroundColor: Colors.primary, borderRadius: 999 },
  quotaSub: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  toggleLabel: { fontSize: 12, fontFamily: Fonts.headingSemiBold, color: Colors.dark },
  pausePill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 5,
    backgroundColor: Colors.surfaceLow,
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 999,
  },
  pausePillText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.dark },
  triRow: { flexDirection: 'row', gap: 10 },
  benefitTile: {
    flex: 1,
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 16,
    padding: 12,
    alignItems: 'center',
    gap: 5,
  },
  benefitIcon: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.ecoTealTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  benefitTitle: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark, textAlign: 'center' },
  benefitSub: { fontSize: 10, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, textAlign: 'center' },
  pkgBadge: { alignSelf: 'flex-start', backgroundColor: Colors.primaryTint, paddingHorizontal: 9, paddingVertical: 3, borderRadius: 999 },
  pkgBadgeText: { fontSize: 9, fontFamily: Fonts.headingExtraBold, color: Colors.primaryDeep },
  pkgTitle: { fontSize: 15, fontFamily: Fonts.headingBold, color: Colors.dark },
  pkgPrice: { fontSize: 21, fontFamily: Fonts.headingExtraBold, color: Colors.dark },
  perkLine: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  pkgBtn: {
    backgroundColor: Colors.surfaceContainer,
    borderRadius: 12,
    paddingVertical: 11,
    alignItems: 'center',
  },
  pkgBtnText: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  menuRow: { flexDirection: 'row', alignItems: 'center', gap: 10, paddingVertical: 4 },
  menuIcon: {
    width: 38,
    height: 38,
    borderRadius: 19,
    backgroundColor: Colors.primaryTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  menuTitle: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  cronBtn: {
    backgroundColor: Colors.inverseSurface,
    borderRadius: 12,
    paddingVertical: 11,
    alignItems: 'center',
    marginTop: 4,
  },
  cronBtnText: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingBold },
  cronFeedback: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.primaryDeep, lineHeight: 16 },
  newScheduleBtn: {
    height: 52,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  newScheduleText: { color: '#FFFFFF', fontSize: 14, fontFamily: Fonts.headingBold },
});
