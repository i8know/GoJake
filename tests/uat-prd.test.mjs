import test, { after, before } from 'node:test';
import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

const TEST_PORT = 3199;
const BASE_URL = `http://127.0.0.1:${TEST_PORT}`;
const TMP_DB_PATH = path.join(os.tmpdir(), `gojek-clone-uat-${Date.now()}.db`);

let serverProc = null;

async function waitForServer(url, timeoutMs = 25000) {
  const start = Date.now();
  while (Date.now() - start < timeoutMs) {
    try {
      const res = await fetch(url);
      if (res.ok) return;
    } catch {
      // still starting
    }
    await new Promise((r) => setTimeout(r, 350));
  }
  throw new Error(`Server did not become ready at ${url} within ${timeoutMs}ms`);
}

before(async () => {
  const nextBin = path.join(process.cwd(), 'node_modules', 'next', 'dist', 'bin', 'next');
  serverProc = spawn(process.execPath, [nextBin, 'start', '-p', String(TEST_PORT), '-H', '127.0.0.1'], {
    cwd: process.cwd(),
    env: {
      ...process.env,
      GOJEK_DB_PATH: TMP_DB_PATH,
    },
    stdio: 'pipe',
  });

  await waitForServer(`${BASE_URL}/api/v2/system/overview`);
});

after(() => {
  if (serverProc && !serverProc.killed) {
    serverProc.kill('SIGTERM');
  }
  for (const suffix of ['', '-wal', '-shm']) {
    const f = `${TMP_DB_PATH}${suffix}`;
    if (fs.existsSync(f)) {
      try {
        fs.unlinkSync(f);
      } catch {
        // ignore cleanup race on Windows
      }
    }
  }
});

test('All 12 PRD screens (SCR-01 to SCR-12) and Profile render HTTP 200', async () => {
  const routes = [
    '/',
    '/booking',
    '/trip',
    '/trip?deviation=1',
    '/guardian/guardian-siska-live-2026',
    '/gobareng',
    '/gobareng/tracking',
    '/commute',
    '/commute/configure',
    '/trip/summary',
    '/gogreen',
    '/offline-mode',
    '/profile',
  ];

  for (const route of routes) {
    const res = await fetch(`${BASE_URL}${route}`);
    assert.equal(res.status, 200, `Expected 200 for ${route}, got ${res.status}`);
  }
});

test('UAT-15 (FR-13): GoSafe telemetry anomaly, SOS < 3s SLA, AES-256 audio hash, Live Guardian, and max 3 emergency contacts', async () => {
  // 1. Deviation > 1 km triggers anomaly
  const devRes = await fetch(`${BASE_URL}/v2/safety/telemetry`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ lat: -6.24, lng: 106.81, speedKmh: 45, deviationKm: 1.3 }),
  });
  assert.equal(devRes.status, 200);
  const devData = await devRes.json();
  assert.equal(devData.anomalyDetected, true);
  assert.equal(devData.triggerType, 'DEV');
  assert.equal(devData.countdownSeconds, 10);

  // 2. Unplanned stop > 5 min triggers STOP anomaly
  const stopRes = await fetch(`${BASE_URL}/v2/safety/telemetry`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ lat: -6.24, lng: 106.81, speedKmh: 0, deviationKm: 0.1, unplannedStopMinutes: 6 }),
  });
  const stopData = await stopRes.json();
  assert.equal(stopData.anomalyDetected, true);
  assert.equal(stopData.triggerType, 'STOP');

  // 3. Trigger SOS endpoint via PRD path /v2/safety/alerts/sos
  const t0 = Date.now();
  const sosRes = await fetch(`${BASE_URL}/v2/safety/alerts/sos`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      tripId: 'trip-active-001',
      triggerType: 'DEV',
      currentLat: -6.2408,
      currentLng: 106.8091,
      deviationKm: 1.3,
    }),
  });
  const elapsedMs = Date.now() - t0;
  assert.equal(sosRes.status, 201);
  assert.ok(elapsedMs < 3000, `SOS SLA violated: ${elapsedMs}ms`);

  const sosData = await sosRes.json();
  assert.ok(sosData.alertId);
  assert.ok(sosData.satgasTicketId.startsWith('SATGAS-'));
  assert.equal(sosData.encryptedAudioHash.length, 64);
  assert.equal(sosData.contactsNotified, 2);

  // 4. Verify Live Guardian public session
  const grdRes = await fetch(`${BASE_URL}/v2/safety/guardian/${sosData.shareToken}`);
  assert.equal(grdRes.status, 200);
  const grdData = await grdRes.json();
  assert.equal(grdData.satgasTicketId, sosData.satgasTicketId);
  assert.equal(grdData.alertStatus, 'OPEN');

  // 5. Max 3 emergency contacts rule (2 seeded -> 3rd succeeds, 4th rejected!)
  const add3 = await fetch(`${BASE_URL}/v2/safety/contacts`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name: 'Budi Santoso', phone: '+62 813-5566-7788', relation: 'Kakak' }),
  });
  assert.equal(add3.status, 201);

  const add4 = await fetch(`${BASE_URL}/v2/safety/contacts`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name: 'Kontak Keempat', phone: '+62 813-0000-0000', relation: 'Teman' }),
  });
  assert.equal(add4.status, 400);
});

