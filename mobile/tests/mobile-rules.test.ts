import test from 'node:test';
import assert from 'node:assert/strict';
import {
  applyAtomicEcoRedemption,
  calculateCarpoolQuote,
  calculateEcoTripCredit,
  computeRouteDeviationKm,
  enqueueOfflineOrderIdempotent,
  evaluateCommuteDispatch,
  evaluateSafetyAnomaly,
  filterDriversByEV,
  maskCoRiderName,
  validateEmergencyContactAdd,
} from '../src/core/domain/rules.ts';
import type { CommuteSubscription, DriverProfile, EcoPointWallet, EmergencyContact } from '../src/core/models/entities.ts';

const MOCK_DRIVERS: DriverProfile[] = [
  {
    driverId: 'd1',
    name: 'Bambang Prasetyo',
    initials: 'BP',
    rating: 5.0,
    vehicleModel: 'Avanza',
    vehiclePlate: 'B 1294 KRO',
    vehicleType: 'ICE',
    serviceTier: 'GoCar',
    distanceKm: 1.4,
    faceVerified: true,
  },
  {
    driverId: 'd2',
    name: 'Dewi Kartika',
    initials: 'DK',
    rating: 5.0,
    vehicleModel: 'Hyundai Ioniq 5 EV',
    vehiclePlate: 'B 2025 EVG',
    vehicleType: 'EV',
    serviceTier: 'GoCar EV',
    distanceKm: 1.8,
    faceVerified: true,
  },
];

test('FR-13 GoSafe: Haversine route deviation > 1 km, unplanned stop > 5 min, and max 3 emergency contacts', () => {
  const polyline = [
    { lat: -6.2889, lng: 106.7972 },
    { lat: -6.2441, lng: 106.8005 },
    { lat: -6.2255, lng: 106.8087 },
  ];

  // Point ~1.55 km east of corridor
  const deviationKm = computeRouteDeviationKm({ lat: -6.2441, lng: 106.8145 }, polyline);
  assert.ok(deviationKm > 1.0, `Expected deviation > 1 km, got ${deviationKm}`);

  const devVerdict = evaluateSafetyAnomaly({ deviationKm, unplannedStopMinutes: 0 });
  assert.equal(devVerdict.anomalyDetected, true);
  assert.equal(devVerdict.triggerType, 'DEV');
  assert.equal(devVerdict.countdownSec, 10);

  const stopVerdict = evaluateSafetyAnomaly({ deviationKm: 0.2, unplannedStopMinutes: 6 });
  assert.equal(stopVerdict.anomalyDetected, true);
  assert.equal(stopVerdict.triggerType, 'STOP');

  const threeContacts: EmergencyContact[] = [
    { contactId: '1', userId: 'u1', name: 'A', phone: '081', relation: 'Ibu', isVerified: true },
    { contactId: '2', userId: 'u1', name: 'B', phone: '082', relation: 'Ayah', isVerified: true },
    { contactId: '3', userId: 'u1', name: 'C', phone: '083', relation: 'Suami', isVerified: true },
  ];
  const fourth = validateEmergencyContactAdd(threeContacts, 'D', '084');
  assert.equal(fourth.ok, false);
});

test('FR-14 GoBareng: 30-40% discount bounds, detour <= 10 min guard, and masked passenger identity', () => {
  const valid = calculateCarpoolQuote({
    regularFare: 40000,
    requestedDiscountPct: 40,
    estimatedDetourMin: 6,
    currentSeatsFilled: 1,
    maxSeats: 3,
  });
  assert.equal(valid.eligible, true);
  assert.equal(valid.discountPct, 40);
  assert.equal(valid.splitFare, 24000);

  const rejectedDetour = calculateCarpoolQuote({
    regularFare: 40000,
    requestedDiscountPct: 35,
    estimatedDetourMin: 12,
    currentSeatsFilled: 1,
    maxSeats: 3,
  });
  assert.equal(rejectedDetour.eligible, false);

  assert.equal(maskCoRiderName('Rian Pratama'), 'Rian P.');
});

