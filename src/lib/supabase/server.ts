import { createServerClient } from '@supabase/ssr';
import { cookies } from 'next/headers';
import { redirect } from 'next/navigation';
import { getSupabaseEnv } from './config';

/**
 * Creates a server-side Supabase client bound to Next.js request cookies.
 * Returns null when Supabase env vars are not yet configured.
 */
export async function createServerSupabaseClient() {
  const { url, key, isConfigured } = getSupabaseEnv();
  if (!isConfigured) return null;

  const cookieStore = await cookies();

  return createServerClient(url, key, {
    cookies: {
      getAll() {
        return cookieStore.getAll();
      },
      setAll(cookiesToSet) {
        try {
          cookiesToSet.forEach(({ name, value, options }) =>
            cookieStore.set(name, value, options)
          );
        } catch {
          // Called from a Server Component where setting cookies is ignored;
          // middleware handles refreshing auth cookies.
        }
      },
    },
  });
}

/**
 * Fast cryptographic JWT validation via getClaims() for Server Components.
 * NEVER uses getSession() for server authorization decisions.
 */
export async function requireServerClaims(redirectTo = '/login') {
  const supabase = await createServerSupabaseClient();
  if (!supabase) return null;

  const { data, error } = await supabase.auth.getClaims();
  if (error || !data?.claims) {
    redirect(redirectTo);
  }
  return data.claims;
}

/**
 * Authoritative Auth server verification via getUser() for sensitive mutations
 * (e.g. billing, SOS contact updates, profile changes, Eco-Points redemption).
 */
export async function getVerifiedServerUser() {
  const supabase = await createServerSupabaseClient();
  if (!supabase) return { configured: false as const, user: null };

  const {
    data: { user },
    error,
  } = await supabase.auth.getUser();

  if (error || !user) {
    return { configured: true as const, user: null };
  }
  return { configured: true as const, user };
}
