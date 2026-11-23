import React, { useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../../src/theme/tokens';
import { ECO_REWARDS, useGojekStore } from '../../src/store/useGojekStore';

const WEEKLY_BARS = [
  { label: 'Mgg 1', kg: 3.4 },
  { label: 'Mgg 2', kg: 4.8 },
  { label: 'Mgg 3', kg: 5.1 },
  { label: 'Mgg 4', kg: 5.4 },
];

export default function GoGreenTabScreen() {
  const ecoWallet = useGojekStore((s) => s.ecoWallet);
  const ecoRecords = useGojekStore((s) => s.ecoRecords);
  const ecoRedemptions = useGojekStore((s) => s.ecoRedemptions);
  const redeemEcoReward = useGojekStore((s) => s.redeemEcoReward);

  const [showHistory, setShowHistory] = useState(false);
  const [notice, setNotice] = useState<{ ok: boolean; text: string } | null>(null);

  const trees = Math.max(14, Math.round(ecoWallet.totalCo2Kg * 0.76));

  return (
    <SafeAreaView style={styles.safe}>
      {/* Top Bar */}
      <View style={styles.header}>
        <Text style={styles.headerTitle}>Dasbor GoGreen</Text>
        <View style={styles.rowGapSm}>
          <Ionicons name="notifications-outline" size={20} color={Colors.dark} />
          <View style={styles.avatarCircle}>
            <Text style={styles.avatarText}>SS</Text>
          </View>
        </View>
      </View>

      {/* Warm Amber Offline Sync Strip */}
      <View style={styles.amberStrip}>
        <Text style={styles.amberLeft} numberOfLines={1}>
          ☁️ Mode Hemat Kuota Aktif • Data Emisi Offline Tersimpan
        </Text>
        <Text style={styles.amberRight}>Sinkron 14:02</Text>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Title Row + Level 3 Aqua Pill */}
        <View style={styles.rowBetween}>
          <View>
            <Text style={styles.kicker}>DAMPAK LINGKUNGAN</Text>
            <Text style={styles.pageHeading}>GoGreen &amp; Emisi Karbon</Text>
          </View>
          <View style={styles.levelAquaPill}>
            <Ionicons name="leaf" size={14} color={Colors.onSecondaryFixed} />
            <Text style={styles.levelAquaText}>Lvl 3: Pejuang Hijau</Text>
          </View>
        </View>

        {/* Stitch SCR-11 Rich Green Hero Card */}
        <View style={styles.heroCard}>
          <View style={styles.rowBetween}>
            <Text style={styles.heroKicker}>TOTAL EMISI CO₂ TERHEMAT</Text>
            <View style={styles.monthChip}>
              <Text style={styles.monthChipText}>Bulan Ini</Text>
            </View>
          </View>

          <Text style={styles.heroBig}>
            {ecoWallet.totalCo2Kg.toFixed(1)}{' '}
            <Text style={styles.heroUnit}>kg CO₂</Text>
          </Text>

          <View style={styles.treeStrip}>
            <Ionicons name="flash" size={16} color={Colors.primaryFixed} />
            <Text style={styles.treeStripText}>
              <Text style={{ color: Colors.primaryFixed, fontFamily: Fonts.headingBold }}>
                Setara {trees} Pohon Terselamatkan
              </Text>{' '}
              • Turun 32% dibanding bulan lalu
            </Text>
          </View>

          <View style={styles.heroBottomRow}>
            <View style={styles.rowGapSm}>
              <View style={styles.ptsIconCircle}>
                <Ionicons name="radio-button-on" size={18} color={Colors.primaryDeep} />
              </View>
              <View>
                <Text style={styles.ptsLabel}>Saldo Eco-Points (Lock v{ecoWallet.version})</Text>
                <Text style={styles.ptsVal}>
                  {ecoWallet.pointBalance.toLocaleString('id-ID')}{' '}
                  <Text style={{ fontSize: 12, fontFamily: Fonts.bodyRegular }}>Poin</Text>
                </Text>
              </View>
            </View>

            <Pressable style={styles.histPillBtn} onPress={() => setShowHistory((v) => !v)}>
              <Text style={styles.histPillText}>
                {showHistory ? 'Katalog →' : 'Riwayat Poin →'}
              </Text>
            </Pressable>
          </View>
        </View>

        {/* Tren Pengurangan Karbon (4-Week Interactive Bars) */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View>
              <Text style={styles.cardHeading}>Tren Pengurangan Karbon</Text>
              <Text style={styles.subMuted}>Performa 4 minggu terakhir berdasarkan trip hijau</Text>
            </View>
            <View style={styles.aktifChip}>
              <Text style={styles.aktifChipText}>Aktif</Text>
            </View>
          </View>

          <View style={styles.chartWrap}>
            {WEEKLY_BARS.map((bar) => {
              const barH = Math.round((bar.kg / 6) * 86);
              return (
                <View key={bar.label} style={styles.barCol}>
                  <Text style={styles.barVal}>{bar.kg}kg</Text>
                  <View style={styles.barTrack}>
                    <View style={[styles.barFill, { height: barH }]} />
                  </View>
                  <Text style={styles.barLabel}>{bar.label}</Text>
                </View>
              );
            })}
          </View>

          <View style={styles.chartLegend}>
            <View style={styles.rowGapXs}>
              <View style={[styles.legendSq, { backgroundColor: Colors.primary }]} />
              <Text style={styles.subMuted}>Pengurangan CO₂ (kg)</Text>
            </View>
            <View style={styles.rowGapXs}>
              <View style={[styles.legendLine, { backgroundColor: Colors.commuteBlue }]} />
              <Text style={styles.subMuted}>Tolok Ukur Jakarta</Text>
            </View>
          </View>
        </View>

        {/* Lencana & Prestasi Hijau */}
        <View style={styles.rowBetween}>
          <Text style={styles.cardHeading}>Lencana &amp; Prestasi Hijau</Text>
          <Text style={styles.greenMeta}>2 dari 3 Terbuka</Text>
        </View>
        <View style={styles.badgeRow}>
          {[
            { icon: '⚡', name: 'Pelopor EV', unlocked: true },
            { icon: '👥', name: 'Pahlawan Carpool', unlocked: true },
            { icon: '🌳', name: 'Penjaga Mangrove', unlocked: false },
          ].map((b) => (
            <View key={b.name} style={[styles.badgeTile, !b.unlocked && { opacity: 0.55 }]}>
              <Text style={{ fontSize: 22 }}>{b.icon}</Text>
              <Text style={styles.badgeTileText}>{b.name}</Text>
            </View>
          ))}
        </View>

        {notice && (
          <View style={[styles.noticeBox, !notice.ok && styles.noticeErr]}>
            <Text style={[styles.noticeText, !notice.ok && { color: Colors.alertRed }]}>
              {notice.text}
            </Text>
          </View>
        )}

        {/* Tukar Eco-Points Anda OR History */}
        {!showHistory ? (
          <View style={{ gap: 10 }}>
            <View style={styles.rowBetween}>
              <View>
                <Text style={styles.cardHeading}>Tukar Eco-Points Anda</Text>
                <Text style={styles.subMuted}>Klaim insentif mobilitas ramah lingkungan &amp; donasi pohon</Text>
              </View>
              <Text style={styles.greenMeta}>Lihat Semua</Text>
            </View>

            {ECO_REWARDS.map((rwd) => {
              const isDonation = rwd.rewardId.includes('mangrove');
              const canAfford = ecoWallet.pointBalance >= rwd.pointsRequired;
              return (
                <View
                  key={rwd.rewardId}
                  style={[
                    styles.rewardCard,
                    Shadows.card,
                    isDonation && { backgroundColor: Colors.ecoTealTint },
                  ]}
                >
                  <View style={styles.rewardTop}>
                    <View
                      style={[
                        styles.rewardIconBox,
                        isDonation && { backgroundColor: Colors.secondaryFixed },
                      ]}
                    >
                      <Text style={{ fontSize: 22 }}>{rwd.icon}</Text>
                    </View>
                    <View style={{ flex: 1 }}>
                      <View style={styles.catChip}>
                        <Text style={styles.catChipText}>
                          {isDonation ? 'Restorasi Pesisir' : 'Diskon Trip / Gaya Hidup'}
                        </Text>
                      </View>
                      <Text style={styles.rewardTitle}>{rwd.title}</Text>
                      <Text style={styles.subMuted} numberOfLines={2}>
                        {rwd.description}
                      </Text>
                      <Text style={styles.ptsCost}>● {rwd.pointsRequired} Poin</Text>
                    </View>
                  </View>

                  <View style={styles.rewardFooter}>
                    <Text style={styles.partnerName}>{rwd.partner}</Text>
                    <Pressable
                      disabled={!canAfford}
                      style={[
                        styles.redeemPill,
                        isDonation && { backgroundColor: Colors.ecoTeal },
                        !canAfford && { backgroundColor: '#CBD5E1' },
                      ]}
                      onPress={() => {
                        const res = redeemEcoReward(rwd, `rdm-${rwd.rewardId}-${Date.now()}`);
                        if (res.ok) {
                          setNotice({
                            ok: true,
                            text: `✓ Voucher ${res.voucherCode} diterbitkan! Sisa: ${res.remainingPoints} Poin.`,
                          });
                        } else {
                          setNotice({ ok: false, text: res.error || 'Penukaran gagal.' });
                        }
                      }}
                    >
                      <Text style={styles.redeemPillText}>
                        {isDonation ? 'Donasi Sekarang' : 'Tukarkan'}
                      </Text>
                    </Pressable>
                  </View>
                </View>
              );
            })}
          </View>
        ) : (
          <View style={[styles.card, Shadows.card]}>
            <Text style={styles.cardHeading}>Riwayat Poin &amp; Penukaran</Text>
            {ecoRedemptions.map((rdm) => (
              <View key={rdm.redemptionId} style={styles.histRow}>
                <View style={{ flex: 1 }}>
                  <Text style={styles.rewardTitle}>🎁 {rdm.rewardTitle}</Text>
                  <Text style={styles.subMuted}>Voucher: {rdm.voucherCode}</Text>
                </View>
                <Text style={styles.minusPts}>-{rdm.pointsSpent} Pts</Text>
              </View>
            ))}
            {ecoRecords.map((rec) => (
              <View key={rec.recordId} style={styles.histRow}>
                <View style={{ flex: 1 }}>
                  <Text style={styles.rewardTitle}>{rec.routeLabel}</Text>
                  <Text style={styles.subMuted}>
                    {rec.vehiclePower} • {rec.distanceKm} km • -{rec.co2SavedGram}g CO₂
                  </Text>
                </View>
                <Text style={styles.plusPts}>+{rec.pointsEarned} Pts</Text>
              </View>
            ))}
          </View>
        )}

        {/* Net Zero 2030 Footer Banner */}
        <View style={styles.netZeroCard}>
          <Ionicons name="earth" size={20} color={Colors.primaryDeep} />
          <Text style={styles.netZeroText}>
            Setiap kilometer dengan <Text style={{ fontFamily: Fonts.headingBold }}>GoGreen</Text> berkontribusi langsung pada komitmen <Text style={{ fontFamily: Fonts.headingBold, color: Colors.primaryDeep }}>Gojek Net Zero Emission 2030</Text>.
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
  headerTitle: { fontSize: 17, fontFamily: Fonts.headingBold, color: Colors.dark },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  rowGapXs: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 },
  avatarCircle: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingBold },
  amberStrip: {
    backgroundColor: Colors.warningAmberTint,
    paddingHorizontal: 14,
    paddingVertical: 8,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 8,
  },
  amberLeft: { flex: 1, fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.warningAmberDark },
  amberRight: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.warningAmberDark },
  scroll: { padding: 16, gap: 14, paddingBottom: 30 },
  kicker: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.textMuted, letterSpacing: 0.5 },
  pageHeading: { fontSize: 18, fontFamily: Fonts.headingBold, color: Colors.dark },
  levelAquaPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 5,
    backgroundColor: Colors.secondaryFixed,
    paddingHorizontal: 11,
    paddingVertical: 6,
    borderRadius: 999,
  },
  levelAquaText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  heroCard: { backgroundColor: Colors.primaryDeep, borderRadius: 22, padding: 18, gap: 12 },
  heroKicker: { color: '#DCFCE7', fontSize: 11, fontFamily: Fonts.headingBold, letterSpacing: 0.4 },
  monthChip: { backgroundColor: 'rgba(255,255,255,0.2)', paddingHorizontal: 10, paddingVertical: 3, borderRadius: 999 },
  monthChipText: { color: '#FFFFFF', fontSize: 10, fontFamily: Fonts.headingBold },
  heroBig: { color: '#FFFFFF', fontSize: 34, fontFamily: Fonts.headingExtraBold },
  heroUnit: { fontSize: 16, fontFamily: Fonts.headingBold, color: '#DCFCE7' },
  treeStrip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    backgroundColor: 'rgba(255,255,255,0.14)',
    borderRadius: 12,
    padding: 10,
  },
  treeStripText: { flex: 1, color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.bodyRegular, lineHeight: 16 },
  heroBottomRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginTop: 4,
  },
  ptsIconCircle: {
    width: 38,
    height: 38,
    borderRadius: 19,
    backgroundColor: '#FFFFFF',
    alignItems: 'center',
    justifyContent: 'center',
  },
  ptsLabel: { color: '#DCFCE7', fontSize: 10, fontFamily: Fonts.bodyRegular },
  ptsVal: { color: '#FFFFFF', fontSize: 18, fontFamily: Fonts.headingExtraBold },
  histPillBtn: { backgroundColor: '#FFFFFF', paddingHorizontal: 14, paddingVertical: 9, borderRadius: 999 },
  histPillText: { color: Colors.primaryDeep, fontSize: 11, fontFamily: Fonts.headingBold },
  card: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 15, gap: 12 },
  cardHeading: { fontSize: 15, fontFamily: Fonts.headingBold, color: Colors.dark },
  subMuted: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  aktifChip: { backgroundColor: Colors.secondaryFixed, paddingHorizontal: 9, paddingVertical: 3, borderRadius: 8 },
  aktifChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  chartWrap: { flexDirection: 'row', justifyContent: 'space-around', alignItems: 'flex-end', height: 124 },
  barCol: { alignItems: 'center', gap: 5 },
  barVal: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  barTrack: {
    width: 36,
    height: 86,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 10,
    justifyContent: 'flex-end',
    overflow: 'hidden',
  },
  barFill: { width: '100%', backgroundColor: Colors.primary, borderRadius: 10 },
  barLabel: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.textSecondary },
  chartLegend: {
    flexDirection: 'row',
    justifyContent: 'center',
    gap: 18,
    paddingTop: 6,
    borderTopWidth: 1,
    borderTopColor: Colors.surfaceLow,
  },
  legendSq: { width: 10, height: 10, borderRadius: 3 },
  legendLine: { width: 12, height: 3, borderRadius: 2 },
  greenMeta: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  badgeRow: { flexDirection: 'row', gap: 10 },
  badgeTile: {
    flex: 1,
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 16,
    paddingVertical: 12,
    alignItems: 'center',
    gap: 5,
    borderWidth: 1,
    borderColor: '#E9EDFF',
  },
  badgeTileText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.dark, textAlign: 'center' },
  noticeBox: { backgroundColor: Colors.primaryTint, padding: 12, borderRadius: 14 },
  noticeErr: { backgroundColor: Colors.alertRedTint },
  noticeText: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  rewardCard: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 14, gap: 10 },
  rewardTop: { flexDirection: 'row', alignItems: 'flex-start', gap: 12 },
  rewardIconBox: {
    width: 50,
    height: 50,
    borderRadius: 14,
    backgroundColor: Colors.surfaceLow,
    alignItems: 'center',
    justifyContent: 'center',
  },
  catChip: { alignSelf: 'flex-start', backgroundColor: '#DCFCE7', paddingHorizontal: 8, paddingVertical: 2, borderRadius: 6, marginBottom: 3 },
  catChipText: { fontSize: 9, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  rewardTitle: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  ptsCost: { fontSize: 12, fontFamily: Fonts.headingExtraBold, color: Colors.primaryDeep, marginTop: 4 },
  rewardFooter: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingTop: 8,
    borderTopWidth: 1,
    borderTopColor: 'rgba(0,0,0,0.05)',
  },
  partnerName: { fontSize: 11, fontFamily: Fonts.bodyMedium, color: Colors.textSecondary },
  redeemPill: { backgroundColor: Colors.primaryDeep, paddingHorizontal: 16, paddingVertical: 9, borderRadius: 999 },
  redeemPillText: { color: '#FFFFFF', fontSize: 12, fontFamily: Fonts.headingBold },
  histRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomColor: Colors.surfaceLow,
  },
  plusPts: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  minusPts: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.textSecondary },
  netZeroCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 16,
    padding: 14,
  },
  netZeroText: { flex: 1, fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, lineHeight: 17 },
});
