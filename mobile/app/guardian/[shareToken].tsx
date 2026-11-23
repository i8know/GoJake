import React, { useEffect, useState } from 'react';
import { Linking, Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { router, useLocalSearchParams } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../../src/theme/tokens';
import { RouteVectorMap } from '../../src/components/RouteVectorMap';
import { subscribeToGuardianRealtime } from '../../src/core/supabase/client';
import { useGojekStore } from '../../src/store/useGojekStore';

export default function LiveGuardianScreen() {
  const { shareToken } = useLocalSearchParams<{ shareToken: string }>();
  const safetyAlerts = useGojekStore((s) => s.safetyAlerts);
  const activeTrip = useGojekStore((s) => s.activeTrip);
  const resolveSosAlert = useGojekStore((s) => s.resolveSosAlert);

  const [pingSec, setPingSec] = useState(1);
  const [resolvedMsg, setResolvedMsg] = useState<string | null>(null);

  const matchedAlert =
    safetyAlerts.find((a) => a.shareToken === shareToken) || safetyAlerts[0] || null;
  const isSosOpen = matchedAlert?.status === 'OPEN';

  useEffect(() => {
    const timer = setInterval(() => setPingSec((p) => (p >= 5 ? 1 : p + 1)), 1000);
    const unsubRealtime = subscribeToGuardianRealtime(shareToken || '', () => {
      setPingSec(1);
    });
    return () => {
      clearInterval(timer);
      unsubRealtime();
    };
  }, [shareToken]);

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <View style={{ alignItems: 'center' }}>
          <Text style={styles.subLabel}>SCR-05 • SUPABASE REALTIME GUARDIAN</Text>
          <Text style={styles.title}>Pengawalan Rute Siska</Text>
        </View>
        <View style={styles.livePill}>
          <Text style={styles.livePillText}>🔋 78% • Ping {pingSec}s</Text>
        </View>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        <View style={[styles.statusBanner, isSosOpen ? styles.bannerRed : styles.bannerBlue]}>
          <Text style={[styles.bannerTitle, isSosOpen && { color: Colors.alertRed }]}>
            {isSosOpen
              ? `🚨 DARURAT SOS AKTIF • ${matchedAlert.satgasTicketId}`
              : '🔒 Telemetri GPS Terenkripsi AES-256 (Aman Terkendali)'}
          </Text>
          <Text style={styles.bannerSub}>
            {isSosOpen
              ? `Satgas P0 siaga • Deviasi +${matchedAlert.deviationKm.toFixed(1)} km`
              : 'Rute sesuai koridor resmi • 0.0 km simpangan'}
          </Text>
        </View>

        <RouteVectorMap
          mode="guardian"
          alertActive={isSosOpen}
          driverLabel={`${activeTrip.driver.name} • 38 km/h`}
          secondaryLabel={activeTrip.destination}
          height={225}
        />

        {matchedAlert && (
          <View style={styles.hashCard}>
            <Text style={styles.hashTitle}>HASH BUKTI AUDIO AES-256 (SUPABASE STORAGE)</Text>
            <Text style={styles.hashValue} numberOfLines={2}>
              {matchedAlert.encryptedAudioHash}
            </Text>
            <Text style={styles.hashRetention}>
              Retensi UU PDP s.d. {new Date(matchedAlert.audioRetentionUntil).toLocaleDateString('id-ID')}
            </Text>
          </View>
        )}

        <View style={styles.card}>
          <Text style={styles.sectionLabel}>PENUMPANG DIKAWAL</Text>
          <View style={styles.rowBetween}>
            <View>
              <Text style={styles.boldName}>Siska Safitri</Text>
              <Text style={styles.muted}>+62 812-****-9000 • Sisa 4.2 km (12 mnt)</Text>
            </View>
            <Pressable
              style={styles.callChip}
              onPress={() => void Linking.openURL('tel:+6281288219000')}
            >
              <Text style={styles.callChipText}>📞 Hubungi</Text>
            </Pressable>
          </View>
        </View>

        <View style={styles.card}>
          <Text style={styles.sectionLabel}>PENGEMUDI TERVERIFIKASI WAJAH</Text>
          <Text style={styles.boldName}>
            {activeTrip.driver.name} (★ {activeTrip.driver.rating.toFixed(1)})
          </Text>
          <Text style={styles.muted}>
            {activeTrip.driver.vehicleModel} • {activeTrip.driver.vehiclePlate}
          </Text>
        </View>

        {resolvedMsg && (
          <View style={styles.resolvedBox}>
            <Text style={styles.resolvedText}>✓ {resolvedMsg}</Text>
          </View>
        )}

        <Pressable
          style={styles.satgasBtn}
          onPress={() => void Linking.openURL('tel:1193')}
        >
          <Text style={styles.satgasBtnText}>🚨 Hubungi Satgas GoSafe 24/7 (1193)</Text>
        </Pressable>

        {isSosOpen && matchedAlert && (
          <Pressable
            style={styles.resolveBtn}
            onPress={() => {
              resolveSosAlert(matchedAlert.shareToken);
              setResolvedMsg('Tiket SOS berhasil ditandai RESOLVED (Aman).');
            }}
          >
            <Text style={styles.resolveBtnText}>Tandai Penumpang Aman (Resolve)</Text>
          </Pressable>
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
    paddingHorizontal: 14,
    paddingVertical: 12,
    backgroundColor: '#FFFFFF',
    borderBottomWidth: 1,
    borderBottomColor: Colors.border,
  },
  backBtn: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.surfaceMuted,
    alignItems: 'center',
    justifyContent: 'center',
  },
  subLabel: { fontSize: 9, fontWeight: '800', color: Colors.textMuted },
  title: { fontSize: 13, fontWeight: '900', color: Colors.dark },
  livePill: {
    backgroundColor: Colors.primaryTint,
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 999,
  },
  livePillText: { fontSize: 10, fontWeight: '800', color: Colors.primaryDark },
  scroll: { padding: 16, gap: 12, paddingBottom: 30 },
  statusBanner: { padding: 12, borderRadius: 14, borderWidth: 1 },
  bannerRed: { backgroundColor: Colors.alertRedTint, borderColor: Colors.alertRed },
  bannerBlue: { backgroundColor: Colors.commuteBlueTint, borderColor: '#7DD3FC' },
  bannerTitle: { fontSize: 12, fontWeight: '900', color: Colors.commuteBlue },
  bannerSub: { fontSize: 11, color: Colors.textSecondary, marginTop: 2 },
  hashCard: {
    backgroundColor: Colors.dark,
    borderRadius: 14,
    padding: 12,
  },
  hashTitle: { fontSize: 9, fontWeight: '900', color: '#4ADE80' },
  hashValue: { fontSize: 10, color: '#E2E8F0', fontFamily: 'monospace', marginTop: 4 },
  hashRetention: { fontSize: 10, color: '#94A3B8', marginTop: 4 },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  sectionLabel: { fontSize: 9, fontWeight: '900', color: Colors.textMuted, marginBottom: 4 },
  rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  boldName: { fontSize: 14, fontWeight: '900', color: Colors.dark },
  muted: { fontSize: 11, color: Colors.textSecondary, marginTop: 2 },
  callChip: {
    backgroundColor: '#F3E8FF',
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 999,
  },
  callChipText: { fontSize: 11, fontWeight: '800', color: '#6B21A8' },
  resolvedBox: {
    backgroundColor: Colors.primaryTint,
    padding: 10,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: '#BBF7D0',
  },
  resolvedText: { fontSize: 12, fontWeight: '800', color: Colors.primaryDark },
  satgasBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.alertRed,
    alignItems: 'center',
    justifyContent: 'center',
  },
  satgasBtnText: { color: '#FFFFFF', fontWeight: '900', fontSize: 13 },
  resolveBtn: {
    height: 44,
    borderRadius: 999,
    backgroundColor: Colors.primaryTint,
    borderWidth: 1,
    borderColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  resolveBtnText: { color: Colors.primaryDark, fontWeight: '800', fontSize: 12 },
});
