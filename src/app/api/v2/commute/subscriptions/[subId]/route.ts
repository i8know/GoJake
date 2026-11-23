import { NextRequest, NextResponse } from 'next/server';
import { updateSubscription } from '@/lib/services';

export const runtime = 'nodejs';

export async function PATCH(
  request: NextRequest,
  context: { params: Promise<{ subId: string }> }
) {
  try {
    const { subId } = await context.params;
    const body = await request.json();

    const result = updateSubscription(subId, {
      status: body.status,
      preferredDriverId: body.preferredDriverId,
      fixedFareCap: body.fixedFareCap !== undefined ? Number(body.fixedFareCap) : undefined,
      scheduleCron: body.scheduleCron,
      autoRenew: body.autoRenew,
      waypoints: body.waypoints,
    });

    if ('error' in result) {
      return NextResponse.json({ error: result.error }, { status: result.status });
    }

    return NextResponse.json(result.data, { status: 200 });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal memperbarui langganan.' },
      { status: 500 }
    );
  }
}
