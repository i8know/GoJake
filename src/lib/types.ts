export type SafetyTriggerType = 'SOS' | 'DEV' | 'STOP';
export type SafetyAlertStatus = 'OPEN' | 'RESOLVED';
export type FallbackChannel = 'DATA' | 'SMS';
export type SyncState = 'PEND' | 'SYNCED' | 'FAILED';
export type CommuteSubStatus = 'ACTIVE' | 'PAUSED' | 'EXPIRED';
export type VehiclePower = 'EV' | 'CARPOOL';

export interface DriverRecord {
  driver_id: string;
  name: string;
  initials: string;
  rating: number;
  vehicle_model: string;
  vehicle_plate: string;
  vehicle_type: 'EV' | 'ICE';
  service_tier: 'GoCar' | 'GoCar EV' | 'GoRide' | 'GoRide EV';
  distance_km: number;
  is_favorite_eligible: number;
  face_verified: number;
}

export interface EmergencyContactRecord {
  contact_id: string;
  user_id: string;
  name: string;
  phone: string;
  relation: string;
  is_verified: number;
  created_at: string;
}

export interface SafetyAlertRecord {
  alert_id: string;
  trip_id: string;
  trigger_type: SafetyTriggerType;
  live_share_url: string;
  share_token: string;
  encrypted_audio_hash: string;
  audio_retention_until: string;
  status: SafetyAlertStatus;
  satgas_ticket_id: string;
  current_lat: number;
  current_lng: number;
  deviation_km: number;
  created_at: string;
}

export interface MultiStopWaypointRecord {
  stop_id: string;
  sub_id: string;
  sequence_order: number;
  lat: number;
  lng: number;
  address_label: string;
  wait_limit_sec: number;
}

export interface CommuteSubscriptionRecord {
  sub_id: string;
  user_id: string;
  package_name: string;
  schedule_cron: string;
  fixed_fare_cap: number;
  preferred_driver_id: string | null;
  valid_until: string;
  status: CommuteSubStatus;
  quota_total: number;
  quota_used: number;
  auto_renew: number;
  last_dispatched_slot: string | null;
  created_at: string;
  waypoints?: MultiStopWaypointRecord[];
  preferred_driver?: DriverRecord | null;
}

export interface EcoRewardItem {
  rewardId: string;
  title: string;
  partner: string;
  pointsRequired: number;
  icon: string;
  category: 'voucher' | 'donation' | 'lifestyle';
  description: string;
}

export interface EcoTripRecord {
  record_id: string;
  trip_id: string;
  user_id: string;
  vehicle_power: VehiclePower;
  distance_km: number;
  co2_saved_gram: number;
  points_earned: number;
  route_label: string;
  created_at: string;
}

export interface EventLogRecord {
  event_id: string;
  topic:
    | 'trip.telemetry.gps'
    | 'safety.sos.triggered'
    | 'trip.completed.v2'
    | 'order.offline.fallback';
  producer: string;
  consumers: string;
  payload_json: string;
  created_at: string;
}
