'use client';

import React, { Suspense, useState } from 'react';
import Link from 'next/link';
import { useRouter, useSearchParams } from 'next/navigation';
import {
  AlertCircle,
  CheckCircle2,
  KeyRound,
  Lock,
  Mail,
  ShieldCheck,
  UserPlus,
  WifiOff,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';
import { createBrowserSupabaseClient } from '@/lib/supabase/client';
import { getSupabaseEnv, sanitizeRedirectPath } from '@/lib/supabase/config';

type AuthMode = 'signin' | 'signup' | 'otp';

function LoginContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const nextPath = sanitizeRedirectPath(searchParams.get('next'), '/');
  const urlError = searchParams.get('error');

  const { isConfigured } = getSupabaseEnv();

  const [mode, setMode] = useState<AuthMode>('signin');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'ok' | 'err'; text: string } | null>(
    urlError
      ? {
          type: 'err',
          text:
            urlError === 'otp_verification_failed'
              ? 'Tautan verifikasi email kedaluwarsa atau tidak valid. Silakan kirim ulang.'
              : 'Autentikasi callback gagal. Silakan coba masuk kembali.',
        }
      : null
  );

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFeedback(null);

    const supabase = createBrowserSupabaseClient();
    if (!supabase) {
      setFeedback({
        type: 'err',
        text: 'Tambahkan NEXT_PUBLIC_SUPABASE_URL & NEXT_PUBLIC_SUPABASE_PUBLISHABLE_KEY di .env.local untuk mengaktifkan login Supabase.',
      });
      return;
    }

    setLoading(true);
    try {
      const origin = typeof window !== 'undefined' ? window.location.origin : '';

      if (mode === 'signin') {
        const { error } = await supabase.auth.signInWithPassword({
          email: email.trim(),
          password,
        });
        if (error) {
          setFeedback({ type: 'err', text: error.message });
          return;
        }
        router.replace(nextPath);
        router.refresh();
      } else if (mode === 'signup') {
        const { data, error } = await supabase.auth.signUp({
          email: email.trim(),
          password,
          options: {
            emailRedirectTo: `${origin}/auth/callback?next=${encodeURIComponent(nextPath)}`,
            data: {
              full_name: fullName.trim() || email.split('@')[0],
            },
          },
        });
        if (error) {
          setFeedback({ type: 'err', text: error.message });
          return;
        }
        if (data.session) {
          router.replace(nextPath);
          router.refresh();
        } else {
          setFeedback({
            type: 'ok',
            text: 'Akun berhasil dibuat! Cek email Anda untuk mengonfirmasi pendaftaran sebelum masuk.',
          });
        }
      } else {
        const { error } = await supabase.auth.signInWithOtp({
          email: email.trim(),
          options: {
            emailRedirectTo: `${origin}/auth/callback?next=${encodeURIComponent(nextPath)}`,
          },
        });
        if (error) {
          setFeedback({ type: 'err', text: error.message });
          return;
        }
        setFeedback({
          type: 'ok',
          text: `Magic Link login sudah dikirim ke ${email.trim()}. Buka tautan di email Anda.`,
        });
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <MobileShell activeScreenId="AUTH">
      <div className="flex-1 flex flex-col justify-between p-5">
        <div className="space-y-5 pt-4">
          {/* Brand Header */}
          <div className="text-center space-y-2">
            <div className="w-14 h-14 rounded-2xl bg-[#00AA13] text-white font-black text-2xl mx-auto flex items-center justify-center shadow-lg">
              G
            </div>
            <div>
              <span className="text-[10px] font-extrabold text-[#00880C] uppercase tracking-widest">
                Supabase Auth • Protected Routes
              </span>
              <h1 className="text-xl font-black text-[#141B2B] mt-0.5">
                Masuk ke Gojek Super-App
              </h1>
              <p className="text-xs text-zinc-500 mt-1">
                Akses aman untuk GoSafe, GoBareng, GoCommute &amp; Eco-Points Anda.
              </p>
            </div>
          </div>

          {/* Unconfigured Env Advisory */}
          {!isConfigured && (
            <div className="bg-amber-50 border border-amber-300 rounded-2xl p-3.5 text-[11px] text-amber-950 space-y-1.5">
              <div className="font-extrabold flex items-center gap-1.5">
                <AlertCircle className="w-4 h-4 text-amber-600 shrink-0" />
                Mode Sandbox Lokal Aktif
              </div>
              <p className="leading-relaxed">
                Salin <code className="font-mono font-bold">.env.example</code> menjadi{' '}
                <code className="font-mono font-bold">.env.local</code> lalu isi{' '}
                <code className="font-mono">NEXT_PUBLIC_SUPABASE_URL</code> dan{' '}
                <code className="font-mono">NEXT_PUBLIC_SUPABASE_PUBLISHABLE_KEY</code> agar middleware
                otomatis mengunci semua rute terproteksi.
              </p>
              <Link
                href="/"
                className="inline-block font-extrabold text-[#00880C] underline pt-0.5"
              >
                Lanjutkan ke Beranda (Mode Sandbox) →
              </Link>
            </div>
          )}

          {/* Mode Tabs */}
          <div className="grid grid-cols-3 bg-zinc-100 p-1 rounded-2xl border border-zinc-200/80 text-xs font-bold">
            {(
              [
                { id: 'signin', label: 'Masuk' },
                { id: 'signup', label: 'Daftar' },
                { id: 'otp', label: 'Magic Link' },
              ] as const
            ).map((tab) => (
              <button
                key={tab.id}
                type="button"
                onClick={() => {
                  setMode(tab.id);
                  setFeedback(null);
                }}
                className={`py-2 rounded-xl transition-all cursor-pointer ${
                  mode === tab.id
                    ? 'bg-white text-[#141B2B] shadow-xs font-extrabold'
                    : 'text-zinc-500 hover:text-zinc-800'
                }`}
              >
                {tab.label}
              </button>
            ))}
          </div>

          {/* Auth Form */}
          <form
            onSubmit={handleSubmit}
            className="bg-white rounded-3xl p-5 border border-zinc-200/80 shadow-sm space-y-3.5"
          >
            {mode === 'signup' && (
              <div className="space-y-1">
                <label className="text-[10px] font-extrabold text-zinc-500 uppercase tracking-wider">
                  Nama Lengkap
                </label>
                <div className="flex items-center gap-2 bg-[#F7F9FA] border border-zinc-200 rounded-xl px-3 h-11">
                  <UserPlus className="w-4 h-4 text-zinc-400 shrink-0" />
                  <input
                    type="text"
                    required
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    placeholder="Siska Safitri"
                    className="w-full bg-transparent text-xs font-semibold text-[#141B2B] focus:outline-none"
                  />
                </div>
              </div>
            )}

            <div className="space-y-1">
              <label className="text-[10px] font-extrabold text-zinc-500 uppercase tracking-wider">
                Email
              </label>
              <div className="flex items-center gap-2 bg-[#F7F9FA] border border-zinc-200 rounded-xl px-3 h-11">
                <Mail className="w-4 h-4 text-zinc-400 shrink-0" />
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="siska@example.com"
                  className="w-full bg-transparent text-xs font-semibold text-[#141B2B] focus:outline-none"
                />
              </div>
            </div>

            {mode !== 'otp' && (
              <div className="space-y-1">
                <label className="text-[10px] font-extrabold text-zinc-500 uppercase tracking-wider">
                  Kata Sandi
                </label>
                <div className="flex items-center gap-2 bg-[#F7F9FA] border border-zinc-200 rounded-xl px-3 h-11">
                  <Lock className="w-4 h-4 text-zinc-400 shrink-0" />
                  <input
                    type="password"
                    required
                    minLength={6}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Minimal 6 karakter"
                    className="w-full bg-transparent text-xs font-semibold text-[#141B2B] focus:outline-none"
                  />
                </div>
              </div>
            )}

            {feedback && (
              <div
                className={`rounded-xl p-3 text-xs font-bold flex items-start gap-2 border ${
                  feedback.type === 'ok'
                    ? 'bg-[#E8F7EA] border-emerald-200 text-[#006E08]'
                    : 'bg-red-50 border-red-200 text-[#EE2737]'
                }`}
              >
                {feedback.type === 'ok' ? (
                  <CheckCircle2 className="w-4 h-4 shrink-0 mt-0.5" />
                ) : (
                  <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
                )}
                <span>{feedback.text}</span>
              </div>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full h-12 bg-[#00AA13] hover:bg-[#00880C] disabled:opacity-60 text-white font-extrabold text-xs rounded-full shadow-lg flex items-center justify-center gap-2 transition-all cursor-pointer"
            >
              <KeyRound className="w-4 h-4" />
              {loading
                ? 'Memverifikasi...'
                : mode === 'signin'
                  ? 'Masuk dengan Email'
                  : mode === 'signup'
                    ? 'Buat Akun & Inisialisasi Eco-Wallet'
                    : 'Kirim Magic Link ke Email'}
            </button>
          </form>
        </div>

        {/* Emergency Public Routes Accessible Without Login */}
        <div className="space-y-2.5 pt-6">
          <div className="text-[10px] font-bold text-zinc-400 uppercase text-center tracking-wider">
            Akses Darurat Publik (Tanpa Login)
          </div>
          <div className="grid grid-cols-2 gap-2">
            <Link
              href="/offline-mode"
              className="py-2.5 px-3 bg-amber-50 border border-amber-200 rounded-xl text-[11px] font-extrabold text-amber-900 flex items-center justify-center gap-1.5"
            >
              <WifiOff className="w-3.5 h-3.5" /> Mode Sinyal Lemah
            </Link>
            <Link
              href="/guardian/guardian-siska-live-2026"
              className="py-2.5 px-3 bg-sky-50 border border-sky-200 rounded-xl text-[11px] font-extrabold text-[#0081A0] flex items-center justify-center gap-1.5"
            >
              <ShieldCheck className="w-3.5 h-3.5" /> Live Guardian
            </Link>
          </div>
          <p className="text-[10px] text-center text-zinc-400">
            Rute terproteksi diverifikasi server via <code className="font-mono">supabase.auth.getClaims()</code> &amp; RLS.
          </p>
        </div>
      </div>
    </MobileShell>
  );
}

export default function LoginPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-slate-950" />}>
      <LoginContent />
    </Suspense>
  );
}
