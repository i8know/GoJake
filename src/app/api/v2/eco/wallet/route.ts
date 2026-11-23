import { NextResponse } from 'next/server';
import { getEcoWallet } from '@/lib/services';

export const runtime = 'nodejs';

export async function GET() {
  const wallet = getEcoWallet();
  return NextResponse.json(wallet, { status: 200 });
}
