import { NextRequest, NextResponse } from 'next/server';
import {
  addEmergencyContact,
  deleteEmergencyContact,
  listEmergencyContacts,
} from '@/lib/services';

export const runtime = 'nodejs';

export async function GET() {
  const contacts = listEmergencyContacts();
  return NextResponse.json({ contacts, maxAllowed: 3 });
}

export async function POST(request: NextRequest) {
  try {
    const body = await request.json();
    const result = addEmergencyContact({
      name: String(body.name || ''),
      phone: String(body.phone || ''),
      relation: body.relation ? String(body.relation) : 'Keluarga',
    });

    if ('error' in result) {
      return NextResponse.json({ error: result.error }, { status: result.status });
    }

    return NextResponse.json(result.data, { status: 201 });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal menambah kontak darurat.' },
      { status: 500 }
    );
  }
}

export async function DELETE(request: NextRequest) {
  try {
    const { searchParams } = new URL(request.url);
    const contactId = searchParams.get('contactId') || '';
    if (!contactId) {
      return NextResponse.json({ error: 'Parameter contactId wajib diisi.' }, { status: 400 });
    }
    const result = deleteEmergencyContact(contactId);
    if ('error' in result) {
      return NextResponse.json({ error: result.error }, { status: result.status });
    }
    return NextResponse.json(result, { status: 200 });
  } catch (err) {
    return NextResponse.json(
      { error: err instanceof Error ? err.message : 'Gagal menghapus kontak darurat.' },
      { status: 500 }
    );
  }
}
