-- ============================================================================
-- Gojek Clone Mobile (Release 2.1 - 2.2) Supabase Migration
-- PostgreSQL 17 + PostGIS + Row-Level Security + Realtime + Storage (UU PDP)
-- Selaras PRD v2.0 & Supabase Postgres Best Practices
-- ============================================================================

create schema if not exists extensions;
create schema if not exists private;

create extension if not exists "pgcrypto" with schema extensions;
create extension if not exists "postgis" with schema extensions;

-- ----------------------------------------------------------------------------
-- 1. ENUM Types
-- ----------------------------------------------------------------------------
do $$ begin
  create type public.safety_trigger_type as enum ('SOS', 'DEV', 'STOP');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.safety_alert_status as enum ('OPEN', 'RESOLVED');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.offline_fallback_channel as enum ('DATA', 'SMS');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.offline_sync_state as enum ('PEND', 'SYNCED', 'FAILED');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.commute_sub_status as enum ('ACTIVE', 'PAUSED', 'EXPIRED');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.eco_vehicle_power as enum ('EV', 'CARPOOL');
exception when duplicate_object then null; end $$;

-- ----------------------------------------------------------------------------
-- 2. Reference Operational Tables (drivers, trips)
-- ----------------------------------------------------------------------------
create table if not exists public.drivers (
  driver_id uuid primary key default gen_random_uuid(),
  name text not null,
  initials text not null,
  rating numeric(3,2) not null check (rating between 1.00 and 5.00),
  vehicle_model text not null,
  vehicle_plate text not null unique,
  vehicle_type text not null check (vehicle_type in ('EV', 'ICE')),
  service_tier text not null,
  distance_km numeric(5,2) not null default 1.50,
  is_favorite_eligible boolean not null default true,
  face_verified boolean not null default true,
  created_at timestamptz not null default now()
);
create index if not exists idx_drivers_vehicle_type on public.drivers (vehicle_type, rating desc);

create table if not exists public.trips (
  trip_id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  driver_id uuid not null references public.drivers(driver_id),
  service_type text not null,
  vehicle_power text not null default 'ICE' check (vehicle_power in ('EV', 'CARPOOL', 'ICE')),
  origin_label text not null,
  destination_label text not null,
  distance_km numeric(8,2) not null default 8.40 check (distance_km > 0),
  regular_fare numeric(12,2) not null default 40000,
  final_fare numeric(12,2) not null default 24000,
  discount_pct numeric(4,2) not null default 0,
  status text not null default 'ON_TRIP' check (status in ('SEARCHING', 'ON_TRIP', 'COMPLETED', 'CANCELLED')),
  current_lat double precision not null default -6.2441,
  current_lng double precision not null default 106.8005,
  speed_kmh smallint not null default 38,
  eta_minutes smallint not null default 14,
  remaining_km numeric(6,2) not null default 4.20,
  passenger_battery smallint not null default 78 check (passenger_battery between 0 and 100),
  deviation_km numeric(6,2) not null default 0,
  share_token text unique,
  created_at timestamptz not null default now(),
  completed_at timestamptz null
);
create index if not exists idx_trips_user_id on public.trips (user_id, status);
create index if not exists idx_trips_driver_id on public.trips (driver_id);

-- ----------------------------------------------------------------------------
-- 3. Nine Core Domain Entities (PRD Class Diagram Bab 8.5)
-- ----------------------------------------------------------------------------

-- Entity 1: safety_alerts (FR-13 GoSafe SOS)
create table if not exists public.safety_alerts (
  alert_id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  trip_id uuid not null references public.trips(trip_id) on delete cascade,
  trigger_type public.safety_trigger_type not null,
  live_share_url text not null,
  share_token text not null unique,
  encrypted_audio_hash text not null,
  audio_storage_path text null,
  audio_retention_until timestamptz not null default (now() + interval '30 days'),
  status public.safety_alert_status not null default 'OPEN',
  satgas_ticket_id text not null,
  current_lat double precision not null,
  current_lng double precision not null,
  deviation_km numeric(6,2) not null default 0,
  created_at timestamptz not null default now()
);
create index if not exists idx_safety_alerts_trip_status on public.safety_alerts (trip_id, status);
create index if not exists idx_safety_alerts_user_id on public.safety_alerts (user_id);
create index if not exists idx_safety_alerts_retention on public.safety_alerts (audio_retention_until);

