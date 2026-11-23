import * as SQLite from 'expo-sqlite';
import type { OfflineOrderQueueItem } from '../models/entities';

let sqliteDb: SQLite.SQLiteDatabase | null = null;

function getNativeSqlite(): SQLite.SQLiteDatabase | null {
  if (sqliteDb) return sqliteDb;
  try {
    const db = SQLite.openDatabaseSync('gojek_mobile_offline.db');
    db.execSync(`
      CREATE TABLE IF NOT EXISTS offline_order_queues (
        queue_id TEXT PRIMARY KEY,
        user_id TEXT NOT NULL,
        idempotency_token TEXT NOT NULL UNIQUE,
        compressed_payload TEXT NOT NULL,
        payload_bytes INTEGER NOT NULL,
        fallback_channel TEXT NOT NULL,
        sync_state TEXT NOT NULL,
        order_id TEXT NOT NULL,
        origin TEXT NOT NULL,
        destination TEXT NOT NULL,
        sms_summary TEXT,
        created_at TEXT NOT NULL
      );
    `);
    sqliteDb = db;
    return db;
  } catch {
    return null;
  }
}

export function persistOfflineQueueItemLocal(item: OfflineOrderQueueItem): void {
  const db = getNativeSqlite();
  if (!db) return;
  try {
    db.runSync(
      `INSERT OR IGNORE INTO offline_order_queues (
        queue_id, user_id, idempotency_token, compressed_payload, payload_bytes,
        fallback_channel, sync_state, order_id, origin, destination, sms_summary, created_at
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      item.queueId,
      item.userId,
      item.idempotencyToken,
      item.compressedPayload,
      item.payloadBytes,
      item.fallbackChannel,
      item.syncState,
      item.orderId,
      item.origin,
      item.destination,
      item.smsSummary,
      item.createdAt
    );
  } catch {
    // Fall back gracefully to Zustand state
  }
}

export function loadOfflineQueueLocal(): OfflineOrderQueueItem[] {
  const db = getNativeSqlite();
  if (!db) return [];
  try {
    const rows = db.getAllSync<Record<string, unknown>>(
      `SELECT * FROM offline_order_queues ORDER BY created_at DESC LIMIT 20`
    );
    return rows.map((r) => ({
      queueId: String(r.queue_id),
      userId: String(r.user_id),
      idempotencyToken: String(r.idempotency_token),
      compressedPayload: String(r.compressed_payload),
      payloadBytes: Number(r.payload_bytes),
      fallbackChannel: r.fallback_channel as 'DATA' | 'SMS',
      syncState: r.sync_state as 'PEND' | 'SYNCED' | 'FAILED',
      orderId: String(r.order_id),
      origin: String(r.origin),
      destination: String(r.destination),
      smsSummary: r.sms_summary ? String(r.sms_summary) : null,
      createdAt: String(r.created_at),
    }));
  } catch {
    return [];
  }
}
