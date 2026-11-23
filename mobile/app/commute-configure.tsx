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
import { Colors } from '../src/theme/tokens';
import { DEFAULT_WAYPOINT_WAIT_SEC } from '../src/core/domain/rules';
import { useGojekStore } from '../src/store/useGojekStore';

export default function CommuteConfigureScreen() {
  const subscription = useGojekStore((s) => s.subscription);
  const drivers = useGojekStore((s) => s.drivers);
  const updateSubscriptionConfig = useGojekStore((s) => s.updateSubscriptionConfig);

  const [stops, setStops] = useState(
    subscription.waypoints.map((w) => w.addressLabel)
  );
  const [selectedDriverId, setSelectedDriverId] = useState<string | null>(
    subscription.preferredDriverId
  );
  const [savedNotice, setSavedNotice] = useState(false);

  const moveStop = (index: number, delta: -1 | 1) => {
    const target = index + delta;
    if (target < 0 || target >= stops.length) return;
    const copy = [...stops];
    const tmp = copy[index];
    copy[index] = copy[target];
    copy[target] = tmp;
    setStops(copy);
  };

  const handleSave = () => {
    updateSubscriptionConfig({
      preferredDriverId: selectedDriverId,
      waypoints: stops.map((addr, idx) => ({
        stopId: `wp-${idx + 1}`,
        subId: subscription.subId,
        sequenceOrder: (idx + 1) as 1 | 2 | 3,
        lat: -6.288 + idx * 0.025,
        lng: 106.797 + idx * 0.005,
        addressLabel: addr.trim() || `Titik ${idx + 1}`,
        waitLimitSec: DEFAULT_WAYPOINT_WAIT_SEC,
      })),
    });
    setSavedNotice(true);
    setTimeout(() => router.back(), 600);
  };

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <View style={{ alignItems: 'center' }}>
          <Text style={styles.subLabel}>SCR-09 • MULTI-STOP (1–3 TITIK)</Text>
          <Text style={styles.title}>Atur Rute &amp; Driver Favorit</Text>
        </View>
        <View style={{ width: 36 }} />
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        {/* Waypoints Editor with Up/Down Reorder */}
        <View style={styles.card}>
          <View style={styles.rowBetween}>
            <Text style={styles.sectionTitle}>Urutan Titik Singgah ({stops.length}/3)</Text>
            <Text style={styles.waitInfo}>Batas tunggu 5 mnt/titik</Text>
          </View>

          {stops.map((addr, idx) => (
            <View key={idx} style={styles.stopRow}>
              <View style={styles.seqBadge}>
                <Text style={styles.seqText}>{idx + 1}</Text>
              </View>
              <TextInput
                value={addr}
                onChangeText={(txt) =>
                  setStops((prev) => prev.map((s, i) => (i === idx ? txt : s)))
                }
                style={styles.input}
              />
              <View style={styles.reorderCol}>
                <Pressable onPress={() => moveStop(idx, -1)} style={styles.smallIconBtn}>
                  <Ionicons name="chevron-up" size={14} color={Colors.dark} />
                </Pressable>
                <Pressable onPress={() => moveStop(idx, 1)} style={styles.smallIconBtn}>
                  <Ionicons name="chevron-down" size={14} color={Colors.dark} />
                </Pressable>
              </View>
              {stops.length > 1 && (
                <Pressable
                  onPress={() => setStops((prev) => prev.filter((_, i) => i !== idx))}
                  style={styles.delBtn}
                >
                  <Ionicons name="trash-outline" size={14} color={Colors.alertRed} />
                </Pressable>
              )}
            </View>
          ))}

          {stops.length < 3 && (
            <Pressable
              style={styles.addBtn}
              onPress={() => setStops((prev) => [...prev, 'Stasiun MRT Senayan'])}
            >
              <Text style={styles.addBtnText}>+ Tambah Titik Singgah (Maks 3)</Text>
            </Pressable>
          )}
        </View>

        {/* Favorite Driver Selector */}
        <View style={styles.card}>
          <Text style={styles.sectionTitle}>⭐ Prioritaskan Driver Favorit (Rating 5.0)</Text>
          <Text style={styles.desc}>
            Penawaran eksklusif 10 detik pertama bila driver berada dalam radius 3 km.
          </Text>

          {drivers.map((drv) => {
            const selected = selectedDriverId === drv.driverId;
            return (
              <Pressable
                key={drv.driverId}
                onPress={() => setSelectedDriverId(selected ? null : drv.driverId)}
                style={[styles.driverCard, selected && styles.driverCardActive]}
              >
                <View style={styles.avatar}>
                  <Text style={styles.avatarText}>{drv.initials}</Text>
                </View>
                <View style={{ flex: 1 }}>
                  <Text style={styles.driverName}>
                    {drv.name} {drv.vehicleType === 'EV' ? '⚡' : ''}
                  </Text>
                  <Text style={styles.driverSub}>
                    ★ {drv.rating.toFixed(2)} • {drv.vehicleModel} • {drv.distanceKm} km
                  </Text>
                </View>
                <Ionicons
                  name={selected ? 'checkmark-circle' : 'ellipse-outline'}
                  size={22}
                  color={selected ? Colors.commuteBlue : '#CBD5E1'}
                />
              </Pressable>
            );
          })}
        </View>

        {savedNotice && (
          <View style={styles.savedBox}>
            <Text style={styles.savedText}>✓ Konfigurasi Multi-Stop &amp; Driver Favorit tersimpan!</Text>
          </View>
        )}

        <Pressable style={styles.saveBtn} onPress={handleSave}>
          <Text style={styles.saveBtnText}>💾 Simpan Konfigurasi Jadwal Komuter</Text>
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
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
    gap: 10,
  },
  rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  sectionTitle: { fontSize: 12, fontWeight: '900', color: Colors.dark },
  waitInfo: { fontSize: 10, fontWeight: '700', color: Colors.commuteBlue },
  desc: { fontSize: 11, color: Colors.textSecondary },
  stopRow: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  seqBadge: {
    width: 24,
    height: 24,
    borderRadius: 12,
    backgroundColor: Colors.commuteBlue,
    alignItems: 'center',
    justifyContent: 'center',
  },
  seqText: { color: '#FFFFFF', fontSize: 11, fontWeight: '900' },
  input: {
    flex: 1,
    backgroundColor: Colors.surfaceMuted,
    borderRadius: 10,
    paddingHorizontal: 10,
    paddingVertical: 8,
    fontSize: 12,
    fontWeight: '700',
    color: Colors.dark,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  reorderCol: { gap: 2 },
  smallIconBtn: {
    width: 24,
    height: 20,
    borderRadius: 6,
    backgroundColor: Colors.surfaceMuted,
    alignItems: 'center',
    justifyContent: 'center',
  },
  delBtn: {
    width: 28,
    height: 34,
    borderRadius: 8,
    backgroundColor: Colors.alertRedTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  addBtn: {
    paddingVertical: 10,
    borderRadius: 12,
    borderWidth: 1,
    borderStyle: 'dashed',
    borderColor: Colors.commuteBlue,
    backgroundColor: Colors.commuteBlueTint,
    alignItems: 'center',
  },
  addBtnText: { color: Colors.commuteBlue, fontSize: 12, fontWeight: '800' },
  driverCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    padding: 10,
    borderRadius: 12,
    backgroundColor: Colors.surfaceMuted,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  driverCardActive: { backgroundColor: Colors.commuteBlueTint, borderColor: Colors.commuteBlue },
  avatar: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.dark,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: { color: '#FFFFFF', fontSize: 11, fontWeight: '900' },
  driverName: { fontSize: 12, fontWeight: '900', color: Colors.dark },
  driverSub: { fontSize: 10, color: Colors.textSecondary, marginTop: 1 },
  savedBox: {
    backgroundColor: Colors.primaryTint,
    padding: 10,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: '#BBF7D0',
    alignItems: 'center',
  },
  savedText: { color: Colors.primaryDark, fontWeight: '800', fontSize: 12 },
  saveBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.commuteBlue,
    alignItems: 'center',
    justifyContent: 'center',
  },
  saveBtnText: { color: '#FFFFFF', fontWeight: '900', fontSize: 13 },
});
