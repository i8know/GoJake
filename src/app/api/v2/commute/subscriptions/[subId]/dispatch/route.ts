import { NextRequest, NextResponse } from 'next/server';
import { dispatchScheduledCommute } from '@/lib/services';

export const runtime = 'nodejs';

export async function POST(
  request: NextRequest,
  context: { params: Promise<{ subId: string }> }
) {
  try {
    const { subId } = await context.params;
    const body = await request.json().catch(() => ({}));

    const result = dispatchScheduledCommute(
      subId,
      body.slotKey,
      body.liveSurgeFare !== undefined ? Number(body.liveSurgeFare) : 36000
    );

    if ('error' in result) {
      return NextResponse.json({ error: result.error }, { status: result.status });
    }

    return NextResponse.json(result.data, { status: result.status });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal menjalankan jadwal cron komuter.' },
      { status: 500 }
    );
  }
}
