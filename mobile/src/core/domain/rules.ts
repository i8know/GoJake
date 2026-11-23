import type {
  CommuteSubscription,
  DriverProfile,
  EcoPointWallet,
  EcoTripRecord,
  EmergencyContact,
  LatLng,
  OfflineOrderQueueItem,
  SafetyTriggerType,
  VehiclePower,
} from '../models/entities';

export const OFFLINE_MAX_PAYLOAD_BYTES = 51200; // < 50 KB (FR-17)
export const MAX_EMERGENCY_CONTACTS = 3; // FR-13
export const MAX_MULTI_STOP_WAYPOINTS = 3; // FR-15
export const DEFAULT_WAYPOINT_WAIT_SEC = 300; // 5 minutes (FR-15)
export const MAX_CARPOOL_DETOUR_MIN = 10; // <= 10 min (FR-14)
export const ROUTE_DEVIATION_THRESHOLD_KM = 1.0; // > 1 km (FR-13)
export const STOP_ANOMALY_THRESHOLD_MIN = 5.0; // > 5 min (FR-13)
export const LOW_SIGNAL_LATENCY_MS = 1500; // > 1500 ms (FR-17)

/**
 * Haversine distance between two WGS-84 coordinates in kilometers.
 */
export function haversineDistanceKm(a: LatLng, b: LatLng): number {
  const R = 6371;
  const toRad = (deg: number) => (deg * Math.PI) / 180;
  const dLat = toRad(b.lat - a.lat);
  const dLng = toRad(b.lng - a.lng);
  const sinLat = Math.sin(dLat / 2);
  const sinLng = Math.sin(dLng / 2);
  const h =
    sinLat * sinLat +
    Math.cos(toRad(a.lat)) * Math.cos(toRad(b.lat)) * sinLng * sinLng;
  return 2 * R * Math.asin(Math.min(1, Math.sqrt(h)));
}

/**
 * Minimum distance (km) from a live GPS coordinate to a planned route polyline.
 */
export function computeRouteDeviationKm(current: LatLng, polyline: LatLng[]): number {
  if (polyline.length === 0) return 0;
  let minKm = Number.POSITIVE_INFINITY;
  for (const pt of polyline) {
    const dist = haversineDistanceKm(current, pt);
    if (dist < minKm) minKm = dist;
  }
  return Number(minKm.toFixed(2));
}

/**
 * FR-13: Evaluates live GPS telemetry against planned polyline and stop duration.
 */
export function evaluateSafetyAnomaly(params: {
  deviationKm: number;
  unplannedStopMinutes: number;
}): { anomalyDetected: boolean; triggerType: SafetyTriggerType | null; countdownSec: number } {
  if (params.deviationKm > ROUTE_DEVIATION_THRESHOLD_KM) {
    return { anomalyDetected: true, triggerType: 'DEV', countdownSec: 10 };
  }
  if (params.unplannedStopMinutes > STOP_ANOMALY_THRESHOLD_MIN) {
    return { anomalyDetected: true, triggerType: 'STOP', countdownSec: 10 };
  }
  return { anomalyDetected: false, triggerType: null, countdownSec: 0 };
}

/**
 * FR-13: Enforces 1..3 verified emergency contacts per user.
 */
export function validateEmergencyContactAdd(existing: EmergencyContact[], name: string, phone: string) {
  if (!name.trim() || !phone.trim()) {
    return { ok: false as const, error: 'Nama dan nomor telepon kontak darurat wajib diisi.' };
  }
  if (existing.length >= MAX_EMERGENCY_CONTACTS) {
    return {
      ok: false as const,
      error: `Maksimal ${MAX_EMERGENCY_CONTACTS} kontak darurat aktif per pengguna (FR-13).`,
    };
  }
  return { ok: true as const };
}

/**
 * FR-14: Calculates split fare with discount strictly bounded in 30%..40% and detour <= 10 min.
 */
export function calculateCarpoolQuote(params: {
  regularFare: number;
  requestedDiscountPct: number;
  estimatedDetourMin: number;
  currentSeatsFilled: number;
  maxSeats: 2 | 3;
}) {
  if (params.estimatedDetourMin > MAX_CARPOOL_DETOUR_MIN) {
    return {
      eligible: false as const,
      reason: `Tambahan waktu tempuh (${params.estimatedDetourMin} mnt) melebihi batas 10 menit.`,
    };
  }
  if (params.currentSeatsFilled >= params.maxSeats) {
    return { eligible: false as const, reason: 'Kapasitas pool GoBareng sudah penuh.' };
  }

  const discountPct = Math.max(30, Math.min(40, params.requestedDiscountPct));
  const splitFare = Math.round(params.regularFare * (1 - discountPct / 100));

  return {
    eligible: true as const,
    discountPct,
    splitFare,
    savingsAmount: params.regularFare - splitFare,
    estimatedDetourMin: params.estimatedDetourMin,
  };
}

/**
 * FR-14 Privacy rule: masks passenger full name to first name + initial only.
 */
export function maskCoRiderName(fullName: string): string {
  const parts = fullName.trim().split(/\s+/);
  if (parts.length <= 1) return parts[0] || 'Rekan';
  return `${parts[0]} ${parts[1][0].toUpperCase()}.`;
}

/**
 * FR-15: Validates 1..3 waypoints and calculates anti-surge capped fare + favorite 5.0 driver window.
 */
