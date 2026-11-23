import { NextRequest, NextResponse } from 'next/server';
import { redeemEcoPoints } from '@/lib/services';

export const runtime = 'nodejs';

export async function POST(request: NextRequest) {
  try {
    const body = await request.json();
    const idempotencyKey =
      request.headers.get('idempotency-key') ||
      request.headers.get('Idempotency-Key') ||
      body.idempotencyKey ||
      '';

    const result = redeemEcoPoints({
      idempotencyKey,
      rewardId: String(body.rewardId || ''),
      pointsRequired: body.pointsRequired !== undefined ? Number(body.pointsRequired) : undefined,
    });

    if ('error' in result) {
      return NextResponse.json({ error: result.error }, { status: result.status });
    }

    return NextResponse.json(result.data, { status: 200 });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal menukarkan Eco-Points.' },
      { status: 500 }
    );
  }
}
