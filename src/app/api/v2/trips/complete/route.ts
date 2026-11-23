import { NextRequest, NextResponse } from 'next/server';
import { completeTripAndCreditEco } from '@/lib/services';

export const runtime = 'nodejs';

export async function POST(request: NextRequest) {
  try {
    const body = await request.json().catch(() => ({}));
    const result = completeTripAndCreditEco({
      tripId: body.tripId,
      distanceKm: body.distanceKm !== undefined ? Number(body.distanceKm) : 8.4,
      vehiclePower: body.vehiclePower === 'EV' ? 'EV' : 'CARPOOL',
      routeLabel: body.routeLabel,
      finalFare: body.finalFare !== undefined ? Number(body.finalFare) : 24000,
    });
    return NextResponse.json(result, { status: 200 });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal menyelesaikan perjalanan.' },
      { status: 500 }
    );
  }
}
