import crypto from 'node:crypto';
import zlib from 'node:zlib';
import {
  DEFAULT_GUARDIAN_TOKEN,
  DEFAULT_TRIP_ID,
  DEFAULT_USER_ID,
  DEFAULT_USER_NAME,
  DEFAULT_USER_PHONE,
  ECO_REWARDS_CATALOG,
  getDb,
} from './db';
import { encryptAudioChunkAes256, maskPhoneNumber } from './crypto';
import type {
  CommuteSubStatus,
  DriverRecord,
  EcoTripRecord,
  EmergencyContactRecord,
  EventLogRecord,
  FallbackChannel,
  MultiStopWaypointRecord,
  SafetyAlertRecord,
  SafetyTriggerType,
  VehiclePower,
} from './types';

function emitKafkaEvent(
  topic: EventLogRecord['topic'],
  producer: string,
  consumers: string,
  payload: Record<string, unknown>
): void {
  const db = getDb();
  db.prepare(`
    INSERT INTO event_logs (event_id, topic, producer, consumers, payload_json)
    VALUES (?, ?, ?, ?, ?)
  `).run(
    `evt-${crypto.randomUUID().slice(0, 8)}`,
    topic,
    producer,
    consumers,
    JSON.stringify(payload)
  );
}

// ============================================================================
// FR-17: OFFLINE SYNC GATEWAY (POST /v2/orders/offline-sync)
// ============================================================================
export interface OfflineSyncInput {
  idempotencyKey: string;
  userId?: string;
  origin: string;
  destination: string;
  serviceType?: string;
  estimatedFare?: number;
  networkMode?: '2G' | 'EDGE' | 'OFFLINE' | 'ONLINE';
  phone?: string;
  rawPayloadSizeOverride?: number;
}

