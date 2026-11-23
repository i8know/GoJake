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
import { Colors } from '../../src/theme/tokens';
import { DEFAULT_SHARE_TOKEN, useGojekStore } from '../../src/store/useGojekStore';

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
        dest: dest || search.trim() || 'SCBD Tower 2, Sudirman (Kantor)',
        ev: ev ? '1' : '0',
      },
    });
  };

  return (
    <SafeAreaView style={styles.safe}>
      {/* Top Bar */}
      <View style={styles.header}>
        <View style={styles.brandRow}>
          <View style={styles.logoBadge}>
            <Text style={styles.logoText}>G</Text>
          </View>
          <View>
            <Text style={styles.releaseTag}>GOJEK MOBILE R2.1–2.2 • SCR-01</Text>
            <Text style={styles.headerTitle}>Beranda</Text>
          </View>
        </View>

        <View style={styles.headerRight}>
          <Pressable
            onPress={() =>
              isLowSignal
                ? setNetworkSimulation('4G', 42)
                : setNetworkSimulation('2G_SLOW', 1850)
            }
            style={[styles.signalChip, isLowSignal && styles.signalChipWarn]}
          >
            <Ionicons
              name={isLowSignal ? 'warning' : 'cellular'}
              size={13}
              color={isLowSignal ? Colors.warningAmberDark : Colors.primaryDark}
            />
            <Text style={[styles.signalChipText, isLowSignal && styles.signalChipTextWarn]}>
              {isLowSignal ? `2G ${latencyMs}ms` : '4G 42ms'}
            </Text>
          </Pressable>

          <Pressable style={styles.iconBtn} onPress={() => router.push('/offline-mode')}>
            <Ionicons name="cloud-offline" size={18} color={Colors.dark} />
          </Pressable>
        </View>
      </View>

      {/* Auto Low-Signal Advisory Banner (FR-17 > 1500ms) */}
      {isLowSignal && (
        <View style={styles.lowSignalBanner}>
          <Text style={styles.lowSignalText}>
            ⚠️ Latensi {latencyMs} ms (2G/EDGE). Pindah ke Mode Ringan &lt;50 KB?
          </Text>
          <Pressable style={styles.lowSignalBtn} onPress={() => router.push('/offline-mode')}>
            <Text style={styles.lowSignalBtnText}>Mode Lite</Text>
          </Pressable>
        </View>
      )}

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Search & Quick Destinations */}
        <View style={styles.card}>
          <View style={styles.searchRow}>
            <Ionicons name="search" size={18} color={Colors.primary} />
            <TextInput
              value={search}
              onChangeText={setSearch}
              placeholder="Mau ke mana hari ini, Siska?"
              placeholderTextColor={Colors.textMuted}
              style={styles.searchInput}
              returnKeyType="search"
              onSubmitEditing={() => goBooking()}
            />
            <Pressable style={styles.searchGoBtn} onPress={() => goBooking()}>
              <Ionicons name="arrow-forward" size={16} color="#FFFFFF" />
            </Pressable>
          </View>

          <ScrollView horizontal showsHorizontalScrollIndicator={false} style={styles.chipRow}>
            {[
              { label: 'Kantor (SCBD)', dest: 'SCBD Tower 2, Sudirman (Kantor)' },
              { label: 'Rumah Fatmawati', dest: 'Jl. Fatmawati Raya No. 42 (Rumah)' },
              { label: 'MRT Fatmawati', dest: 'Stasiun MRT Fatmawati' },
            ].map((chip) => (
              <Pressable key={chip.label} style={styles.chip} onPress={() => goBooking(chip.dest)}>
                <Text style={styles.chipText}>{chip.label}</Text>
              </Pressable>
            ))}
          </ScrollView>
        </View>

        {/* Dual Balance Pod: GoPay & Live Eco-Points */}
        <View style={styles.card}>
          <View style={styles.balanceRow}>
            <View style={styles.balanceCol}>
              <Text style={styles.balanceLabel}>GOPAY SALDO</Text>
              <Text style={styles.balanceValue}>
                Rp {gopayBalance.toLocaleString('id-ID')}
              </Text>
              <Text style={styles.savingsNote}>↗ Hemat Rp 42rb mgg ini</Text>
            </View>

            <Pressable style={styles.ecoBox} onPress={() => router.push('/(tabs)/gogreen')}>
              <View style={styles.ecoHeader}>
                <Text style={styles.ecoPoints}>
                  🌱 {ecoWallet.pointBalance.toLocaleString('id-ID')} Pts
                </Text>
                <Text style={styles.levelBadge}>Lv.3</Text>
              </View>
              <Text style={styles.ecoSub}>Pejuang Hijau • {ecoWallet.totalCo2Kg} kg CO₂</Text>
              <View style={styles.progressTrack}>
                <View style={[styles.progressFill, { width: `${levelProgress}%` }]} />
              </View>
            </Pressable>
          </View>
        </View>

        {/* GoSafe AES-256 Sentinel & Mode Lite */}
        <Pressable style={styles.sentinelCard} onPress={() => router.push('/trip')}>
          <View style={styles.sentinelIcon}>
            <Ionicons name="shield-checkmark" size={22} color={Colors.primary} />
          </View>
          <View style={{ flex: 1 }}>
            <View style={styles.rowGap}>
              <Text style={styles.sentinelTitle}>GoSafe Aktif</Text>
              <Text style={styles.aesPill}>AES-256</Text>
            </View>
            <Text style={styles.sentinelSub}>
              Enkripsi audio kabin &amp; deteksi deviasi &gt;1 km siaga
            </Text>
          </View>
          <Ionicons name="chevron-forward" size={20} color={Colors.primary} />
        </Pressable>

        {/* Service Grid 4x2 */}
        <View style={styles.card}>
          <View style={styles.sectionHeader}>
            <Text style={styles.sectionTitle}>Layanan Super-App</Text>
            <Text style={styles.sectionBadge}>Rilis 2.1–2.2</Text>
          </View>

          <View style={styles.grid}>
            {[
              { label: 'GoRide', icon: 'bicycle' as const, tint: Colors.primaryTint, color: Colors.primary, onPress: () => goBooking() },
              { label: 'GoCar', icon: 'car' as const, tint: Colors.primaryTint, color: Colors.primary, onPress: () => goBooking() },
              { label: 'GoBareng', icon: 'people' as const, tint: Colors.ecoTealTint, color: Colors.ecoTeal, badge: '-40%', onPress: () => router.push('/gobareng') },
              { label: 'GoCommute', icon: 'calendar' as const, tint: Colors.commuteBlueTint, color: Colors.commuteBlue, badge: 'Flat', onPress: () => router.push('/(tabs)/commute') },
              { label: 'GoGreen EV', icon: 'leaf' as const, tint: Colors.primaryTint, color: Colors.primaryDark, onPress: () => goBooking(undefined, true) },
              { label: 'GoSafe Trip', icon: 'warning' as const, tint: Colors.alertRedTint, color: Colors.alertRed, onPress: () => router.push('/trip') },
              { label: 'Guardian', icon: 'eye' as const, tint: Colors.commuteBlueTint, color: Colors.commuteBlue, onPress: () => router.push(`/guardian/${DEFAULT_SHARE_TOKEN}`) },
              { label: 'Mode Lite', icon: 'wifi' as const, tint: Colors.warningAmberTint, color: Colors.warningAmberDark, badge: '<50KB', onPress: () => router.push('/offline-mode') },
            ].map((item) => (
              <Pressable key={item.label} style={styles.gridItem} onPress={item.onPress}>
                {item.badge && (
                  <View style={styles.tileBadge}>
                    <Text style={styles.tileBadgeText}>{item.badge}</Text>
                  </View>
                )}
                <View style={[styles.tileIcon, { backgroundColor: item.tint }]}>
                  <Ionicons name={item.icon} size={24} color={item.color} />
                </View>
                <Text style={styles.tileLabel}>{item.label}</Text>
              </Pressable>
            ))}
          </View>
        </View>

        {/* Commute Quick Shortcuts */}
        <View style={styles.card}>
          <View style={styles.sectionHeader}>
            <Text style={styles.sectionTitle}>Rute Komuter Cepat</Text>
            <Pressable onPress={() => router.push('/commute-configure')}>
              <Text style={styles.linkText}>Atur Multi-Stop</Text>
            </Pressable>
          </View>

          <Pressable style={styles.shortcutRow} onPress={() => router.push('/gobareng')}>
            <View style={{ flex: 1 }}>
              <Text style={styles.shortcutTitle}>Kantor • SCBD Tower 2 (GoBareng)</Text>
              <Text style={styles.shortcutMeta}>18 mnt • Rp 24.000 (Hemat 40%)</Text>
            </View>
            <View style={styles.shortcutAction}>
              <Ionicons name="arrow-forward" size={16} color="#FFFFFF" />
            </View>
          </Pressable>

          <Pressable
            style={[styles.shortcutRow, { marginTop: 10 }]}
            onPress={() => goBooking('Stasiun MRT Fatmawati', true)}
          >
            <View style={{ flex: 1 }}>
              <Text style={styles.shortcutTitle}>Stasiun MRT Fatmawati (Armada EV)</Text>
              <Text style={styles.shortcutMeta}>9 mnt • Rp 14.000 • 🌱 +20 Eco-Points</Text>
            </View>
            <View style={[styles.shortcutAction, { backgroundColor: Colors.ecoTeal }]}>
              <Ionicons name="flash" size={16} color="#FFFFFF" />
            </View>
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
    paddingVertical: 12,
    backgroundColor: '#FFFFFF',
    borderBottomWidth: 1,
    borderBottomColor: Colors.border,
  },
  brandRow: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  logoBadge: {
    width: 36,
    height: 36,
    borderRadius: 12,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  logoText: { color: '#FFFFFF', fontWeight: '900', fontSize: 18 },
  releaseTag: { fontSize: 9, fontWeight: '800', color: Colors.primaryDark, letterSpacing: 0.5 },
  headerTitle: { fontSize: 16, fontWeight: '900', color: Colors.dark },
  headerRight: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  signalChip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 4,
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 999,
    backgroundColor: Colors.primaryTint,
  },
  signalChipWarn: {
    backgroundColor: Colors.warningAmberTint,
    borderWidth: 1,
    borderColor: Colors.warningAmber,
  },
  signalChipText: { fontSize: 10, fontWeight: '800', color: Colors.primaryDark },
  signalChipTextWarn: { color: Colors.warningAmberDark },
  iconBtn: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.surfaceMuted,
    alignItems: 'center',
    justifyContent: 'center',
    borderWidth: 1,
    borderColor: Colors.border,
  },
  lowSignalBanner: {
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
  lowSignalText: { flex: 1, fontSize: 11, fontWeight: '700', color: Colors.warningAmberDark },
  lowSignalBtn: {
    backgroundColor: Colors.warningAmberDark,
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 999,
  },
  lowSignalBtnText: { color: '#FFFFFF', fontSize: 10, fontWeight: '800' },
  scroll: { padding: 16, gap: 14, paddingBottom: 28 },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  searchRow: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: Colors.surfaceMuted,
    borderRadius: 999,
    paddingLeft: 14,
    paddingRight: 6,
    height: 46,
    borderWidth: 1,
    borderColor: Colors.border,
    gap: 8,
  },
  searchInput: { flex: 1, fontSize: 13, color: Colors.dark, fontWeight: '600' },
  searchGoBtn: {
    width: 32,
    height: 32,
    borderRadius: 16,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  chipRow: { marginTop: 10 },
  chip: {
    backgroundColor: '#F1F3FF',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 999,
    marginRight: 8,
  },
  chipText: { fontSize: 11, fontWeight: '700', color: Colors.dark },
  balanceRow: { flexDirection: 'row', gap: 10 },
  balanceCol: { flex: 1, justifyContent: 'space-between' },
  balanceLabel: { fontSize: 10, fontWeight: '800', color: Colors.textMuted },
  balanceValue: { fontSize: 18, fontWeight: '900', color: Colors.dark, marginTop: 2 },
  savingsNote: { fontSize: 10, fontWeight: '700', color: Colors.primaryDark, marginTop: 6 },
  ecoBox: {
    flex: 1.1,
    backgroundColor: Colors.primaryTint,
    borderRadius: 12,
    padding: 10,
    borderWidth: 1,
    borderColor: '#BBF7D0',
  },
  ecoHeader: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  ecoPoints: { fontSize: 12, fontWeight: '900', color: Colors.primaryDark },
  levelBadge: {
    fontSize: 9,
    fontWeight: '900',
    color: '#FFFFFF',
    backgroundColor: Colors.primary,
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 999,
    overflow: 'hidden',
  },
  ecoSub: { fontSize: 10, color: Colors.textSecondary, fontWeight: '600', marginTop: 4 },
  progressTrack: {
    height: 6,
    backgroundColor: '#FFFFFF',
    borderRadius: 999,
    marginTop: 8,
    overflow: 'hidden',
  },
  progressFill: { height: '100%', backgroundColor: Colors.primary, borderRadius: 999 },
  sentinelCard: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: '#BBF7D0',
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  sentinelIcon: {
    width: 42,
    height: 42,
    borderRadius: 21,
    backgroundColor: Colors.primaryTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  rowGap: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  sentinelTitle: { fontSize: 13, fontWeight: '900', color: Colors.dark },
  aesPill: {
    fontSize: 9,
    fontWeight: '900',
    color: Colors.primaryDark,
    backgroundColor: Colors.primaryTint,
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 4,
  },
  sentinelSub: { fontSize: 11, color: Colors.textSecondary, marginTop: 2 },
  sectionHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  sectionTitle: { fontSize: 14, fontWeight: '900', color: Colors.dark },
  sectionBadge: {
    fontSize: 10,
    fontWeight: '800',
    color: Colors.primaryDark,
    backgroundColor: Colors.primaryTint,
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 999,
  },
  linkText: { fontSize: 12, fontWeight: '800', color: Colors.primary },
  grid: { flexDirection: 'row', flexWrap: 'wrap', rowGap: 14 },
  gridItem: { width: '25%', alignItems: 'center', position: 'relative' },
  tileBadge: {
    position: 'absolute',
    top: -6,
    zIndex: 2,
    backgroundColor: Colors.alertRed,
    paddingHorizontal: 5,
    paddingVertical: 1,
    borderRadius: 999,
  },
  tileBadgeText: { color: '#FFFFFF', fontSize: 8, fontWeight: '900' },
  tileIcon: {
    width: 52,
    height: 52,
    borderRadius: 16,
    alignItems: 'center',
    justifyContent: 'center',
  },
  tileLabel: { fontSize: 11, fontWeight: '700', color: Colors.dark, marginTop: 6 },
  shortcutRow: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: Colors.surfaceMuted,
    padding: 12,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  shortcutTitle: { fontSize: 12, fontWeight: '800', color: Colors.dark },
  shortcutMeta: { fontSize: 11, color: Colors.textSecondary, marginTop: 2 },
  shortcutAction: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
