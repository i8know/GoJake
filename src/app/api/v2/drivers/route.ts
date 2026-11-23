import { NextRequest, NextResponse } from 'next/server';
import { listDrivers } from '@/lib/services';

export const runtime = 'nodejs';

export async function GET(request: NextRequest) {
  const { searchParams } = new URL(request.url);
  const evOnly = searchParams.get('evOnly') === 'true' || searchParams.get('evOnly') === '1';
  const drivers = listDrivers(evOnly);
  return NextResponse.json({ drivers, evOnly });
}