export function syncOfflineOrder(input: OfflineSyncInput) {
  const db = getDb();
  const userId = input.userId || DEFAULT_USER_ID;
  const idempotencyToken = input.idempotencyKey.trim();

  if (!idempotencyToken || idempotencyToken.length > 64) {
    return { status: 400 as const, error: 'Idempotency-Key wajib diisi (maks 64 karakter).' };
  }

  const compactPayload = {
    u: userId,
    o: input.origin,
    d: input.destination,
    s: input.serviceType || 'GoRide',
    f: input.estimatedFare ?? 18000,
    n: input.networkMode || '2G',
  };

  const jsonBuffer = Buffer.from(JSON.stringify(compactPayload), 'utf8');
  const gzipped = zlib.gzipSync(jsonBuffer);
  const effectiveBytes = input.rawPayloadSizeOverride ?? gzipped.byteLength;

  // Enforce PRD FR-17: Mode Ringan payload MUST be < 50 KB (51,200 bytes)
  if (effectiveBytes >= 51200) {
    return {
      status: 413 as const,
      error: `Ukuran payload (${effectiveBytes} bytes) melebihi batas Mode Sinyal Lemah 50 KB.`,
    };
  }

  // Deduplication check via UNIQUE idempotency_token
  const existing = db
    .prepare(
      `SELECT queue_id, order_id, sync_state, fallback_channel, payload_bytes, sms_summary, created_at
       FROM offline_order_queues WHERE idempotency_token = ?`
    )
    .get(idempotencyToken) as
    | {
        queue_id: string;
        order_id: string;
        sync_state: 'PEND' | 'SYNCED' | 'FAILED';
        fallback_channel: FallbackChannel;
        payload_bytes: number;
        sms_summary: string | null;
        created_at: string;
      }
    | undefined;

  if (existing) {
    return {
      status: 200 as const,
      data: {
        queueId: existing.queue_id,
        orderId: existing.order_id,
        idempotencyToken,
        syncState: existing.sync_state,
        fallbackChannel: existing.fallback_channel,
        smsFallbackTriggered: existing.fallback_channel === 'SMS',
        deduplicated: true,
        payloadBytes: existing.payload_bytes,
        smsReceipt: existing.sms_summary,
        createdAt: existing.created_at,
      },
    };
  }

  const queueId = `q-${crypto.randomUUID().slice(0, 8)}`;
  const orderId = `ORD-LITE-${crypto.randomInt(10000, 99999)}`;
  const isOfflineOr2G =
    input.networkMode === 'OFFLINE' ||
    input.networkMode === '2G' ||
    input.networkMode === 'EDGE';
  const fallbackChannel: FallbackChannel = isOfflineOr2G ? 'SMS' : 'DATA';
  const syncState = isOfflineOr2G ? 'SYNCED' : 'SYNCED';

  const driver = db
    .prepare(`SELECT name, vehicle_plate FROM drivers WHERE driver_id = 'drv-ev-002' LIMIT 1`)
    .get() as { name: string; vehicle_plate: string } | undefined;

  const driverName = driver?.name || 'Bagus Pratama';
  const vehiclePlate = driver?.vehicle_plate || 'B 4108 EVR';
  const etaMinutes = 4;

  const smsSummary = isOfflineOr2G
    ? `[GOJEK SMS 3456] Order ${orderId} TERKONFIRMASI. Driver: ${driverName} (${vehiclePlate}), ETA ${etaMinutes} mnt. Rute: ${input.origin} -> ${input.destination}. Token: ${idempotencyToken}`
    : null;

  db.prepare(`
    INSERT INTO offline_order_queues (
      queue_id, user_id, idempotency_token, compressed_payload,
      payload_bytes, fallback_channel, sync_state, order_id, sms_summary
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    queueId,
    userId,
    idempotencyToken,
    gzipped,
    effectiveBytes,
    fallbackChannel,
    syncState,
    orderId,
    smsSummary
  );

  if (isOfflineOr2G) {
    emitKafkaEvent('order.offline.fallback', 'Offline Sync Gateway', 'SMS Gateway Adapter', {
      queueId,
      orderId,
      idempotencyToken,
      phone: maskPhoneNumber(input.phone || DEFAULT_USER_PHONE),
      driverName,
      vehiclePlate,
      etaMinutes,
      payloadBytes: effectiveBytes,
    });
  }

  return {
    status: 202 as const,
    data: {
      queueId,
      orderId,
      idempotencyToken,
      syncState,
      fallbackChannel,
      smsFallbackTriggered: isOfflineOr2G,
      deduplicated: false,
      payloadBytes: effectiveBytes,
      smsReceipt: smsSummary,
      driver: {
        name: driverName,
        vehiclePlate,
        etaMinutes,
      },
    },
  };
}

export function listOfflineQueue(userId = DEFAULT_USER_ID) {
  const db = getDb();
  return db
    .prepare(
      `SELECT queue_id, order_id, idempotency_token, payload_bytes, fallback_channel, sync_state, sms_summary, created_at
       FROM offline_order_queues
       WHERE user_id = ?
       ORDER BY created_at DESC
       LIMIT 10`
    )
    .all(userId);
}

// ============================================================================
// FR-14: CARPOOL MATCHING ENGINE (POST /v2/carpool/match)
// ============================================================================
export interface CarpoolMatchInput {
  origin: string;
  destination: string;
  passengerCount?: number;
  isEVOnly?: boolean;
  simulateNoMatch?: boolean;
  userId?: string;
}

export function matchCarpool(input: CarpoolMatchInput) {
  const db = getDb();
  const userId = input.userId || DEFAULT_USER_ID;
  const passengerCount = Math.max(1, Math.min(2, input.passengerCount ?? 1));
  const isEVOnly = Boolean(input.isEVOnly);

  // FR-14 rule: If no corridor match within 45s, offer quick fallback to regular GoCar
  if (input.simulateNoMatch) {
    return {
      matched: false,
      timeoutSeconds: 45,
      message: 'Belum ditemukan rekan searah dalam 45 detik. Beralih cepat ke GoCar reguler?',
      fallbackService: {
        serviceId: isEVOnly ? 'gocar_ev' : 'gocar',
        name: isEVOnly ? 'GoCar EV Reguler' : 'GoCar Reguler',
        regularFare: isEVOnly ? 45000 : 40000,
        etaMinutes: 5,
      },
    };
  }

  // Pick pool matching EV filter
  const pool = db
    .prepare(
      `SELECT p.*, d.name as driver_name, d.initials as driver_initials, d.rating as driver_rating,
              d.vehicle_model, d.vehicle_plate, d.vehicle_type
       FROM carpool_pools p
       JOIN drivers d ON d.driver_id = p.driver_id
       WHERE p.status = 'OPEN' AND (? = 0 OR d.vehicle_type = 'EV')
       ORDER BY p.created_at ASC
       LIMIT 1`
    )
    .get(isEVOnly ? 1 : 0) as
    | {
        pool_id: string;
        driver_id: string;
        corridor_polyline: string;
        max_seats: number;
        max_detour_min: number;
        is_ev: number;
        driver_name: string;
        driver_initials: string;
        driver_rating: number;
        vehicle_model: string;
        vehicle_plate: string;
        vehicle_type: 'EV' | 'ICE';
      }
    | undefined;

  if (!pool) {
    return {
      matched: false,
      timeoutSeconds: 45,
      message: 'Tidak ada koridor pool terbuka saat ini.',
      fallbackService: {
        serviceId: isEVOnly ? 'gocar_ev' : 'gocar',
        name: isEVOnly ? 'GoCar EV Reguler' : 'GoCar Reguler',
        regularFare: 42000,
        etaMinutes: 6,
      },
    };
  }

  const existingBookings = db
    .prepare(
      `SELECT booking_id, passenger_id, passenger_alias, origin_label, destination_label, pickup_seq, estimated_detour_min
       FROM carpool_bookings WHERE pool_id = ? ORDER BY pickup_seq ASC`
    )
    .all(pool.pool_id) as Array<{
    booking_id: string;
    passenger_id: string;
    passenger_alias: string;
    origin_label: string;
    destination_label: string;
    pickup_seq: number;
    estimated_detour_min: number;
  }>;

  const coRider = existingBookings.find((b) => b.passenger_id !== userId) || existingBookings[0];
  const regularFare = isEVOnly ? 45000 : 40000;
  // FR-14: Discount strictly within 30% - 40%
  const discountPct = isEVOnly ? 36 : 40;
  const splitFare = Math.round(regularFare * (1 - discountPct / 100));
  // FR-14: Detour strictly <= 10 minutes
  const estimatedDetourMin = Math.min(pool.max_detour_min, isEVOnly ? 5 : 6);
  const detourKm = isEVOnly ? 0.9 : 1.1;

  // Check if user already booked this pool; otherwise insert booking
  let userBooking = existingBookings.find((b) => b.passenger_id === userId);
  const seatsFilled = Math.min(
    pool.max_seats,
    (userBooking ? existingBookings.length : existingBookings.length + passengerCount)
  );

  let bookingId = userBooking?.booking_id;
  if (!userBooking) {
    bookingId = `bkg-${crypto.randomUUID().slice(0, 8)}`;
    db.prepare(`
      INSERT INTO carpool_bookings (
        booking_id, pool_id, passenger_id, passenger_alias, origin_label,
        destination_label, regular_fare, discount_pct, split_fare, pickup_seq, estimated_detour_min
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    `).run(
      bookingId,
      pool.pool_id,
      userId,
      'Siska S.',
      input.origin,
      input.destination,
      regularFare,
      discountPct,
      splitFare,
      1,
      estimatedDetourMin
    );
  }

  // Update active trip record so SCR-07 / SCR-10 reflect latest match
  db.prepare(`
    UPDATE trips
    SET driver_id = ?, service_type = ?, vehicle_power = ?, origin_label = ?, destination_label = ?,
        regular_fare = ?, final_fare = ?, discount_pct = ?, status = 'ON_TRIP'
    WHERE trip_id = ?
  `).run(
    pool.driver_id,
    isEVOnly ? 'GoBareng EV' : 'GoBareng',
    isEVOnly ? 'EV' : 'CARPOOL',
    input.origin,
    input.destination,
    regularFare,
    splitFare,
    discountPct,
    DEFAULT_TRIP_ID
  );

  return {
    matched: true,
    poolId: pool.pool_id,
    bookingId,
    regularFare,
    splitFare,
    discountPct,
    estimatedDetourMin,
    detourKm,
    seatsFilled,
    maxSeats: pool.max_seats,
    corridorMatchPct: isEVOnly ? 96 : 94,
    isEV: pool.vehicle_type === 'EV',
    // Privacy rule: only masked alias, NEVER full name or phone number
    coRider: {
      alias: coRider?.passenger_alias || 'Rian P.',
      pickupLabel: coRider?.origin_label || 'Lobi Menara Palma',
      destinationLabel: coRider?.destination_label || 'Gedung Bursa Efek (SCBD)',
      verified: true,
    },
    driver: {
      driverId: pool.driver_id,
      name: pool.driver_name,
      initials: pool.driver_initials,
      rating: pool.driver_rating,
      vehicleModel: pool.vehicle_model,
      vehiclePlate: pool.vehicle_plate,
      vehicleType: pool.vehicle_type,
    },
    pickupSequence: [
      { seq: 1, label: 'Jemput Anda (Siska)', address: input.origin, status: 'DONE', eta: '08:24 WIB' },
      {
        seq: 2,
        label: `Jemput Rekan (${coRider?.passenger_alias || 'Rian P.'})`,
        address: coRider?.origin_label || 'Lobi Menara Palma',
        status: 'ACTIVE',
        eta: '~3 mnt lagi',
      },
      {
        seq: 3,
        label: `Tujuan Bersama: ${input.destination}`,
        address: 'Pemberhentian Terakhir',
        status: 'UPCOMING',
        eta: 'Est. 08:48 WIB',
      },
    ],
  };
}

export function getActiveCarpoolStatus() {
  const db = getDb();
  const pool = db
    .prepare(
      `SELECT p.*, d.name as driver_name, d.initials as driver_initials, d.rating as driver_rating,
              d.vehicle_model, d.vehicle_plate, d.vehicle_type
       FROM carpool_pools p
       JOIN drivers d ON d.driver_id = p.driver_id
       ORDER BY p.created_at ASC
       LIMIT 1`
    )
    .get() as Record<string, unknown> | undefined;

  if (!pool) return null;

  const bookings = db
    .prepare(
      `SELECT booking_id, passenger_alias, origin_label, destination_label, regular_fare, discount_pct, split_fare, pickup_seq, estimated_detour_min
       FROM carpool_bookings WHERE pool_id = ? ORDER BY pickup_seq ASC`
    )
    .all(pool.pool_id as string);

  return { pool, bookings };
}

// ============================================================================
// FR-15: SUBSCRIPTION SERVICE (GoCommute & Multi-Stop)
// ============================================================================
export function listDrivers(isEVOnly = false): DriverRecord[] {
  const db = getDb();
  if (isEVOnly) {
    return db
      .prepare(`SELECT * FROM drivers WHERE vehicle_type = 'EV' ORDER BY rating DESC, distance_km ASC`)
      .all() as unknown as DriverRecord[];
  }
  return db
    .prepare(`SELECT * FROM drivers ORDER BY rating DESC, distance_km ASC`)
    .all() as unknown as DriverRecord[];
}

function computeNextScheduledRun(scheduleCron: string): string {
  const parts = scheduleCron.trim().split(/\s+/);
  const minute = Number(parts[0] || 30);
  const hour = Number(parts[1] || 7);
  const next = new Date();
  next.setDate(next.getDate() + 1);
  next.setHours(Number.isFinite(hour) ? hour : 7, Number.isFinite(minute) ? minute : 30, 0, 0);
  return next.toISOString();
}

export function listSubscriptions(userId = DEFAULT_USER_ID) {
  const db = getDb();
  const subs = db
    .prepare(`SELECT * FROM commute_subscriptions WHERE user_id = ? ORDER BY created_at DESC`)
    .all(userId) as Array<Record<string, unknown>>;

  return subs.map((sub) => {
    const waypoints = db
      .prepare(
        `SELECT * FROM multi_stop_waypoints WHERE sub_id = ? ORDER BY sequence_order ASC`
      )
      .all(sub.sub_id as string) as unknown as MultiStopWaypointRecord[];

    const preferredDriver = sub.preferred_driver_id
      ? (db
          .prepare(`SELECT * FROM drivers WHERE driver_id = ?`)
          .get(sub.preferred_driver_id as string) as unknown as DriverRecord | undefined) || null
      : null;

    return {
      ...sub,
      waypoints,
      preferred_driver: preferredDriver,
      nextScheduledRun: computeNextScheduledRun(sub.schedule_cron as string),
    };
  });
}

export interface CreateSubscriptionInput {
  userId?: string;
  packageName?: string;
  scheduleCron: string;
  fixedFareCap: number;
  waypoints: Array<{
    sequenceOrder: number;
    lat?: number;
    lng?: number;
    addressLabel: string;
    waitLimitSec?: number;
  }>;
  preferredDriverId?: string | null;
  validUntil: string;
}

export function createSubscription(input: CreateSubscriptionInput) {
  const db = getDb();
  const userId = input.userId || DEFAULT_USER_ID;

  if (!input.waypoints || input.waypoints.length < 1 || input.waypoints.length > 3) {
    return {
      status: 400 as const,
      error: 'GoCommute mendukung antara 1 hingga 3 titik singgah (MultiStopWaypoint).',
    };
  }

  if (input.fixedFareCap <= 0) {
    return { status: 400 as const, error: 'fixedFareCap harus lebih besar dari 0.' };
  }

  const subId = `sub-${crypto.randomUUID().slice(0, 8)}`;

  db.exec('BEGIN IMMEDIATE');
  try {
    db.prepare(`
      INSERT INTO commute_subscriptions (
        sub_id, user_id, package_name, schedule_cron, fixed_fare_cap,
        preferred_driver_id, valid_until, status, quota_total, quota_used, auto_renew
      ) VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIVE', 20, 0, 1)
    `).run(
      subId,
      userId,
      input.packageName || 'Paket Komuter Prioritas SCBD',
      input.scheduleCron,
      input.fixedFareCap,
      input.preferredDriverId ?? null,
      input.validUntil
    );

    const insertWp = db.prepare(`
      INSERT INTO multi_stop_waypoints (stop_id, sub_id, sequence_order, lat, lng, address_label, wait_limit_sec)
      VALUES (?, ?, ?, ?, ?, ?, ?)
    `);

    input.waypoints.forEach((wp, idx) => {
      insertWp.run(
        `wp-${crypto.randomUUID().slice(0, 8)}`,
        subId,
        wp.sequenceOrder || idx + 1,
        wp.lat ?? -6.25 - idx * 0.01,
        wp.lng ?? 106.8 + idx * 0.005,
        wp.addressLabel,
        wp.waitLimitSec ?? 300
      );
    });

    db.exec('COMMIT');
  } catch (err) {
    db.exec('ROLLBACK');
    throw err;
  }

  return {
    status: 201 as const,
    data: {
      subId,
      nextScheduledRun: computeNextScheduledRun(input.scheduleCron),
      status: 'ACTIVE' as CommuteSubStatus,
      fixedFareCap: input.fixedFareCap,
      waypointCount: input.waypoints.length,
    },
  };
}

export interface UpdateSubscriptionInput {
  status?: CommuteSubStatus;
  preferredDriverId?: string | null;
  fixedFareCap?: number;
  scheduleCron?: string;
  autoRenew?: boolean;
  waypoints?: Array<{
    sequenceOrder: number;
    addressLabel: string;
    lat?: number;
    lng?: number;
    waitLimitSec?: number;
  }>;
}

export function updateSubscription(subId: string, input: UpdateSubscriptionInput) {
  const db = getDb();
  const existing = db
    .prepare(`SELECT * FROM commute_subscriptions WHERE sub_id = ?`)
    .get(subId) as Record<string, unknown> | undefined;

  if (!existing) {
    return { status: 404 as const, error: 'Langganan tidak ditemukan.' };
  }

  if (input.waypoints && (input.waypoints.length < 1 || input.waypoints.length > 3)) {
    return { status: 400 as const, error: 'Jumlah titik singgah wajib 1 s.d. 3.' };
  }

  const nextStatus = input.status ?? (existing.status as CommuteSubStatus);
  const nextDriver =
    input.preferredDriverId !== undefined
      ? input.preferredDriverId
      : (existing.preferred_driver_id as string | null);
  const nextFareCap = input.fixedFareCap ?? (existing.fixed_fare_cap as number);
  const nextCron = input.scheduleCron ?? (existing.schedule_cron as string);
  const nextAutoRenew =
    input.autoRenew !== undefined ? (input.autoRenew ? 1 : 0) : (existing.auto_renew as number);

  db.exec('BEGIN IMMEDIATE');
  try {
    db.prepare(`
      UPDATE commute_subscriptions
      SET status = ?, preferred_driver_id = ?, fixed_fare_cap = ?, schedule_cron = ?, auto_renew = ?
      WHERE sub_id = ?
    `).run(nextStatus, nextDriver, nextFareCap, nextCron, nextAutoRenew, subId);

    if (input.waypoints) {
      db.prepare(`DELETE FROM multi_stop_waypoints WHERE sub_id = ?`).run(subId);
      const insertWp = db.prepare(`
        INSERT INTO multi_stop_waypoints (stop_id, sub_id, sequence_order, lat, lng, address_label, wait_limit_sec)
        VALUES (?, ?, ?, ?, ?, ?, ?)
      `);
      input.waypoints.forEach((wp, idx) => {
        insertWp.run(
          `wp-${crypto.randomUUID().slice(0, 8)}`,
          subId,
          wp.sequenceOrder || idx + 1,
          wp.lat ?? -6.28 + idx * 0.025,
          wp.lng ?? 106.797 + idx * 0.005,
          wp.addressLabel,
          wp.waitLimitSec ?? 300
        );
      });
    }
    db.exec('COMMIT');
  } catch (err) {
    db.exec('ROLLBACK');
    throw err;
  }

  return {
    status: 200 as const,
    data: {
      subId,
      status: nextStatus,
      preferredDriverId: nextDriver,
      fixedFareCap: nextFareCap,
      scheduleCron: nextCron,
      autoRenew: Boolean(nextAutoRenew),
    },
  };
}

/**
 * FR-15 Distributed Lock Cron Dispatch:
 * Ensures at most ONE order per schedule slot, enforces anti-surge fixed_fare_cap,
 * and grants a 10-second exclusive offer window to favorite 5.0-rated driver within 3 km.
 */
export function dispatchScheduledCommute(subId: string, slotKey?: string, liveSurgeFare = 34000) {
  const db = getDb();
  const slot = slotKey || new Date().toISOString().slice(0, 13); // hourly cron lock slot

  const sub = db
    .prepare(`SELECT * FROM commute_subscriptions WHERE sub_id = ?`)
    .get(subId) as Record<string, unknown> | undefined;

  if (!sub) {
    return { status: 404 as const, error: 'Langganan tidak ditemukan.' };
  }
  if (sub.status !== 'ACTIVE') {
    return { status: 409 as const, error: `Langganan berstatus ${sub.status}, tidak dapat dijadwalkan.` };
  }

  // Distributed lock emulation (atomic SQL update checking last_dispatched_slot != slot)
  const lockUpdate = db
    .prepare(
      `UPDATE commute_subscriptions
       SET last_dispatched_slot = ?, quota_used = MIN(quota_total, quota_used + 1)
       WHERE sub_id = ? AND status = 'ACTIVE' AND (last_dispatched_slot IS NULL OR last_dispatched_slot != ?)`
    )
    .run(slot, subId, slot);

  if (lockUpdate.changes === 0) {
    return {
      status: 200 as const,
      data: {
        dispatched: false,
        duplicatePreventedByLock: true,
        slotKey: slot,
        message: 'Distributed Lock aktif: order untuk slot jadwal ini sudah dibuat sebelumnya (anti-duplikasi).',
      },
    };
  }

  const fixedCap = sub.fixed_fare_cap as number;
  const billedFare = Math.min(liveSurgeFare, fixedCap);
  const surgeSaved = Math.max(0, liveSurgeFare - billedFare);

  // Check preferred 5.0-rated driver within 3 km radius
  const favoriteDriver = sub.preferred_driver_id
    ? (db
        .prepare(
          `SELECT * FROM drivers WHERE driver_id = ? AND rating >= 5.0 AND distance_km <= 3.0`
        )
        .get(sub.preferred_driver_id as string) as unknown as DriverRecord | undefined)
    : undefined;

  const waypoints = db
    .prepare(`SELECT * FROM multi_stop_waypoints WHERE sub_id = ? ORDER BY sequence_order ASC`)
    .all(subId) as unknown as MultiStopWaypointRecord[];

  const orderId = `CMT-${crypto.randomInt(10000, 99999)}`;

  return {
    status: 201 as const,
    data: {
      dispatched: true,
      duplicatePreventedByLock: false,
      orderId,
      slotKey: slot,
      liveSurgeFare,
      fixedFareCap: fixedCap,
      billedFare,
      surgeSaved,
      exclusiveDriverOfferWindowSec: favoriteDriver ? 10 : 0,
      assignedPriorityDriver: favoriteDriver
        ? {
            driverId: favoriteDriver.driver_id,
            name: favoriteDriver.name,
            rating: favoriteDriver.rating,
            distanceKm: favoriteDriver.distance_km,
            vehiclePlate: favoriteDriver.vehicle_plate,
          }
        : null,
      fallbackQueueUsed: !favoriteDriver,
      waypointsCount: waypoints.length,
      waitLimitSecPerStop: 300,
    },
  };
}

// ============================================================================
// FR-13: SAFETY SERVICE (GoSafe SOS, Anomaly Telemetry, Live Guardian, Contacts)
// ============================================================================
export function evaluateGpsTelemetry(input: {
  tripId?: string;
  lat: number;
  lng: number;
  speedKmh: number;
  deviationKm: number;
  unplannedStopMinutes?: number;
}) {
  const tripId = input.tripId || DEFAULT_TRIP_ID;
  const deviationKm = Number(input.deviationKm || 0);
  const stopMinutes = Number(input.unplannedStopMinutes || 0);

  let anomalyDetected = false;
  let triggerType: SafetyTriggerType | null = null;
  let reason = 'Rute sesuai koridor resmi (Aman Terkendali)';

  // FR-13 rule: deviation > 1 km OR unplanned stop outside traffic > 5 min
  if (deviationKm > 1.0) {
    anomalyDetected = true;
    triggerType = 'DEV';
    reason = `Deviasi jalur terdeteksi +${deviationKm.toFixed(1)} km (> 1.0 km batas aman).`;
  } else if (stopMinutes > 5.0) {
    anomalyDetected = true;
    triggerType = 'STOP';
    reason = `Kendaraan berhenti di luar titik macet selama ${stopMinutes.toFixed(1)} menit (> 5 menit).`;
  }

  const db = getDb();
  db.prepare(
    `UPDATE trips SET current_lat = ?, current_lng = ?, speed_kmh = ?, deviation_km = ? WHERE trip_id = ?`
  ).run(input.lat, input.lng, input.speedKmh, deviationKm, tripId);

  emitKafkaEvent('trip.telemetry.gps', 'Location Service', 'Safety Service', {
    tripId,
    lat: input.lat,
    lng: input.lng,
    speed: input.speedKmh,
    deviationKm,
    stopMinutes,
    anomalyDetected,
    triggerType,
    timestamp: new Date().toISOString(),
  });

  return {
    tripId,
    anomalyDetected,
    triggerType,
    deviationKm,
    stopMinutes,
    countdownSeconds: anomalyDetected ? 10 : 0,
    reason,
  };
}

export interface TriggerSosInput {
  tripId?: string;
  triggerType?: SafetyTriggerType;
  currentLat?: number;
  currentLng?: number;
  audioCipherHash?: string;
  deviationKm?: number;
  userId?: string;
}

export function triggerSafetySos(input: TriggerSosInput) {
  const startedAt = Date.now();
  const db = getDb();
  const tripId = input.tripId || DEFAULT_TRIP_ID;
  const userId = input.userId || DEFAULT_USER_ID;
  const triggerType: SafetyTriggerType = input.triggerType || 'SOS';
  const currentLat = input.currentLat ?? -6.2441;
  const currentLng = input.currentLng ?? 106.8005;
  const deviationKm = input.deviationKm ?? (triggerType === 'DEV' ? 1.2 : 0);

  const audioArtifact = encryptAudioChunkAes256(
    `gosafe-audio-${tripId}-${triggerType}-${Date.now()}`
  );
  const encryptedAudioHash = input.audioCipherHash || audioArtifact.cipherHash;

  const alertId = `alt-${crypto.randomUUID().slice(0, 8)}`;
  const shareToken = `grd-${crypto.randomBytes(6).toString('hex')}`;
  const liveShareUrl = `/guardian/${shareToken}`;
  const satgasTicketId = `SATGAS-${crypto.randomInt(100000, 999999)}`;

  const contacts = db
    .prepare(
      `SELECT contact_id, name, phone, relation FROM emergency_contacts WHERE user_id = ? AND is_verified = 1`
    )
    .all(userId) as Array<{ contact_id: string; name: string; phone: string; relation: string }>;

  db.prepare(`
    INSERT INTO safety_alerts (
      alert_id, trip_id, trigger_type, live_share_url, share_token,
      encrypted_audio_hash, audio_retention_until, status, satgas_ticket_id,
      current_lat, current_lng, deviation_km
    ) VALUES (?, ?, ?, ?, ?, ?, ?, 'OPEN', ?, ?, ?, ?)
  `).run(
    alertId,
    tripId,
    triggerType,
    liveShareUrl,
    shareToken,
    encryptedAudioHash,
    audioArtifact.retentionUntilIso,
    satgasTicketId,
    currentLat,
    currentLng,
    deviationKm
  );

  // Bind latest live share token to the active trip as well
  db.prepare(`UPDATE trips SET share_token = ?, deviation_km = ? WHERE trip_id = ?`).run(
    shareToken,
    deviationKm,
    tripId
  );

  emitKafkaEvent('safety.sos.triggered', 'Safety Service', 'Satgas Dashboard, Notification Service', {
    alertId,
    tripId,
    triggerType,
    liveShareUrl,
    satgasTicketId,
    audioCipherHash: encryptedAudioHash,
    retentionUntil: audioArtifact.retentionUntilIso,
    contacts: contacts.map((c) => ({ name: c.name, phoneMasked: maskPhoneNumber(c.phone) })),
  });

  const responseMs = Math.max(12, Date.now() - startedAt);

  return {
    alertId,
    tripId,
    triggerType,
    shareToken,
    liveShareUrl,
    satgasTicketId,
    contactsNotified: contacts.length,
    notifiedList: contacts.map((c) => ({
      name: c.name,
      relation: c.relation,
      phoneMasked: maskPhoneNumber(c.phone),
    })),
    encryptedAudioHash,
    audioAlgorithm: 'AES-256-GCM',
    retentionUntil: audioArtifact.retentionUntilIso,
    slaTargetMs: 3000,
    responseMs,
  };
}

export function getGuardianSession(shareToken: string) {
  const db = getDb();

  const alert = db
    .prepare(`SELECT * FROM safety_alerts WHERE share_token = ? ORDER BY created_at DESC LIMIT 1`)
    .get(shareToken) as unknown as SafetyAlertRecord | undefined;

  const trip = db
    .prepare(
      `SELECT t.*, d.name as driver_name, d.initials as driver_initials, d.rating as driver_rating,
              d.vehicle_model, d.vehicle_plate, d.face_verified
       FROM trips t
       JOIN drivers d ON d.driver_id = t.driver_id
       WHERE t.share_token = ? OR t.trip_id = ?
       LIMIT 1`
    )
    .get(shareToken, alert?.trip_id || DEFAULT_TRIP_ID) as Record<string, unknown> | undefined;

  if (!trip && !alert) {
    return null;
  }

  // Also check if there is an open SOS alert on this trip even when accessed via default share token
  const activeAlert =
    alert ||
    (db
      .prepare(
        `SELECT * FROM safety_alerts WHERE trip_id = ? ORDER BY created_at DESC LIMIT 1`
      )
      .get((trip?.trip_id as string) || DEFAULT_TRIP_ID) as unknown as SafetyAlertRecord | undefined);

  const isSosOpen = activeAlert?.status === 'OPEN';

  return {
    shareToken,
    tripId: (trip?.trip_id as string) || DEFAULT_TRIP_ID,
    passengerName: DEFAULT_USER_NAME,
    passengerPhoneMasked: maskPhoneNumber(DEFAULT_USER_PHONE),
    passengerBattery: (trip?.passenger_battery as number) ?? 78,
    originLabel: (trip?.origin_label as string) || 'Jl. Fatmawati Raya No. 42',
    destinationLabel: (trip?.destination_label as string) || 'SCBD Tower 2, Sudirman',
    liveCoords: {
      lat: activeAlert?.current_lat ?? (trip?.current_lat as number) ?? -6.2441,
      lng: activeAlert?.current_lng ?? (trip?.current_lng as number) ?? 106.8005,
    },
    speedKmh: (trip?.speed_kmh as number) ?? 38,
    etaMinutes: (trip?.eta_minutes as number) ?? 12,
    remainingKm: (trip?.remaining_km as number) ?? 4.2,
    driverName: (trip?.driver_name as string) || 'Bambang Prasetyo',
    driverInitials: (trip?.driver_initials as string) || 'BP',
    driverRating: (trip?.driver_rating as number) ?? 5.0,
    vehicleModel: (trip?.vehicle_model as string) || 'Toyota Avanza Putih',
    vehiclePlate: (trip?.vehicle_plate as string) || 'B 1294 KRO',
    faceVerified: Boolean(trip?.face_verified ?? 1),
    deviationKm: activeAlert?.deviation_km ?? (trip?.deviation_km as number) ?? 0,
    routeStatus: isSosOpen
      ? activeAlert.trigger_type === 'DEV'
        ? 'DEVIATION_SOS_ACTIVE'
        : activeAlert.trigger_type === 'STOP'
          ? 'STOP_ANOMALY_SOS_ACTIVE'
          : 'MANUAL_SOS_ACTIVE'
      : 'NORMAL_SAFE',
    satgasStatus: isSosOpen ? 'DISPATCHED_PRIORITY_P0' : 'STANDBY_24_7',
    satgasTicketId: activeAlert?.satgas_ticket_id || null,
    alertId: activeAlert?.alert_id || null,
    alertStatus: activeAlert?.status || 'NONE',
    encryptedAudioHash: activeAlert?.encrypted_audio_hash || null,
    audioRetentionUntil: activeAlert?.audio_retention_until || null,
  };
}

export function resolveSafetyAlert(shareToken: string) {
  const db = getDb();
  const updated = db
    .prepare(`UPDATE safety_alerts SET status = 'RESOLVED' WHERE share_token = ? AND status = 'OPEN'`)
    .run(shareToken);
  return { resolved: updated.changes > 0, shareToken };
}

export function listEmergencyContacts(userId = DEFAULT_USER_ID): EmergencyContactRecord[] {
  const db = getDb();
  return db
    .prepare(`SELECT * FROM emergency_contacts WHERE user_id = ? ORDER BY created_at ASC`)
    .all(userId) as unknown as EmergencyContactRecord[];
}

export function addEmergencyContact(input: {
  name: string;
  phone: string;
  relation?: string;
  userId?: string;
}) {
  const db = getDb();
  const userId = input.userId || DEFAULT_USER_ID;

  if (!input.name.trim() || !input.phone.trim()) {
    return { status: 400 as const, error: 'Nama dan nomor telepon kontak darurat wajib diisi.' };
  }

  const count = (
    db
      .prepare(`SELECT COUNT(*) as cnt FROM emergency_contacts WHERE user_id = ?`)
      .get(userId) as { cnt: number }
  ).cnt;

  if (count >= 3) {
    return {
      status: 400 as const,
      error: 'Maksimal 3 kontak darurat aktif per pengguna sesuai aturan bisnis FR-13.',
    };
  }

  const contactId = `cnt-${crypto.randomUUID().slice(0, 8)}`;
  try {
    db.prepare(`
      INSERT INTO emergency_contacts (contact_id, user_id, name, phone, relation, is_verified)
      VALUES (?, ?, ?, ?, ?, 1)
    `).run(contactId, userId, input.name.trim(), input.phone.trim(), input.relation || 'Keluarga');
  } catch (err) {
    const msg = err instanceof Error ? err.message : 'Gagal menyimpan kontak';
    if (msg.includes('MAX_EMERGENCY_CONTACTS_EXCEEDED')) {
      return { status: 400 as const, error: 'Maksimal 3 kontak darurat aktif per pengguna.' };
    }
    throw err;
  }

  return {
    status: 201 as const,
    data: {
      contact_id: contactId,
      name: input.name.trim(),
      phone: input.phone.trim(),
      relation: input.relation || 'Keluarga',
      is_verified: 1,
    },
  };
}

export function deleteEmergencyContact(contactId: string, userId = DEFAULT_USER_ID) {
  const db = getDb();
  const count = (
    db
      .prepare(`SELECT COUNT(*) as cnt FROM emergency_contacts WHERE user_id = ?`)
      .get(userId) as { cnt: number }
  ).cnt;

  if (count <= 1) {
    return {
      status: 400 as const,
      error: 'Minimal 1 kontak darurat terverifikasi harus tetap aktif (FR-13).',
    };
  }

  const res = db
    .prepare(`DELETE FROM emergency_contacts WHERE contact_id = ? AND user_id = ?`)
    .run(contactId, userId);

  return { status: 200 as const, deleted: res.changes > 0 };
}

// ============================================================================
// FR-16: ECO-ANALYTICS SERVICE (Wallet, Optimistic Redeem, Trip Complete Event)
// ============================================================================
export function getEcoWallet(userId = DEFAULT_USER_ID) {
  const db = getDb();
  const wallet = db
    .prepare(`SELECT * FROM eco_point_wallets WHERE user_id = ?`)
    .get(userId) as
    | {
        wallet_id: string;
        user_id: string;
        point_balance: number;
        total_co2_kg: number;
        version: number;
        updated_at: string;
      }
    | undefined;

  const recentRecords = db
    .prepare(
      `SELECT * FROM eco_trip_records WHERE user_id = ? ORDER BY created_at DESC LIMIT 12`
    )
    .all(userId) as unknown as EcoTripRecord[];

  const redemptions = db
    .prepare(
      `SELECT * FROM eco_redemptions WHERE user_id = ? ORDER BY created_at DESC LIMIT 10`
    )
    .all(userId) as Array<{
    redemption_id: string;
    reward_id: string;
    reward_title: string;
    points_spent: number;
    voucher_code: string;
    created_at: string;
  }>;

  const totalCo2Kg = Number((wallet?.total_co2_kg ?? 18.4).toFixed(3));
  const pointBalance = wallet?.point_balance ?? 1450;
  const treesEquivalent = Number((totalCo2Kg / 2.0).toFixed(1)); // ~2kg CO2 per mangrove sapling credit

  const levelInfo =
    pointBalance >= 2000
      ? { level: 4, title: 'Pahlawan Lestari', nextTarget: 3500 }
      : { level: 3, title: 'Pejuang Hijau', nextTarget: 2000 };

  const latestCo2Kg = recentRecords.slice(0, 2).reduce((acc, r) => acc + r.co2_saved_gram / 1000, 0);

  const weeklyTrend = [
    { week: 'Mgg 1', co2Kg: 3.4, points: 210 },
    { week: 'Mgg 2', co2Kg: 4.8, points: 315 },
    { week: 'Mgg 3', co2Kg: 5.1, points: 340 },
    { week: 'Mgg 4', co2Kg: Number((4.0 + latestCo2Kg).toFixed(2)), points: 280 + recentRecords.length * 10 },
  ];

  return {
    walletId: wallet?.wallet_id || 'wallet-siska-001',
    userId,
    pointBalance,
    totalCo2Kg,
    version: wallet?.version ?? 1,
    treesEquivalent,
    level: levelInfo.level,
    levelTitle: levelInfo.title,
    nextLevelTarget: levelInfo.nextTarget,
    weeklyTrend,
    recentRecords,
    redemptions,
    rewards: ECO_REWARDS_CATALOG,
  };
}

export function redeemEcoPoints(input: {
  idempotencyKey: string;
  rewardId: string;
  pointsRequired?: number;
  userId?: string;
}) {
  const db = getDb();
  const userId = input.userId || DEFAULT_USER_ID;
  const key = input.idempotencyKey.trim();

  if (!key) {
    return { status: 400 as const, error: 'Header Idempotency-Key wajib disertakan.' };
  }

  // Idempotency check
  const existing = db
    .prepare(`SELECT * FROM eco_redemptions WHERE idempotency_key = ?`)
    .get(key) as
    | {
        voucher_code: string;
        reward_title: string;
        points_spent: number;
      }
    | undefined;

  if (existing) {
    const wallet = db
      .prepare(`SELECT point_balance FROM eco_point_wallets WHERE user_id = ?`)
      .get(userId) as { point_balance: number };
    return {
      status: 200 as const,
      data: {
        voucherCode: existing.voucher_code,
        rewardTitle: existing.reward_title,
        pointsSpent: existing.points_spent,
        remainingPoints: wallet.point_balance,
        deduplicated: true,
      },
    };
  }

  const reward = ECO_REWARDS_CATALOG.find((r) => r.rewardId === input.rewardId);
  const cost = reward?.pointsRequired ?? input.pointsRequired ?? 0;
  const title = reward?.title ?? `Reward ${input.rewardId}`;

  if (cost <= 0) {
    return { status: 400 as const, error: 'Reward atau jumlah poin tidak valid.' };
  }

  const wallet = db
    .prepare(`SELECT wallet_id, point_balance, version FROM eco_point_wallets WHERE user_id = ?`)
    .get(userId) as { wallet_id: string; point_balance: number; version: number } | undefined;

  if (!wallet) {
    return { status: 404 as const, error: 'Dompet Eco-Points tidak ditemukan.' };
  }

  if (wallet.point_balance < cost) {
    return {
      status: 409 as const,
      error: `Saldo Eco-Points tidak mencukupi (saldo ${wallet.point_balance}, butuh ${cost}).`,
    };
  }

  const voucherCode = `GOGREEN-${crypto.randomBytes(3).toString('hex').toUpperCase()}`;

  // Atomic transaction + Optimistic Locking (WHERE version = ?)
  db.exec('BEGIN IMMEDIATE');
  try {
    const updateRes = db
      .prepare(
        `UPDATE eco_point_wallets
         SET point_balance = point_balance - ?,
             version = version + 1,
             updated_at = datetime('now')
         WHERE wallet_id = ? AND version = ? AND point_balance >= ?`
      )
      .run(cost, wallet.wallet_id, wallet.version, cost);

    if (updateRes.changes === 0) {
      db.exec('ROLLBACK');
      return {
        status: 409 as const,
        error: 'Konflik optimistic locking atau saldo berubah bersamaan. Silakan coba lagi.',
      };
    }

    db.prepare(`
      INSERT INTO eco_redemptions (
        redemption_id, user_id, reward_id, reward_title, points_spent, voucher_code, idempotency_key
      ) VALUES (?, ?, ?, ?, ?, ?, ?)
    `).run(`rdm-${crypto.randomUUID().slice(0, 8)}`, userId, input.rewardId, title, cost, voucherCode, key);

    db.exec('COMMIT');
  } catch (err) {
    db.exec('ROLLBACK');
    throw err;
  }

  const updatedWallet = db
    .prepare(`SELECT point_balance, version FROM eco_point_wallets WHERE wallet_id = ?`)
    .get(wallet.wallet_id) as { point_balance: number; version: number };

  return {
    status: 200 as const,
    data: {
      voucherCode,
      rewardTitle: title,
      pointsSpent: cost,
      remainingPoints: updatedWallet.point_balance,
      walletVersion: updatedWallet.version,
      deduplicated: false,
    },
  };
}

/**
 * Emits trip.completed.v2 and runs Eco-Analytics Service calculation:
 * co2SavedGram = distanceKm * emissionFactor (EV: 120 g/km, CARPOOL: 70 g/km)
 * Enforces UNIQUE(trip_id) so points can never be double-credited.
 */
export function completeTripAndCreditEco(input: {
  tripId?: string;
  userId?: string;
  distanceKm?: number;
  vehiclePower?: VehiclePower;
  routeLabel?: string;
  finalFare?: number;
}) {
  const db = getDb();
  const userId = input.userId || DEFAULT_USER_ID;
  const tripId = input.tripId || `trip-done-${crypto.randomUUID().slice(0, 8)}`;
  const distanceKm = Number(input.distanceKm ?? 8.4);
  const vehiclePower: VehiclePower = input.vehiclePower || 'EV';
  const emissionFactorGramPerKm = vehiclePower === 'EV' ? 120 : 70;
  const co2SavedGram = Math.round(distanceKm * emissionFactorGramPerKm);
  const pointsEarned = Math.max(10, Math.round(co2SavedGram / 18));
  const routeLabel = input.routeLabel || 'Jl. Fatmawati -> SCBD Tower 2';

  // Idempotent guard via UNIQUE trip_id on eco_trip_records
  const existing = db
    .prepare(`SELECT * FROM eco_trip_records WHERE trip_id = ?`)
    .get(tripId) as unknown as EcoTripRecord | undefined;

  if (existing) {
    const wallet = getEcoWallet(userId);
    return {
      alreadyCredited: true,
      record: existing,
      pointBalance: wallet.pointBalance,
      totalCo2Kg: wallet.totalCo2Kg,
      treeEquivalent: Number((existing.co2_saved_gram / 2000).toFixed(2)),
    };
  }

  const recordId = `eco-${crypto.randomUUID().slice(0, 8)}`;
  const co2DeltaKg = co2SavedGram / 1000;

  db.exec('BEGIN IMMEDIATE');
  try {
    db.prepare(`
      INSERT INTO eco_trip_records (
        record_id, trip_id, user_id, vehicle_power, distance_km,
        co2_saved_gram, points_earned, route_label
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    `).run(recordId, tripId, userId, vehiclePower, distanceKm, co2SavedGram, pointsEarned, routeLabel);

    db.prepare(`
      UPDATE eco_point_wallets
      SET point_balance = point_balance + ?,
          total_co2_kg = ROUND(total_co2_kg + ?, 3),
          version = version + 1,
          updated_at = datetime('now')
      WHERE user_id = ?
    `).run(pointsEarned, co2DeltaKg, userId);

    db.exec('COMMIT');
  } catch (err) {
    db.exec('ROLLBACK');
    throw err;
  }

  emitKafkaEvent('trip.completed.v2', 'Order Service', 'Eco-Analytics Service, Carpool Engine', {
    tripId,
    userId,
    distanceKm,
    isEV: vehiclePower === 'EV',
    isCarpool: vehiclePower === 'CARPOOL',
    co2SavedGram,
    pointsEarned,
    finalFare: input.finalFare ?? 24000,
  });

  const wallet = getEcoWallet(userId);
  const record = db
    .prepare(`SELECT * FROM eco_trip_records WHERE record_id = ?`)
    .get(recordId) as unknown as EcoTripRecord;

  return {
    alreadyCredited: false,
    record,
    pointBalance: wallet.pointBalance,
    totalCo2Kg: wallet.totalCo2Kg,
    treeEquivalent: Number((co2SavedGram / 2000).toFixed(2)),
  };
}

// ============================================================================
// SYSTEM OVERVIEW (ADR-04 Feature Flags, Kafka Event Bus, 9-Entity DB Metrics)
// ============================================================================
export function getSystemOverview() {
  const db = getDb();
  const tables = [
    'safety_alerts',
    'emergency_contacts',
    'offline_order_queues',
    'carpool_pools',
    'carpool_bookings',
    'commute_subscriptions',
    'multi_stop_waypoints',
    'eco_trip_records',
    'eco_point_wallets',
  ] as const;

  const entityCounts: Record<string, number> = {};
  for (const table of tables) {
    const row = db.prepare(`SELECT COUNT(*) as cnt FROM ${table}`).get() as { cnt: number };
    entityCounts[table] = row.cnt;
  }

  const featureFlags = db.prepare(`SELECT * FROM feature_flags ORDER BY release_tag, flag_key`).all();
  const recentEvents = db
    .prepare(`SELECT * FROM event_logs ORDER BY created_at DESC, rowid DESC LIMIT 15`)
    .all();
  const recentAlerts = db
    .prepare(`SELECT * FROM safety_alerts ORDER BY created_at DESC LIMIT 10`)
    .all();

  return {
    defaultGuardianToken: DEFAULT_GUARDIAN_TOKEN,
    entityCounts,
    featureFlags,
    recentEvents,
    recentAlerts,
  };
}

export function toggleFeatureFlag(flagKey: string, enabled: boolean) {
  const db = getDb();
  db.prepare(`UPDATE feature_flags SET enabled = ? WHERE flag_key = ?`).run(
    enabled ? 1 : 0,
    flagKey
  );
  return db.prepare(`SELECT * FROM feature_flags WHERE flag_key = ?`).get(flagKey);
}
