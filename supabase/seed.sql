-- Seed reference drivers (EV + ICE, including 5.0 favorite-eligible) and open PostGIS carpool pools
insert into public.drivers (
  driver_id, name, initials, rating, vehicle_model, vehicle_plate,
  vehicle_type, service_tier, distance_km, is_favorite_eligible, face_verified
) values
  ('11111111-1111-4111-8111-111111111101', 'Bambang Prasetyo', 'BP', 5.00, 'Toyota Avanza Putih', 'B 1294 KRO', 'ICE', 'GoCar', 1.40, true, true),
  ('11111111-1111-4111-8111-111111111102', 'Dewi Kartika', 'DK', 5.00, 'Hyundai Ioniq 5 Putih (EV)', 'B 2025 EVG', 'EV', 'GoCar EV', 1.80, true, true),
  ('11111111-1111-4111-8111-111111111103', 'Bagus Pratama', 'BG', 4.95, 'Electrum H5 Hijau (EV)', 'B 4108 EVR', 'EV', 'GoRide EV', 0.90, true, true),
  ('11111111-1111-4111-8111-111111111104', 'Hendra Gunawan', 'HG', 4.92, 'Honda Mobilio Abu', 'B 2041 TZA', 'ICE', 'GoCar', 2.30, false, true)
on conflict (driver_id) do nothing;

insert into public.carpool_pools (
  pool_id, driver_id, corridor_polyline, max_seats, max_detour_min, is_ev, status
) values
  (
    '22222222-2222-4222-8222-222222222201',
    '11111111-1111-4111-8111-111111111101',
    extensions.ST_GeogFromText('SRID=4326;LINESTRING(106.7972 -6.2889, 106.8005 -6.2441, 106.8087 -6.2255)'),
    3,
    10,
    false,
    'OPEN'
  ),
  (
    '22222222-2222-4222-8222-222222222202',
    '11111111-1111-4111-8111-111111111102',
    extensions.ST_GeogFromText('SRID=4326;LINESTRING(106.7972 -6.2889, 106.8030 -6.2400, 106.8087 -6.2255)'),
    3,
    10,
    true,
    'OPEN'
  )
on conflict (pool_id) do nothing;
