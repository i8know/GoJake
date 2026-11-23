import { redirect } from 'next/navigation';
import { DEFAULT_GUARDIAN_TOKEN } from '@/lib/db';

export default function GoSafeGuardianShortcutPage() {
  redirect(`/guardian/${DEFAULT_GUARDIAN_TOKEN}`);
}
