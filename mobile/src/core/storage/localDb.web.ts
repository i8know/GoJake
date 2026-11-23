import type { OfflineOrderQueueItem } from '../models/entities';

const STORAGE_KEY = 'gojek_mobile_offline_order_queues_v1';

export function persistOfflineQueueItemLocal(item: OfflineOrderQueueItem): void {
  if (typeof window === 'undefined' || !window.localStorage) return;
  try {
    const existing = loadOfflineQueueLocal();
    if (existing.some((x) => x.idempotencyToken === item.idempotencyToken)) return;
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify([item, ...existing].slice(0, 20)));
  } catch {
    // ignore storage quota errors on web
  }
}

export function loadOfflineQueueLocal(): OfflineOrderQueueItem[] {
  if (typeof window === 'undefined' || !window.localStorage) return [];
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? (parsed as OfflineOrderQueueItem[]) : [];
  } catch {
    return [];
  }
}
