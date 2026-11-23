import 'react-native-url-polyfill/auto';
import { AppState, Platform } from 'react-native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { createClient, type RealtimeChannel, type SupabaseClient } from '@supabase/supabase-js';
import type { SafetyAlert } from '../models/entities';

const SUPABASE_URL = (process.env.EXPO_PUBLIC_SUPABASE_URL || '').trim();
const SUPABASE_KEY = (
  process.env.EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY ||
  process.env.EXPO_PUBLIC_SUPABASE_ANON_KEY ||
  ''
).trim();

export const isSupabaseConfigured =
  Boolean(SUPABASE_URL) &&
  Boolean(SUPABASE_KEY) &&
  !SUPABASE_URL.includes('YOUR_PROJECT_REF') &&
  !SUPABASE_KEY.includes('YOUR_KEY_HERE');

let cachedClient: SupabaseClient | null = null;
let appStateListenerBound = false;

/**
 * Returns a configured Supabase client using AsyncStorage session persistence,
 * publishable key only (NEVER service_role), and AppState foreground token auto-refresh.
 * Returns null in local sandbox mode before EXPO_PUBLIC_SUPABASE_* keys are added.
 */
export function getSupabaseClient(): SupabaseClient | null {
  if (!isSupabaseConfigured) return null;
  if (Platform.OS === 'web' && typeof window === 'undefined') return null;
  if (!cachedClient) {
    cachedClient = createClient(SUPABASE_URL, SUPABASE_KEY, {
      auth: {
        storage: AsyncStorage,
        autoRefreshToken: true,
        persistSession: true,
        detectSessionInUrl: false,
      },
    });
  }

  if (Platform.OS !== 'web' && !appStateListenerBound && cachedClient) {
    appStateListenerBound = true;
    const clientRef = cachedClient;
    AppState.addEventListener('change', (state) => {
      if (state === 'active') {
        void clientRef.auth.startAutoRefresh();
      } else {
        void clientRef.auth.stopAutoRefresh();
      }
    });
  }

  return cachedClient;
}

/**
 * Uploads encrypted AES-256 audio bytes to private Supabase Storage bucket `gosafe-audio`
 * under `<userId>/<alertId>.enc` (protected by RLS INSERT/SELECT/UPDATE policies).
 */
export async function uploadEncryptedAudioToStorage(params: {
  userId: string;
  alertId: string;
  encryptedBytes: Uint8Array;
}): Promise<{ uploaded: boolean; path: string }> {
  const path = `${params.userId}/${params.alertId}.enc`;
  const client = getSupabaseClient();
  if (!client) {
    return { uploaded: false, path };
  }

  const { error } = await client.storage
    .from('gosafe-audio')
    .upload(path, params.encryptedBytes, {
      contentType: 'application/octet-stream',
      upsert: true,
    });

  return { uploaded: !error, path };
}

/**
 * Subscribes to Supabase Realtime changes on `safety_alerts` for Live Guardian (SCR-05).
 */
export function subscribeToGuardianRealtime(
  shareToken: string,
  onAlertUpdate: (payload: Partial<SafetyAlert>) => void
): () => void {
  const client = getSupabaseClient();
  if (!client) return () => {};

  const channel: RealtimeChannel = client
    .channel(`guardian:${shareToken}`)
    .on(
      'postgres_changes',
      {
        event: '*',
        schema: 'public',
        table: 'safety_alerts',
        filter: `share_token=eq.${shareToken}`,
      },
      (payload) => {
        const row = payload.new as Record<string, unknown> | undefined;
        if (!row) return;
        onAlertUpdate({
          status: row.status as SafetyAlert['status'],
          currentLat: Number(row.current_lat),
          currentLng: Number(row.current_lng),
          deviationKm: Number(row.deviation_km ?? 0),
          satgasTicketId: String(row.satgas_ticket_id || ''),
        });
      }
    )
    .subscribe();

  return () => {
    void client.removeChannel(channel);
  };
}
