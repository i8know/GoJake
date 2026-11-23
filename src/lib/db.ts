import fs from 'node:fs';
import path from 'node:path';
import { DatabaseSync } from 'node:sqlite';
import { encryptAudioChunkAes256 } from './crypto';
import type { EcoRewardItem } from './types';

export const DEFAULT_USER_ID = 'usr-siska-001';
export const DEFAULT_USER_NAME = 'Siska Safitri';
export const DEFAULT_USER_PHONE = '+6281288219000';
export const DEFAULT_TRIP_ID = 'trip-active-001';
export const DEFAULT_GUARDIAN_TOKEN = 'guardian-siska-live-2026';

export const ECO_REWARDS_CATALOG: EcoRewardItem[] = [
  {
    rewardId: 'rwd-ev-voucher',
    title: 'Voucher Diskon 50% GoCar & GoRide EV',
    partner: 'Gojek EV Eco-Fleet',
    pointsRequired: 300,
    icon: '⚡',
    category: 'voucher',
    description: 'Potongan hingga Rp 15.000 untuk 3 perjalanan armada listrik bebas emisi.',
  },
  {
    rewardId: 'rwd-coffee-tumbler',
    title: 'Voucher Kopi Keliling Ramah Lingkungan',
    partner: 'Kopi Keliling Nusantara',
    pointsRequired: 400,
    icon: '☕',
    category: 'lifestyle',
    description: 'Gratis 1 gelas Cold Brew saat membawa tumbler pribadi di gerai mitra.',
  },
  {
    rewardId: 'rwd-mangrove-adopt',
    title: 'Donasi 1 Bibit Pohon Mangrove Pesisir',
    partner: 'Yayasan LindungiHutan',
    pointsRequired: 500,
    icon: '🌳',
    category: 'donation',
    description: 'Adopsi bibit mangrove Muara Gembong lengkap dengan sertifikat & tag GPS.',
  },
  {
    rewardId: 'rwd-zerowaste-mart',
    title: 'Diskon 30% Belanja Eco-Refill Organik',
    partner: 'ZeroWaste Mart ID',
    pointsRequired: 600,
    icon: '🥬',
    category: 'lifestyle',
    description: 'Potongan paket kebutuhan harian tanpa kemasan plastik sekali pakai.',
  },
];

let dbInstance: DatabaseSync | null = null;
let currentDbPath: string | null = null;

export function getDb(): DatabaseSync {
  const targetPath =
    process.env.GOJEK_DB_PATH ||
    path.join(process.cwd(), 'data', 'gojek_clone.db');

  if (dbInstance && currentDbPath === targetPath) {
    return dbInstance;
  }

  if (targetPath !== ':memory:') {
    const dir = path.dirname(targetPath);
    if (!fs.existsSync(dir)) {
      fs.mkdirSync(dir, { recursive: true });
    }
  }

  const db = new DatabaseSync(targetPath);
  db.exec('PRAGMA foreign_keys = ON;');
  if (targetPath !== ':memory:') {
    db.exec('PRAGMA journal_mode = WAL;');
  }

  initializeSchema(db);
  seedDatabaseIfEmpty(db);

  dbInstance = db;
  currentDbPath = targetPath;
  return db;
}

export function resetDbForTests(): void {
  if (dbInstance) {
    dbInstance.close();
  }
  dbInstance = null;
  currentDbPath = null;
}