-- Entity 2: emergency_contacts (FR-13, max 3 active per user_id)
create table if not exists public.emergency_contacts (
  contact_id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  name text not null,
  phone text not null,
  relation text not null default 'Keluarga',
  is_verified boolean not null default true,
  created_at timestamptz not null default now()
);
create index if not exists idx_emergency_contacts_user_id on public.emergency_contacts (user_id);

create or replace function public.enforce_max_emergency_contacts()
returns trigger
language plpgsql
security invoker
set search_path = ''
as $$
begin
  if (select count(*) from public.emergency_contacts where user_id = new.user_id) >= 3 then
    raise exception 'MAX_EMERGENCY_CONTACTS_EXCEEDED: Maksimal 3 kontak darurat aktif per pengguna (FR-13)';
  end if;
  return new;
end;
$$;

drop trigger if exists trg_max_emergency_contacts on public.emergency_contacts;
create trigger trg_max_emergency_contacts
before insert on public.emergency_contacts
for each row execute function public.enforce_max_emergency_contacts();

-- Entity 3: offline_order_queues (FR-17 Mode Sinyal Lemah & SMS Fallback)
create table if not exists public.offline_order_queues (
  queue_id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  idempotency_token text not null unique,
  compressed_payload bytea not null,
  payload_bytes integer not null check (payload_bytes > 0 and payload_bytes < 51200),
  fallback_channel public.offline_fallback_channel not null default 'DATA',
  sync_state public.offline_sync_state not null default 'PEND',
  order_id text not null,
  sms_summary text null,
  created_at timestamptz not null default now()
);
create index if not exists idx_offline_order_queues_user_id on public.offline_order_queues (user_id, created_at desc);

-- Entity 4: carpool_pools (FR-14 GoBareng, PostGIS corridor LINESTRING)
create table if not exists public.carpool_pools (
  pool_id uuid primary key default gen_random_uuid(),
  driver_id uuid not null references public.drivers(driver_id),
  corridor_polyline extensions.geography(linestring, 4326) not null,
  max_seats smallint not null default 3 check (max_seats between 2 and 3),
  max_detour_min smallint not null default 10 check (max_detour_min <= 10),
  is_ev boolean not null default false,
  status text not null default 'OPEN' check (status in ('OPEN', 'FULL', 'COMPLETED', 'CANCELLED')),
  created_at timestamptz not null default now()
);
create index if not exists idx_carpool_pools_driver_id on public.carpool_pools (driver_id);
create index if not exists idx_carpool_pools_corridor_gist on public.carpool_pools using gist (corridor_polyline);

-- Entity 5: carpool_bookings (FR-14 GoBareng, 30-40% discount, masked alias)
create table if not exists public.carpool_bookings (
  booking_id uuid primary key default gen_random_uuid(),
  pool_id uuid not null references public.carpool_pools(pool_id) on delete cascade,
  passenger_id uuid not null references auth.users(id) on delete cascade,
  passenger_alias text not null,
  origin_label text not null,
  destination_label text not null,
  regular_fare numeric(12,2) not null check (regular_fare > 0),
  discount_pct numeric(4,2) not null check (discount_pct between 30.00 and 40.00),
  split_fare numeric(12,2) not null check (split_fare >= 0),
  pickup_seq smallint not null check (pickup_seq between 1 and 3),
  estimated_detour_min smallint not null default 6 check (estimated_detour_min <= 10),
  created_at timestamptz not null default now()
);
create index if not exists idx_carpool_bookings_pool_seq on public.carpool_bookings (pool_id, pickup_seq);
create index if not exists idx_carpool_bookings_passenger_id on public.carpool_bookings (passenger_id);

-- Entity 6: commute_subscriptions (FR-15 GoCommute)
create table if not exists public.commute_subscriptions (
  sub_id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  package_name text not null default 'Paket Komuter Prioritas SCBD',
  schedule_cron text not null,
  fixed_fare_cap numeric(12,2) not null check (fixed_fare_cap > 0),
  preferred_driver_id uuid null references public.drivers(driver_id),
  valid_until date not null,
  status public.commute_sub_status not null default 'ACTIVE',
  quota_total smallint not null default 20,
  quota_used smallint not null default 0,
  auto_renew boolean not null default true,
  last_dispatched_slot text null,
  created_at timestamptz not null default now()
);
create index if not exists idx_commute_subs_status_valid on public.commute_subscriptions (status, valid_until);
create index if not exists idx_commute_subs_user_id on public.commute_subscriptions (user_id);
create index if not exists idx_commute_subs_driver_id on public.commute_subscriptions (preferred_driver_id);

