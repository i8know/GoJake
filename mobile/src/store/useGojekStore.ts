import { create } from 'zustand';
import type {
  CarpoolBooking,
  CommuteSubscription,
  DriverProfile,
  EcoPointWallet,
  EcoRedemption,
  EcoRewardCatalogItem,
  EcoTripRecord,
  EmergencyContact,
  OfflineOrderQueueItem,
  SafetyAlert,
  SafetyTriggerType,
  VehiclePower,
} from '../core/models/entities';
import {
  applyAtomicEcoRedemption,
  calculateCarpoolQuote,
  calculateEcoTripCredit,
  enqueueOfflineOrderIdempotent,
  evaluateCommuteDispatch,
  validateEmergencyContactAdd,
} from '../core/domain/rules';
import { encryptCabinAudioChunk } from '../core/security/audioEncryptor';
import {
  getSupabaseClient,
  isSupabaseConfigured,
  uploadEncryptedAudioToStorage,
} from '../core/supabase/client';
import { loadOfflineQueueLocal, persistOfflineQueueItemLocal } from '../core/storage/localDb';

export const USER_ID = 'usr-siska-001';
export const DEFAULT_TRIP_ID = 'trip-active-001';
export const DEFAULT_SHARE_TOKEN = 'guardian-siska-live-2026';

export const ECO_REWARDS: EcoRewardCatalogItem[] = [
  {
    rewardId: 'rwd-ev-voucher',
    title: 'Voucher Diskon 50% GoCar & GoRide EV',
    partner: 'Gojek EV Eco-Fleet',
    pointsRequired: 300,
    icon: '⚡',
    description: 'Potongan hingga Rp 15.000 untuk 3 perjalanan armada listrik.',
  },
  {
    rewardId: 'rwd-coffee-tumbler',
    title: 'Voucher Kopi Keliling Ramah Lingkungan',
    partner: 'Kopi Keliling Nusantara',
    pointsRequired: 400,
    icon: '☕',
    description: 'Gratis Cold Brew dengan membawa tumbler pribadi.',
  },
  {
    rewardId: 'rwd-mangrove-adopt',
    title: 'Donasi 1 Bibit Pohon Mangrove',
    partner: 'Yayasan LindungiHutan',
    pointsRequired: 500,
    icon: '🌳',
    description: 'Adopsi mangrove Muara Gembong lengkap dengan sertifikat GPS.',
  },
  {
    rewardId: 'rwd-zerowaste-mart',
    title: 'Diskon 30% Belanja Eco-Refill Organik',
    partner: 'ZeroWaste Mart ID',
    pointsRequired: 600,
    icon: '🥬',
    description: 'Belanja kebutuhan harian tanpa kemasan plastik sekali pakai.',
  },
];