test('UAT-16 (FR-14): GoBareng carpool matching (30-40% discount, detour <= 10m, masked co-rider, 45s fallback)', async () => {
  const matchRes = await fetch(`${BASE_URL}/v2/carpool/match`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      origin: 'Jl. Fatmawati Raya No. 42',
      destination: 'SCBD Tower 2',
      passengerCount: 1,
      isEVOnly: false,
    }),
  });
  assert.equal(matchRes.status, 200);
  const data = await matchRes.json();
  assert.equal(data.matched, true);
  assert.ok(data.discountPct >= 30 && data.discountPct <= 40);
  assert.ok(data.estimatedDetourMin <= 10);
  assert.ok(data.maxSeats <= 3);
  assert.equal(data.coRider.alias, 'Rian P.');
  assert.equal(data.coRider.phone, undefined);

  // 45s no-match fallback to regular GoCar
  const noMatchRes = await fetch(`${BASE_URL}/v2/carpool/match`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      origin: 'Fatmawati',
      destination: 'SCBD',
      simulateNoMatch: true,
    }),
  });
  const noMatch = await noMatchRes.json();
  assert.equal(noMatch.matched, false);
  assert.equal(noMatch.timeoutSeconds, 45);
  assert.ok(noMatch.fallbackService.name.includes('GoCar'));
});

