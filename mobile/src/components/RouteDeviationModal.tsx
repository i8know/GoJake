import React, { useEffect, useRef, useState } from 'react';
import { Modal, Pressable, StyleSheet, Text, View } from 'react-native';
import { Colors } from '../theme/tokens';
import type { SafetyTriggerType } from '../core/models/entities';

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
  deviationKm = 1.2,
  stopMinutes = 6,
  onSafe,
  onConfirmSOS,
}: RouteDeviationModalProps) {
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
    <Modal visible={visible} transparent animationType="fade" onRequestClose={onSafe}>
      <View style={styles.backdrop}>
        <View style={styles.card}>
          <View style={styles.timerCircle}>
            <Text style={styles.timerDigits}>{String(secondsLeft).padStart(2, '0')}</Text>
            <Text style={styles.timerLabel}>DETIK</Text>
          </View>

          <View style={styles.badge}>
            <Text style={styles.badgeText}>
              SCR-04 • {triggerType === 'STOP' ? 'BERHENTI > 5 MNT' : triggerType === 'SOS' ? 'DARURAT SOS' : 'DEVIASI > 1 KM'}
            </Text>
          </View>

          <Text style={styles.title}>
            {triggerType === 'STOP'
              ? 'Kendaraan Berhenti Tak Wajar!'
              : triggerType === 'SOS'
                ? 'Aktifkan Bantuan Darurat GoSafe?'
                : 'Kendaraan Menyimpang dari Rute!'}
          </Text>

          <Text style={styles.desc}>
            {triggerType === 'STOP'
              ? `Terdeteksi berhenti di luar titik macet selama ${stopMinutes} menit.`
              : triggerType === 'SOS'
                ? 'Satgas GoSafe 24/7 & kontak darurat akan menerima Live Guardian + audio AES-256.'
                : `Terdeteksi penyimpangan +${deviationKm.toFixed(1)} km dari koridor resmi.`}{' '}
            Eskalasi otomatis dalam {secondsLeft} detik jika tanpa konfirmasi.
          </Text>

          <Pressable style={styles.sosBtn} onPress={onConfirmSOS}>
            <Text style={styles.sosBtnText}>🚨 Aktifkan SOS &amp; Hubungi Satgas</Text>
          </Pressable>

          <Pressable style={styles.safeBtn} onPress={onSafe}>
            <Text style={styles.safeBtnText}>Saya Aman, Lanjutkan Perjalanan</Text>
          </Pressable>

          <Text style={styles.footnote}>
            Audio kabin dienkripsi AES-256-GCM &amp; otomatis dihapus 30 hari (UU PDP).
          </Text>
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  backdrop: {
    flex: 1,
    backgroundColor: 'rgba(15, 23, 42, 0.78)',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 20,
  },
  card: {
    width: '100%',
    maxWidth: 360,
    backgroundColor: '#FFFFFF',
    borderRadius: 24,
    padding: 22,
    borderTopWidth: 5,
    borderTopColor: Colors.alertRed,
    alignItems: 'center',
  },
  timerCircle: {
    width: 78,
    height: 78,
    borderRadius: 39,
    backgroundColor: Colors.alertRedTint,
    borderWidth: 2.5,
    borderColor: Colors.alertRed,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 12,
  },
  timerDigits: {
    fontSize: 26,
    fontWeight: '900',
    color: Colors.alertRed,
  },
  timerLabel: {
    fontSize: 9,
    fontWeight: '800',
    color: Colors.textSecondary,
    letterSpacing: 1,
  },
  badge: {
    backgroundColor: '#FEE2E2',
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
    marginBottom: 8,
  },
  badgeText: {
    fontSize: 10,
    fontWeight: '900',
    color: Colors.alertRed,
  },
  title: {
    fontSize: 17,
    fontWeight: '900',
    color: Colors.dark,
    textAlign: 'center',
  },
  desc: {
    fontSize: 12,
    color: Colors.textSecondary,
    textAlign: 'center',
    lineHeight: 18,
    marginTop: 6,
    marginBottom: 16,
  },
  sosBtn: {
    width: '100%',
    height: 48,
    borderRadius: 999,
    backgroundColor: Colors.alertRed,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 10,
  },
  sosBtnText: {
    color: '#FFFFFF',
    fontWeight: '800',
    fontSize: 13,
  },
  safeBtn: {
    width: '100%',
    height: 44,
    borderRadius: 999,
    backgroundColor: '#F3F4F6',
    alignItems: 'center',
    justifyContent: 'center',
  },
  safeBtnText: {
    color: Colors.textPrimary,
    fontWeight: '700',
    fontSize: 12,
  },
  footnote: {
    fontSize: 10,
    color: Colors.textMuted,
    textAlign: 'center',
    marginTop: 12,
  },
});
