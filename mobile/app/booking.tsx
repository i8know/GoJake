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
import { router, useLocalSearchParams } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../src/theme/tokens';
import { filterDriversByEV } from '../src/core/domain/rules';
import { useGojekStore } from '../src/store/useGojekStore';

const SERVICES = [
  { id: 'gobareng', name: 'GoBareng Carpool', price: 24000, regular: 40000, badge: 'Hemat 40%', eta: '4–6 mnt', isEV: false, isCarpool: true, co2: 588, pts: 35 },
  { id: 'gocar_ev', name: 'GoCar EV Listrik', price: 42000, regular: 46000, badge: 'Nol Emisi EV', eta: '3–5 mnt', isEV: true, isCarpool: false, co2: 1008, pts: 56 },
  { id: 'goride_ev', name: 'GoRide EV', price: 14000, regular: 18000, badge: '-420g CO₂', eta: '2–4 mnt', isEV: true, isCarpool: false, co2: 420, pts: 25 },
  { id: 'gocar', name: 'GoCar Reguler', price: 42000, regular: 48000, badge: 'Diskon 6rb', eta: '5–8 mnt', isEV: false, isCarpool: false, co2: 0, pts: 0 },
];

export default function BookingScreen() {
  const params = useLocalSearchParams<{ dest?: string; ev?: string }>();
  const drivers = useGojekStore((s) => s.drivers);
  const startTripBooking = useGojekStore((s) => s.startTripBooking);

  const [origin, setOrigin] = useState('Jl. Fatmawati Raya No. 42 (Rumah)');
  const [extraStop, setExtraStop] = useState<string | null>(null);
  const [destination, setDestination] = useState(
    params.dest || 'SCBD Tower 2, Sudirman (Kantor)'
  );
  const [evOnly, setEvOnly] = useState(params.ev === '1');
  const [selectedId, setSelectedId] = useState(params.ev === '1' ? 'gocar_ev' : 'gobareng');

  const availableDrivers = filterDriversByEV(drivers, evOnly);
  const visibleServices = evOnly
    ? SERVICES.filter((s) => s.isEV || s.isCarpool)
    : SERVICES;
  const activeService = visibleServices.find((s) => s.id === selectedId) || visibleServices[0];

  const handleConfirm = () => {
    if (activeService.id === 'gobareng') {
      router.push({
        pathname: '/gobareng',
        params: { origin, dest: destination, ev: evOnly ? '1' : '0' },
      });
      return;
    }

    startTripBooking({
      serviceName: activeService.name,
      vehiclePower: activeService.isEV ? 'EV' : 'CARPOOL',
      origin,
      destination,
      fare: activeService.price,
      isEVOnly: evOnly || activeService.isEV,
    });
    router.push('/trip');
  };

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <Pressable style={styles.backBtn} onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={20} color={Colors.dark} />
        </Pressable>
        <View style={{ alignItems: 'center' }}>
          <Text style={styles.subLabel}>SCR-02 • FR-14 / FR-16</Text>
          <Text style={styles.title}>Pemesanan &amp; Pilih Layanan</Text>
        </View>
        <Pressable style={styles.backBtn} onPress={() => router.push('/offline-mode')}>
          <Ionicons name="cloud-offline" size={18} color={Colors.warningAmberDark} />
        </Pressable>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        {/* Route Card with Multi-Stop (max 3 stops) */}
        <View style={styles.card}>
          <Text style={styles.fieldLabel}>TITIK JEMPUT</Text>
          <TextInput value={origin} onChangeText={setOrigin} style={styles.input} />

          {extraStop !== null && (
            <View style={{ marginTop: 8 }}>
              <View style={styles.rowBetween}>
                <Text style={[styles.fieldLabel, { color: Colors.warningAmberDark }]}>
                  SINGGAH ANTARA (TUNGGU MAKS 5 MNT)
                </Text>
                <Pressable onPress={() => setExtraStop(null)}>
                  <Text style={styles.removeText}>Hapus</Text>
                </Pressable>
              </View>
              <TextInput value={extraStop} onChangeText={setExtraStop} style={styles.input} />
            </View>
          )}

          <Text style={[styles.fieldLabel, { marginTop: 8 }]}>TUJUAN AKHIR</Text>
          <TextInput value={destination} onChangeText={setDestination} style={styles.input} />

          <View style={styles.routeFooter}>
            <Text style={styles.metaText}>📍 8.4 km • ~18–22 mnt</Text>
            {extraStop === null && (
              <Pressable
                style={styles.addStopBtn}
                onPress={() => setExtraStop('Daycare Bintang Kecil, Cilandak')}
              >
                <Text style={styles.addStopText}>+ Tambah Singgah</Text>
              </Pressable>
            )}
          </View>
        </View>

        {/* FR-16 EV Fleet Filter Switch */}
        <View style={[styles.evCard, evOnly && styles.evCardActive]}>
          <View style={{ flex: 1 }}>
            <Text style={styles.evTitle}>⚡ Filter Armada Listrik (EV)</Text>
            <Text style={styles.evSub}>
              {evOnly
                ? `${availableDrivers.length} driver EV aktif (${availableDrivers[0]?.vehicleModel})`
                : 'Hanya cocokkan kendaraan listrik bebas emisi (FR-16)'}
            </Text>
          </View>
          <Switch
            value={evOnly}
            onValueChange={setEvOnly}
            trackColor={{ false: '#CBD5E1', true: Colors.ecoTeal }}
            thumbColor="#FFFFFF"
          />
        </View>

        {/* Service Cards */}
        <Text style={styles.sectionTitle}>Rekomendasi Armada</Text>
        {visibleServices.map((svc) => {
          const selected = activeService.id === svc.id;
          return (
            <Pressable
              key={svc.id}
              onPress={() => setSelectedId(svc.id)}
              style={[styles.serviceCard, selected && styles.serviceCardSelected]}
            >
              <View style={{ flex: 1 }}>
                <View style={styles.rowGap}>
                  <Text style={styles.serviceName}>
                    {svc.isCarpool && evOnly ? 'GoBareng EV Carpool' : svc.name}
                  </Text>
                  <Text style={styles.serviceBadge}>{svc.badge}</Text>
                </View>
                <Text style={styles.serviceMeta}>⏱ {svc.eta}</Text>
                {svc.pts > 0 && (
                  <Text style={styles.ecoLine}>
                    🌱 -{svc.co2}g CO₂ • +{svc.pts} Eco-Points
                  </Text>
                )}
              </View>
              <View style={{ alignItems: 'flex-end' }}>
                <Text style={styles.price}>Rp {svc.price.toLocaleString('id-ID')}</Text>
                {svc.regular > svc.price && (
                  <Text style={styles.strikePrice}>
                    Rp {svc.regular.toLocaleString('id-ID')}
                  </Text>
                )}
              </View>
            </Pressable>
          );
        })}
      </ScrollView>

      <View style={styles.footer}>
        <Pressable style={styles.ctaBtn} onPress={handleConfirm}>
          <Text style={styles.ctaText}>Pesan {activeService.name}</Text>
          <Text style={styles.ctaPrice}>
            Rp {activeService.price.toLocaleString('id-ID')}
          </Text>
        </Pressable>
      </View>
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
  scroll: { padding: 16, gap: 12, paddingBottom: 24 },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  fieldLabel: { fontSize: 9, fontWeight: '800', color: Colors.textMuted, marginBottom: 4 },
  input: {
    backgroundColor: Colors.surfaceMuted,
    borderRadius: 10,
    paddingHorizontal: 12,
    paddingVertical: 9,
    fontSize: 13,
    fontWeight: '700',
    color: Colors.dark,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  removeText: { fontSize: 11, fontWeight: '800', color: Colors.alertRed },
  routeFooter: {
    marginTop: 12,
    paddingTop: 10,
    borderTopWidth: 1,
    borderTopColor: Colors.border,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  metaText: { fontSize: 11, fontWeight: '700', color: Colors.textSecondary },
  addStopBtn: {
    backgroundColor: Colors.commuteBlueTint,
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 999,
  },
  addStopText: { fontSize: 11, fontWeight: '800', color: Colors.commuteBlue },
  evCard: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  evCardActive: { backgroundColor: Colors.ecoTealTint, borderColor: Colors.ecoTeal },
  evTitle: { fontSize: 13, fontWeight: '900', color: Colors.dark },
  evSub: { fontSize: 11, color: Colors.textSecondary, marginTop: 2 },
  sectionTitle: { fontSize: 12, fontWeight: '900', color: Colors.textSecondary, textTransform: 'uppercase' },
  serviceCard: {
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.border,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  serviceCardSelected: {
    backgroundColor: Colors.primaryTint,
    borderColor: Colors.primary,
    borderWidth: 2,
  },
  rowGap: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  serviceName: { fontSize: 13, fontWeight: '900', color: Colors.dark },
  serviceBadge: {
    fontSize: 9,
    fontWeight: '900',
    color: '#FFFFFF',
    backgroundColor: Colors.ecoTeal,
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 999,
    overflow: 'hidden',
  },
  serviceMeta: { fontSize: 11, color: Colors.textSecondary, marginTop: 3 },
  ecoLine: { fontSize: 11, fontWeight: '800', color: Colors.ecoTeal, marginTop: 3 },
  price: { fontSize: 15, fontWeight: '900', color: Colors.dark },
  strikePrice: {
    fontSize: 11,
    color: Colors.textMuted,
    textDecorationLine: 'line-through',
    marginTop: 2,
  },
  footer: {
    padding: 16,
    backgroundColor: '#FFFFFF',
    borderTopWidth: 1,
    borderTopColor: Colors.border,
  },
  ctaBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    paddingHorizontal: 20,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  ctaText: { color: '#FFFFFF', fontWeight: '900', fontSize: 14 },
  ctaPrice: { color: '#FFFFFF', fontWeight: '900', fontSize: 15 },
});
