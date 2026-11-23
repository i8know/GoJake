import React, { useState } from 'react';
import {
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Switch,
  Text,
  TextInput,
  View,
} from 'react-native';
import { router } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts, Shadows } from '../src/theme/tokens';
import { DEFAULT_WAYPOINT_WAIT_SEC } from '../src/core/domain/rules';
import { useGojekStore } from '../src/store/useGojekStore';

const WEEKDAYS = ['Sen', 'Sel', 'Rab', 'Kam', 'Jum', 'Sab', 'Min'];

export default function CommuteConfigureScreen() {
  const subscription = useGojekStore((s) => s.subscription);
  const drivers = useGojekStore((s) => s.drivers);
  const updateSubscriptionConfig = useGojekStore((s) => s.updateSubscriptionConfig);

  const [stops, setStops] = useState(
    subscription.waypoints.map((w) => w.addressLabel)
  );
  const [activeDays, setActiveDays] = useState<string[]>(['Sen', 'Sel', 'Rab', 'Kam', 'Jum']);
  const [h15Notify, setH15Notify] = useState(true);
  const [favoritePriority, setFavoritePriority] = useState(Boolean(subscription.preferredDriverId));
  const [selectedDriverId, setSelectedDriverId] = useState<string | null>(
    subscription.preferredDriverId || drivers[0]?.driverId || null
  );
  const [savedNotice, setSavedNotice] = useState(false);

  const toggleDay = (d: string) => {
    setActiveDays((prev) =>
      prev.includes(d) ? (prev.length > 1 ? prev.filter((x) => x !== d) : prev) : [...prev, d]
    );
  };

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
      preferredDriverId: favoritePriority ? selectedDriverId : null,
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
    setTimeout(() => router.back(), 650);
  };

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <Text style={styles.headerTitle}>Atur Rute Multi-Stop</Text>
        <View style={styles.avatarCircle}>
          <Text style={styles.avatarText}>SS</Text>
        </View>
      </View>

      {/* Warm Amber Fixed-Fare Guarantee Top Strip */}
      <View style={styles.amberStrip}>
        <Ionicons name="shield-checkmark-outline" size={15} color={Colors.warningAmberDark} />
        <Text style={styles.amberText}>
          Garansi Tarif Terkunci aktif untuk rute komuter terjadwal &gt;
        </Text>
      </View>

      <ScrollView contentContainerStyle={styles.scroll} showsVerticalScrollIndicator={false}>
        <View style={styles.mintPill}>
          <Text style={styles.mintPillText}>⇄ MULTI-STOP COMMUTE</Text>
        </View>

        <Text style={styles.headline}>Atur Rute Multi-Stop &amp; Driver</Text>
        <Text style={styles.lead}>
          Susun hingga 3 titik singgah berurutan untuk perjalanan komuter rutin Anda.
        </Text>

        {/* Urutan Titik Perjalanan (1-3 Waypoints) */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View>
              <Text style={styles.cardHeading}>Urutan Titik Perjalanan</Text>
              <Text style={styles.subMuted}>Gunakan panah untuk menukar urutan singgah</Text>
            </View>
            <View style={styles.countChip}>
              <Text style={styles.countChipText}>{stops.length} / 3 Titik</Text>
            </View>
          </View>

          {stops.map((addr, idx) => {
            const isFirst = idx === 0;
            const isLast = idx === stops.length - 1;
            const badgeBg = isFirst
              ? Colors.primary
              : isLast
                ? Colors.alertRed
                : Colors.commuteBlueBright;
            const tagText = isFirst
              ? 'Titik Awal • 07:00 WIB'
              : isLast
                ? 'Tujuan Akhir • Est. 07:42 WIB'
                : `Singgah ${idx} • +8 mnt transit`;

            return (
              <View key={idx} style={styles.stopCard}>
                <View style={[styles.stopCircle, { backgroundColor: badgeBg }]}>
                  <Ionicons
                    name={isFirst ? 'radio-button-on' : isLast ? 'location' : 'people'}
                    size={14}
                    color="#FFFFFF"
                  />
                </View>

                <View style={{ flex: 1, gap: 4 }}>
                  <Text style={styles.stopTag}>{tagText}</Text>
                  <TextInput
                    value={addr}
                    onChangeText={(txt) =>
                      setStops((prev) => prev.map((s, i) => (i === idx ? txt : s)))
                    }
                    style={styles.stopInput}
                  />
                  {!isFirst && !isLast && (
                    <View style={styles.waitHintBox}>
                      <Text style={styles.waitHintText}>
                        💬 &quot;Tunggu maksimal 5 menit di titik singgah (300 dtk)&quot;
                      </Text>
                    </View>
                  )}
                </View>

                <View style={styles.reorderCol}>
                  <Pressable onPress={() => moveStop(idx, -1)} style={styles.reorderBtn}>
                    <Ionicons name="chevron-up" size={14} color={Colors.dark} />
                  </Pressable>
                  <Pressable onPress={() => moveStop(idx, 1)} style={styles.reorderBtn}>
                    <Ionicons name="chevron-down" size={14} color={Colors.dark} />
                  </Pressable>
                  {stops.length > 1 && (
                    <Pressable
                      onPress={() => setStops((prev) => prev.filter((_, i) => i !== idx))}
                      style={[styles.reorderBtn, { backgroundColor: Colors.errorContainer }]}
                    >
                      <Ionicons name="trash-outline" size={12} color={Colors.alertRed} />
                    </Pressable>
                  )}
                </View>
              </View>
            );
          })}

          <Pressable
            disabled={stops.length >= 3}
            style={[styles.addStopBtn, stops.length >= 3 && { opacity: 0.55 }]}
            onPress={() => setStops((prev) => [...prev, 'SD Menteng 01 (Antar Anak)'])}
          >
            <Text style={styles.addStopText}>
              {stops.length >= 3
                ? '⊕ + Tambah Titik Singgah (Batas 3 Tercapai)'
                : '⊕ + Tambah Titik Singgah (Maks. 3)'}
            </Text>
          </Pressable>
        </View>

        {/* Jadwal Pengambilan Rutin (7-Day Selector) */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <Text style={styles.cardHeading}>📅 Jadwal Pengambilan Rutin</Text>
            <Text style={styles.greenMeta}>{activeDays.length} Hari Aktif</Text>
          </View>

          <View style={styles.daysRow}>
            {WEEKDAYS.map((day) => {
              const on = activeDays.includes(day);
              return (
                <Pressable
                  key={day}
                  onPress={() => toggleDay(day)}
                  style={[styles.dayPill, on && styles.dayPillOn]}
                >
                  <Text style={[styles.dayText, on && styles.dayTextOn]}>{day}</Text>
                  {on && <View style={styles.dayDot} />}
                </Pressable>
              );
            })}
          </View>

          <View style={styles.timeRowBox}>
            <View>
              <Text style={styles.subMuted}>Waktu Jemput Rutin</Text>
              <Text style={styles.timeValue}>07:00 WIB</Text>
            </View>
            <View style={styles.changeTimePill}>
              <Text style={styles.changeTimeText}>Ubah Waktu</Text>
            </View>
          </View>

          <View style={styles.rowBetween}>
            <View style={{ flex: 1, paddingRight: 10 }}>
              <Text style={styles.stopInput}>Notifikasi Otomatis H-15 Menit</Text>
              <Text style={styles.subMuted}>
                Dapatkan kabar saat driver mulai berjalan menuju titik jemput
              </Text>
            </View>
            <Switch
              value={h15Notify}
              onValueChange={setH15Notify}
              trackColor={{ false: '#CBD5E1', true: Colors.primary }}
              thumbColor="#FFFFFF"
            />
          </View>
        </View>

        {/* Prioritas Mitra Driver Favorit */}
        <View style={[styles.card, Shadows.card]}>
          <View style={styles.rowBetween}>
            <View style={{ flex: 1 }}>
              <Text style={styles.cardHeading}>⭐ Prioritas Mitra Driver Favorit</Text>
              <Text style={styles.subMuted}>
                Penawaran eksklusif 10 detik pertama ke mitra bintang 5 (≤ 3 km)
              </Text>
            </View>
            <Switch
              value={favoritePriority}
              onValueChange={setFavoritePriority}
              trackColor={{ false: '#CBD5E1', true: Colors.primary }}
              thumbColor="#FFFFFF"
            />
          </View>

          {favoritePriority &&
            drivers.slice(0, 3).map((drv) => {
              const selected = selectedDriverId === drv.driverId;
              return (
                <Pressable
                  key={drv.driverId}
                  onPress={() => setSelectedDriverId(drv.driverId)}
                  style={[styles.driverCard, selected && styles.driverCardSelected]}
                >
                  <View style={styles.driverAvatar}>
                    <Text style={styles.driverAvatarText}>{drv.initials}</Text>
                  </View>
                  <View style={{ flex: 1 }}>
                    <View style={styles.rowBetween}>
                      <Text style={styles.driverName}>Pak {drv.name}</Text>
                      <Text style={styles.starTag}>★ {drv.rating.toFixed(1)}</Text>
                    </View>
                    <Text style={styles.subMuted}>
                      {drv.vehicleModel} • {drv.vehiclePlate}
                    </Text>
                    <View style={styles.driverTagsRow}>
                      <View style={styles.goSafeTiny}>
                        <Text style={styles.goSafeTinyText}>GoSafe Verified</Text>
                      </View>
                      {drv.vehicleType === 'EV' && (
                        <View style={styles.evTiny}>
                          <Text style={styles.evTinyText}>EV Driver</Text>
                        </View>
                      )}
                    </View>
                  </View>
                </Pressable>
              );
            })}
        </View>

        {/* Jaminan Bebas Lonjakan Card */}
        <View style={styles.guaranteeBox}>
          <View style={styles.lockCircle}>
            <Ionicons name="lock-closed" size={20} color="#FFFFFF" />
          </View>
          <View style={{ flex: 1 }}>
            <View style={styles.rowBetween}>
              <Text style={styles.guaranteeKicker}>JAMINAN BEBAS LONJAKAN</Text>
              <View style={styles.hematDarkPill}>
                <Text style={styles.hematDarkText}>Hemat 28%</Text>
              </View>
            </View>
            <Text style={styles.guaranteePrice}>
              Rp {subscription.fixedFareCap.toLocaleString('id-ID')}{' '}
              <Text style={styles.subMuted}>/hari</Text>
            </Text>
            <Text style={styles.subMuted}>
              Termasuk {stops.length} titik singgah &amp; bebas lonjakan macet pagi (Anti-Surge).
            </Text>
          </View>
        </View>

        {savedNotice && (
          <View style={styles.savedBox}>
            <Text style={styles.savedText}>✓ Pengaturan Rute &amp; Jadwal berhasil disimpan!</Text>
          </View>
        )}

        <Pressable style={styles.saveBtn} onPress={handleSave}>
          <Ionicons name="checkmark-circle-outline" size={18} color="#FFFFFF" />
          <Text style={styles.saveBtnText}>Simpan Pengaturan Rute &amp; Jadwal</Text>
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
  amberStrip: {
    backgroundColor: Colors.warningAmberTint,
    paddingHorizontal: 16,
    paddingVertical: 9,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  amberText: { fontSize: 11, fontFamily: Fonts.headingSemiBold, color: Colors.warningAmberDark },
  scroll: { padding: 16, gap: 12, paddingBottom: 32 },
  mintPill: {
    alignSelf: 'flex-start',
    backgroundColor: Colors.secondaryFixed,
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
  },
  mintPillText: { fontSize: 10, fontFamily: Fonts.headingExtraBold, color: Colors.onSecondaryFixed },
  headline: { fontSize: 21, fontFamily: Fonts.headingBold, color: Colors.dark },
  lead: { fontSize: 12, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary, lineHeight: 18 },
  card: { backgroundColor: Colors.surfaceLowest, borderRadius: 18, padding: 15, gap: 12 },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 },
  cardHeading: { fontSize: 14, fontFamily: Fonts.headingBold, color: Colors.dark },
  subMuted: { fontSize: 11, fontFamily: Fonts.bodyRegular, color: Colors.textSecondary },
  countChip: { backgroundColor: Colors.surfaceLow, paddingHorizontal: 10, paddingVertical: 4, borderRadius: 999 },
  countChipText: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.dark },
  stopCard: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: 10,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 11,
  },
  stopCircle: {
    width: 28,
    height: 28,
    borderRadius: 14,
    alignItems: 'center',
    justifyContent: 'center',
    marginTop: 2,
  },
  stopTag: { fontSize: 10, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  stopInput: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark, paddingVertical: 2 },
  waitHintBox: { backgroundColor: Colors.surfaceContainer, borderRadius: 8, padding: 7 },
  waitHintText: { fontSize: 10, fontFamily: Fonts.bodyMedium, color: Colors.textSecondary },
  reorderCol: { gap: 4 },
  reorderBtn: {
    width: 26,
    height: 24,
    borderRadius: 8,
    backgroundColor: Colors.surfaceLowest,
    alignItems: 'center',
    justifyContent: 'center',
  },
  addStopBtn: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 999,
    paddingVertical: 11,
    alignItems: 'center',
  },
  addStopText: { fontSize: 12, fontFamily: Fonts.headingSemiBold, color: Colors.textSecondary },
  greenMeta: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  daysRow: { flexDirection: 'row', justifyContent: 'space-between', gap: 4 },
  dayPill: {
    flex: 1,
    height: 44,
    borderRadius: 12,
    backgroundColor: Colors.surfaceLow,
    alignItems: 'center',
    justifyContent: 'center',
    gap: 3,
  },
  dayPillOn: { backgroundColor: Colors.primary },
  dayText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.dark },
  dayTextOn: { color: '#FFFFFF' },
  dayDot: { width: 4, height: 4, borderRadius: 2, backgroundColor: '#FFFFFF' },
  timeRowBox: {
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 12,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  timeValue: { fontSize: 18, fontFamily: Fonts.headingExtraBold, color: Colors.dark },
  changeTimePill: { backgroundColor: Colors.surfaceLowest, paddingHorizontal: 12, paddingVertical: 7, borderRadius: 999 },
  changeTimeText: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  driverCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    backgroundColor: Colors.surfaceLow,
    borderRadius: 14,
    padding: 12,
    borderWidth: 1.5,
    borderColor: 'transparent',
  },
  driverCardSelected: { borderColor: Colors.primary, backgroundColor: Colors.primaryTint },
  driverAvatar: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: Colors.inverseSurface,
    alignItems: 'center',
    justifyContent: 'center',
  },
  driverAvatarText: { color: '#FFFFFF', fontSize: 14, fontFamily: Fonts.headingBold },
  driverName: { fontSize: 13, fontFamily: Fonts.headingBold, color: Colors.dark },
  starTag: { fontSize: 11, fontFamily: Fonts.headingBold, color: Colors.warningAmberDark },
  driverTagsRow: { flexDirection: 'row', gap: 6, marginTop: 5 },
  goSafeTiny: { backgroundColor: Colors.secondaryFixed, paddingHorizontal: 7, paddingVertical: 2, borderRadius: 999 },
  goSafeTinyText: { fontSize: 9, fontFamily: Fonts.headingBold, color: Colors.onSecondaryFixed },
  evTiny: { backgroundColor: '#DCFCE7', paddingHorizontal: 7, paddingVertical: 2, borderRadius: 999 },
  evTinyText: { fontSize: 9, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  guaranteeBox: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    backgroundColor: Colors.ecoTealTint,
    borderRadius: 18,
    padding: 14,
  },
  lockCircle: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: Colors.primaryDeep,
    alignItems: 'center',
    justifyContent: 'center',
  },
  guaranteeKicker: { fontSize: 10, fontFamily: Fonts.headingExtraBold, color: Colors.primaryDeep },
  hematDarkPill: { backgroundColor: Colors.primaryDeep, paddingHorizontal: 8, paddingVertical: 2, borderRadius: 999 },
  hematDarkText: { color: '#FFFFFF', fontSize: 9, fontFamily: Fonts.headingBold },
  guaranteePrice: { fontSize: 18, fontFamily: Fonts.headingExtraBold, color: Colors.dark, marginTop: 2 },
  savedBox: { backgroundColor: Colors.primaryTint, padding: 10, borderRadius: 12, alignItems: 'center' },
  savedText: { fontSize: 12, fontFamily: Fonts.headingBold, color: Colors.primaryDeep },
  saveBtn: {
    height: 52,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  saveBtnText: { color: '#FFFFFF', fontSize: 14, fontFamily: Fonts.headingBold },
});
