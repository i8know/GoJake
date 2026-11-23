import { createBrowserClient } from '@supabase/ssr';
import { getSupabaseEnv } from './config';

/**
 * Creates a browser Supabase client using public URL + publishable key.
 * Returns null if Supabase env vars have not been configured yet.
 */
export function createBrowserSupabaseClient() {
  const { url, key, isConfigured } = getSupabaseEnv();
  if (!isConfigured) return null;
  return createBrowserClient(url, key);
}
