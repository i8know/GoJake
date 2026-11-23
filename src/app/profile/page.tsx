'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import {
  Activity,
  Database,
  Flag,
  LogIn,
  LogOut,
  Plus,
  Shield,
  ShieldAlert,
  Trash2,
  UserPlus,
} from 'lucide-react';
import { MobileShell } from '@/components/MobileShell';
import { BottomNavbar } from '@/components/BottomNavbar';
import type { EmergencyContactRecord, EventLogRecord, SafetyAlertRecord } from '@/lib/types';

interface AuthMeState {
  configured: boolean;
  authenticated: boolean;
  user: { id: string; email?: string; fullName: string } | null;
}

interface FeatureFlagRow {
  flag_key: string;
  release_tag: string;
  label: string;
  rollout_pct: number;
  enabled: number;
}

interface SystemOverview {
  entityCounts: Record<string, number>;
  featureFlags: FeatureFlagRow[];
  recentEvents: EventLogRecord[];
  recentAlerts: SafetyAlertRecord[];
}

export default function ProfileAndSafetyOpsPage() {
  const router = useRouter();
  const [contacts, setContacts] = useState<EmergencyContactRecord[]>([]);
  const [overview, setOverview] = useState<SystemOverview | null>(null);
  const [authMe, setAuthMe] = useState<AuthMeState | null>(null);
  const [signingOut, setSigningOut] = useState(false);
  const [name, setName] = useState('');
  const [phone, setPhone] = useState('');
  const [relation, setRelation] = useState('Kerabat');
  const [contactMsg, setContactMsg] = useState<{ ok: boolean; text: string } | null>(null);

  const loadAll = () => {
    fetch('/api/auth/me')
      .then((r) => r.json())
      .then((data) => {
        if (data) setAuthMe(data);
      })
      .catch(() => {});

    fetch('/api/v2/safety/contacts')
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data?.contacts) setContacts(data.contacts);
      })
      .catch(() => {});

    fetch('/api/v2/system/overview')
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data) setOverview(data);
      })
      .catch(() => {});
  };

  const handleSignOut = async () => {
    setSigningOut(true);
    try {
      await fetch('/auth/signout', {
        method: 'POST',
        headers: { Accept: 'application/json' },
      });
      router.replace('/login');
      router.refresh();
    } finally {
      setSigningOut(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleAddContact = async (e: React.FormEvent) => {
    e.preventDefault();
    setContactMsg(null);
    const res = await fetch('/api/v2/safety/contacts', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, phone, relation }),
    });
    const data = await res.json();
    if (!res.ok) {
      setContactMsg({ ok: false, text: data.error });
    } else {
      setName('');
      setPhone('');
      setContactMsg({ ok: true, text: `Kontak darurat "${data.name}" ditambahkan & terverifikasi.` });
      loadAll();
    }
  };

  const handleDeleteContact = async (contactId: string) => {
    setContactMsg(null);
    const res = await fetch(`/api/v2/safety/contacts?contactId=${encodeURIComponent(contactId)}`, {
      method: 'DELETE',
    });
    const data = await res.json();
    if (!res.ok) {
      setContactMsg({ ok: false, text: data.error });
    } else {
      setContactMsg({ ok: true, text: 'Kontak darurat dihapus.' });
      loadAll();
    }
  };

  const handleToggleFlag = async (flag: FeatureFlagRow) => {
    await fetch('/api/v2/system/overview', {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ flagKey: flag.flag_key, enabled: !flag.enabled }),
    });
    loadAll();
  };

  return (
    <MobileShell activeScreenId="OPS">
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md px-4 h-14 border-b border-zinc-200/70 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-full bg-emerald-700 text-white font-black text-xs flex items-center justify-center">
            SS
          </div>
          <div>
            <h1 className="text-xs font-black text-[#141B2B]">Siska Safitri</h1>
            <p className="text-[10px] text-zinc-500">Kontak Darurat, Satgas &amp; Observabilitas R2.1–2.2</p>
          </div>
        </div>
        <span className="text-[9px] font-mono font-bold bg-slate-900 text-emerald-400 px-2 py-0.5 rounded-full">
          SQLite Live
        </span>
      </header>

      <div className="flex-1 p-4 space-y-4 pb-6">
        {/* 0. Supabase Auth Session & Protected Route Status */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-2.5">
          <div className="flex items-center justify-between gap-2">
            <div>
              <div className="text-[10px] font-extrabold text-zinc-400 uppercase tracking-wider">
                Supabase Auth &amp; Protected Routes
              </div>
              <div className="text-xs font-black text-[#141B2B] mt-0.5">
                {authMe?.authenticated && authMe.user
                  ? `${authMe.user.fullName} (${authMe.user.email})`
                  : authMe?.configured
                    ? 'Sesi belum terverifikasi'
                    : 'Mode Sandbox Lokal (.env.local belum diatur)'}
              </div>
            </div>
            <span
              className={`text-[9px] font-black px-2 py-0.5 rounded-full ${
                authMe?.authenticated
                  ? 'bg-[#E8F7EA] text-[#006E08]'
                  : 'bg-amber-50 text-amber-800 border border-amber-200'
              }`}
            >
              {authMe?.authenticated ? 'JWT Verified' : 'Sandbox'}
            </span>
          </div>

          {authMe?.authenticated ? (
            <button
              type="button"
              disabled={signingOut}
              onClick={handleSignOut}
              className="w-full py-2.5 bg-red-50 hover:bg-red-100 text-[#EE2737] border border-red-200 rounded-xl font-extrabold text-xs flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <LogOut className="w-3.5 h-3.5" />
              {signingOut ? 'Keluar...' : 'Keluar Akun (Sign Out)'}
            </button>
          ) : (
            <Link
              href="/login"
              className="w-full py-2.5 bg-[#00AA13] hover:bg-[#00880C] text-white rounded-xl font-extrabold text-xs flex items-center justify-center gap-1.5"
            >
              <LogIn className="w-3.5 h-3.5" />
              Buka Halaman Login Supabase (/login)
            </Link>
          )}
        </section>

        {/* 1. FR-13 Emergency Contacts (1-3 Max Enforced in DB & App) */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="text-xs font-black text-[#141B2B] flex items-center gap-1.5">
              <Shield className="w-4 h-4 text-[#00AA13]" />
              Kontak Darurat GoSafe ({contacts.length}/3)
            </h2>
            <span className="text-[9px] font-extrabold bg-[#E8F7EA] text-[#006E08] px-2 py-0.5 rounded-full">
              FR-13 Maks 3
            </span>
          </div>

          <div className="space-y-2">
            {contacts.map((c) => (
              <div
                key={c.contact_id}
                className="bg-[#F7F9FA] border border-zinc-200/80 rounded-xl p-2.5 flex items-center justify-between"
              >
                <div>
                  <div className="text-xs font-extrabold text-[#141B2B]">
                    {c.name}{' '}
                    <span className="text-[10px] font-semibold text-zinc-500">({c.relation})</span>
                  </div>
                  <div className="text-[10px] font-mono text-zinc-500">{c.phone}</div>
                </div>
                <button
                  type="button"
                  onClick={() => handleDeleteContact(c.contact_id)}
                  className="w-8 h-8 rounded-lg bg-red-50 text-[#EE2737] flex items-center justify-center cursor-pointer"
                  title="Hapus kontak"
                >
                  <Trash2 className="w-3.5 h-3.5" />
                </button>
              </div>
            ))}
          </div>

          <form onSubmit={handleAddContact} className="space-y-2 pt-2 border-t border-zinc-100">
            <div className="text-[10px] font-extrabold text-zinc-500 uppercase flex items-center gap-1">
              <UserPlus className="w-3 h-3" /> Tambah Kontak Darurat (Uji Batas 3 Kontak)
            </div>
            <div className="grid grid-cols-2 gap-2">
              <input
                type="text"
                placeholder="Nama lengkap"
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
                className="bg-[#F7F9FA] border border-zinc-200 rounded-xl px-2.5 py-2 text-xs"
              />
              <input
                type="text"
                placeholder="+62 812-..."
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                required
                className="bg-[#F7F9FA] border border-zinc-200 rounded-xl px-2.5 py-2 text-xs"
              />
            </div>
            <div className="flex gap-2">
              <input
                type="text"
                placeholder="Hubungan (mis. Kakak)"
                value={relation}
                onChange={(e) => setRelation(e.target.value)}
                className="flex-1 bg-[#F7F9FA] border border-zinc-200 rounded-xl px-2.5 py-2 text-xs"
              />
              <button
                type="submit"
                className="px-4 py-2 bg-[#00AA13] hover:bg-[#00880C] text-white font-extrabold text-xs rounded-xl flex items-center gap-1 cursor-pointer"
              >
                <Plus className="w-3.5 h-3.5" /> Tambah
              </button>
            </div>
          </form>

          {contactMsg && (
            <div
              className={`text-[11px] font-bold px-3 py-2 rounded-xl border ${
                contactMsg.ok
                  ? 'bg-[#E8F7EA] border-emerald-200 text-[#006E08]'
                  : 'bg-red-50 border-red-200 text-[#EE2737]'
              }`}
            >
              {contactMsg.text}
            </div>
          )}
        </section>

        {/* 2. Satgas GoSafe Alert Tickets */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-2.5">
          <div className="flex items-center justify-between">
            <h2 className="text-xs font-black text-[#141B2B] flex items-center gap-1.5">
              <ShieldAlert className="w-4 h-4 text-[#EE2737]" />
              Tiket Satgas GoSafe ({overview?.recentAlerts.length ?? 0})
            </h2>
            <Link href="/trip?deviation=1" className="text-[10px] font-bold text-[#EE2737] hover:underline">
              Tes SOS →
            </Link>
          </div>
          {overview?.recentAlerts.length ? (
            <div className="space-y-1.5">
              {overview.recentAlerts.slice(0, 4).map((al) => (
                <Link
                  key={al.alert_id}
                  href={al.live_share_url}
                  className="block bg-red-50/60 hover:bg-red-50 border border-red-200 rounded-xl p-2.5 text-[10px]"
                >
                  <div className="flex items-center justify-between font-extrabold">
                    <span className="text-[#EE2737]">
                      {al.satgas_ticket_id} ({al.trigger_type})
                    </span>
                    <span
                      className={`px-1.5 py-0.5 rounded font-mono ${
                        al.status === 'OPEN'
                          ? 'bg-[#EE2737] text-white'
                          : 'bg-emerald-100 text-emerald-800'
                      }`}
                    >
                      {al.status}
                    </span>
                  </div>
                  <div className="font-mono text-[9px] text-zinc-500 truncate mt-0.5">
                    AES-256 Hash: {al.encrypted_audio_hash}
                  </div>
                </Link>
              ))}
            </div>
          ) : (
            <p className="text-[11px] text-zinc-500">
              Belum ada insiden SOS aktif. Gunakan tombol &quot;Tes Deviasi&quot; atau &quot;SOS Bantuan&quot; pada SCR-03/SCR-04.
            </p>
          )}
        </section>

        {/* 3. Feature Flags (ADR-04 Canary Controls) */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-2.5">
          <h2 className="text-xs font-black text-[#141B2B] flex items-center gap-1.5">
            <Flag className="w-4 h-4 text-[#0081A0]" />
            Feature Flags Canary Rollout (ADR-04)
          </h2>
          <div className="space-y-2">
            {(overview?.featureFlags || []).map((flag) => (
              <div
                key={flag.flag_key}
                className="flex items-center justify-between gap-2 bg-[#F7F9FA] px-3 py-2 rounded-xl border border-zinc-200/60"
              >
                <div className="min-w-0">
                  <div className="text-[11px] font-extrabold text-[#141B2B] truncate">
                    {flag.label}
                  </div>
                  <div className="text-[9px] font-mono text-zinc-500">
                    {flag.release_tag} • Canary {flag.rollout_pct}%
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => handleToggleFlag(flag)}
                  className={`w-10 h-5 rounded-full p-0.5 transition-colors shrink-0 cursor-pointer ${
                    flag.enabled ? 'bg-[#00AA13]' : 'bg-zinc-300'
                  }`}
                >
                  <div
                    className={`w-4 h-4 rounded-full bg-white shadow transition-transform ${
                      flag.enabled ? 'translate-x-5' : 'translate-x-0'
                    }`}
                  />
                </button>
              </div>
            ))}
          </div>
        </section>

        {/* 4. 9 UML Entities Live Row Counts */}
        <section className="bg-white rounded-2xl p-4 border border-zinc-200/80 shadow-xs space-y-2.5">
          <h2 className="text-xs font-black text-[#141B2B] flex items-center gap-1.5">
            <Database className="w-4 h-4 text-[#00A88F]" />
            9 Entitas Basis Data PRD (SQLite Live)
          </h2>
          <div className="grid grid-cols-3 gap-1.5">
            {Object.entries(overview?.entityCounts || {}).map(([table, count]) => (
              <div
                key={table}
                className="bg-[#F7F9FA] border border-zinc-200/70 rounded-xl p-2 text-center"
              >
                <div className="text-sm font-black text-[#00AA13] tabular-nums">{count}</div>
                <div className="text-[8px] font-mono text-zinc-600 truncate" title={table}>
                  {table}
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* 5. Kafka Asynchronous Event Bus Log */}
        <section className="bg-slate-900 text-slate-100 rounded-2xl p-4 space-y-2">
          <h2 className="text-xs font-black text-emerald-400 flex items-center gap-1.5">
            <Activity className="w-4 h-4" />
            Log Topik Event Kafka (Section 4.2)
          </h2>
          <div className="space-y-1.5 max-h-48 overflow-y-auto no-scrollbar">
            {(overview?.recentEvents || []).slice(0, 6).map((evt) => (
              <div
                key={evt.event_id}
                className="bg-white/5 border border-white/10 rounded-xl p-2 text-[10px] font-mono"
              >
                <div className="flex items-center justify-between text-sky-300 font-bold">
                  <span>{evt.topic}</span>
                  <span className="text-slate-400 text-[9px]">{evt.producer}</span>
                </div>
                <div className="text-[9px] text-slate-300 truncate mt-0.5">
                  {evt.payload_json}
                </div>
              </div>
            ))}
          </div>
        </section>
      </div>

      <BottomNavbar activeTab="profile" />
    </MobileShell>
  );
}