-- Entity 7: multi_stop_waypoints (FR-15, 1..3 waypoints, 300s default wait)
create table if not exists public.multi_stop_waypoints (
  stop_id uuid primary key default gen_random_uuid(),
  sub_id uuid not null references public.commute_subscriptions(sub_id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  sequence_order smallint not null check (sequence_order between 1 and 3),
  lat double precision not null,
  lng double precision not null,
  address_label text not null,
  wait_limit_sec integer not null default 300 check (wait_limit_sec > 0),
  constraint uq_multi_stop_sub_seq unique (sub_id, sequence_order)
);
create index if not exists idx_multi_stop_sub_id on public.multi_stop_waypoints (sub_id);
create index if not exists idx_multi_stop_user_id on public.multi_stop_waypoints (user_id);

-- Entity 8: eco_trip_records (FR-16 GoGreen, UNIQUE trip_id prevents double credit)
create table if not exists public.eco_trip_records (
  record_id uuid primary key default gen_random_uuid(),
  trip_id uuid not null unique references public.trips(trip_id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  vehicle_power public.eco_vehicle_power not null,
  distance_km numeric(8,2) not null check (distance_km > 0),
  co2_saved_gram numeric(10,2) not null check (co2_saved_gram >= 0),
  points_earned integer not null check (points_earned >= 0),
  route_label text not null default 'Fatmawati -> SCBD Tower 2',
  created_at timestamptz not null default now()
);
create index if not exists idx_eco_trip_records_user_id on public.eco_trip_records (user_id, created_at desc);

-- Entity 9: eco_point_wallets (FR-16, optimistic locking version & balance >= 0)
create table if not exists public.eco_point_wallets (
  wallet_id uuid primary key default gen_random_uuid(),
  user_id uuid not null unique references auth.users(id) on delete cascade,
  point_balance integer not null default 0 check (point_balance >= 0),
  total_co2_kg numeric(10,3) not null default 0,
  version integer not null default 1,
  updated_at timestamptz not null default now()
);

-- Supporting: eco_redemptions (idempotency_key anti-duplicate voucher redemption)
create table if not exists public.eco_redemptions (
  redemption_id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  reward_id text not null,
  reward_title text not null,
  points_spent integer not null check (points_spent > 0),
  voucher_code text not null,
  idempotency_key text not null unique,
  created_at timestamptz not null default now()
);
create index if not exists idx_eco_redemptions_user_id on public.eco_redemptions (user_id, created_at desc);

-- ----------------------------------------------------------------------------
-- 4. Row-Level Security (RLS) on ALL public tables
-- Uses TO authenticated + (select auth.uid()) initPlan caching + USING & WITH CHECK
-- ----------------------------------------------------------------------------
alter table public.drivers enable row level security;
alter table public.trips enable row level security;
alter table public.safety_alerts enable row level security;
alter table public.emergency_contacts enable row level security;
alter table public.offline_order_queues enable row level security;
alter table public.carpool_pools enable row level security;
alter table public.carpool_bookings enable row level security;
alter table public.commute_subscriptions enable row level security;
alter table public.multi_stop_waypoints enable row level security;
alter table public.eco_trip_records enable row level security;
alter table public.eco_point_wallets enable row level security;
alter table public.eco_redemptions enable row level security;

-- drivers: read-only catalog for authenticated users
create policy "drivers_select_authenticated" on public.drivers
  for select to authenticated using (true);

-- trips: user owns their own trips
create policy "trips_select_own" on public.trips
  for select to authenticated using ((select auth.uid()) = user_id);
create policy "trips_insert_own" on public.trips
  for insert to authenticated with check ((select auth.uid()) = user_id);
create policy "trips_update_own" on public.trips
  for update to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

-- safety_alerts: user owns their alerts
create policy "safety_alerts_select_own" on public.safety_alerts
  for select to authenticated using ((select auth.uid()) = user_id);
create policy "safety_alerts_insert_own" on public.safety_alerts
  for insert to authenticated with check ((select auth.uid()) = user_id);
create policy "safety_alerts_update_own" on public.safety_alerts
  for update to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

-- emergency_contacts: user CRUD on own contacts (max 3 enforced by trigger)
create policy "emergency_contacts_select_own" on public.emergency_contacts
  for select to authenticated using ((select auth.uid()) = user_id);
create policy "emergency_contacts_insert_own" on public.emergency_contacts
  for insert to authenticated with check ((select auth.uid()) = user_id);
create policy "emergency_contacts_update_own" on public.emergency_contacts
  for update to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);
create policy "emergency_contacts_delete_own" on public.emergency_contacts
  for delete to authenticated using ((select auth.uid()) = user_id);

-- offline_order_queues: user owns their offline sync queue
create policy "offline_queues_select_own" on public.offline_order_queues
  for select to authenticated using ((select auth.uid()) = user_id);
create policy "offline_queues_insert_own" on public.offline_order_queues
  for insert to authenticated with check ((select auth.uid()) = user_id);
create policy "offline_queues_update_own" on public.offline_order_queues
  for update to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

-- carpool_pools: authenticated users can read open pools for matching
create policy "carpool_pools_select_open" on public.carpool_pools
  for select to authenticated using (status = 'OPEN');

-- carpool_bookings: passenger owns their booking (no PII leaked to others)
create policy "carpool_bookings_select_own" on public.carpool_bookings
  for select to authenticated using ((select auth.uid()) = passenger_id);
create policy "carpool_bookings_insert_own" on public.carpool_bookings
  for insert to authenticated with check ((select auth.uid()) = passenger_id);

-- commute_subscriptions: user owns their commute subscriptions
create policy "commute_subs_select_own" on public.commute_subscriptions
  for select to authenticated using ((select auth.uid()) = user_id);
create policy "commute_subs_insert_own" on public.commute_subscriptions
  for insert to authenticated with check ((select auth.uid()) = user_id);
create policy "commute_subs_update_own" on public.commute_subscriptions
  for update to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

-- multi_stop_waypoints: user owns waypoints belonging to their subscriptions
create policy "waypoints_select_own" on public.multi_stop_waypoints
  for select to authenticated using ((select auth.uid()) = user_id);
create policy "waypoints_insert_own" on public.multi_stop_waypoints
  for insert to authenticated with check ((select auth.uid()) = user_id);
create policy "waypoints_update_own" on public.multi_stop_waypoints
  for update to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);
