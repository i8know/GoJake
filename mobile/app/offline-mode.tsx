import React, { useState } from 'react';
import { Linking, Pressable, SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../src/theme/tokens';
import { useGojekStore } from '../src/store/useGojekStore';

const CACHED_ROUTES = [
  { id: 'scbd', origin: 'Stasiun Sudirman', dest: 'Kantor SCBD Tower 2', fare: 18000 },
  { id: 'home', origin: 'SCBD Tower 2', dest: 'Jl. Fatmawati Raya No. 42 (Rumah)', fare: 18000 },
];

export default function OfflineLiteModeScreen() {
  const offlineQueue = useGojekStore((s) => s.offlineQueue);
  const enqueueOfflineBooking = useGojekStore((s) => s.enqueueOfflineBooking);

  const [mode, setMode] = useState<'2G' | 'OFFLINE'>('2G');
  const [routeId, setRouteId] = useState<'scbd' | 'home'>('scbd');
  const [token, setToken] = useState('OFFLINE-ID-99281-JKT');
  const [resultText, setResultText] = useState<string | null>(null);
  const [smsBody, setSmsBody] = useState<string | null>(null);

  const route = CACHED_ROUTES.find((r) => r.id === routeId) || CACHED_ROUTES[0];

  const handleSendOrder = () => {
    const res = enqueueOfflineBooking({
      idempotencyToken: token,
      origin: route.origin,
      destination: route.dest,
      estimatedFare: route.fare,
      isOfflineOr2G: true,
    });

    if (res.ok) {
      setResultText(
        `Order ${res.item.orderId} (${res.deduplicated ? 'Deduplikasi 200' : 'Antrean SQLite Baru 202'}) • Payload ${res.item.payloadBytes} bytes (<50KB)`
      );
      setSmsBody(res.item.smsSummary);
    } else {
      setResultText(`Error ${res.status}: ${res.error}`);
    }
  };

  const handleTestDoubleTap = () => {
    const testToken = `OFFLINE-UAT19-${Date.now().toString().slice(-5)}`;
    setToken(testToken);
    const r1 = enqueueOfflineBooking({
      idempotencyToken: testToken,
      origin: route.origin,
      destination: route.dest,
      estimatedFare: route.fare,
      isOfflineOr2G: true,
    });
    const r2 = enqueueOfflineBooking({
      idempotencyToken: testToken,
      origin: route.origin,
      destination: route.dest,
      estimatedFare: route.fare,
      isOfflineOr2G: true,
    });
    if (r1.ok && r2.ok) {
      setResultText(
        `✓ Uji Tap 2× (${testToken}): #1 status ${r1.status} (${r1.item.orderId}), #2 status ${r2.status} (deduplicated=${String(
          r2.deduplicated
        )}, orderId sama!). Nol duplikasi.`
      );
      setSmsBody(r2.item.smsSummary);
    }
  };

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <View style={{ alignItems: 'center' }}>
          <Text style={styles.subLabel}>SCR-12 • FR-17 LITE MODE</Text>
          <Text style={styles.title}>Mode Sinyal Lemah &amp; SMS</Text>
        </View>
        <Text style={styles.kbBadge}>&lt;50KB</Text>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        {/* Low-Signal Banner (No map widgets rendered!) */}
        <View style={styles.amberCard}>
          <Text style={styles.amberTitle}>
            ⚠️ {mode === 'OFFLINE' ? 'Koneksi Data Terputus (0G)' : 'Sinyal Sangat Lambat (2G/EDGE >1500ms)'}
          </Text>
          <Text style={styles.amberDesc}>
            Peta dinonaktifkan sepenuhnya agar muatan &lt;50 KB. Pesanan disimpan ke SQLite lokal dengan Idempotency-Key.
          </Text>
          <View style={styles.modeRow}>
            {(['2G', 'OFFLINE'] as const).map((m) => (
              <Pressable
                key={m}
                style={[styles.modeBtn, mode === m && styles.modeBtnActive]}
                onPress={() => setMode(m)}
              >
                <Text style={[styles.modeBtnText, mode === m && { color: '#FFFFFF' }]}>
                  {m === 'OFFLINE' ? '0G Offline' : 'Sinyal 2G'}
                </Text>
              </Pressable>
            ))}
          </View>
        </View>

        {/* Cached Offline QR Ticket */}
        <View style={styles.qrCard}>
          <Text style={styles.sectionLabel}>TIKET QR OFFLINE &amp; IDEMPOTENCY TOKEN</Text>
          <View style={styles.qrFrame}>
            <Text style={styles.qrToken}>#{token}</Text>
            <Text style={styles.qrSub}>AES-TOKEN • ZERO-RATE 3456</Text>
          </View>
          <Pressable
            onPress={() =>
              setToken(`OFFLINE-ID-${Math.floor(10000 + Math.random() * 89999)}-JKT`)
            }
          >
            <Text style={styles.newTokenLink}>↻ Generate Token Baru</Text>
          </Pressable>
        </View>

        {/* Locally Cached Favorite Routes */}
        <Text style={styles.sectionLabel}>RUTE TERSIMPAN LOKAL (SQLITE CACHE)</Text>
        {CACHED_ROUTES.map((r) => {
          const active = routeId === r.id;
          return (
            <Pressable
              key={r.id}
              onPress={() => setRouteId(r.id as 'scbd' | 'home')}
              style={[styles.routeCard, active && styles.routeCardActive]}
            >
              <Text style={styles.routeTitle}>
                {r.origin} → {r.dest}
              </Text>
              <Text style={styles.routeMeta}>
                Tarif Flat Cache: Rp {r.fare.toLocaleString('id-ID')} • GoRide Lite
              </Text>
            </Pressable>
          );
        })}

        {resultText && (
          <View style={styles.resultBox}>
            <Text style={styles.resultTitle}>{resultText}</Text>
            {smsBody && (
              <View style={styles.smsBox}>
                <Text style={styles.smsText}>📩 {smsBody}</Text>
              </View>
            )}
          </View>
        )}

        <Pressable style={styles.primaryBtn} onPress={handleSendOrder}>
          <Text style={styles.primaryBtnText}>💬 Kirim Pesanan &amp; Info Driver via SMS</Text>
        </Pressable>

        <Pressable style={styles.secondaryBtn} onPress={handleTestDoubleTap}>
          <Text style={styles.secondaryBtnText}>✓ Uji Tap Ganda 2× Anti-Duplikasi (UAT-19)</Text>
        </Pressable>

        <Pressable
          style={styles.smsNativeLink}
          onPress={() =>
            void Linking.openURL(
              `sms:3456?body=${encodeURIComponent(`GOJEK PESAN ${route.id.toUpperCase()} ${token}`)}`
            )
          }
        >
          <Text style={styles.smsNativeText}>Buka Aplikasi SMS Native (Zero-Rate 3456) →</Text>
        </Pressable>

        {offlineQueue.length > 0 && (
          <View style={styles.queueCard}>
            <Text style={styles.sectionLabel}>
              ANTREAN LOKAL OFFLINE_ORDER_QUEUES ({offlineQueue.length})
            </Text>
            {offlineQueue.slice(0, 4).map((q) => (
              <Text key={q.queueId} style={styles.queueItem}>
                • {q.orderId} ({q.fallbackChannel}, {q.payloadBytes}B) — {q.idempotencyToken}
              </Text>
            ))}
          </View>
        )}
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1, backgroundColor: '#FFFFFF' },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
    paddingVertical: 12,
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
  kbBadge: {
    fontSize: 10,
    fontWeight: '900',
    color: Colors.ecoTeal,
    backgroundColor: Colors.ecoTealTint,
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 999,
    overflow: 'hidden',
  },
  scroll: { padding: 16, gap: 12, paddingBottom: 30 },
  amberCard: {
    backgroundColor: Colors.warningAmberTint,
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.warningAmber,
    gap: 8,
  },
  amberTitle: { fontSize: 13, fontWeight: '900', color: Colors.warningAmberDark },
  amberDesc: { fontSize: 11, color: Colors.warningAmberDark, lineHeight: 16 },
  modeRow: { flexDirection: 'row', gap: 8 },
  modeBtn: {
    flex: 1,
    paddingVertical: 8,
    borderRadius: 10,
    backgroundColor: '#FFFFFF',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: Colors.warningAmber,
  },
  modeBtnActive: { backgroundColor: Colors.warningAmberDark },
  modeBtnText: { fontSize: 11, fontWeight: '800', color: Colors.warningAmberDark },
  qrCard: {
    backgroundColor: Colors.surfaceMuted,
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
    alignItems: 'center',
    gap: 8,
  },
  sectionLabel: { fontSize: 10, fontWeight: '900', color: Colors.textMuted },
  qrFrame: {
    width: '100%',
    paddingVertical: 18,
    borderRadius: 14,
    backgroundColor: Colors.dark,
    alignItems: 'center',
  },
  qrToken: { color: '#FFFFFF', fontFamily: 'monospace', fontSize: 14, fontWeight: '900' },
  qrSub: { color: '#4ADE80', fontFamily: 'monospace', fontSize: 10, marginTop: 4 },
  newTokenLink: { fontSize: 11, fontWeight: '800', color: Colors.primaryDark },
  routeCard: {
    backgroundColor: '#FFFFFF',
    borderRadius: 14,
    padding: 12,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  routeCardActive: { backgroundColor: Colors.primaryTint, borderColor: Colors.primary, borderWidth: 2 },
  routeTitle: { fontSize: 13, fontWeight: '800', color: Colors.dark },
  routeMeta: { fontSize: 11, color: Colors.textSecondary, marginTop: 2 },
  resultBox: {
    backgroundColor: Colors.primaryTint,
    borderRadius: 14,
    padding: 12,
    borderWidth: 1,
    borderColor: '#86EFAC',
    gap: 8,
  },
  resultTitle: { fontSize: 11, fontWeight: '800', color: Colors.primaryDark },
  smsBox: { backgroundColor: Colors.dark, borderRadius: 10, padding: 10 },
  smsText: { color: '#86EFAC', fontFamily: 'monospace', fontSize: 10, lineHeight: 15 },
  primaryBtn: {
    height: 48,
    borderRadius: 999,
    backgroundColor: Colors.dark,
    alignItems: 'center',
    justifyContent: 'center',
  },
  primaryBtnText: { color: '#FFFFFF', fontWeight: '900', fontSize: 13 },
  secondaryBtn: {
    height: 44,
    borderRadius: 999,
    backgroundColor: Colors.ecoTealTint,
    borderWidth: 1,
    borderColor: Colors.ecoTeal,
    alignItems: 'center',
    justifyContent: 'center',
  },
  secondaryBtnText: { color: Colors.ecoTeal, fontWeight: '900', fontSize: 12 },
  smsNativeLink: { alignItems: 'center', paddingVertical: 4 },
  smsNativeText: { color: Colors.primaryDark, fontWeight: '800', fontSize: 12 },
  queueCard: {
    backgroundColor: Colors.surfaceMuted,
    borderRadius: 14,
    padding: 12,
    borderWidth: 1,
    borderColor: Colors.border,
    gap: 4,
  },
  queueItem: { fontSize: 10, fontFamily: 'monospace', color: Colors.dark },
});
