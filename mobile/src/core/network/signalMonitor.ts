import NetInfo from '@react-native-community/netinfo';
import { LOW_SIGNAL_LATENCY_MS } from '../domain/rules';

export type NetworkQuality = '4G' | '2G_SLOW' | 'OFFLINE';

export interface SignalSnapshot {
  isConnected: boolean;
  quality: NetworkQuality;
  latencyMs: number;
  recommendLiteMode: boolean;
}

export function subscribeSignalMonitor(
  onUpdate: (snapshot: SignalSnapshot) => void
): () => void {
  const unsubscribe = NetInfo.addEventListener((state) => {
    const isConnected = Boolean(state.isConnected);
    const cellularGen =
      state.type === 'cellular' ? state.details?.cellularGeneration : null;

    if (!isConnected) {
      onUpdate({
        isConnected: false,
        quality: 'OFFLINE',
        latencyMs: 9999,
        recommendLiteMode: true,
      });
      return;
    }

    if (cellularGen === '2g') {
      onUpdate({
        isConnected: true,
        quality: '2G_SLOW',
        latencyMs: 1850,
        recommendLiteMode: true,
      });
      return;
    }

    onUpdate({
      isConnected: true,
      quality: '4G',
      latencyMs: 42,
      recommendLiteMode: false,
    });
  });

  return unsubscribe;
}

export function shouldAutoSuggestLiteMode(latencyMs: number, isConnected: boolean): boolean {
  return !isConnected || latencyMs > LOW_SIGNAL_LATENCY_MS;
}
