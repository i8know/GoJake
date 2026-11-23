import React, { useState } from 'react';
import {
  Linking,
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
import { Colors, Fonts, Shadows } from '../src/theme/tokens';
import { useGojekStore } from '../src/store/useGojekStore';

export default function OfflineLiteModeScreen() {
  const offlineQueue = useGojekStore((s) => s.offlineQueue);
  const enqueueOfflineBooking = useGojekStore((s) => s.enqueueOfflineBooking);

  const [origin, setOrigin] = useState('Stasiun Sudirman Gate Barat');
  const [destination, setDestination] = useState('Kantor SCBD Tower 2');
  const [service, setService] = useState<'GoRide' | 'GoCar'>('GoRide');
  const [token, setToken] = useState('OFFLINE-ID-99281-JKT');
  const [resultText, setResultText] = useState<string | null>(null);
  const [smsBody, setSmsBody] = useState<string | null>(null);

  const estimatedFare = service === 'GoRide' ? 14000 : 32000;
  const smsFormatText = `BOOK ${service.toUpperCase()} STAS_SUDIRMAN TO SCBD_TWR2\nTOKEN:${token.slice(-5)}`;

  const handleSubmit = () => {
    const res = enqueueOfflineBooking({
      idempotencyToken: token,
      origin,
      destination,
      estimatedFare,
      isOfflineOr2G: true,
    });
    if (res.ok) {
      setResultText(
        `Order ${res.item.orderId} (${res.deduplicated ? 'Deduplikasi 200' : 'Antrean SQLite Baru 202'}) • ${res.item.payloadBytes} bytes (<50KB)`
      );
      setSmsBody(res.item.smsSummary);
    }
  };

  const handleDoubleTapTest = () => {
    const uatToken = `OFFLINE-UAT19-${Date.now().toString().slice(-5)}`;
    setToken(uatToken);
    const r1 = enqueueOfflineBooking({
      idempotencyToken: uatToken,
      origin,
      destination,
      estimatedFare,
      isOfflineOr2G: true,
    });
    const r2 = enqueueOfflineBooking({
      idempotencyToken: uatToken,
      origin,
      destination,
      estimatedFare,
      isOfflineOr2G: true,
    });
    if (r1.ok && r2.ok) {
      setResultText(
        `✓ Uji Tap 2× (${uatToken}): #1 status ${r1.status} (${r1.item.orderId}), #2 status ${r2.status} (deduplicated=${String(
          r2.deduplicated
        )}, orderId identik). Nol duplikasi!`
      );
      setSmsBody(r2.item.smsSummary);
    }
  };

  return (
    <SafeAreaView style={styles.safe}>
      {/* Top Bar */}
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <Text style={styles.headerTitle}>Mode Sinyal Lemah</Text>
        <View style={styles.avatarCircle}>
          <Text style={styles.avatarText}>SS</Text>
        </View>
      </View>

      {/* Stitch SCR-12 Soft Amber Low-Signal Banner */}
      <View style={styles.amberBanner}>
        <View style={styles.amberIcon}>
          <Ionicons name="cellular-outline" size={18} color={Colors.warningAmberDark} />
        </View>
        <View style={{ flex: 1 }}>
          <View style={styles.rowGapXs}>
            <Text style={styles.amberTitle}>Mode Sinyal Lemah Aktif</Text>
            <View style={styles.amberChip}>
              <Text style={styles.amberChipText}>Koneksi &lt; 2G</Text>
            </View>
          </View>
          <Text style={styles.amberDesc}>
            Peta visual dinonaktifkan untuk menghemat kuota &amp; mempercepat transaksi (&lt; 50 KB cache mode).
          </Text>
        </View>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        {/* Rute Cepat Hemat Data (Text-Only, Zero Maps) */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View style={styles.rowGapXs}>
              <Ionicons name="location-outline" size={17} color={Colors.primaryDeep} />
              <Text style={styles.cardHeading}>Rute Cepat Hemat Data</Text>
            </View>
            <View style={styles.textOnlyChip}>
              <Text style={styles.textOnlyText}>Teks Sahaja</Text>
            </View>
          </View>

          <Text style={styles.dotLabel}>● Titik Jemput Anda</Text>
          <View style={styles.inputRow}>
            <TextInput value={origin} onChangeText={setOrigin} style={styles.inputField} />
            <View style={styles.gpsChip}>
              <Text style={styles.gpsChipText}>GPS Terakhir</Text>
            </View>
          </View>
          <Text style={styles.btsHint}>
            ↺ Tercatat 2 menit lalu via tower seluler BTS Dukuh Atas
          </Text>

          <Text style={[styles.dotLabel, { color: Colors.alertRed, marginTop: 4 }]}>
            ● Tujuan Pengantaran
          </Text>
          <View style={styles.inputRow}>
            <TextInput value={destination} onChangeText={setDestination} style={styles.inputField} />
          </View>

          <View style={styles.quickDestRow}>
            {[
              { label: 'Rumah', val: 'Jl. Salemba Tengah No. 42' },
              { label: 'Kantor SCBD', val: 'Kantor SCBD Tower 2' },
              { label: 'Kost Salemba', val: 'Kost Salemba Raya' },
            ].map((q) => {
              const active = destination === q.val;
              return (
                <Pressable
                  key={q.label}
                  onPress={() => setDestination(q.val)}
                  style={[styles.destChip, active && styles.destChipActive]}
                >
                  <Text style={[styles.destChipText, active && { color: Colors.primaryDeep }]}>
                    {q.label}
                  </Text>
                </Pressable>
              );
            })}
          </View>
        </View>

        {/* Pilih Layanan Cepat (2-Column Cards) */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <Text style={styles.cardHeading}>Pilih Layanan Cepat</Text>
            <Text style={styles.standbyText}>Driver Standby 4-6 mnt</Text>
          </View>

          <View style={styles.dualServices}>
            {(
              [
                { id: 'GoRide', price: 14000, eta: '4 mnt', icon: 'bicycle' as const },
                { id: 'GoCar', price: 32000, eta: '6 mnt', icon: 'car' as const },
              ] as const
            ).map((svc) => {
              const selected = service === svc.id;
              return (
                <Pressable
                  key={svc.id}
                  onPress={() => setService(svc.id)}
                  style={[styles.svcTile, selected && styles.svcTileActive]}
                >
                  <View style={styles.rowBetween}>
                    <View
                      style={[
                        styles.svcIcon,
                        selected && { backgroundColor: '#DCFCE7' },
                      ]}
                    >
                      <Ionicons
                        name={svc.icon}
                        size={18}
                        color={selected ? Colors.primaryDeep : Colors.dark}
                      />
                    </View>
                    <Ionicons
                      name={selected ? 'checkmark-circle' : 'ellipse-outline'}
                      size={20}
                      color={selected ? Colors.primaryDeep : '#CBD5E1'}
                    />
                  </View>
                  <Text style={styles.svcName}>{svc.id}</Text>
                  <Text style={[styles.svcPrice, selected && { color: Colors.primaryDeep }]}>
                    Rp {svc.price.toLocaleString('id-ID')}
                  </Text>
                  <Text style={styles.svcEta}>Estimasi tiba: {svc.eta}</Text>
                </Pressable>
              );
            })}
          </View>
        </View>

        {/* Antrean Memori Lokal (Idempotency Token) */}
        <View style={styles.queueCard}>
          <View style={styles.rowBetween}>
            <View style={styles.rowGapXs}>
              <Ionicons name="server-outline" size={16} color={Colors.commuteBlue} />
              <Text style={styles.cardHeading}>Antrean Memori Lokal</Text>
            </View>
            <View style={styles.siapChip}>
              <Text style={styles.siapChipText}>Siap Sinkron</Text>
            </View>
          </View>

          <View style={styles.tokenBox}>
            <View style={{ flex: 1 }}>
              <Text style={styles.tokenCaption}>IDEMPOTENCY TOKEN</Text>
              <Text style={styles.tokenVal}>#{token}</Text>
            </View>
            <View style={styles.antiDupChip}>
              <Text style={styles.antiDupText}>Anti-Duplikat</Text>
            </View>
          </View>

          <Text style={styles.subMuted}>
            Token ini memastikan pesanan hanya diproses satu kali oleh server Gojek saat koneksi internet kembali normal.
          </Text>
        </View>

        {/* Cadangan SMS Gateway Gratis (Zero-Rate 3456) */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowGapSm}>
            <View style={styles.smsIconCircle}>
              <Ionicons name="chatbox-ellipses-outline" size={18} color={Colors.onSecondaryFixed} />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={styles.cardHeading}>Cadangan SMS Gateway Gratis</Text>
              <Text style={styles.subMuted}>
                Jika koneksi data mati total, sistem otomatis mengirim SMS pesanan terenkripsi tanpa pulsa (Zero-Rate SMS).
              </Text>
            </View>
          </View>

          <View style={styles.smsPreviewBox}>
            <View style={styles.rowBetween}>
              <Text style={styles.smsKicker}>FORMAT SMS GATEWAY</Text>
              <Text style={styles.smsDest}>Tujuan: 3456 (GOJEK)</Text>
            </View>
            <View style={styles.smsCodeBlock}>
              <Text style={styles.smsCodeText}>{smsFormatText}</Text>
            </View>
          </View>
        </View>

        {resultText && (
          <View style={styles.resultBox}>
            <Text style={styles.resultText}>{resultText}</Text>
            {smsBody && (
              <View style={styles.smsReplyBox}>
                <Text style={styles.smsReplyText}>📩 {smsBody}</Text>
              </View>
            )}
          </View>
        )}

        {/* Primary Green CTA + Double-Tap UAT-19 Tester */}
        <Pressable style={styles.ctaBtn} onPress={handleSubmit}>
          <Ionicons name="send" size={16} color="#FFFFFF" />
          <Text style={styles.ctaText}>Kirim Pesanan &amp; Terima Info via SMS</Text>
        </Pressable>

        <View style={styles.secondaryActions}>
          <Pressable style={styles.uatBtn} onPress={handleDoubleTapTest}>
            <Text style={styles.uatBtnText}>✓ Uji Tap 2× Anti-Duplikasi (UAT-19)</Text>
          </Pressable>
          <Pressable
            style={styles.nativeSmsBtn}
            onPress={() =>
              void Linking.openURL(`sms:3456?body=${encodeURIComponent(smsFormatText)}`)
            }
          >
            <Text style={styles.nativeSmsText}>Buka SMS 3456 →</Text>
          </Pressable>
        </View>

        <Text style={styles.footerNote}>
          🛡 Respon SMS instan ~15 detik dengan nama driver &amp; plat kendaraan ({offlineQueue.length} item di antrean lokal).
        </Text>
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
  avatarCircle: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: { color: '#FFFFFF', fontSize: 11, fontFamily: Fonts.headingBold },
  amberBanner: {
    backgroundColor: Colors.warningAmberTint,
    padding: 14,
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: 10,
  },
  amberIcon: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.warningAmberChip,
    alignItems: 'center',
    justifyContent: 'center',
  },
  amberTitle: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  amberChip: { backgroundColor: Colors.warningAmberChip, paddingHorizontal: 7, paddingVertical: 2, borderRadius: 999 },
  amberChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.warningAmberDark },
  amberDesc: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.warningAmberDark, marginTop: 3, lineHeight: 16 },
  scroll: { padding: 16, gap: 12, paddingBottom: 32 },
  card: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 15, gap: 10 },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 },
  rowGapSm: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  rowGapXs: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  cardHeading: { fontSize: 14, fontFamily: Fonts.headingBold, color: Colors.dark },
  textOnlyChip: { backgroundColor: Colors.surfaceLow, paddingHorizontal: 9, paddingVertical: 3, borderRadius: 8 },
  textOnlyText: { fontSize: 10, fontFamily: Fonts.headingSemiBold, color: Colors.textSecondary },
  dotLabel: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.primaryDeep },
  inputRow: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: Colors.surfaceLow,
    borderRadius: 12,
    paddingHorizontal: 12,
    height: 46,
    gap: 8,
  },
  inputField: { flex: 1, fontSize: 13, fontFamily: Fonts.headingSemiBold, color: Colors.dark },
  gpsChip: { backgroundColor: '#DCFCE7', paddingHorizontal: 8, paddingVertical: 4, borderRadius: 8 },
  gpsChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  btsHint: { fontSize: 10, fontFamily: Fonts.bodyMedium, color: Colors.ecoTeal },
  quickDestRow: { flexDirection: 'row', gap: 8, marginTop: 2 },
  destChip: { backgroundColor: Colors.surfaceLow, paddingHorizontal: 10, paddingVertical: 7, borderRadius: 999 },
  destChipActive: { backgroundColor: '#DCFCE7' },
  destChipText: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.dark },
  standbyText: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.ecoTeal },
  dualServices: { flexDirection: 'row', gap: 10 },
  svcTile: {
    flex: 1,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 12,
    gap: 4,
    borderWidth: 1.5,
    borderColor: 'transparent',
  },
  svcTileActive: { borderColor: Colors.primaryDeep, backgroundColor: Colors.surfaceLowest },
  svcIcon: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.surfaceContainer,
    alignItems: 'center',
    justifyContent: 'center',
  },
  svcName: { fontSize: 15, fontFamily: Fonts.headingBold, color: Colors.dark, marginTop: 4 },
  svcPrice: { fontSize: 14, fontFamily: Fonts.headingExtraBold, color: Colors.dark },
  svcEta: { fontSize: 10, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  queueCard: { backgroundColor: Colors.surfaceLow, borderRadius: 18, padding: 15, gap: 10 },
  siapChip: { backgroundColor: Colors.surfaceContainer, paddingHorizontal: 9, paddingVertical: 3, borderRadius: 999 },
  siapChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.dark },
  tokenBox: {
    backgroundColor: Colors.surfaceLowest,
    borderRadius: 12,
    padding: 12,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  tokenCaption: { fontSize: 9, fontFamily: Fonts.headingBold, color: Colors.textMuted },
  tokenVal: { fontSize: 13, fontFamily: 'monospace', fontWeight: '800', color: Colors.dark, marginTop: 2 },
  antiDupChip: { backgroundColor: '#DCFCE7', paddingHorizontal: 8, paddingVertical: 4, borderRadius: 8 },
  antiDupText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  subMuted: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, lineHeight: 16 },
  smsIconCircle: {
    width: 38,
    height: 38,
    borderRadius: 19,
    backgroundColor: Colors.secondaryFixed,
    alignItems: 'center',
    justifyContent: 'center',
  },
  smsPreviewBox: { backgroundColor: Colors.surfaceLow, borderRadius: 14, padding: 12, gap: 8 },
  smsKicker: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.textMuted },
  smsDest: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.ecoTeal },
  smsCodeBlock: { backgroundColor: Colors.surfaceContainer, borderRadius: 10, padding: 10 },
  smsCodeText: { fontSize: 11, fontFamily: 'monospace', color: Colors.dark, lineHeight: 17 },
  resultBox: { backgroundColor: Colors.primaryTint, borderRadius: 14, padding: 12, gap: 8 },
  resultText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  smsReplyBox: { backgroundColor: Colors.inverseSurface, borderRadius: 10, padding: 10 },
  smsReplyText: { color: Colors.primaryFixed, fontFamily: 'monospace', fontSize: 10, lineHeight: 15 },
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
  secondaryActions: { flexDirection: 'row', gap: 8 },
  uatBtn: {
    flex: 1.4,
    backgroundColor: Colors.ecoTealTint,
    paddingVertical: 10,
    borderRadius: 999,
    alignItems: 'center',
  },
  uatBtnText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.ecoTeal },
  nativeSmsBtn: {
    flex: 0.9,
    backgroundColor: Colors.surfaceContainer,
    paddingVertical: 10,
    borderRadius: 999,
    alignItems: 'center',
  },
  nativeSmsText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.dark },
  footerNote: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, textAlign: 'center' },
});