create policy "waypoints_delete_own" on public.multi_stop_waypoints
  for delete to authenticated using ((select auth.uid()) = user_id);

-- eco_trip_records: user owns their carbon records
create policy "eco_records_select_own" on public.eco_trip_records
  for select to authenticated using ((select auth.uid()) = user_id);
create policy "eco_records_insert_own" on public.eco_trip_records
  for insert to authenticated with check ((select auth.uid()) = user_id);

-- eco_point_wallets: user reads/updates own wallet
create policy "eco_wallets_select_own" on public.eco_point_wallets
  for select to authenticated using ((select auth.uid()) = user_id);
create policy "eco_wallets_insert_own" on public.eco_point_wallets
  for insert to authenticated with check ((select auth.uid()) = user_id);
create policy "eco_wallets_update_own" on public.eco_point_wallets
  for update to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

-- eco_redemptions: user owns their redemptions
create policy "eco_redemptions_select_own" on public.eco_redemptions
  for select to authenticated using ((select auth.uid()) = user_id);
create policy "eco_redemptions_insert_own" on public.eco_redemptions
  for insert to authenticated with check ((select auth.uid()) = user_id);

-- ----------------------------------------------------------------------------
-- 5. Atomic RPC Functions (Optimistic Locking & Scoped Live Guardian)
-- ----------------------------------------------------------------------------

-- Atomic Eco-Points Redemption (SECURITY INVOKER -> respects RLS!)
create or replace function public.redeem_eco_points(
  p_reward_id text,
  p_reward_title text,
  p_points_required integer,
  p_expected_version integer,
  p_idempotency_key text
)
returns table (
  voucher_code text,
  remaining_points integer,
  new_version integer,
  deduplicated boolean
)
language plpgsql
security invoker
set search_path = ''
as $$
declare
  v_uid uuid := (select auth.uid());
  v_existing record;
  v_wallet record;
  v_voucher text;
