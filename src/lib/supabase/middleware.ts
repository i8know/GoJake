import { createServerClient } from '@supabase/ssr';
import { NextResponse, type NextRequest } from 'next/server';
import {
  getSupabaseEnv,
  isPublicApiPath,
  isPublicWebPath,
  sanitizeRedirectPath,
} from './config';

export async function updateSessionAndProtectRoutes(request: NextRequest) {
  const { url, key, isConfigured } = getSupabaseEnv();
  const pathname = request.nextUrl.pathname;

  // In local sandbox mode (before .env.local Supabase keys are added), pass through cleanly
  if (!isConfigured) {
    return NextResponse.next({ request });
  }

  let supabaseResponse = NextResponse.next({ request });

  const supabase = createServerClient(url, key, {
    cookies: {
      getAll() {
        return request.cookies.getAll();
      },
      setAll(cookiesToSet) {
        cookiesToSet.forEach(({ name, value }) => request.cookies.set(name, value));
        supabaseResponse = NextResponse.next({ request });
        cookiesToSet.forEach(({ name, value, options }) =>
          supabaseResponse.cookies.set(name, value, options)
        );
      },
    },
  });

  // Cryptographically verify JWT claims (and refresh expired tokens via cookies)
  // Do NOT use getSession() on the server for authorization decisions.
  const { data, error } = await supabase.auth.getClaims();
  const isAuthenticated = !error && Boolean(data?.claims?.sub);

  const isApiRoute = pathname.startsWith('/api/') || pathname.startsWith('/v2/');

  if (isApiRoute) {
    if (!isAuthenticated && !isPublicApiPath(pathname)) {
      return NextResponse.json(
        { error: 'Autentikasi Supabase diperlukan untuk mengakses endpoint ini.' },
        { status: 401 }
      );
    }
    return supabaseResponse;
  }

  // Redirect already-authenticated users away from /login
  if (isAuthenticated && pathname === '/login') {
    const nextTarget = sanitizeRedirectPath(request.nextUrl.searchParams.get('next'), '/');
    const redirectUrl = request.nextUrl.clone();
    redirectUrl.pathname = nextTarget;
    redirectUrl.search = '';
    return NextResponse.redirect(redirectUrl);
  }

  // Protect all non-public web routes
  if (!isAuthenticated && !isPublicWebPath(pathname)) {
    const loginUrl = request.nextUrl.clone();
    loginUrl.pathname = '/login';
    loginUrl.search = '';
    const requested = `${pathname}${request.nextUrl.search}`;
    if (requested !== '/') {
      loginUrl.searchParams.set('next', requested);
    }
    return NextResponse.redirect(loginUrl);
  }

  return supabaseResponse;
}
