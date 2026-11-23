import * as Location from 'expo-location';
import { computeRouteDeviationKm, evaluateSafetyAnomaly } from '../domain/rules';
import type { LatLng, SafetyTriggerType } from '../models/entities';

export const PLANNED_SCBD_CORRIDOR: LatLng[] = [
  { lat: -6.2889, lng: 106.7972 }, // Fatmawati
  { lat: -6.2665, lng: 106.7988 }, // Cipete
  { lat: -6.2441, lng: 106.8005 }, // Blok M / Antasari
  { lat: -6.2255, lng: 106.8087 }, // SCBD Tower 2
];

export interface TelemetrySample {
  coords: LatLng;
  speedKmh: number;
  deviationKm: number;
  unplannedStopMinutes: number;
  anomalyDetected: boolean;
  triggerType: SafetyTriggerType | null;
}

export async function requestLocationPermissionSafe(): Promise<{
  granted: boolean;
  message: string;
}> {
  try {
    const { status } = await Location.requestForegroundPermissionsAsync();
    if (status === 'granted') {
      return { granted: true, message: 'Izin lokasi GPS aktif untuk GoSafe & GoBareng.' };
    }
    return {
      granted: false,
      message: 'Izin lokasi ditolak. Anda tetap dapat mengisi alamat secara manual.',
    };
  } catch {
    return {
      granted: false,
      message: 'GPS perangkat tidak tersedia; menggunakan mode simulasi koridor Jakarta.',
    };
  }
}

export function evaluateLiveCoordinate(
  coords: LatLng,
  speedKmh: number,
  unplannedStopMinutes = 0
): TelemetrySample {
  const deviationKm = computeRouteDeviationKm(coords, PLANNED_SCBD_CORRIDOR);
  const verdict = evaluateSafetyAnomaly({ deviationKm, unplannedStopMinutes });
  return {
    coords,
    speedKmh,
    deviationKm,
    unplannedStopMinutes,
    anomalyDetected: verdict.anomalyDetected,
    triggerType: verdict.triggerType,
  };
}