function initializeSchema(db: DatabaseSync): void {
  db.exec(`
    -- Operational reference: drivers
    CREATE TABLE IF NOT EXISTS drivers (
      driver_id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      initials TEXT NOT NULL,
      rating REAL NOT NULL,
      vehicle_model TEXT NOT NULL,
      vehicle_plate TEXT NOT NULL,
      vehicle_type TEXT NOT NULL CHECK(vehicle_type IN ('EV', 'ICE')),
      service_tier TEXT NOT NULL,
      distance_km REAL NOT NULL DEFAULT 1.5,
      is_favorite_eligible INTEGER NOT NULL DEFAULT 1,
      face_verified INTEGER NOT NULL DEFAULT 1
    );

    -- Operational reference: trips
    CREATE TABLE IF NOT EXISTS trips (
      trip_id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      driver_id TEXT NOT NULL,
      service_type TEXT NOT NULL,
      vehicle_power TEXT NOT NULL DEFAULT 'ICE',
      origin_label TEXT NOT NULL,
      destination_label TEXT NOT NULL,
      distance_km REAL NOT NULL DEFAULT 8.4,
      regular_fare REAL NOT NULL DEFAULT 40000,
      final_fare REAL NOT NULL DEFAULT 24000,
      discount_pct REAL NOT NULL DEFAULT 0,
      status TEXT NOT NULL DEFAULT 'ON_TRIP',
      current_lat REAL NOT NULL DEFAULT -6.2441,
      current_lng REAL NOT NULL DEFAULT 106.8005,
      speed_kmh INTEGER NOT NULL DEFAULT 38,
      eta_minutes INTEGER NOT NULL DEFAULT 14,
      remaining_km REAL NOT NULL DEFAULT 4.2,
      passenger_battery INTEGER NOT NULL DEFAULT 78,
      deviation_km REAL NOT NULL DEFAULT 0,
      share_token TEXT UNIQUE,
      created_at TEXT NOT NULL DEFAULT (datetime('now')),
      completed_at TEXT NULL
    );

    -- 1. safety_alerts (PRD Table 1 - Safety Service / FR-13)
    CREATE TABLE IF NOT EXISTS safety_alerts (
      alert_id TEXT PRIMARY KEY,
      trip_id TEXT NOT NULL,
      trigger_type TEXT NOT NULL CHECK(trigger_type IN ('SOS', 'DEV', 'STOP')),
      live_share_url TEXT NOT NULL,
      share_token TEXT NOT NULL UNIQUE,
      encrypted_audio_hash TEXT NOT NULL,
      audio_retention_until TEXT NOT NULL,
      status TEXT NOT NULL DEFAULT 'OPEN' CHECK(status IN ('OPEN', 'RESOLVED')),
      satgas_ticket_id TEXT NOT NULL,
      current_lat REAL NOT NULL,
      current_lng REAL NOT NULL,
      deviation_km REAL NOT NULL DEFAULT 0,
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );
    CREATE INDEX IF NOT EXISTS idx_safety_alerts_trip_status ON safety_alerts (trip_id, status);

    -- 2. emergency_contacts (PRD Table 2 - Safety Service / FR-13)
    CREATE TABLE IF NOT EXISTS emergency_contacts (
      contact_id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      name TEXT NOT NULL,
      phone TEXT NOT NULL,
      relation TEXT NOT NULL DEFAULT 'Keluarga',
      is_verified INTEGER NOT NULL DEFAULT 1,
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );
    CREATE INDEX IF NOT EXISTS idx_emergency_contacts_user ON emergency_contacts (user_id);

    CREATE TRIGGER IF NOT EXISTS trg_max_emergency_contacts
    BEFORE INSERT ON emergency_contacts
    BEGIN
      SELECT CASE
        WHEN (SELECT COUNT(*) FROM emergency_contacts WHERE user_id = NEW.user_id) >= 3
        THEN RAISE(ABORT, 'MAX_EMERGENCY_CONTACTS_EXCEEDED')
      END;
    END;

    -- 3. offline_order_queues (PRD Table 3 - Offline Sync Gateway / FR-17)
    CREATE TABLE IF NOT EXISTS offline_order_queues (
      queue_id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      idempotency_token TEXT NOT NULL UNIQUE,
      compressed_payload BLOB NOT NULL,
      payload_bytes INTEGER NOT NULL CHECK(payload_bytes < 51200),
      fallback_channel TEXT NOT NULL DEFAULT 'DATA' CHECK(fallback_channel IN ('DATA', 'SMS')),
      sync_state TEXT NOT NULL DEFAULT 'PEND' CHECK(sync_state IN ('PEND', 'SYNCED', 'FAILED')),
      order_id TEXT NOT NULL,
      sms_summary TEXT NULL,
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );
    CREATE UNIQUE INDEX IF NOT EXISTS idx_offline_queues_idempotency ON offline_order_queues (idempotency_token);

    -- 4. carpool_pools (PRD Table 4 - Carpool Matching Engine / FR-14)
    CREATE TABLE IF NOT EXISTS carpool_pools (
      pool_id TEXT PRIMARY KEY,
      driver_id TEXT NOT NULL,
      corridor_polyline TEXT NOT NULL,
      max_seats INTEGER NOT NULL DEFAULT 3 CHECK(max_seats BETWEEN 2 AND 3),
      max_detour_min INTEGER NOT NULL DEFAULT 10 CHECK(max_detour_min <= 10),
      is_ev INTEGER NOT NULL DEFAULT 0,
      status TEXT NOT NULL DEFAULT 'OPEN',
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );

    -- 5. carpool_bookings (PRD Table 5 - Carpool Matching Engine / FR-14)
    CREATE TABLE IF NOT EXISTS carpool_bookings (
      booking_id TEXT PRIMARY KEY,
      pool_id TEXT NOT NULL REFERENCES carpool_pools(pool_id) ON DELETE CASCADE,
      passenger_id TEXT NOT NULL,
      passenger_alias TEXT NOT NULL,
      origin_label TEXT NOT NULL,
      destination_label TEXT NOT NULL,
      regular_fare REAL NOT NULL,
      discount_pct REAL NOT NULL CHECK(discount_pct BETWEEN 30 AND 40),
      split_fare REAL NOT NULL CHECK(split_fare >= 0),
      pickup_seq INTEGER NOT NULL CHECK(pickup_seq BETWEEN 1 AND 3),
      estimated_detour_min INTEGER NOT NULL DEFAULT 6 CHECK(estimated_detour_min <= 10),
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );
    CREATE INDEX IF NOT EXISTS idx_carpool_bookings_pool_seq ON carpool_bookings (pool_id, pickup_seq);

    -- 6. commute_subscriptions (PRD Table 6 - Subscription Service / FR-15)
    CREATE TABLE IF NOT EXISTS commute_subscriptions (
      sub_id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      package_name TEXT NOT NULL DEFAULT 'Paket Komuter Prioritas SCBD',
      schedule_cron TEXT NOT NULL,
      fixed_fare_cap REAL NOT NULL CHECK(fixed_fare_cap > 0),
      preferred_driver_id TEXT NULL,
      valid_until TEXT NOT NULL,
      status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK(status IN ('ACTIVE', 'PAUSED', 'EXPIRED')),
      quota_total INTEGER NOT NULL DEFAULT 20,
      quota_used INTEGER NOT NULL DEFAULT 0,
      auto_renew INTEGER NOT NULL DEFAULT 1,
      last_dispatched_slot TEXT NULL,
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );
    CREATE INDEX IF NOT EXISTS idx_commute_subs_status_valid ON commute_subscriptions (status, valid_until);

    -- 7. multi_stop_waypoints (PRD Table 7 - Subscription Service / FR-15)
    CREATE TABLE IF NOT EXISTS multi_stop_waypoints (
      stop_id TEXT PRIMARY KEY,
      sub_id TEXT NOT NULL REFERENCES commute_subscriptions(sub_id) ON DELETE CASCADE,
      sequence_order INTEGER NOT NULL CHECK(sequence_order BETWEEN 1 AND 3),
      lat REAL NOT NULL,
      lng REAL NOT NULL,
      address_label TEXT NOT NULL,
      wait_limit_sec INTEGER NOT NULL DEFAULT 300 CHECK(wait_limit_sec > 0),
      UNIQUE(sub_id, sequence_order)
    );

    -- 8. eco_trip_records (PRD Table 8 - Eco-Analytics Service / FR-16)
    CREATE TABLE IF NOT EXISTS eco_trip_records (
      record_id TEXT PRIMARY KEY,
      trip_id TEXT NOT NULL UNIQUE,
      user_id TEXT NOT NULL,
      vehicle_power TEXT NOT NULL CHECK(vehicle_power IN ('EV', 'CARPOOL')),
      distance_km REAL NOT NULL CHECK(distance_km > 0),
      co2_saved_gram REAL NOT NULL CHECK(co2_saved_gram >= 0),
      points_earned INTEGER NOT NULL CHECK(points_earned >= 0),
      route_label TEXT NOT NULL DEFAULT 'Fatmawati -> SCBD Tower 2',
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );
    CREATE UNIQUE INDEX IF NOT EXISTS idx_eco_trip_records_trip ON eco_trip_records (trip_id);

    -- 9. eco_point_wallets (PRD Table 9 - Eco-Analytics Service / FR-16)
    CREATE TABLE IF NOT EXISTS eco_point_wallets (
      wallet_id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL UNIQUE,
      point_balance INTEGER NOT NULL DEFAULT 0 CHECK(point_balance >= 0),
      total_co2_kg REAL NOT NULL DEFAULT 0,
      version INTEGER NOT NULL DEFAULT 1,
      updated_at TEXT NOT NULL DEFAULT (datetime('now'))
    );

    -- Supporting operational tables: redemptions, Kafka event log, feature flags, satgas tickets
    CREATE TABLE IF NOT EXISTS eco_redemptions (
      redemption_id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      reward_id TEXT NOT NULL,
      reward_title TEXT NOT NULL,
      points_spent INTEGER NOT NULL,
      voucher_code TEXT NOT NULL,
      idempotency_key TEXT NOT NULL UNIQUE,
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );

    CREATE TABLE IF NOT EXISTS event_logs (
      event_id TEXT PRIMARY KEY,
      topic TEXT NOT NULL,
      producer TEXT NOT NULL,
      consumers TEXT NOT NULL,
      payload_json TEXT NOT NULL,
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );

    CREATE TABLE IF NOT EXISTS feature_flags (
      flag_key TEXT PRIMARY KEY,
      release_tag TEXT NOT NULL,
      label TEXT NOT NULL,
      rollout_pct INTEGER NOT NULL DEFAULT 100,
      enabled INTEGER NOT NULL DEFAULT 1
    );
  `);
}

