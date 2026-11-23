import { NextRequest, NextResponse } from 'next/server';
import { triggerSafetySos } from '@/lib/services';

export const runtime = 'nodejs';

export async function POST(request: NextRequest) {
  try {
    const body = await request.json().catch(() => ({}));
    const result = triggerSafetySos({
      tripId: body.tripId,
      triggerType: body.triggerType || 'SOS',
      currentLat: body.currentLat !== undefined ? Number(body.currentLat) : undefined,
      currentLng: body.currentLng !== undefined ? Number(body.currentLng) : undefined,
      audioCipherHash: body.audioCipherHash,
      deviationKm: body.deviationKm !== undefined ? Number(body.deviationKm) : undefined,
    });

    return NextResponse.json(result, {
      status: 201,
      headers: {
        'X-GoSafe-SLA-Ms': String(result.responseMs),
      },
    });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal memicu GoSafe SOS.' },
      { status: 500 }
    );
  }
}