export function evaluateCommuteDispatch(params: {
  subscription: CommuteSubscription;
  slotKey: string;
  liveSurgeFare: number;
  drivers: DriverProfile[];
}) {
  const { subscription, slotKey, liveSurgeFare, drivers } = params;

  if (subscription.status !== 'ACTIVE') {
    return { dispatched: false as const, reason: `Langganan berstatus ${subscription.status}.` };
  }
  if (subscription.waypoints.length < 1 || subscription.waypoints.length > MAX_MULTI_STOP_WAYPOINTS) {
    return { dispatched: false as const, reason: 'Jumlah titik singgah wajib 1 hingga 3 titik.' };
  }
  if (subscription.lastDispatchedSlot === slotKey) {
    return {
      dispatched: false as const,
      duplicatePreventedByLock: true as const,
      reason: 'Distributed Lock aktif: order terjadwal untuk slot ini sudah dibuat sebelumnya.',
    };
  }

  const billedFare = Math.min(liveSurgeFare, subscription.fixedFareCap);
  const priorityDriver = subscription.preferredDriverId
    ? drivers.find(
        (d) =>
          d.driverId === subscription.preferredDriverId &&
          d.rating >= 5.0 &&
          d.distanceKm <= 3.0
      ) || null
    : null;

  return {
    dispatched: true as const,
    duplicatePreventedByLock: false as const,
    billedFare,
    surgeSaved: Math.max(0, liveSurgeFare - billedFare),
    exclusiveDriverWindowSec: priorityDriver ? 10 : 0,
    priorityDriver,
  };
}

/**
 * FR-16: Filters EV-only fleet and computes CO2 savings & Eco-Points idempotently.
 */
export function filterDriversByEV(drivers: DriverProfile[], isEVOnly: boolean): DriverProfile[] {
  return isEVOnly ? drivers.filter((d) => d.vehicleType === 'EV') : drivers;
}

export function calculateEcoTripCredit(params: {
  tripId: string;
  distanceKm: number;
  vehiclePower: VehiclePower;
  existingRecords: EcoTripRecord[];
}) {
  const duplicate = params.existingRecords.find((r) => r.tripId === params.tripId);
  if (duplicate) {
    return { alreadyCredited: true as const, co2SavedGram: duplicate.co2SavedGram, pointsEarned: duplicate.pointsEarned };
  }
  const emissionFactorGramPerKm = params.vehiclePower === 'EV' ? 120 : 70;
  const co2SavedGram = Math.round(params.distanceKm * emissionFactorGramPerKm);
  const pointsEarned = Math.max(10, Math.round(co2SavedGram / 18));
  return { alreadyCredited: false as const, co2SavedGram, pointsEarned };
}

/**
 * FR-16: Atomic optimistic-locking point deduction so wallet balance NEVER goes negative.
 */
export function applyAtomicEcoRedemption(params: {
  wallet: EcoPointWallet;
  expectedVersion: number;
  pointsRequired: number;
}) {
  if (params.wallet.version !== params.expectedVersion) {
    return { ok: false as const, error: 'Konflik optimistic locking (versi saldo berubah).' };
  }
  if (params.pointsRequired <= 0 || params.wallet.pointBalance < params.pointsRequired) {
    return { ok: false as const, error: 'Saldo Eco-Points tidak mencukupi (saldo wajib >= 0).' };
  }
  return {
    ok: true as const,
    nextWallet: {
      ...params.wallet,
      pointBalance: params.wallet.pointBalance - params.pointsRequired,
      version: params.wallet.version + 1,
      updatedAt: new Date().toISOString(),
    },
  };
}

/**
 * FR-17: Enforces < 50 KB payload and idempotency_token deduplication on OfflineOrderQueue.
 */
export function enqueueOfflineOrderIdempotent(params: {
  existingQueue: OfflineOrderQueueItem[];
  idempotencyToken: string;
  origin: string;
  destination: string;
  serviceType: string;
  estimatedFare: number;
  isOfflineOr2G: boolean;
  userId: string;
}) {
  const token = params.idempotencyToken.trim();
  if (!token || token.length > 64) {
    return { ok: false as const, status: 400, error: 'Idempotency-Key wajib diisi (maks 64 karakter).' };
  }

  const compactJson = JSON.stringify({
    u: params.userId,
    o: params.origin,
    d: params.destination,
    s: params.serviceType,
    f: params.estimatedFare,
  });

  const payloadBytes = new TextEncoder().encode(compactJson).length;
  if (payloadBytes >= OFFLINE_MAX_PAYLOAD_BYTES) {
    return {
      ok: false as const,
      status: 413,
      error: `Payload (${payloadBytes} bytes) melebihi batas Mode Sinyal Lemah 50 KB.`,
    };
  }

  const existing = params.existingQueue.find((item) => item.idempotencyToken === token);
  if (existing) {
    return {
      ok: true as const,
      status: 200,
      deduplicated: true,
      item: existing,
    };
  }

  const orderId = `ORD-MOB-${Math.floor(10000 + Math.random() * 89999)}`;
  const item: OfflineOrderQueueItem = {
    queueId: `q-${Date.now().toString(36)}`,
    userId: params.userId,
    idempotencyToken: token,
    compressedPayload: compactJson,
    payloadBytes,
    fallbackChannel: params.isOfflineOr2G ? 'SMS' : 'DATA',
    syncState: params.isOfflineOr2G ? 'PEND' : 'SYNCED',
    orderId,
    origin: params.origin,
    destination: params.destination,
    smsSummary: params.isOfflineOr2G
      ? `[GOJEK SMS 3456] ${orderId} TERKONFIRMASI. Driver: Bagus Pratama (B 4108 EVR), ETA 4 mnt. Token: ${token}`
      : null,
    createdAt: new Date().toISOString(),
  };

  return {
    ok: true as const,
    status: 202,
    deduplicated: false,
    item,
  };
}