function seedDatabaseIfEmpty(db: DatabaseSync): void {
  const driverCount = db
    .prepare('SELECT COUNT(*) as cnt FROM drivers')
    .get() as { cnt: number };

  if (driverCount.cnt > 0) {
    return;
  }

  // 1. Seed Drivers (including EV fleet & 5.0 rated favorite drivers within 3 km)
  const insertDriver = db.prepare(`
    INSERT INTO drivers (
      driver_id, name, initials, rating, vehicle_model, vehicle_plate,
      vehicle_type, service_tier, distance_km, is_favorite_eligible, face_verified
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `);

  insertDriver.run(
    'drv-bambang-001',
    'Bambang Prasetyo',
    'BP',
    5.0,
    'Toyota Avanza Putih',
    'B 1294 KRO',
    'ICE',
    'GoCar',
    1.4,
    1,
    1
  );
  insertDriver.run(
    'drv-ev-001',
    'Dewi Kartika',
    'DK',
    5.0,
    'Hyundai Ioniq 5 Putih (EV)',
    'B 2025 EVG',
    'EV',
    'GoCar EV',
    1.8,
    1,
    1
  );
  insertDriver.run(
    'drv-ev-002',
    'Bagus Pratama',
    'BG',
    4.95,
    'Electrum H5 Hijau (EV)',
    'B 4108 EVR',
    'EV',
    'GoRide EV',
    0.9,
    1,
    1
  );
  insertDriver.run(
    'drv-hendra-001',
    'Hendra Gunawan',
    'HG',
    4.92,
    'Honda Mobilio Abu',
    'B 2041 TZA',
    'ICE',
    'GoCar',
    2.3,
    0,
    1
  );

  // 2. Seed Emergency Contacts (2 verified contacts; user can add up to 3 max)
  const insertContact = db.prepare(`
    INSERT INTO emergency_contacts (contact_id, user_id, name, phone, relation, is_verified)
    VALUES (?, ?, ?, ?, ?, ?)
  `);
  insertContact.run('cnt-001', DEFAULT_USER_ID, 'Ibu Ratna Safitri', '+62 811-2233-4455', 'Ibu', 1);
  insertContact.run('cnt-002', DEFAULT_USER_ID, 'Dimas Pratama', '+62 812-7788-9900', 'Suami', 1);

  // 3. Seed Active Trip for SCR-03 & Live Guardian SCR-05
  db.prepare(`
    INSERT INTO trips (
      trip_id, user_id, driver_id, service_type, vehicle_power, origin_label,
      destination_label, distance_km, regular_fare, final_fare, discount_pct,
      status, current_lat, current_lng, speed_kmh, eta_minutes, remaining_km,
      passenger_battery, deviation_km, share_token
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    DEFAULT_TRIP_ID,
    DEFAULT_USER_ID,
    'drv-bambang-001',
    'GoBareng',
    'CARPOOL',
    'Jl. Fatmawati Raya No. 42 (Rumah)',
    'SCBD Tower 2, Sudirman (Kantor)',
    8.4,
    40000,
    24000,
    40,
    'ON_TRIP',
    -6.2441,
    106.8005,
    38,
    14,
    4.2,
    78,
    0,
    DEFAULT_GUARDIAN_TOKEN
  );

  // 4. Seed Carpool Pool with existing co-rider (Rian P.) so matching immediately finds a shared corridor
  db.prepare(`
    INSERT INTO carpool_pools (pool_id, driver_id, corridor_polyline, max_seats, max_detour_min, is_ev, status)
    VALUES (?, ?, ?, ?, ?, ?, ?)
  `).run(
    'pool-scbd-001',
    'drv-bambang-001',
    'LINESTRING(106.7972 -6.2889, 106.8005 -6.2441, 106.8087 -6.2255)',
    3,
    10,
    0,
    'OPEN'
  );

  db.prepare(`
    INSERT INTO carpool_bookings (
      booking_id, pool_id, passenger_id, passenger_alias, origin_label,
      destination_label, regular_fare, discount_pct, split_fare, pickup_seq, estimated_detour_min
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    'bkg-rian-001',
    'pool-scbd-001',
    'usr-rian-002',
    'Rian P.',
    'Lobi Menara Palma, Kuningan',
    'Gedung Bursa Efek (SCBD)',
    40000,
    40,
    24000,
    2,
    6
  );

  // Seed an EV Carpool pool too so EV-only filter finds EV carpool cleanly
  db.prepare(`
    INSERT INTO carpool_pools (pool_id, driver_id, corridor_polyline, max_seats, max_detour_min, is_ev, status)
    VALUES (?, ?, ?, ?, ?, ?, ?)
  `).run(
    'pool-ev-scbd-002',
    'drv-ev-001',
    'LINESTRING(106.7972 -6.2889, 106.8030 -6.2400, 106.8087 -6.2255)',
    3,
    10,
    1,
    'OPEN'
  );

  db.prepare(`
    INSERT INTO carpool_bookings (
      booking_id, pool_id, passenger_id, passenger_alias, origin_label,
      destination_label, regular_fare, discount_pct, split_fare, pickup_seq, estimated_detour_min
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    'bkg-nadia-002',
    'pool-ev-scbd-002',
    'usr-nadia-003',
    'Nadia K.',
    'MRT Cipete Raya',
    'Pacific Place SCBD',
    45000,
    36,
    28800,
    2,
    5
  );

  // 5. Seed Active GoCommute Subscription & 3 Multi-Stop Waypoints
  db.prepare(`
    INSERT INTO commute_subscriptions (
      sub_id, user_id, package_name, schedule_cron, fixed_fare_cap,
      preferred_driver_id, valid_until, status, quota_total, quota_used, auto_renew
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    'sub-commute-001',
    DEFAULT_USER_ID,
    'Paket Komuter Prioritas SCBD',
    '30 7 * * 1-5',
    22000,
    'drv-bambang-001',
    '2026-12-31',
    'ACTIVE',
    20,
    6,
    1
  );

  const insertWaypoint = db.prepare(`
    INSERT INTO multi_stop_waypoints (stop_id, sub_id, sequence_order, lat, lng, address_label, wait_limit_sec)
    VALUES (?, ?, ?, ?, ?, ?, ?)
  `);
  insertWaypoint.run('wp-001', 'sub-commute-001', 1, -6.2889, 106.7972, 'Jl. Fatmawati Raya No. 42 (Rumah)', 300);
  insertWaypoint.run('wp-002', 'sub-commute-001', 2, -6.2712, 106.7995, 'Daycare Bintang Kecil, Cilandak', 300);
  insertWaypoint.run('wp-003', 'sub-commute-001', 3, -6.2255, 106.8087, 'SCBD Tower 2, Sudirman (Kantor)', 300);

  // 6. Seed EcoPointWallet & 4 historical EcoTripRecords
  db.prepare(`
    INSERT INTO eco_point_wallets (wallet_id, user_id, point_balance, total_co2_kg, version)
    VALUES (?, ?, ?, ?, ?)
  `).run('wallet-siska-001', DEFAULT_USER_ID, 1450, 18.4, 1);

  const insertEco = db.prepare(`
    INSERT INTO eco_trip_records (
      record_id, trip_id, user_id, vehicle_power, distance_km, co2_saved_gram,
      points_earned, route_label, created_at
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
  `);

  insertEco.run('eco-rec-001', 'trip-hist-001', DEFAULT_USER_ID, 'CARPOOL', 8.4, 588, 35, 'GoBareng Fatmawati -> SCBD Tower 2', '2026-11-22 08:47:00');
  insertEco.run('eco-rec-002', 'trip-hist-002', DEFAULT_USER_ID, 'EV', 6.2, 744, 42, 'GoCar EV SCBD -> Pondok Indah', '2026-11-19 17:52:00');
  insertEco.run('eco-rec-003', 'trip-hist-003', DEFAULT_USER_ID, 'EV', 4.5, 540, 28, 'GoRide EV Rumah -> MRT Fatmawati', '2026-11-12 07:40:00');
  insertEco.run('eco-rec-004', 'trip-hist-004', DEFAULT_USER_ID, 'CARPOOL', 9.1, 637, 38, 'GoBareng Cilandak -> Sudirman', '2026-11-05 08:25:00');

  // 7. Seed Feature Flags (ADR-04 Canary Release Controls)
  const insertFlag = db.prepare(`
    INSERT INTO feature_flags (flag_key, release_tag, label, rollout_pct, enabled)
    VALUES (?, ?, ?, ?, ?)
  `);
  insertFlag.run('fr13_gosafe_sos', 'R2.1', 'FR-13 GoSafe SOS & Live Guardian (AES-256)', 100, 1);
  insertFlag.run('fr14_gobareng_carpool', 'R2.1', 'FR-14 GoBareng Smart Carpool (30-40% Diskon)', 100, 1);
  insertFlag.run('fr17_offline_sms', 'R2.1', 'FR-17 Mode Sinyal Lemah & SMS Fallback (<50KB)', 100, 1);
  insertFlag.run('fr15_gocommute_sub', 'R2.2', 'FR-15 GoCommute Langganan & Multi-Stop', 100, 1);
  insertFlag.run('fr16_gogreen_tracker', 'R2.2', 'FR-16 GoGreen EV Filter & Carbon Tracker', 100, 1);

  // 8. Seed initial Kafka Event Bus entries
  const sampleAudio = encryptAudioChunkAes256('seed-cabin-audio-telemetry-check');
  const insertEvent = db.prepare(`
    INSERT INTO event_logs (event_id, topic, producer, consumers, payload_json)
    VALUES (?, ?, ?, ?, ?)
  `);
  insertEvent.run(
    'evt-seed-001',
    'trip.telemetry.gps',
    'Location Service',
    'Safety Service',
    JSON.stringify({
      tripId: DEFAULT_TRIP_ID,
      lat: -6.2441,
      lng: 106.8005,
      speed: 38,
      expectedPolylineId: 'poly-fatmawati-scbd',
      audioHashPreview: sampleAudio.cipherHash.slice(0, 16),
    })
  );
  insertEvent.run(
    'evt-seed-002',
    'trip.completed.v2',
    'Order Service',
    'Eco-Analytics Service, Carpool Engine',
    JSON.stringify({
      tripId: 'trip-hist-001',
      userId: DEFAULT_USER_ID,
      distanceKm: 8.4,
      isEV: false,
      isCarpool: true,
      finalFare: 24000,
    })
  );
}
