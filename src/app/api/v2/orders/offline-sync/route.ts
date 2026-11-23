import { NextRequest, NextResponse } from 'next/server';
import { listOfflineQueue, syncOfflineOrder } from '@/lib/services';

export const runtime = 'nodejs';

export async function GET() {
  const queues = listOfflineQueue();
  return NextResponse.json({ queues });
}

export async function POST(request: NextRequest) {
  try {
    const rawBody = await request.text();
    const rawBytes = Buffer.byteLength(rawBody, 'utf8');
    if (rawBytes >= 51200) {
      return NextResponse.json(
        { error: `Payload mentah (${rawBytes} bytes) melebihi batas Mode Ringan 50 KB.` },
        { status: 413 }
      );
    }

    const body = rawBody ? JSON.parse(rawBody) : {};
    const headerKey =
      request.headers.get('idempotency-key') ||
      request.headers.get('Idempotency-Key') ||
      body.idempotencyToken ||
      '';

    const result = syncOfflineOrder({
      idempotencyKey: headerKey,
      origin: body.origin || 'Stasiun Sudirman',
      destination: body.destination || 'Kantor SCBD Tower 2',
      serviceType: body.serviceType || 'GoRide',
      estimatedFare: Number(body.estimatedFare ?? 18000),
      networkMode: body.networkMode || '2G',
      phone: body.phone,
      rawPayloadSizeOverride: body.rawPayloadSizeOverride,
    });

    if ('error' in result) {
      return NextResponse.json({ error: result.error }, { status: result.status });
    }

    return NextResponse.json(result.data, {
      status: result.status,
      headers: {
        'X-Offline-Payload-Bytes': String(result.data.payloadBytes),
        'X-Idempotent-Replay': String(result.data.deduplicated),
      },
    });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal memproses offline-sync.' },
      { status: 500 }
    );
  }
}
