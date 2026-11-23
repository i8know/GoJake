import { NextRequest, NextResponse } from 'next/server';
import { getSystemOverview, toggleFeatureFlag } from '@/lib/services';

export const runtime = 'nodejs';

export async function GET() {
  const overview = getSystemOverview();
  return NextResponse.json(overview, { status: 200 });
}

export async function PATCH(request: NextRequest) {
  try {
    const body = await request.json();
    const updated = toggleFeatureFlag(String(body.flagKey || ''), Boolean(body.enabled));
    return NextResponse.json({ flag: updated }, { status: 200 });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal memperbarui feature flag.' },
      { status: 500 }
    );
  }
}
