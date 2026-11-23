import { NextResponse } from 'next/server';
import { getVerifiedServerUser } from '@/lib/supabase/server';

export const runtime = 'nodejs';

export async function GET() {
  const result = await getVerifiedServerUser();
  if (!result.configured) {
    return NextResponse.json({
      configured: false,
      authenticated: false,
      user: null,
    });
  }

  if (!result.user) {
    return NextResponse.json(
      {
        configured: true,
        authenticated: false,
        user: null,
      },
      { status: 401 }
    );
  }

  return NextResponse.json({
    configured: true,
    authenticated: true,
    user: {
      id: result.user.id,
      email: result.user.email,
      fullName:
        (typeof result.user.user_metadata?.full_name === 'string' &&
          result.user.user_metadata.full_name) ||
        result.user.email?.split('@')[0] ||
        'Pengguna Gojek',
    },
  });
}
