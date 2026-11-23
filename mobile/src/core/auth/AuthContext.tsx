import React, { createContext, useContext, useEffect, useState } from 'react';
import type { Session, User } from '@supabase/supabase-js';
import { getSupabaseClient, isSupabaseConfigured } from '../supabase/client';

/**
 * Routes accessible without authentication on mobile:
 * - login: Supabase Auth sign-in/sign-up screen
 * - guardian: FR-13 public time-limited Live Guardian deep link
 * - offline-mode: FR-17 emergency low-signal / SMS fallback screen
 */
export function isPublicMobileRoute(firstSegment: string | undefined): boolean {
  return (
    firstSegment === 'login' ||
    firstSegment === 'guardian' ||
    firstSegment === 'offline-mode'
  );
}

interface AuthActionResult {
  ok: boolean;
  message?: string;
  error?: string;
}

interface AuthContextValue {
  session: Session | null;
  user: User | null;
  isLoading: boolean;
  isSupabaseReady: boolean;
  isSandboxSignedIn: boolean;
  isAuthenticated: boolean;
  signInWithPassword: (email: string, password: string) => Promise<AuthActionResult>;
  signUpWithEmail: (email: string, password: string, fullName: string) => Promise<AuthActionResult>;
  signInWithOtp: (email: string) => Promise<AuthActionResult>;
  enterSandboxMode: () => void;
  signOut: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [session, setSession] = useState<Session | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  // When Supabase env keys aren't configured yet, default sandbox to signed-in so local Expo dev opens smoothly,
  // while still letting the developer test Sign Out -> /login -> Sandbox Sign In!
  const [isSandboxSignedIn, setIsSandboxSignedIn] = useState(!isSupabaseConfigured);

  useEffect(() => {
    const client = getSupabaseClient();
    if (!client) {
      setIsLoading(false);
      return;
    }

    let mounted = true;

    client.auth
      .getSession()
      .then(({ data }) => {
        if (!mounted) return;
        setSession(data.session ?? null);
        setIsLoading(false);
      })
      .catch(() => {
        if (!mounted) return;
        setSession(null);
        setIsLoading(false);
      });

    const {
      data: { subscription },
    } = client.auth.onAuthStateChange((_event, nextSession) => {
      if (!mounted) return;
      setSession(nextSession ?? null);
    });

    return () => {
      mounted = false;
      subscription.unsubscribe();
    };
  }, []);

  const signInWithPassword = async (email: string, password: string): Promise<AuthActionResult> => {
    const client = getSupabaseClient();
    if (!client) {
      return {
        ok: false,
        error: 'Isi EXPO_PUBLIC_SUPABASE_URL & EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY di mobile/.env terlebih dahulu.',
      };
    }
    const { error } = await client.auth.signInWithPassword({
      email: email.trim(),
      password,
    });
    if (error) return { ok: false, error: error.message };
    return { ok: true };
  };

  const signUpWithEmail = async (
    email: string,
    password: string,
    fullName: string
  ): Promise<AuthActionResult> => {
    const client = getSupabaseClient();
    if (!client) {
      return {
        ok: false,
        error: 'Isi EXPO_PUBLIC_SUPABASE_URL & EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY di mobile/.env terlebih dahulu.',
      };
    }
    const { data, error } = await client.auth.signUp({
      email: email.trim(),
      password,
      options: {
        data: { full_name: fullName.trim() || email.split('@')[0] },
      },
    });
    if (error) return { ok: false, error: error.message };
    if (!data.session) {
      return {
        ok: true,
        message: 'Pendaftaran berhasil! Cek email Anda untuk mengonfirmasi akun sebelum masuk.',
      };
    }
    return { ok: true };
  };

  const signInWithOtp = async (email: string): Promise<AuthActionResult> => {
    const client = getSupabaseClient();
    if (!client) {
      return {
        ok: false,
        error: 'Isi EXPO_PUBLIC_SUPABASE_URL & EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY di mobile/.env terlebih dahulu.',
      };
    }
    const { error } = await client.auth.signInWithOtp({
      email: email.trim(),
    });
    if (error) return { ok: false, error: error.message };
    return {
      ok: true,
      message: `Tautan / kode OTP login dikirim ke ${email.trim()}.`,
    };
  };

  const enterSandboxMode = () => {
    if (!isSupabaseConfigured) {
      setIsSandboxSignedIn(true);
    }
  };

  const signOut = async () => {
    const client = getSupabaseClient();
    if (client) {
      await client.auth.signOut();
      setSession(null);
    } else {
      setIsSandboxSignedIn(false);
    }
  };

  const isAuthenticated = isSupabaseConfigured ? Boolean(session) : isSandboxSignedIn;

  return (
    <AuthContext.Provider
      value={{
        session,
        user: session?.user ?? null,
        isLoading,
        isSupabaseReady: isSupabaseConfigured,
        isSandboxSignedIn,
        isAuthenticated,
        signInWithPassword,
        signUpWithEmail,
        signInWithOtp,
        enterSandboxMode,
        signOut,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used inside <AuthProvider>');
  }
  return ctx;
}
