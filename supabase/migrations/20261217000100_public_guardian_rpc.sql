-- ============================================================================
-- Public Read-Only Live Guardian RPC (FR-13, Android Native without Next.js)
-- Exposes single token-matched alert snapshot to anon & authenticated clients
-- while keeping public.safety_alerts RLS strictly auth.uid() = user_id.
-- ============================================================================

create or replace function public.fetch_guardian_by_token(p_share_token text)
returns table (
  alert_id uuid,
  trip_id uuid,
  share_token text,
  trigger_type text,
  alert_status text,
  route_status text,
  satgas_status text,
  satgas_ticket_id text,
  live_lat double precision,
  live_lng double precision,
  deviation_km numeric,
  encrypted_audio_hash text,
  audio_retention_until timestamptz,
  created_at timestamptz,
  driver_name text,
  vehicle_plate text,
  vehicle_model text,
  origin_label text,
  destination_label text
)
language sql
security definer
set search_path = ''
as $$
  select
    sa.alert_id,
    sa.trip_id,
    sa.share_token,
    sa.trigger_type::text as trigger_type,
    sa.status::text as alert_status,
    case when sa.status = 'OPEN' then 'SOS_ACTIVE' else 'NORMAL_SAFE' end as route_status,
    case when sa.status = 'OPEN' then 'DISPATCHED_PRIORITY_P0' else 'STANDBY_24_7' end as satgas_status,
    sa.satgas_ticket_id,
    sa.current_lat as live_lat,
    sa.current_lng as live_lng,
    sa.deviation_km,
    sa.encrypted_audio_hash,
    sa.audio_retention_until,
    sa.created_at,
    d.name as driver_name,
    d.vehicle_plate,
    d.vehicle_model,
    t.origin_label,
    t.destination_label
  from public.safety_alerts sa
  join public.trips t on t.trip_id = sa.trip_id
  join public.drivers d on d.driver_id = t.driver_id
  where sa.share_token = p_share_token
    and length(trim(coalesce(p_share_token, ''))) >= 8
    and sa.audio_retention_until > now()
  limit 1;
$$;

revoke all on function public.fetch_guardian_by_token(text) from public;
grant execute on function public.fetch_guardian_by_token(text) to anon, authenticated;
