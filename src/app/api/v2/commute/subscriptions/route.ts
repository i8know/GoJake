import { NextRequest, NextResponse } from 'next/server';
import { createSubscription, listDrivers, listSubscriptions } from '@/lib/services';

export const runtime = 'nodejs';

export async function GET() {
  const subscriptions = listSubscriptions();
  const drivers = listDrivers(false);
  return NextResponse.json({ subscriptions, drivers });
}

export async function POST(request: NextRequest) {
  try {
    const body = await request.json();
    const result = createSubscription({
      packageName: body.packageName,
      scheduleCron: body.scheduleCron || '30 7 * * 1-5',
      fixedFareCap: Number(body.fixedFareCap ?? 22000),
      waypoints: Array.isArray(body.waypoints) ? body.waypoints : [],
      preferredDriverId: body.preferredDriverId ?? null,
      validUntil: body.validUntil || '2026-12-31',
    });

    if ('error' in result) {
      return NextResponse.json({ error: result.error }, { status: result.status });
    }

    return NextResponse.json(result.data, { status: 201 });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal membuat langganan GoCommute.' },
      { status: 500 }
    );
  }
}
