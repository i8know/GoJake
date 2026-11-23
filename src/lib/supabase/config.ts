/**
 * Shared Supabase Auth configuration & route protection rules for Next.js App Router.
 * Uses publishable key (with legacy anon key fallback) — NEVER service_role.
 */

export function getSupabaseEnv() {
  const url = (process.env.NEXT_PUBLIC_SUPABASE_URL || '').trim();
  const key = (
    process.env.NEXT_PUBLIC_SUPABASE_PUBLISHABLE_KEY ||
    process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY ||
    ''
  ).trim();

  const isConfigured =
    Boolean(url) &&
    Boolean(key) &&
    !url.includes('YOUR_PROJECT_REF') &&
    !key.includes('YOUR_KEY_HERE');

  return { url, key, isConfigured };
}

/**
 * Web pages accessible without a Supabase session:
 * - Auth flows (/login, /auth/*)
 * - FR-13 Live Guardian time-limited emergency link (/guardian/*, /gosafe-guardian)
 * - FR-17 Emergency Low-Signal / Offline SMS Fallback (/offline-mode)
 */
export function isPublicWebPath(pathname: string): boolean {
  if (
    pathname === '/login' ||
    pathname.startsWith('/auth/') ||
    pathname === '/auth' ||
    pathname.startsWith('/guardian/') ||
    pathname === '/gosafe-guardian' ||
    pathname === '/offline-mode'
  ) {
    return true;
  }
  return false;
}

/**
 * API routes accessible without a Supabase session:
 * - Public time-limited Live Guardian token endpoint (FR-13)
 * - Emergency Offline SMS Fallback sync endpoint (FR-17)
 * - Auth endpoints (/api/auth/*)
 */
export function isPublicApiPath(pathname: string): boolean {
  return (
    pathname.startsWith('/api/auth') ||
    pathname.startsWith('/api/v2/safety/guardian/') ||
    pathname.startsWith('/v2/safety/guardian/') ||
    pathname === '/api/v2/orders/offline-sync' ||
    pathname === '/v2/orders/offline-sync'
  );
}

/**
 * Prevents open-redirect attacks by only allowing relative single-slash internal paths.
 */
export function sanitizeRedirectPath(nextPath: string | null | undefined, fallback = '/'): string {
  if (!nextPath) return fallback;
  const trimmed = nextPath.trim();
  if (!trimmed.startsWith('/') || trimmed.startsWith('//') || trimmed.startsWith('/\\')) {
    return fallback;
  }
  if (trimmed === '/login' || trimmed.startsWith('/login?')) {
    return fallback;
  }
  return trimmed;
}