test('FR-15 GoCommute: Anti-surge fixed cap, 10s favorite 5.0 driver priority, and distributed lock anti-duplicate', () => {
  const sub: CommuteSubscription = {
    subId: 'sub-1',
    userId: 'u1',
    packageName: 'SCBD Pass',
    scheduleCron: '30 7 * * 1-5',
    fixedFareCap: 22000,
    preferredDriverId: 'd1',
    validUntil: '2026-12-31',
    status: 'ACTIVE',
    quotaTotal: 20,
    quotaUsed: 6,
    autoRenew: true,
    lastDispatchedSlot: null,
    waypoints: [
      { stopId: 'w1', subId: 'sub-1', sequenceOrder: 1, lat: -6.28, lng: 106.79, addressLabel: 'Rumah', waitLimitSec: 300 },
      { stopId: 'w2', subId: 'sub-1', sequenceOrder: 2, lat: -6.22, lng: 106.80, addressLabel: 'SCBD', waitLimitSec: 300 },
    ],
  };

  const first = evaluateCommuteDispatch({
    subscription: sub,
    slotKey: '2026-11-24T07:30',
    liveSurgeFare: 38000,
    drivers: MOCK_DRIVERS,
  });
  assert.equal(first.dispatched, true);
  assert.equal(first.billedFare, 22000);
  assert.equal(first.exclusiveDriverWindowSec, 10);
  assert.equal(first.priorityDriver?.driverId, 'd1');

  const second = evaluateCommuteDispatch({
    subscription: { ...sub, lastDispatchedSlot: '2026-11-24T07:30' },
    slotKey: '2026-11-24T07:30',
    liveSurgeFare: 38000,
    drivers: MOCK_DRIVERS,
  });
  assert.equal(second.dispatched, false);
  assert.equal(second.duplicatePreventedByLock, true);
});

test('FR-16 GoGreen: EV-only filter, idempotent CO2 credit, and atomic optimistic-locking Eco-Points redemption', () => {
  const evOnly = filterDriversByEV(MOCK_DRIVERS, true);
  assert.equal(evOnly.length, 1);
  assert.equal(evOnly[0].vehicleType, 'EV');

  const credit1 = calculateEcoTripCredit({
    tripId: 'trip-ev-1',
    distanceKm: 10,
    vehiclePower: 'EV',
    existingRecords: [],
  });
  assert.equal(credit1.alreadyCredited, false);
  assert.equal(credit1.co2SavedGram, 1200);

  const creditReplay = calculateEcoTripCredit({
    tripId: 'trip-ev-1',
    distanceKm: 10,
    vehiclePower: 'EV',
    existingRecords: [
      {
        recordId: 'r1',
        tripId: 'trip-ev-1',
        userId: 'u1',
        vehiclePower: 'EV',
        distanceKm: 10,
        co2SavedGram: 1200,
        pointsEarned: 67,
        routeLabel: 'EV',
        createdAt: '',
      },
    ],
  });
  assert.equal(creditReplay.alreadyCredited, true);

  const wallet: EcoPointWallet = {
    walletId: 'w1',
    userId: 'u1',
    pointBalance: 500,
    totalCo2Kg: 10,
    version: 3,
    updatedAt: '',
  };

  // Stale optimistic lock version rejected
  const stale = applyAtomicEcoRedemption({ wallet, expectedVersion: 2, pointsRequired: 300 });
  assert.equal(stale.ok, false);

  // Over-balance rejected (never negative)
  const over = applyAtomicEcoRedemption({ wallet, expectedVersion: 3, pointsRequired: 600 });
  assert.equal(over.ok, false);

  // Valid deduction increments version cleanly
  const ok = applyAtomicEcoRedemption({ wallet, expectedVersion: 3, pointsRequired: 300 });
  assert.equal(ok.ok, true);
  assert.equal(ok.nextWallet.pointBalance, 200);
  assert.equal(ok.nextWallet.version, 4);
});

test('FR-17 Offline Mode: < 50 KB payload guard, SMS fallback channel, and idempotency deduplication', () => {
  const first = enqueueOfflineOrderIdempotent({
    existingQueue: [],
    idempotencyToken: 'OFFLINE-MOB-001',
    origin: 'Stasiun Sudirman',
    destination: 'SCBD Tower 2',
    serviceType: 'GoRide Lite',
    estimatedFare: 18000,
    isOfflineOr2G: true,
    userId: 'u1',
  });
  assert.equal(first.ok, true);
  assert.equal(first.status, 202);
  assert.equal(first.deduplicated, false);
  assert.ok(first.item.payloadBytes < 51200);
  assert.equal(first.item.fallbackChannel, 'SMS');

  // Double-tap replay with same token produces ZERO duplicate order
  const second = enqueueOfflineOrderIdempotent({
    existingQueue: [first.item],
    idempotencyToken: 'OFFLINE-MOB-001',
    origin: 'Stasiun Sudirman',
    destination: 'SCBD Tower 2',
    serviceType: 'GoRide Lite',
    estimatedFare: 18000,
    isOfflineOr2G: true,
    userId: 'u1',
  });
  assert.equal(second.ok, true);
  assert.equal(second.status, 200);
  assert.equal(second.deduplicated, true);
  assert.equal(second.item.orderId, first.item.orderId);

  // Payload >= 50 KB rejected with 413
  const huge = enqueueOfflineOrderIdempotent({
    existingQueue: [],
    idempotencyToken: 'OFFLINE-HUGE',
    origin: 'X'.repeat(55000),
    destination: 'SCBD',
    serviceType: 'GoRide Lite',
    estimatedFare: 18000,
    isOfflineOr2G: true,
    userId: 'u1',
  });
  assert.equal(huge.ok, false);
  assert.equal(huge.status, 413);
});
