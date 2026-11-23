import { NextRequest, NextResponse } from 'next/server';
import { evaluateGpsTelemetry } from '@/lib/services';

export const runtime = 'nodejs';

export async function POST(request: NextRequest) {
  try {
    const body = await request.json();
    const result = evaluateGpsTelemetry({
      tripId: body.tripId,
      lat: Number(body.lat ?? -6.2441),
      lng: Number(body.lng ?? 106.8005),
      speedKmh: Number(body.speedKmh ?? 38),
      deviationKm: Number(body.deviationKm ?? 0),
      unplannedStopMinutes: Number(body.unplannedStopMinutes ?? 0),
    });
    return NextResponse.json(result, { status: 200 });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal memproses telemetri GPS.' },
      { status: 500 }
    );
  }
}
