export type SafetyTriggerType = 'SOS' | 'DEV' | 'STOP';
export type SafetyAlertStatus = 'OPEN' | 'RESOLVED';
export type FallbackChannel = 'DATA' | 'SMS';
export type SyncState = 'PEND' | 'SYNCED' | 'FAILED';
export type CommuteSubStatus = 'ACTIVE' | 'PAUSED' | 'EXPIRED';
export type VehiclePower = 'EV' | 'CARPOOL';

export interface LatLng {
  lat: number;
  lng: number;
}

export interface DriverProfile {
  driverId: string;
  name: string;
  initials: string;
  rating: number;
  vehicleModel: string;
  vehiclePlate: string;
  vehicleType: 'EV' | 'ICE';
  serviceTier: 'GoCar' | 'GoCar EV' | 'GoRide' | 'GoRide EV';
  distanceKm: number;
  faceVerified: boolean;
}

// 1. SafetyAlert
export interface SafetyAlert {
  alertId: string;
  tripId: string;
  triggerType: SafetyTriggerType;
  liveShareUrl: string;
  shareToken: string;
  encryptedAudioHash: string;
  audioRetentionUntil: string;
  satgasTicketId: string;
  status: SafetyAlertStatus;
  currentLat: number;
  currentLng: number;
  deviationKm: number;
  createdAt: string;
}

// 2. EmergencyContact (max 3 per user)
export interface EmergencyContact {
  contactId: string;
  userId: string;
  name: string;
  phone: string;
  relation: string;
  isVerified: boolean;
}

// 3. OfflineOrderQueue (< 50 KB + idempotencyToken)
export interface OfflineOrderQueueItem {
  queueId: string;
  userId: string;
  idempotencyToken: string;
  compressedPayload: string;
  payloadBytes: number;
  fallbackChannel: FallbackChannel;
  syncState: SyncState;
  orderId: string;
  origin: string;
  destination: string;
  smsSummary: string | null;
  createdAt: string;
}

// 4 & 5. CarpoolPool & CarpoolBooking
export interface CarpoolPool {
  poolId: string;
  driverId: string;
  corridorPolyline: LatLng[];
  maxSeats: 2 | 3;
  maxDetourMin: number;
  isEV: boolean;
  status: 'OPEN' | 'FULL' | 'COMPLETED';
}

export interface CarpoolBooking {
  bookingId: string;
  poolId: string;
  passengerId: string;
  passengerAlias: string; // Masked privacy alias (e.g. "Rian P.")
  originLabel: string;
  destinationLabel: string;
  regularFare: number;
  discountPct: number; // 30..40
  splitFare: number;
  pickupSeq: 1 | 2 | 3;
  estimatedDetourMin: number; // <= 10
}

// 6 & 7. CommuteSubscription & MultiStopWaypoint
export interface MultiStopWaypoint {
  stopId: string;
  subId: string;
  sequenceOrder: 1 | 2 | 3;
  lat: number;
  lng: number;
  addressLabel: string;
  waitLimitSec: number; // default 300s (5 min)
}

export interface CommuteSubscription {
  subId: string;
  userId: string;
  packageName: string;
  scheduleCron: string;
  fixedFareCap: number;
  preferredDriverId: string | null;
  validUntil: string;
  status: CommuteSubStatus;
  quotaTotal: number;
  quotaUsed: number;
  autoRenew: boolean;
  lastDispatchedSlot: string | null;
  waypoints: MultiStopWaypoint[];
}

// 8 & 9. EcoTripRecord & EcoPointWallet
export interface EcoTripRecord {
  recordId: string;
  tripId: string;
  userId: string;
  vehiclePower: VehiclePower;
  distanceKm: number;
  co2SavedGram: number;
  pointsEarned: number;
  routeLabel: string;
  createdAt: string;
}

export interface EcoRedemption {
  redemptionId: string;
  rewardId: string;
  rewardTitle: string;
  pointsSpent: number;
  voucherCode: string;
  idempotencyKey: string;
  createdAt: string;
}

export interface EcoPointWallet {
  walletId: string;
  userId: string;
  pointBalance: number;
  totalCo2Kg: number;
  version: number; // Optimistic lock version
  updatedAt: string;
}

export interface EcoRewardCatalogItem {
  rewardId: string;
  title: string;
  partner: string;
  pointsRequired: number;
  icon: string;
  description: string;
}