const INITIAL_DRIVERS: DriverProfile[] = [
  {
    driverId: 'drv-bambang-001',
    name: 'Bambang Prasetyo',
    initials: 'BP',
    rating: 5.0,
    vehicleModel: 'Toyota Avanza Putih',
    vehiclePlate: 'B 1294 KRO',
    vehicleType: 'ICE',
    serviceTier: 'GoCar',
    distanceKm: 1.4,
    faceVerified: true,
  },
  {
    driverId: 'drv-ev-001',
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
  {
    driverId: 'drv-ev-002',
    name: 'Bagus Pratama',
    initials: 'BG',
    rating: 4.95,
    vehicleModel: 'Electrum H5 Hijau EV',
    vehiclePlate: 'B 4108 EVR',
    vehicleType: 'EV',
    serviceTier: 'GoRide EV',
    distanceKm: 0.9,
    faceVerified: true,
  },
  {
    driverId: 'drv-hendra-001',
    name: 'Hendra Gunawan',
    initials: 'HG',
    rating: 4.92,
    vehicleModel: 'Honda Mobilio Abu',
    vehiclePlate: 'B 2041 TZA',
    vehicleType: 'ICE',
    serviceTier: 'GoCar',
    distanceKm: 2.3,
    faceVerified: true,
  },
];

interface ActiveTripState {
  tripId: string;
  serviceName: string;
  vehiclePower: VehiclePower;
  origin: string;
  destination: string;
  fare: number;
  distanceKm: number;
  driver: DriverProfile;
  deviationKm: number;
  stopMinutes: number;
  lastCo2SavedGram: number;
  lastPointsEarned: number;
}

interface GojekStoreState {
  supabaseMode: 'CONNECTED' | 'LOCAL_SANDBOX';
  latencyMs: number;
  networkQuality: '4G' | '2G_SLOW' | 'OFFLINE';
  gopayBalance: number;
  drivers: DriverProfile[];
  emergencyContacts: EmergencyContact[];
  safetyAlerts: SafetyAlert[];
  offlineQueue: OfflineOrderQueueItem[];
  activeCarpool: CarpoolBooking | null;
  subscription: CommuteSubscription;
  ecoWallet: EcoPointWallet;
  ecoRecords: EcoTripRecord[];
  ecoRedemptions: EcoRedemption[];
  activeTrip: ActiveTripState;

  // Actions
  setNetworkSimulation: (quality: '4G' | '2G_SLOW' | 'OFFLINE', latencyMs: number) => void;
  startTripBooking: (params: {
    serviceName: string;
    vehiclePower: VehiclePower;
    origin: string;
    destination: string;
    fare: number;
    isEVOnly: boolean;
  }) => void;
  matchCarpoolTrip: (params: {
    origin: string;
    destination: string;
    isEVOnly: boolean;
  }) => { matched: boolean; booking?: CarpoolBooking; driver?: DriverProfile };
  triggerSosAlert: (params: {
    triggerType: SafetyTriggerType;
    deviationKm?: number;
  }) => Promise<SafetyAlert>;
  resolveSosAlert: (shareToken: string) => void;
  addEmergencyContact: (name: string, phone: string, relation: string) => { ok: boolean; error?: string };
  removeEmergencyContact: (contactId: string) => { ok: boolean; error?: string };
  updateSubscriptionConfig: (patch: Partial<CommuteSubscription>) => void;
  dispatchCommuteCron: (slotKey: string, liveSurgeFare: number) => ReturnType<typeof evaluateCommuteDispatch>;
  completeActiveTrip: () => { co2SavedGram: number; pointsEarned: number; alreadyCredited: boolean };
  redeemEcoReward: (
    reward: EcoRewardCatalogItem,
    idempotencyKey: string
  ) => { ok: boolean; voucherCode?: string; remainingPoints?: number; error?: string };
  enqueueOfflineBooking: (params: {
    idempotencyToken: string;
    origin: string;
    destination: string;
    estimatedFare: number;
    isOfflineOr2G: boolean;
  }) => ReturnType<typeof enqueueOfflineOrderIdempotent>;
}

export const useGojekStore = create<GojekStoreState>((set, get) => ({
  supabaseMode: isSupabaseConfigured ? 'CONNECTED' : 'LOCAL_SANDBOX',
  latencyMs: 42,
  networkQuality: '4G',
  gopayBalance: 184500,
  drivers: INITIAL_DRIVERS,
  emergencyContacts: [
    {
      contactId: 'cnt-001',
      userId: USER_ID,
      name: 'Ibu Ratna Safitri',
      phone: '+62 811-2233-4455',
      relation: 'Ibu',
      isVerified: true,
    },
    {
      contactId: 'cnt-002',
      userId: USER_ID,
      name: 'Dimas Pratama',
      phone: '+62 812-7788-9900',
      relation: 'Suami',
      isVerified: true,
    },
  ],
  safetyAlerts: [],
  offlineQueue: loadOfflineQueueLocal(),
  activeCarpool: {
    bookingId: 'bkg-siska-001',
    poolId: 'pool-scbd-001',
    passengerId: USER_ID,
    passengerAlias: 'Rian P.',
    originLabel: 'Jl. Fatmawati Raya No. 42 (Rumah)',
    destinationLabel: 'SCBD Tower 2, Sudirman (Kantor)',
    regularFare: 40000,
    discountPct: 40,
    splitFare: 24000,
    pickupSeq: 1,
    estimatedDetourMin: 6,
  },
  subscription: {
    subId: 'sub-commute-001',
    userId: USER_ID,
    packageName: 'Paket Komuter Prioritas SCBD',
    scheduleCron: '30 7 * * 1-5',
    fixedFareCap: 22000,
    preferredDriverId: 'drv-bambang-001',
    validUntil: '2026-12-31',
    status: 'ACTIVE',
    quotaTotal: 20,
    quotaUsed: 6,
    autoRenew: true,
    lastDispatchedSlot: null,
    waypoints: [
      {
        stopId: 'wp-1',
        subId: 'sub-commute-001',
        sequenceOrder: 1,
        lat: -6.2889,
        lng: 106.7972,
        addressLabel: 'Jl. Fatmawati Raya No. 42 (Rumah)',
        waitLimitSec: 300,
      },
      {
        stopId: 'wp-2',
        subId: 'sub-commute-001',
        sequenceOrder: 2,
        lat: -6.2712,
        lng: 106.7995,
        addressLabel: 'Daycare Bintang Kecil, Cilandak',
        waitLimitSec: 300,
      },
      {
        stopId: 'wp-3',
        subId: 'sub-commute-001',
        sequenceOrder: 3,
        lat: -6.2255,
        lng: 106.8087,
        addressLabel: 'SCBD Tower 2, Sudirman (Kantor)',
        waitLimitSec: 300,
      },
    ],
  },
  ecoWallet: {
    walletId: 'wallet-siska-001',
    userId: USER_ID,
    pointBalance: 1450,
    totalCo2Kg: 18.4,
    version: 1,
    updatedAt: new Date().toISOString(),
  },
  ecoRecords: [
    {
      recordId: 'eco-1',
      tripId: 'trip-hist-1',
      userId: USER_ID,
      vehiclePower: 'CARPOOL',
      distanceKm: 8.4,
      co2SavedGram: 588,
      pointsEarned: 35,
      routeLabel: 'GoBareng Fatmawati -> SCBD Tower 2',
      createdAt: '2026-11-22 08:47',
    },
    {
      recordId: 'eco-2',
      tripId: 'trip-hist-2',
      userId: USER_ID,
      vehiclePower: 'EV',
      distanceKm: 6.2,
      co2SavedGram: 744,
      pointsEarned: 42,
      routeLabel: 'GoCar EV SCBD -> Pondok Indah',
      createdAt: '2026-11-19 17:52',
    },
    {
      recordId: 'eco-3',
      tripId: 'trip-hist-3',
      userId: USER_ID,
      vehiclePower: 'EV',
      distanceKm: 4.5,
      co2SavedGram: 540,
      pointsEarned: 28,
      routeLabel: 'GoRide EV Rumah -> MRT Fatmawati',
      createdAt: '2026-11-12 07:40',
    },
  ],
  ecoRedemptions: [],
  activeTrip: {
    tripId: DEFAULT_TRIP_ID,
    serviceName: 'GoBareng Carpool',
    vehiclePower: 'CARPOOL',
    origin: 'Jl. Fatmawati Raya No. 42 (Rumah)',
    destination: 'SCBD Tower 2, Sudirman (Kantor)',
    fare: 24000,
    distanceKm: 8.4,
    driver: INITIAL_DRIVERS[0],
    deviationKm: 0,
    stopMinutes: 0,
    lastCo2SavedGram: 588,
    lastPointsEarned: 35,
  },

  setNetworkSimulation: (networkQuality, latencyMs) => set({ networkQuality, latencyMs }),

  startTripBooking: ({ serviceName, vehiclePower, origin, destination, fare, isEVOnly }) => {
    const drivers = get().drivers;
    const pickedDriver = isEVOnly
      ? drivers.find((d) => d.vehicleType === 'EV') || drivers[1]
      : drivers[0];

    set({
      activeTrip: {
        tripId: `trip-${Date.now().toString(36)}`,
        serviceName,
        vehiclePower,
        origin,
        destination,
        fare,
        distanceKm: 8.4,
        driver: pickedDriver,
        deviationKm: 0,
        stopMinutes: 0,
        lastCo2SavedGram: vehiclePower === 'EV' ? 1008 : 588,
        lastPointsEarned: vehiclePower === 'EV' ? 56 : 35,
      },
    });
  },

  matchCarpoolTrip: ({ origin, destination, isEVOnly }) => {
    const drivers = get().drivers;
    const regularFare = isEVOnly ? 45000 : 40000;
    const quote = calculateCarpoolQuote({
      regularFare,
      requestedDiscountPct: isEVOnly ? 36 : 40,
      estimatedDetourMin: isEVOnly ? 5 : 6,
      currentSeatsFilled: 1,
      maxSeats: 3,
    });

    if (!quote.eligible) return { matched: false };

    const driver = isEVOnly
      ? drivers.find((d) => d.vehicleType === 'EV') || drivers[1]
      : drivers[0];

    const booking: CarpoolBooking = {
      bookingId: `bkg-${Date.now().toString(36)}`,
      poolId: isEVOnly ? 'pool-ev-scbd-002' : 'pool-scbd-001',
      passengerId: USER_ID,
      passengerAlias: isEVOnly ? 'Nadia K.' : 'Rian P.',
      originLabel: origin,
      destinationLabel: destination,
      regularFare,
      discountPct: quote.discountPct,
      splitFare: quote.splitFare,
      pickupSeq: 1,
      estimatedDetourMin: quote.estimatedDetourMin,
    };

    set({
      activeCarpool: booking,
      activeTrip: {
        ...get().activeTrip,
        tripId: `trip-pool-${Date.now().toString(36)}`,
        serviceName: isEVOnly ? 'GoBareng EV' : 'GoBareng Carpool',
        vehiclePower: isEVOnly ? 'EV' : 'CARPOOL',
        origin,
        destination,
        fare: quote.splitFare,
        driver,
      },
    });

    return { matched: true, booking, driver };
  },

  triggerSosAlert: async ({ triggerType, deviationKm = 1.2 }) => {
    const { activeTrip } = get();
    const audio = await encryptCabinAudioChunk(activeTrip.tripId, triggerType);
    const alertId = `alt-${Date.now().toString(36)}`;
    const shareToken = `grd-${Math.random().toString(16).slice(2, 10)}`;
    const satgasTicketId = `SATGAS-${Math.floor(100000 + Math.random() * 899999)}`;

    // Upload encrypted audio bytes to Supabase Storage if configured
    await uploadEncryptedAudioToStorage({
      userId: USER_ID,
      alertId,
      encryptedBytes: audio.encryptedBytes,
    });

    const alert: SafetyAlert = {
      alertId,
      tripId: activeTrip.tripId,
      triggerType,
      liveShareUrl: `gojekclone://guardian/${shareToken}`,
      shareToken,
      encryptedAudioHash: audio.cipherHash,
      audioRetentionUntil: audio.retentionUntilIso,
      satgasTicketId,
      status: 'OPEN',
      currentLat: -6.2408,
      currentLng: 106.8091,
      deviationKm,
      createdAt: new Date().toISOString(),
    };

    // Attempt Supabase sync if configured & authenticated
    const client = getSupabaseClient();
    if (client) {
      void client.from('safety_alerts').insert({
        trip_id: activeTrip.tripId,
        trigger_type: triggerType,
        live_share_url: alert.liveShareUrl,
        share_token: shareToken,
        encrypted_audio_hash: audio.cipherHash,
        audio_retention_until: audio.retentionUntilIso,
        satgas_ticket_id: satgasTicketId,
        current_lat: alert.currentLat,
        current_lng: alert.currentLng,
        deviation_km: deviationKm,
      });
    }

    set((state) => ({
      safetyAlerts: [alert, ...state.safetyAlerts],
      activeTrip: { ...state.activeTrip, deviationKm },
    }));

    return alert;
  },

  resolveSosAlert: (shareToken) => {
    set((state) => ({
      safetyAlerts: state.safetyAlerts.map((a) =>
        a.shareToken === shareToken ? { ...a, status: 'RESOLVED' } : a
      ),
    }));
  },

  addEmergencyContact: (name, phone, relation) => {
    const existing = get().emergencyContacts;
    const check = validateEmergencyContactAdd(existing, name, phone);
    if (!check.ok) return check;

    const newContact: EmergencyContact = {
      contactId: `cnt-${Date.now().toString(36)}`,
      userId: USER_ID,
      name: name.trim(),
      phone: phone.trim(),
      relation: relation.trim() || 'Keluarga',
      isVerified: true,
    };

    set({ emergencyContacts: [...existing, newContact] });
    return { ok: true };
  },

  removeEmergencyContact: (contactId) => {
    const existing = get().emergencyContacts;
    if (existing.length <= 1) {
      return { ok: false, error: 'Minimal 1 kontak darurat terverifikasi harus tetap aktif (FR-13).' };
    }
    set({ emergencyContacts: existing.filter((c) => c.contactId !== contactId) });
    return { ok: true };
  },

  updateSubscriptionConfig: (patch) => {
    set((state) => ({
      subscription: { ...state.subscription, ...patch },
    }));
  },

  dispatchCommuteCron: (slotKey, liveSurgeFare) => {
    const { subscription, drivers } = get();
    const res = evaluateCommuteDispatch({ subscription, slotKey, liveSurgeFare, drivers });
    if (res.dispatched) {
      set({
        subscription: {
          ...subscription,
          lastDispatchedSlot: slotKey,
          quotaUsed: Math.min(subscription.quotaTotal, subscription.quotaUsed + 1),
        },
      });
    }
    return res;
  },

  completeActiveTrip: () => {
    const { activeTrip, ecoRecords, ecoWallet } = get();
    const credit = calculateEcoTripCredit({
      tripId: activeTrip.tripId,
      distanceKm: activeTrip.distanceKm,
      vehiclePower: activeTrip.vehiclePower,
      existingRecords: ecoRecords,
    });

    if (credit.alreadyCredited) {
      return {
        co2SavedGram: credit.co2SavedGram,
        pointsEarned: credit.pointsEarned,
        alreadyCredited: true,
      };
    }

    const newRec: EcoTripRecord = {
      recordId: `eco-${Date.now().toString(36)}`,
      tripId: activeTrip.tripId,
      userId: USER_ID,
      vehiclePower: activeTrip.vehiclePower,
      distanceKm: activeTrip.distanceKm,
      co2SavedGram: credit.co2SavedGram,
      pointsEarned: credit.pointsEarned,
      routeLabel: `${activeTrip.serviceName} -> ${activeTrip.destination}`,
      createdAt: new Date().toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' }),
    };

    set({
      ecoRecords: [newRec, ...ecoRecords],
      ecoWallet: {
        ...ecoWallet,
        pointBalance: ecoWallet.pointBalance + credit.pointsEarned,
        totalCo2Kg: Number((ecoWallet.totalCo2Kg + credit.co2SavedGram / 1000).toFixed(3)),
        version: ecoWallet.version + 1,
        updatedAt: new Date().toISOString(),
      },
      activeTrip: {
        ...activeTrip,
        lastCo2SavedGram: credit.co2SavedGram,
        lastPointsEarned: credit.pointsEarned,
      },
    });

    return {
      co2SavedGram: credit.co2SavedGram,
      pointsEarned: credit.pointsEarned,
      alreadyCredited: false,
    };
  },

  redeemEcoReward: (reward, idempotencyKey) => {
    const { ecoWallet, ecoRedemptions } = get();
    const replay = ecoRedemptions.find((r) => r.idempotencyKey === idempotencyKey);
    if (replay) {
      return {
        ok: true,
        voucherCode: replay.voucherCode,
        remainingPoints: ecoWallet.pointBalance,
      };
    }

    const res = applyAtomicEcoRedemption({
      wallet: ecoWallet,
      expectedVersion: ecoWallet.version,
      pointsRequired: reward.pointsRequired,
    });

    if (!res.ok) {
      return { ok: false, error: res.error };
    }

    const voucherCode = `GOGREEN-${Math.random().toString(16).slice(2, 8).toUpperCase()}`;
    const redemption: EcoRedemption = {
      redemptionId: `rdm-${Date.now().toString(36)}`,
      rewardId: reward.rewardId,
      rewardTitle: reward.title,
      pointsSpent: reward.pointsRequired,
      voucherCode,
      idempotencyKey,
      createdAt: new Date().toISOString(),
    };

    set({
      ecoWallet: res.nextWallet,
      ecoRedemptions: [redemption, ...ecoRedemptions],
    });

    return {
      ok: true,
      voucherCode,
      remainingPoints: res.nextWallet.pointBalance,
    };
  },

  enqueueOfflineBooking: ({
    idempotencyToken,
    origin,
    destination,
    estimatedFare,
    isOfflineOr2G,
  }) => {
    const res = enqueueOfflineOrderIdempotent({
      existingQueue: get().offlineQueue,
      idempotencyToken,
      origin,
      destination,
      serviceType: 'GoRide Lite',
      estimatedFare,
      isOfflineOr2G,
      userId: USER_ID,
    });

    if (res.ok && !res.deduplicated) {
      persistOfflineQueueItemLocal(res.item);
      set((state) => ({ offlineQueue: [res.item, ...state.offlineQueue] }));
    }

    return res;
  },
}));
