import React, { useState } from 'react';
import { Pressable, SafeAreaView, ScrollView, StyleSheet, Switch, Text, View } from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../src/theme/tokens';
import { useGojekStore } from '../src/store/useGojekStore';

export default function TripSummaryEcoReceiptScreen() {
  const activeTrip = useGojekStore((s) => s.activeTrip);
  const updateSubscriptionConfig = useGojekStore((s) => s.updateSubscriptionConfig);

  const [rating, setRating] = useState(5);
  const [saveFav, setSaveFav] = useState(true);
  const [sharedMsg, setSharedMsg] = useState(false);

  const treeEq = (activeTrip.lastCo2SavedGram / 2000).toFixed(2);

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.replace('/(tabs)')}>
          <Ionicons name="close" size={20} color={Colors.dark} />
        </Pressable>
        <View style={{ alignItems: 'center' }}>
          <Text style={styles.subLabel}>SCR-10 • FR-16 ECO-RECEIPT</Text>
          <Text style={styles.title}>Ringkasan &amp; Carbon Tracker</Text>
        </View>
        <Pressable style={styles.backBtn} onPress={() => router.replace('/(tabs)/gogreen')}>
          <Ionicons name="leaf" size={18} color={Colors.primary} />
        </Pressable>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        <View style={styles.doneHeader}>
          <View style={styles.checkCircle}>
            <Ionicons name="checkmark" size={26} color={Colors.primary} />
          </View>
          <Text style={styles.doneTitle}>Perjalanan Selesai Tepat Waktu!</Text>
          <Text style={styles.doneSub}>
            {activeTrip.serviceName} • {activeTrip.distanceKm} km • {activeTrip.destination}
          </Text>
        </View>

        {/* Hero Eco Impact Card */}
        <View style={styles.ecoCard}>
          <View style={styles.rowBetween}>
            <Text style={styles.ecoTag}>● DAMPAK KARBON TERVERIFIKASI</Text>
            <Text style={styles.ptsBadge}>+{activeTrip.lastPointsEarned} Eco-Points</Text>
          </View>

          <Text style={styles.co2Big}>-{activeTrip.lastCo2SavedGram}g CO₂</Text>
          <Text style={styles.ecoDesc}>
            Setara {treeEq} bibit pohon mangrove di Muara Gembong. Poin dikreditkan idempoten (1× per trip_id).
          </Text>

          <Pressable
            style={styles.shareBtn}
            onPress={() => {
              setSharedMsg(true);
              setTimeout(() => setSharedMsg(false), 2500);
            }}
          >
            <Text style={styles.shareBtnText}>📸 Bagikan Badge ke Instagram Story</Text>
          </Pressable>
          {sharedMsg && (
            <Text style={styles.sharedHint}>✓ Kartu Eco-Story berhasil disiapkan!</Text>
          )}
        </View>

        {/* Payment Receipt */}
        <View style={styles.card}>
          <Text style={styles.sectionLabel}>STRUK DIGITAL GOPAY</Text>
          <View style={styles.rowBetween}>
            <Text style={styles.muted}>Layanan ({activeTrip.serviceName})</Text>
            <Text style={styles.boldVal}>
              Rp {activeTrip.fare.toLocaleString('id-ID')}
            </Text>
          </View>
          <View style={styles.divider} />
          <View style={styles.rowBetween}>
            <Text style={styles.boldVal}>Total Dibayar</Text>
            <Text style={styles.totalVal}>
              Rp {activeTrip.fare.toLocaleString('id-ID')}
            </Text>
          </View>
        </View>

        {/* Rating & Save Favorite Driver (TC-COMM-04) */}
        <View style={styles.card}>
          <Text style={styles.boldVal}>
            {activeTrip.driver.name} ({activeTrip.driver.vehiclePlate})
          </Text>
          <View style={styles.starRow}>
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

          <View style={styles.divider} />

          <View style={styles.rowBetween}>
            <View style={{ flex: 1, paddingRight: 10 }}>
              <Text style={styles.boldVal}>Simpan sebagai Driver Favorit GoCommute</Text>
              <Text style={styles.muted}>Prioritas 10 detik pertama pada jadwal komuter</Text>
            </View>
            <Switch
              value={saveFav}
              onValueChange={(v) => {
                setSaveFav(v);
                updateSubscriptionConfig({
                  preferredDriverId: v ? activeTrip.driver.driverId : null,
                });
              }}
              trackColor={{ false: '#CBD5E1', true: Colors.commuteBlue }}
              thumbColor="#FFFFFF"
            />
          </View>
        </View>

        <Pressable
          style={styles.ctaBtn}
          onPress={() => router.replace('/(tabs)/gogreen')}
        >
          <Text style={styles.ctaBtnText}>🌱 Buka Dasbor GoGreen &amp; Tukar Poin (SCR-11)</Text>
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
    paddingVertical: 12,
    backgroundColor: '#FFFFFF',
    borderBottomWidth: 1,
    borderBottomColor: Colors.border,
  },
  backBtn: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.surfaceMuted,
    alignItems: 'center',
    justifyContent: 'center',
  },
  subLabel: { fontSize: 10, fontWeight: '800', color: Colors.textMuted },
  title: { fontSize: 14, fontWeight: '900', color: Colors.dark },
  scroll: { padding: 16, gap: 14, paddingBottom: 30 },
  doneHeader: { alignItems: 'center', gap: 4 },
  checkCircle: {
    width: 48,
    height: 48,
    borderRadius: 24,
    backgroundColor: Colors.primaryTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  doneTitle: { fontSize: 16, fontWeight: '900', color: Colors.dark, marginTop: 4 },
  doneSub: { fontSize: 11, color: Colors.textSecondary },
  ecoCard: {
    backgroundColor: Colors.primaryDark,
    borderRadius: 22,
    padding: 16,
    gap: 10,
  },
  rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  ecoTag: { fontSize: 9, fontWeight: '900', color: '#BBF7D0' },
  ptsBadge: {
    fontSize: 10,
    fontWeight: '900',
    color: '#FFFFFF',
    backgroundColor: 'rgba(255,255,255,0.2)',
    paddingHorizontal: 10,
    paddingVertical: 3,
    borderRadius: 999,
    overflow: 'hidden',
  },
  co2Big: { fontSize: 30, fontWeight: '900', color: '#FFFFFF' },
  ecoDesc: { fontSize: 11, color: '#DCFCE7', lineHeight: 16 },
  shareBtn: {
    backgroundColor: '#FFFFFF',
    paddingVertical: 11,
    borderRadius: 999,
    alignItems: 'center',
  },
  shareBtnText: { color: Colors.primaryDark, fontWeight: '900', fontSize: 12 },
  sharedHint: { color: '#BBF7D0', fontSize: 11, fontWeight: '700', textAlign: 'center' },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
    gap: 8,
  },
  sectionLabel: { fontSize: 9, fontWeight: '900', color: Colors.textMuted },
  muted: { fontSize: 11, color: Colors.textSecondary },
  boldVal: { fontSize: 13, fontWeight: '800', color: Colors.dark },
  totalVal: { fontSize: 16, fontWeight: '900', color: Colors.dark },
  divider: { height: 1, backgroundColor: Colors.border, marginVertical: 4 },
  starRow: { flexDirection: 'row', justifyContent: 'center', gap: 8, paddingVertical: 4 },
  ctaBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  ctaBtnText: { color: '#FFFFFF', fontWeight: '900', fontSize: 13 },
});
