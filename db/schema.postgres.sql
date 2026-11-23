-- ============================================================================
-- Gojek Clone (Release 2.1 - 2.2) Production PostgreSQL + PostGIS DDL
-- Selaras PRD Bab 3 (Desain Skema Basis Data - 9 Entitas UML)
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "postgis";

-- ENUM types
CREATE TYPE safety_trigger_type AS ENUM ('SOS', 'DEV', 'STOP');
CREATE TYPE safety_alert_status AS ENUM ('OPEN', 'RESOLVED');
CREATE TYPE offline_fallback_channel AS ENUM ('DATA', 'SMS');
CREATE TYPE offline_sync_state AS ENUM ('PEND', 'SYNCED', 'FAILED');
CREATE TYPE commute_sub_status AS ENUM ('ACTIVE', 'PAUSED', 'EXPIRED');
CREATE TYPE eco_vehicle_power AS ENUM ('EV', 'CARPOOL');

-- 1. safety_alerts (Safety Service - FR-13)
CREATE TABLE safety_alerts (
  alert_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  trip_id UUID NOT NULL,
  trigger_type safety_trigger_type NOT NULL,
  live_share_url TEXT NOT NULL,
  share_token VARCHAR(64) NOT NULL UNIQUE,
  encrypted_audio_hash VARCHAR(128) NOT NULL,
  audio_retention_until TIMESTAMPTZ NOT NULL DEFAULT (NOW() + INTERVAL '30 days'),
  status safety_alert_status NOT NULL DEFAULT 'OPEN',
  satgas_ticket_id VARCHAR(64) NOT NULL,
  current_lat DOUBLE PRECISION NOT NULL,
  current_lng DOUBLE PRECISION NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_safety_alerts_trip_status ON safety_alerts (trip_id, status);
CREATE INDEX idx_safety_alerts_retention ON safety_alerts (audio_retention_until);

-- 2. emergency_contacts (Safety Service - FR-13)
CREATE TABLE emergency_contacts (
  contact_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL,
  name VARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  is_verified BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_emergency_contacts_user ON emergency_contacts (user_id);

-- Enforce max 3 active emergency contacts per user_id
CREATE OR REPLACE FUNCTION enforce_max_emergency_contacts()
RETURNS TRIGGER AS $$
BEGIN
  IF (SELECT COUNT(*) FROM emergency_contacts WHERE user_id = NEW.user_id) >= 3 THEN
    RAISE EXCEPTION 'Maksimal 3 kontak darurat aktif per pengguna (FR-13)';
  END IF;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_max_emergency_contacts
BEFORE INSERT ON emergency_contacts
FOR EACH ROW EXECUTE FUNCTION enforce_max_emergency_contacts();

-- 3. offline_order_queues (Offline Sync Gateway - FR-17)
CREATE TABLE offline_order_queues (
  queue_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL,
  idempotency_token VARCHAR(64) NOT NULL UNIQUE,
  compressed_payload BYTEA NOT NULL,
  payload_bytes INT NOT NULL CHECK (payload_bytes < 51200),
  fallback_channel offline_fallback_channel NOT NULL DEFAULT 'DATA',
  sync_state offline_sync_state NOT NULL DEFAULT 'PEND',
  order_id UUID NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX idx_offline_queues_idempotency ON offline_order_queues (idempotency_token);

-- 4. carpool_pools (Carpool Matching Engine - FR-14)
CREATE TABLE carpool_pools (
  pool_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  driver_id UUID NOT NULL,
  corridor_polyline GEOGRAPHY(LINESTRING, 4326) NOT NULL,
  max_seats SMALLINT NOT NULL CHECK (max_seats BETWEEN 2 AND 3),
  max_detour_min SMALLINT NOT NULL DEFAULT 10 CHECK (max_detour_min <= 10),
  is_ev BOOLEAN NOT NULL DEFAULT FALSE,
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_carpool_pools_corridor ON carpool_pools USING GIST (corridor_polyline);

-- 5. carpool_bookings (Carpool Matching Engine - FR-14)
CREATE TABLE carpool_bookings (
  booking_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  pool_id UUID NOT NULL REFERENCES carpool_pools (pool_id) ON DELETE CASCADE,
  passenger_id UUID NOT NULL,
  passenger_alias VARCHAR(40) NOT NULL,
  discount_pct NUMERIC(4,2) NOT NULL CHECK (discount_pct BETWEEN 30.00 AND 40.00),
  split_fare NUMERIC(12,2) NOT NULL CHECK (split_fare >= 0),
  pickup_seq SMALLINT NOT NULL CHECK (pickup_seq BETWEEN 1 AND 3),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_carpool_bookings_pool_seq ON carpool_bookings (pool_id, pickup_seq);

-- 6. commute_subscriptions (Subscription Service - FR-15)
CREATE TABLE commute_subscriptions (
  sub_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL,
  schedule_cron VARCHAR(50) NOT NULL,
  fixed_fare_cap NUMERIC(12,2) NOT NULL CHECK (fixed_fare_cap > 0),
  preferred_driver_id UUID NULL,
  valid_until DATE NOT NULL,
  status commute_sub_status NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_commute_subs_status_valid ON commute_subscriptions (status, valid_until);

-- 7. multi_stop_waypoints (Subscription Service - FR-15)
CREATE TABLE multi_stop_waypoints (
  stop_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  sub_id UUID NOT NULL REFERENCES commute_subscriptions (sub_id) ON DELETE CASCADE,
  sequence_order SMALLINT NOT NULL CHECK (sequence_order BETWEEN 1 AND 3),
  lat DOUBLE PRECISION NOT NULL,
  lng DOUBLE PRECISION NOT NULL,
  address_label TEXT NOT NULL,
  wait_limit_sec INT NOT NULL DEFAULT 300 CHECK (wait_limit_sec > 0),
  CONSTRAINT uq_multi_stop_sub_seq UNIQUE (sub_id, sequence_order)
);

-- 8. eco_trip_records (Eco-Analytics Service - FR-16)
CREATE TABLE eco_trip_records (
  record_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  trip_id UUID NOT NULL UNIQUE,
  user_id UUID NOT NULL,
  vehicle_power eco_vehicle_power NOT NULL,
  distance_km NUMERIC(8,2) NOT NULL CHECK (distance_km > 0),
  co2_saved_gram NUMERIC(10,2) NOT NULL CHECK (co2_saved_gram >= 0),
  points_earned INT NOT NULL CHECK (points_earned >= 0),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX idx_eco_trip_records_trip ON eco_trip_records (trip_id);

-- 9. eco_point_wallets (Eco-Analytics Service - FR-16)
CREATE TABLE eco_point_wallets (
  wallet_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL UNIQUE,
  point_balance INT NOT NULL DEFAULT 0 CHECK (point_balance >= 0),
  total_co2_kg NUMERIC(10,3) NOT NULL DEFAULT 0,
  version INT NOT NULL DEFAULT 1,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
