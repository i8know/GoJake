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
import { useAuth } from '../../src/core/auth/AuthContext';
import { useGojekStore } from '../../src/store/useGojekStore';

export default function ProfileSafetyTabScreen() {
  const { user, isSupabaseReady, signOut } = useAuth();
  const supabaseMode = useGojekStore((s) => s.supabaseMode);
  const emergencyContacts = useGojekStore((s) => s.emergencyContacts);
  const safetyAlerts = useGojekStore((s) => s.safetyAlerts);
  const offlineQueue = useGojekStore((s) => s.offlineQueue);
  const addEmergencyContact = useGojekStore((s) => s.addEmergencyContact);
  const removeEmergencyContact = useGojekStore((s) => s.removeEmergencyContact);

  const [name, setName] = useState('');
  const [phone, setPhone] = useState('');
  const [relation, setRelation] = useState('Kerabat');
  const [feedback, setFeedback] = useState<{ ok: boolean; text: string } | null>(null);

  const handleAdd = () => {
    const res = addEmergencyContact(name, phone, relation);
    if (res.ok) {
      setName('');
      setPhone('');
      setFeedback({ ok: true, text: 'Kontak darurat ditambahkan & diverifikasi.' });
    } else {
      setFeedback({ ok: false, text: res.error || 'Gagal menambah kontak.' });
    }
  };

  return (
    <SafeAreaView style={styles.safe}>
      <View style={styles.header}>
        <View>
          <Text style={styles.subLabel}>PROFIL &amp; KEAMANAN GOSAFE</Text>
          <Text style={styles.title}>Siska Safitri</Text>
        </View>
        <Text style={styles.supaBadge}>
          Supabase: {supabaseMode === 'CONNECTED' ? 'Live' : 'Sandbox'}
        </Text>
      </View>

      <ScrollView contentContainerStyle={styles.scroll}>
        {/* Supabase Auth Session & Sign Out */}
        <View style={styles.card}>
          <View style={styles.rowBetween}>
            <View style={{ flex: 1 }}>
              <Text style={styles.sectionTitle}>🔐 Sesi Supabase Auth</Text>
              <Text style={styles.muted}>
                {user?.email
                  ? `Masuk sebagai ${user.email}`
                  : isSupabaseReady
                    ? 'Belum masuk akun Supabase'
                    : 'Mode Sandbox Lokal (mobile/.env belum diisi)'}
              </Text>
            </View>
            <Text style={styles.ruleBadge}>{user ? 'Verified' : 'Sandbox'}</Text>
          </View>

          <Pressable
            style={[styles.addBtn, { backgroundColor: Colors.alertRed }]}
            onPress={async () => {
              await signOut();
              router.replace('/login');
            }}
          >
            <Text style={styles.addBtnText}>
              {user ? 'Keluar Akun (Sign Out)' : 'Buka Layar Login Supabase (/login)'}
            </Text>
          </Pressable>
        </View>

        {/* Emergency Contacts (FR-13: 1..3 Max Enforced) */}
        <View style={styles.card}>
          <View style={styles.rowBetween}>
            <Text style={styles.sectionTitle}>
              🛡️ Kontak Darurat GoSafe ({emergencyContacts.length}/3)
            </Text>
            <Text style={styles.ruleBadge}>FR-13 Maks 3</Text>
          </View>

          {emergencyContacts.map((c) => (
            <View key={c.contactId} style={styles.contactRow}>
              <View style={{ flex: 1 }}>
                <Text style={styles.contactName}>
                  {c.name} ({c.relation})
                </Text>
                <Text style={styles.contactPhone}>{c.phone}</Text>
              </View>
              <Pressable
                style={styles.delBtn}
                onPress={() => {
                  const res = removeEmergencyContact(c.contactId);
                  if (!res.ok) setFeedback({ ok: false, text: res.error || '' });
                }}
              >
                <Ionicons name="trash-outline" size={16} color={Colors.alertRed} />
              </Pressable>
            </View>
          ))}

          <Text style={styles.subTitle}>Tambah Kontak (Uji Batas 3 Kontak)</Text>
          <TextInput
            value={name}
            onChangeText={setName}
            placeholder="Nama kontak darurat"
            style={styles.input}
          />
          <TextInput
            value={phone}
            onChangeText={setPhone}
            placeholder="+62 812-xxxx-xxxx"
            keyboardType="phone-pad"
            style={styles.input}
          />
          <TextInput
            value={relation}
            onChangeText={setRelation}
            placeholder="Hubungan (mis. Kakak)"
            style={styles.input}
          />

          <Pressable style={styles.addBtn} onPress={handleAdd}>
            <Text style={styles.addBtnText}>+ Simpan Kontak Darurat</Text>
          </Pressable>

          {feedback && (
            <Text style={[styles.feedback, !feedback.ok && { color: Colors.alertRed }]}>
              {feedback.text}
            </Text>
          )}
        </View>

        {/* Satgas SOS Alerts Log */}
        <View style={styles.card}>
          <View style={styles.rowBetween}>
            <Text style={styles.sectionTitle}>🚨 Riwayat Tiket Satgas ({safetyAlerts.length})</Text>
            <Pressable onPress={() => router.push('/trip')}>
              <Text style={styles.link}>Tes SOS →</Text>
            </Pressable>
          </View>

          {safetyAlerts.length === 0 ? (
            <Text style={styles.muted}>
              Belum ada insiden SOS aktif. Buka SCR-03 (Perjalanan Aktif) untuk uji SOS &amp; deviasi rute.
            </Text>
          ) : (
            safetyAlerts.map((al) => (
              <Pressable
                key={al.alertId}
                style={styles.alertRow}
                onPress={() => router.push(`/guardian/${al.shareToken}`)}
              >
                <Text style={styles.alertTicket}>
                  {al.satgasTicketId} ({al.triggerType}) • {al.status}
                </Text>
                <Text style={styles.alertHash} numberOfLines={1}>
                  AES-256: {al.encryptedAudioHash}
                </Text>
              </Pressable>
            ))
          )}
        </View>

        {/* Supabase & Offline Architecture Status */}
        <View style={styles.darkCard}>
          <Text style={styles.darkTitle}>Status Backend Supabase &amp; SQLite Lokal</Text>
          <Text style={styles.darkItem}>• Skema Migrasi: 9 Entitas UML + PostGIS + RLS aktif</Text>
          <Text style={styles.darkItem}>• Storage Bucket: gosafe-audio (Privat, AES-256, TTL 30 hari)</Text>
          <Text style={styles.darkItem}>• Realtime Channel: safety_alerts, trips, carpool_bookings</Text>
          <Text style={styles.darkItem}>
            • Antrean SQLite Offline: {offlineQueue.length} item tersimpan lokal
          </Text>
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1, backgroundColor: Colors.surface },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 12,
    backgroundColor: '#FFFFFF',
    borderBottomWidth: 1,
    borderBottomColor: Colors.border,
  },
  subLabel: { fontSize: 10, fontWeight: '800', color: Colors.textMuted },
  title: { fontSize: 16, fontWeight: '900', color: Colors.dark },
  supaBadge: {
    fontSize: 10,
    fontWeight: '900',
    color: Colors.primaryDark,
    backgroundColor: Colors.primaryTint,
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
    overflow: 'hidden',
  },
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
  sectionTitle: { fontSize: 13, fontWeight: '900', color: Colors.dark },
  ruleBadge: {
    fontSize: 9,
    fontWeight: '900',
    color: Colors.primaryDark,
    backgroundColor: Colors.primaryTint,
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 999,
    overflow: 'hidden',
  },
  contactRow: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: Colors.surfaceMuted,
    padding: 10,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  contactName: { fontSize: 12, fontWeight: '800', color: Colors.dark },
  contactPhone: { fontSize: 11, fontFamily: 'monospace', color: Colors.textSecondary },
  delBtn: {
    width: 32,
    height: 32,
    borderRadius: 8,
    backgroundColor: Colors.alertRedTint,
    alignItems: 'center',
    justifyContent: 'center',
  },
  subTitle: { fontSize: 11, fontWeight: '800', color: Colors.textSecondary, marginTop: 4 },
  input: {
    backgroundColor: Colors.surfaceMuted,
    borderRadius: 10,
    paddingHorizontal: 12,
    paddingVertical: 9,
    fontSize: 12,
    color: Colors.dark,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  addBtn: {
    height: 44,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  addBtnText: { color: '#FFFFFF', fontWeight: '900', fontSize: 12 },
  feedback: { fontSize: 11, fontWeight: '800', color: Colors.primaryDark },
  link: { fontSize: 12, fontWeight: '800', color: Colors.alertRed },
  muted: { fontSize: 11, color: Colors.textSecondary },
  alertRow: {
    backgroundColor: Colors.alertRedTint,
    borderRadius: 12,
    padding: 10,
    borderWidth: 1,
    borderColor: '#FECACA',
  },
  alertTicket: { fontSize: 11, fontWeight: '900', color: Colors.alertRed },
  alertHash: { fontSize: 9, fontFamily: 'monospace', color: Colors.textSecondary, marginTop: 2 },
  darkCard: {
    backgroundColor: Colors.dark,
    borderRadius: 16,
    padding: 14,
    gap: 5,
  },
  darkTitle: { fontSize: 12, fontWeight: '900', color: '#4ADE80', marginBottom: 2 },
  darkItem: { fontSize: 11, color: '#E2E8F0' },
});