begin
  if v_uid is null then
    raise exception 'UNAUTHENTICATED';
  end if;

  select r.voucher_code into v_existing
  from public.eco_redemptions r
  where r.idempotency_key = p_idempotency_key and r.user_id = v_uid;

  if found then
    select w.point_balance, w.version into v_wallet
    from public.eco_point_wallets w
    where w.user_id = v_uid;

    return query select v_existing.voucher_code, v_wallet.point_balance, v_wallet.version, true;
    return;
  end if;

  update public.eco_point_wallets
  set point_balance = point_balance - p_points_required,
      version = version + 1,
      updated_at = now()
  where user_id = v_uid
    and version = p_expected_version
    and point_balance >= p_points_required
  returning point_balance, version into v_wallet;

  if not found then
    raise exception 'OPTIMISTIC_LOCK_OR_INSUFFICIENT_BALANCE';
  end if;

  v_voucher := 'GOGREEN-' || upper(substr(encode(extensions.gen_random_bytes(3), 'hex'), 1, 6));

  insert into public.eco_redemptions (
    user_id, reward_id, reward_title, points_spent, voucher_code, idempotency_key
  ) values (
    v_uid, p_reward_id, p_reward_title, p_points_required, v_voucher, p_idempotency_key
  );

  return query select v_voucher, v_wallet.point_balance, v_wallet.version, false;
end;
$$;

-- Internal private helper for public time-limited Live Guardian token lookup
create or replace function private.fetch_guardian_by_token(p_share_token text)
returns table (
  share_token text,
  live_lat double precision,
  live_lng double precision,
  driver_name text,
  vehicle_plate text,
  route_status text,
  satgas_status text,
  satgas_ticket_id text,
  alert_status text
)
language sql
security definer
set search_path = ''
as $$
  select
    sa.share_token,
    sa.current_lat as live_lat,
    sa.current_lng as live_lng,
    d.name as driver_name,
    d.vehicle_plate,
    case when sa.status = 'OPEN' then 'SOS_ACTIVE' else 'NORMAL_SAFE' end as route_status,
    case when sa.status = 'OPEN' then 'DISPATCHED_PRIORITY_P0' else 'STANDBY_24_7' end as satgas_status,
    sa.satgas_ticket_id,
    sa.status::text as alert_status
  from public.safety_alerts sa
  join public.trips t on t.trip_id = sa.trip_id
  join public.drivers d on d.driver_id = t.driver_id
  where sa.share_token = p_share_token
    and sa.audio_retention_until > now()
  limit 1;
$$;

revoke execute on function private.fetch_guardian_by_token(text) from public, anon, authenticated;

-- ----------------------------------------------------------------------------
-- 6. Supabase Realtime Publication (Live Guardian & Carpool Tracking)
-- ----------------------------------------------------------------------------
do $$ begin
  alter publication supabase_realtime add table public.safety_alerts;
exception when duplicate_object then null; end $$;

do $$ begin
  alter publication supabase_realtime add table public.trips;
exception when duplicate_object then null; end $$;

do $$ begin
  alter publication supabase_realtime add table public.carpool_bookings;
exception when duplicate_object then null; end $$;

-- ----------------------------------------------------------------------------
-- 7. Supabase Storage Bucket: gosafe-audio (Encrypted AES-256 Audio, Private)
-- Upsert requires INSERT + SELECT + UPDATE policies
-- ----------------------------------------------------------------------------
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values (
  'gosafe-audio',
  'gosafe-audio',
  false,
  10485760,
  array['application/octet-stream', 'audio/m4a', 'audio/mp4', 'audio/mpeg']
)
on conflict (id) do nothing;

create policy "gosafe_audio_select_own" on storage.objects
  for select to authenticated
  using (
    bucket_id = 'gosafe-audio'
    and (storage.foldername(name))[1] = (select auth.uid())::text
  );

create policy "gosafe_audio_insert_own" on storage.objects
  for insert to authenticated
  with check (
    bucket_id = 'gosafe-audio'
    and (storage.foldername(name))[1] = (select auth.uid())::text
  );

create policy "gosafe_audio_update_own" on storage.objects
  for update to authenticated
  using (
    bucket_id = 'gosafe-audio'
    and (storage.foldername(name))[1] = (select auth.uid())::text
  )
  with check (
    bucket_id = 'gosafe-audio'
    and (storage.foldername(name))[1] = (select auth.uid())::text
  );

create policy "gosafe_audio_delete_own" on storage.objects
  for delete to authenticated
  using (
    bucket_id = 'gosafe-audio'
    and (storage.foldername(name))[1] = (select auth.uid())::text
  );
