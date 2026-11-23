import React, { useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { router } from 'expo-router';
import { Colors } from '../src/theme/tokens';
import { useAuth } from '../src/core/auth/AuthContext';
import { DEFAULT_SHARE_TOKEN } from '../src/store/useGojekStore';

type AuthTab = 'signin' | 'signup' | 'otp';

export default function MobileLoginScreen() {
  const {
    isSupabaseReady,
    signInWithPassword,
    signUpWithEmail,
    signInWithOtp,
    enterSandboxMode,
  } = useAuth();

  const [tab, setTab] = useState<AuthTab>('signin');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [feedback, setFeedback] = useState<{ ok: boolean; text: string } | null>(null);

  const handleSubmit = async () => {
    setFeedback(null);
    setSubmitting(true);
    try {
      const res =
        tab === 'signin'
          ? await signInWithPassword(email, password)
          : tab === 'signup'
            ? await signUpWithEmail(email, password, fullName)
            : await signInWithOtp(email);

      if (!res.ok) {
        setFeedback({ ok: false, text: res.error || 'Autentikasi gagal.' });
      } else if (res.message) {
        setFeedback({ ok: true, text: res.message });
      } else {
        router.replace('/(tabs)');
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <SafeAreaView style={styles.safe}>
      <ScrollView contentContainerStyle={styles.scroll} keyboardShouldPersistTaps="handled">
        <View style={styles.brand}>
          <View style={styles.logo}>
            <Text style={styles.logoText}>G</Text>
          </View>
          <Text style={styles.kicker}>SUPABASE AUTH • PROTECTED ROUTES</Text>
          <Text style={styles.title}>Masuk ke Gojek Mobile</Text>
          <Text style={styles.subtitle}>
            Lindungi GoSafe SOS, langganan GoCommute, dan dompet Eco-Points Anda.
          </Text>
        </View>

        {!isSupabaseReady && (
          <View style={styles.sandboxBox}>
            <Text style={styles.sandboxTitle}>⚠️ Mode Sandbox Lokal</Text>
            <Text style={styles.sandboxText}>
              Salin mobile/.env.example menjadi mobile/.env dan isi EXPO_PUBLIC_SUPABASE_URL serta
              EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY untuk mengaktifkan login Supabase cloud.
            </Text>
            <Pressable
              style={styles.sandboxBtn}
              onPress={() => {
                enterSandboxMode();
                router.replace('/(tabs)');
              }}
            >
              <Text style={styles.sandboxBtnText}>Masuk Mode Sandbox Lokal →</Text>
            </Pressable>
          </View>
        )}

        <View style={styles.tabs}>
          {(
            [
              { id: 'signin', label: 'Masuk' },
              { id: 'signup', label: 'Daftar' },
              { id: 'otp', label: 'Magic OTP' },
            ] as const
          ).map((item) => (
            <Pressable
              key={item.id}
              onPress={() => {
                setTab(item.id);
                setFeedback(null);
              }}
              style={[styles.tabBtn, tab === item.id && styles.tabBtnActive]}
            >
              <Text style={[styles.tabText, tab === item.id && styles.tabTextActive]}>
                {item.label}
              </Text>
            </Pressable>
          ))}
        </View>

        <View style={styles.card}>
          {tab === 'signup' && (
            <>
              <Text style={styles.label}>NAMA LENGKAP</Text>
              <TextInput
                value={fullName}
                onChangeText={setFullName}
                placeholder="Siska Safitri"
                style={styles.input}
              />
            </>
          )}

          <Text style={styles.label}>EMAIL</Text>
          <TextInput
            value={email}
            onChangeText={setEmail}
            placeholder="siska@example.com"
            autoCapitalize="none"
            keyboardType="email-address"
            style={styles.input}
          />

          {tab !== 'otp' && (
            <>
              <Text style={styles.label}>KATA SANDI</Text>
              <TextInput
                value={password}
                onChangeText={setPassword}
                placeholder="Minimal 6 karakter"
                secureTextEntry
                style={styles.input}
              />
            </>
          )}

          {feedback && (
            <View style={[styles.feedbackBox, !feedback.ok && styles.feedbackErr]}>
              <Text style={[styles.feedbackText, !feedback.ok && { color: Colors.alertRed }]}>
                {feedback.text}
              </Text>
            </View>
          )}

          <Pressable style={styles.ctaBtn} disabled={submitting} onPress={handleSubmit}>
            {submitting ? (
              <ActivityIndicator color="#FFFFFF" />
            ) : (
              <Text style={styles.ctaText}>
                {tab === 'signin'
                  ? 'Masuk dengan Supabase Auth'
                  : tab === 'signup'
                    ? 'Daftar Akun Baru'
                    : 'Kirim Kode / Magic Link'}
              </Text>
            )}
          </Pressable>
        </View>

        {/* Public Emergency Access (FR-13 Guardian & FR-17 Offline SMS) */}
        <View style={styles.emergencyWrap}>
          <Text style={styles.emergencyLabel}>AKSES DARURAT TANPA LOGIN</Text>
          <View style={styles.emergencyRow}>
            <Pressable style={styles.emergAmber} onPress={() => router.push('/offline-mode')}>
              <Text style={styles.emergAmberText}>📶 Mode Sinyal Lemah</Text>
            </Pressable>
            <Pressable
              style={styles.emergBlue}
              onPress={() => router.push(`/guardian/${DEFAULT_SHARE_TOKEN}`)}
            >
              <Text style={styles.emergBlueText}>🛡️ Live Guardian</Text>
            </Pressable>
          </View>
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1, backgroundColor: Colors.surface },
  scroll: { padding: 20, gap: 16, paddingBottom: 36 },
  brand: { alignItems: 'center', marginTop: 12, gap: 6 },
  logo: {
    width: 56,
    height: 56,
    borderRadius: 18,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  logoText: { color: '#FFFFFF', fontSize: 28, fontWeight: '900' },
  kicker: { fontSize: 10, fontWeight: '900', color: Colors.primaryDark, letterSpacing: 1 },
  title: { fontSize: 21, fontWeight: '900', color: Colors.dark },
  subtitle: { fontSize: 12, color: Colors.textSecondary, textAlign: 'center', lineHeight: 18 },
  sandboxBox: {
    backgroundColor: Colors.warningAmberTint,
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: Colors.warningAmber,
    gap: 8,
  },
  sandboxTitle: { fontSize: 12, fontWeight: '900', color: Colors.warningAmberDark },
  sandboxText: { fontSize: 11, color: Colors.warningAmberDark, lineHeight: 16 },
  sandboxBtn: {
    backgroundColor: Colors.warningAmberDark,
    borderRadius: 999,
    paddingVertical: 10,
    alignItems: 'center',
  },
  sandboxBtnText: { color: '#FFFFFF', fontWeight: '900', fontSize: 12 },
  tabs: { flexDirection: 'row', backgroundColor: '#E5E7EB', padding: 4, borderRadius: 14 },
  tabBtn: { flex: 1, paddingVertical: 9, borderRadius: 10, alignItems: 'center' },
  tabBtnActive: { backgroundColor: '#FFFFFF' },
  tabText: { fontSize: 12, fontWeight: '700', color: Colors.textSecondary },
  tabTextActive: { color: Colors.dark, fontWeight: '900' },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
    padding: 18,
    borderWidth: 1,
    borderColor: Colors.border,
    gap: 8,
  },
  label: { fontSize: 10, fontWeight: '900', color: Colors.textMuted, marginTop: 4 },
  input: {
    backgroundColor: Colors.surfaceMuted,
    borderRadius: 12,
    paddingHorizontal: 14,
    height: 46,
    fontSize: 13,
    fontWeight: '700',
    color: Colors.dark,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  feedbackBox: {
    backgroundColor: Colors.primaryTint,
    borderRadius: 12,
    padding: 10,
    borderWidth: 1,
    borderColor: '#BBF7D0',
    marginTop: 4,
  },
  feedbackErr: { backgroundColor: Colors.alertRedTint, borderColor: Colors.alertRed },
  feedbackText: { fontSize: 11, fontWeight: '800', color: Colors.primaryDark },
  ctaBtn: {
    height: 50,
    borderRadius: 999,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
    marginTop: 8,
  },
  ctaText: { color: '#FFFFFF', fontWeight: '900', fontSize: 13 },
  emergencyWrap: { gap: 8, marginTop: 6 },
  emergencyLabel: {
    fontSize: 10,
    fontWeight: '900',
    color: Colors.textMuted,
    textAlign: 'center',
  },
  emergencyRow: { flexDirection: 'row', gap: 10 },
  emergAmber: {
    flex: 1,
    paddingVertical: 11,
    borderRadius: 12,
    backgroundColor: Colors.warningAmberTint,
    borderWidth: 1,
    borderColor: Colors.warningAmber,
    alignItems: 'center',
  },
  emergAmberText: { fontSize: 11, fontWeight: '900', color: Colors.warningAmberDark },
  emergBlue: {
    flex: 1,
    paddingVertical: 11,
    borderRadius: 12,
    backgroundColor: Colors.commuteBlueTint,
    borderWidth: 1,
    borderColor: '#7DD3FC',
    alignItems: 'center',
  },
  emergBlueText: { fontSize: 11, fontWeight: '900', color: Colors.commuteBlue },
});
