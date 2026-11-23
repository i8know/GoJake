import { NextRequest, NextResponse } from 'next/server';
import { getActiveCarpoolStatus, matchCarpool } from '@/lib/services';

export const runtime = 'nodejs';

export async function GET() {
  const status = getActiveCarpoolStatus();
  return NextResponse.json({ activeCarpool: status });
}

export async function POST(request: NextRequest) {
  try {
    const body = await request.json();
    const result = matchCarpool({
      origin: body.origin || 'Jl. Fatmawati Raya No. 42 (Rumah)',
      destination: body.destination || 'SCBD Tower 2, Sudirman (Kantor)',
      passengerCount: Number(body.passengerCount ?? 1),
      isEVOnly: Boolean(body.isEVOnly),
      simulateNoMatch: Boolean(body.simulateNoMatch),
    });

    return NextResponse.json(result, { status: 200 });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal mencocokkan koridor carpool.' },
      { status: 500 }
    );
  }
}