test('UAT-17 (FR-15): GoCommute 1-3 waypoints, status PATCH, anti-surge fixed cap, distributed lock, and favorite driver priority', async () => {
  // Reject 4 waypoints (> 3 limit)
  const badSub = await fetch(`${BASE_URL}/v2/commute/subscriptions`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      scheduleCron: '30 7 * * 1-5',
      fixedFareCap: 25000,
      validUntil: '2026-12-31',
      waypoints: [
        { sequenceOrder: 1, addressLabel: 'A' },
        { sequenceOrder: 2, addressLabel: 'B' },
        { sequenceOrder: 3, addressLabel: 'C' },
        { sequenceOrder: 4, addressLabel: 'D' },
      ],
    }),
  });
  assert.equal(badSub.status, 400);

  // Create valid 2-stop subscription
  const createRes = await fetch(`${BASE_URL}/v2/commute/subscriptions`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      scheduleCron: '15 7 * * 1-5',
      fixedFareCap: 22000,
      preferredDriverId: 'drv-bambang-001',
      validUntil: '2026-12-31',
      waypoints: [
        { sequenceOrder: 1, addressLabel: 'Rumah Fatmawati' },
        { sequenceOrder: 2, addressLabel: 'SCBD Tower 2' },
      ],
    }),
  });
  assert.equal(createRes.status, 201);
  const created = await createRes.json();
  assert.equal(created.status, 'ACTIVE');

  // Distributed lock dispatch: 1st call creates order capped at fixedFareCap with 10s favorite driver offer
  const d1 = await fetch(`${BASE_URL}/v2/commute/subscriptions/${created.subId}/dispatch`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ slotKey: '2026-11-24T07:15', liveSurgeFare: 39000 }),
  });
  assert.equal(d1.status, 201);
  const d1Data = await d1.json();
  assert.equal(d1Data.dispatched, true);
  assert.equal(d1Data.billedFare, 22000);
  assert.equal(d1Data.exclusiveDriverOfferWindowSec, 10);
  assert.equal(d1Data.assignedPriorityDriver.rating, 5.0);

  // 2nd call for the same slot is blocked by distributed lock
  const d2 = await fetch(`${BASE_URL}/v2/commute/subscriptions/${created.subId}/dispatch`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ slotKey: '2026-11-24T07:15', liveSurgeFare: 39000 }),
  });
  assert.equal(d2.status, 200);
  const d2Data = await d2.json();
  assert.equal(d2Data.duplicatePreventedByLock, true);

  // Pause subscription via PATCH
  const patchRes = await fetch(`${BASE_URL}/v2/commute/subscriptions/${created.subId}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ status: 'PAUSED' }),
  });
  assert.equal(patchRes.status, 200);
  const patched = await patchRes.json();
  assert.equal(patched.status, 'PAUSED');
});

test('UAT-18 (FR-16): EV fleet filter, idempotent CO2 trip credit, and atomic optimistic-locking Eco-Points redemption', async () => {
  // EV filter returns ONLY EV drivers
  const evDriversRes = await fetch(`${BASE_URL}/v2/drivers?evOnly=true`);
  assert.equal(evDriversRes.status, 200);
  const evDriversData = await evDriversRes.json();
  assert.ok(evDriversData.drivers.length > 0);
  for (const d of evDriversData.drivers) {
    assert.equal(d.vehicle_type, 'EV');
  }

  // Complete EV trip credits CO2 & points ONCE (replaying tripId does not double credit)
  const tripId = 'trip-uat18-ev-001';
  const c1 = await fetch(`${BASE_URL}/v2/trips/complete`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ tripId, distanceKm: 10, vehiclePower: 'EV' }),
  });
  assert.equal(c1.status, 200);
  const c1Data = await c1.json();
  assert.equal(c1Data.alreadyCredited, false);
  assert.equal(c1Data.record.co2_saved_gram, 1200);

  const c2 = await fetch(`${BASE_URL}/v2/trips/complete`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ tripId, distanceKm: 10, vehiclePower: 'EV' }),
  });
  const c2Data = await c2.json();
  assert.equal(c2Data.alreadyCredited, true);
  assert.equal(c2Data.pointBalance, c1Data.pointBalance);

  // Redeem Eco-Points idempotently & atomically
  const rdmKey = 'uat18-redeem-key-001';
  const r1 = await fetch(`${BASE_URL}/v2/eco/wallet/redeem`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': rdmKey },
    body: JSON.stringify({ rewardId: 'rwd-ev-voucher', pointsRequired: 300 }),
  });
  assert.equal(r1.status, 200);
  const r1Data = await r1.json();
  assert.ok(r1Data.voucherCode.startsWith('GOGREEN-'));
  assert.equal(r1Data.remainingPoints, c1Data.pointBalance - 300);

  // Replay with same Idempotency-Key must NOT deduct points again
  const r2 = await fetch(`${BASE_URL}/v2/eco/wallet/redeem`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': rdmKey },
    body: JSON.stringify({ rewardId: 'rwd-ev-voucher', pointsRequired: 300 }),
  });
  const r2Data = await r2.json();
  assert.equal(r2Data.deduplicated, true);
  assert.equal(r2Data.voucherCode, r1Data.voucherCode);
  assert.equal(r2Data.remainingPoints, r1Data.remainingPoints);

  // Attempting to redeem more than balance is rejected (balance never negative)
  const rFail = await fetch(`${BASE_URL}/v2/eco/wallet/redeem`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': 'uat18-over-balance' },
    body: JSON.stringify({ rewardId: 'custom-huge', pointsRequired: 999999 }),
  });
  assert.equal(rFail.status, 409);
});

test('UAT-19 (FR-17): Offline Sync < 50 KB payload, Idempotency-Key deduplication, SMS fallback, and 413 guard', async () => {
  const token = 'OFFLINE-UAT19-DEDUP-001';

  const first = await fetch(`${BASE_URL}/v2/orders/offline-sync`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': token },
    body: JSON.stringify({
      origin: 'Stasiun Sudirman',
      destination: 'SCBD Tower 2',
      networkMode: '2G',
    }),
  });
  assert.equal(first.status, 202);
  const firstData = await first.json();
  assert.ok(firstData.payloadBytes < 51200);
  assert.equal(firstData.smsFallbackTriggered, true);
  assert.equal(firstData.deduplicated, false);
  assert.ok(firstData.smsReceipt.includes(firstData.orderId));

  // Double-tap replay with same Idempotency-Key returns same orderId with deduplicated=true
  const second = await fetch(`${BASE_URL}/v2/orders/offline-sync`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': token },
    body: JSON.stringify({
      origin: 'Stasiun Sudirman',
      destination: 'SCBD Tower 2',
      networkMode: '2G',
    }),
  });
  assert.equal(second.status, 200);
  const secondData = await second.json();
  assert.equal(secondData.deduplicated, true);
  assert.equal(secondData.orderId, firstData.orderId);

  // Oversized payload (>= 50 KB) rejected with HTTP 413
  const huge = await fetch(`${BASE_URL}/v2/orders/offline-sync`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': 'OFFLINE-HUGE-001' },
    body: JSON.stringify({
      origin: 'A'.repeat(55000),
      destination: 'SCBD',
      networkMode: '2G',
    }),
  });
  assert.equal(huge.status, 413);
});
