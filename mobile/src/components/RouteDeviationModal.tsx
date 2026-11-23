import React, { useEffect, useRef, useState } from 'react';
import { Modal, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts } from '../theme/tokens';
import type { SafetyTriggerType } from '../core/models/entities';
import { useGojekStore } from '../store/useGojekStore';

interface RouteDeviationModalProps {
  visible: boolean;
  triggerType: SafetyTriggerType;
  deviationKm?: number;
  stopMinutes?: number;
  onSafe: () => void;
  onConfirmSOS: () => void;
}

export function RouteDeviationModal({
  visible,
  triggerType,
  deviationKm = 1.34,
  stopMinutes = 6,
  onSafe,
  onConfirmSOS,
}: RouteDeviationModalProps) {
  const emergencyContacts = useGojekStore((s) => s.emergencyContacts);
  const [secondsLeft, setSecondsLeft] = useState(10);
  const autoTriggered = useRef(false);

  useEffect(() => {
    if (!visible) {
      autoTriggered.current = false;
      return;
    }
    setSecondsLeft(10);
    const interval = setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev <= 1) {
          clearInterval(interval);
          if (!autoTriggered.current) {
            autoTriggered.current = true;
            onConfirmSOS();
          }
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(interval);
  }, [visible, onConfirmSOS]);

  return (
    <Modal visible={visible} transparent animationType="slide" onRequestClose={onSafe}>
      <View style={styles.backdrop}>
        {/* Top Anomaly Status Strip */}
        <View style={styles.topPillsRow}>
          <View style={styles.anomalyPill}>
            <View style={styles.whiteDot} />
            <Text style={styles.anomalyPillText}>ANOMALI PERJALANAN (FR-13)</Text>
          </View>
          <Text style={styles.gpsLabel}>GPS Akurat • 4G</Text>
        </View>

        <View style={styles.devFloatingChip}>
          <Ionicons name="git-branch" size={14} color={Colors.alertRed} />
          <Text style={styles.devFloatingText}>
            {triggerType === 'STOP'
              ? `Berhenti Anomali: ${stopMinutes} mnt`
              : `Deviasi Jalur: +${deviationKm.toFixed(2)} km`}
          </Text>
        </View>

        {/* Stitch SCR-04 Bottom Sheet Modal */}
        <View style={styles.sheet}>
          <ScrollView contentContainerStyle={styles.sheetScroll} showsVerticalScrollIndicator={false}>
            <View style={styles.dragHandle} />

            {/* Pulsing Crimson Countdown Circle */}
            <View style={styles.radarOuter}>
              <View style={styles.radarInner}>
                <Text style={styles.countdownDigits}>{String(secondsLeft).padStart(2, '0')}</Text>
                <Text style={styles.countdownSub}>DTK</Text>
              </View>
            </View>

            <Text style={styles.title}>Apakah Anda Baik-Baik Saja?</Text>
            <Text style={styles.subtitle}>
              {triggerType === 'STOP'
                ? `Kendaraan berhenti > 5 menit (${stopMinutes} mnt) di luar titik singgah.`
                : `Deviasi Rute > 1.2 km Terdeteksi di luar jalur yang seharusnya.`}
            </Text>

            {/* Protokol Darurat Otomatis Box */}
            <View style={styles.protocolBox}>
              <Text style={styles.protocolTitle}>Protokol Darurat Otomatis</Text>
              <Text style={styles.protocolDesc}>
                Jika tidak ada tanggapan dalam {secondsLeft} detik, sinyal darurat otomatis dikirim ke Satgas Gojek &amp; Kontak Darurat Anda.
              </Text>
            </View>

            {/* Audio AES-256 & Live Telemetry Strips */}
            <View style={styles.infoRow}>
              <View style={styles.redRecDot} />
              <View style={{ flex: 1 }}>
                <Text style={styles.infoRowTitle}>Rekaman Audio Kabin AES-256 Aktif</Text>
                <Text style={styles.infoRowSub}>Retensi Terenkripsi 30 Hari • Privasi Terlindungi</Text>
              </View>
              <Ionicons name="lock-closed" size={18} color={Colors.ecoTeal} />
            </View>

            <View style={styles.infoRow}>
              <Ionicons name="location-outline" size={18} color={Colors.commuteBlue} />
              <View style={{ flex: 1 }}>
                <Text style={styles.infoRowSub}>Telemetri GPS Terkini</Text>
                <Text style={styles.infoRowTitle} numberOfLines={1}>
                  Jl. K.H. Mas Mansyur, Tanah Abang
                </Text>
              </View>
              <View style={styles.liveTrackChip}>
                <Text style={styles.liveTrackText}>Live Tracking</Text>
              </View>
            </View>

            {/* Connected Emergency Contacts */}
            <View style={styles.contactsHeader}>
              <Text style={styles.contactsTitle}>Kontak Darurat Terhubung</Text>
              <Text style={styles.contactsCount}>{emergencyContacts.length} Kontak Siap</Text>
            </View>

            {emergencyContacts.map((c) => (
              <View key={c.contactId} style={styles.contactRow}>
                <View style={styles.contactAvatar}>
                  <Ionicons name="person-outline" size={16} color={Colors.dark} />
                </View>
                <View style={{ flex: 1 }}>
                  <Text style={styles.contactName}>
                    {c.relation} <Text style={styles.contactPhone}>({c.phone})</Text>
                  </Text>
                  <Text style={styles.contactReady}>📡 Siap dikirimi live link GPS otomatis</Text>
                </View>
                <Ionicons name="checkmark-circle-outline" size={20} color={Colors.primaryDeep} />
              </View>
            ))}

            {/* Dual Action Pills */}
            <Pressable style={styles.sosBtn} onPress={onConfirmSOS}>
              <Text style={styles.sosBtnTitle}>Aktifkan SOS &amp; Hubungi Satgas Sekarang</Text>
              <Text style={styles.sosBtnSub}>Target respons satgas tanggap &lt; 30 detik</Text>
            </Pressable>

            <Pressable style={styles.safeBtn} onPress={onSafe}>
              <Ionicons name="checkmark" size={18} color={Colors.primaryDeep} />
              <Text style={styles.safeBtnText}>Saya Aman (Driver Menghindari Macet)</Text>
            </Pressable>

            <Text style={styles.footnote}>
              Keamanan perjalanan Anda dilindungi oleh Satgas 24/7 GoSafe Indonesia.
            </Text>
          </ScrollView>
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  backdrop: {
    flex: 1,
    backgroundColor: 'rgba(41, 48, 64, 0.85)',
    justifyContent: 'flex-end',
  },
  topPillsRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
    marginBottom: 14,
  },
  anomalyPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: Colors.alertRed,
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 999,
  },
  whiteDot: { width: 7, height: 7, borderRadius: 4, backgroundColor: '#FFFFFF' },
  anomalyPillText: { color: '#FFFFFF', fontSize: 10, fontFamily: Fonts.headingExtraBold },
  gpsLabel: { color: '#E2E8F0', fontSize: 11, fontFamily: Fonts.headingSemiBold },
  devFloatingChip: {
    alignSelf: 'center',
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: '#FFFFFF',
    paddingHorizontal: 14,
    paddingVertical: 7,
    borderRadius: 999,
    marginBottom: -12,
    zIndex: 4,
  },
  devFloatingText: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
  sheet: {
    maxHeight: '84%',
    backgroundColor: '#FFFFFF',
    borderTopLeftRadius: 28,
    borderTopRightRadius: 28,
    paddingTop: 18,
  },
  sheetScroll: { paddingHorizontal: 18, paddingBottom: 24, gap: 10, alignItems: 'center' },
  dragHandle: { width: 38, height: 4, borderRadius: 2, backgroundColor: '#D1D5DB', marginBottom: 6 },
  radarOuter: {
    width: 82,
    height: 82,
    borderRadius: 41,
    backgroundColor: Colors.errorContainer,
    alignItems: 'center',
    justifyContent: 'center',
  },
  radarInner: {
    width: 62,
    height: 62,
    borderRadius: 31,
    backgroundColor: Colors.alertRed,
    alignItems: 'center',
    justifyContent: 'center',
  },
  countdownDigits: { color: '#FFFFFF', fontSize: 22, fontFamily: Fonts.headingExtraBold },
  countdownSub: { color: '#FECACA', fontSize: 9, fontFamily: Fonts.headingBold },
  title: { fontSize: 20, fontFamily: Fonts.headingBold, color: Colors.dark, textAlign: 'center', marginTop: 4 },
  subtitle: { fontSize: 12, fontFamily: Fonts.bodyMedium, color: Colors.alertRed, textAlign: 'center', lineHeight: 18 },
  protocolBox: {
    width: '100%',
    backgroundColor: Colors.alertRedTint,
    borderRadius: 16,
    padding: 14,
    gap: 4,
  },
  protocolTitle: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  protocolDesc: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, lineHeight: 17 },
  infoRow: {
    width: '100%',
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 12,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  redRecDot: { width: 10, height: 10, borderRadius: 5, backgroundColor: Colors.alertRed },
  infoRowTitle: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
  infoRowSub: { fontSize: 10, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  liveTrackChip: { backgroundColor: Colors.secondaryFixed, paddingHorizontal: 8, paddingVertical: 4, borderRadius: 8 },
  liveTrackText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  contactsHeader: {
    width: '100%',
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginTop: 4,
  },
  contactsTitle: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
  contactsCount: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  contactRow: {
    width: '100%',
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 11,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  contactAvatar: {
    width: 34,
    height: 34,
    borderRadius: 17,
    backgroundColor: Colors.surfaceContainer,
    alignItems: 'center',
    justifyContent: 'center',
  },
  contactName: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.dark },
  contactPhone: { fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  contactReady: { fontSize: 10, fontFamily: Fonts.bodyMedium, color: Colors.ecoTeal, marginTop: 1 },
  sosBtn: {
    width: '100%',
    backgroundColor: Colors.alertRed,
    borderRadius: 999,
    paddingVertical: 13,
    alignItems: 'center',
    marginTop: 6,
  },
  sosBtnTitle: { color: '#FFFFFF', fontSize: 13, fontFamily: Fonts.headingBold },
  sosBtnSub: { color: '#FECACA', fontSize: 10, fontFamily: Fonts.bodyRegular, marginTop: 1 },
  safeBtn: {
    width: '100%',
    backgroundColor: Colors.surfaceContainer,
    borderRadius: 999,
    paddingVertical: 13,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 6,
  },
  safeBtnText: { color: Colors.dark, fontSize: 13, fontFamily: Fonts.headingBold },
  footnote: { fontSize: 10, fontFamily: Fonts.bodyRegular, color: Colors.textMuted, textAlign: 'center', marginTop: 4 },
});
