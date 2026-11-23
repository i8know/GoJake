import { NextRequest, NextResponse } from 'next/server';
import { getGuardianSession, resolveSafetyAlert } from '@/lib/services';

export const runtime = 'nodejs';

export async function GET(
  _request: NextRequest,
  context: { params: Promise<{ shareToken: string }> }
) {
  const { shareToken } = await context.params;
  const session = getGuardianSession(shareToken);
  if (!session) {
    return NextResponse.json({ error: 'Token Live Guardian tidak valid atau kedaluwarsa.' }, { status: 404 });
  }
  return NextResponse.json(session, { status: 200 });
}

export async function PATCH(
  request: NextRequest,
  context: { params: Promise<{ shareToken: string }> }
) {
  const { shareToken } = await context.params;
  const body = await request.json().catch(() => ({}));
  if (body.action === 'RESOLVE') {
    const res = resolveSafetyAlert(shareToken);
    return NextResponse.json(res, { status: 200 });
  }
  return NextResponse.json({ error: 'Aksi tidak dikenali.' }, { status: 400 });
}
