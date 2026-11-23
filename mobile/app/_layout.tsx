import React, { useEffect } from 'react';
import { Stack } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import { subscribeSignalMonitor } from '../src/core/network/signalMonitor';
import { useGojekStore } from '../src/store/useGojekStore';

export default function RootLayout() {
  const setNetworkSimulation = useGojekStore((s) => s.setNetworkSimulation);

  useEffect(() => {
    const unsub = subscribeSignalMonitor((snap) => {
      setNetworkSimulation(snap.quality, snap.latencyMs);
    });
    return unsub;
  }, [setNetworkSimulation]);

  return (
    <>
      <StatusBar style="dark" />
      <Stack screenOptions={{ headerShown: false }}>
        <Stack.Screen name="(tabs)" />
        <Stack.Screen name="booking" />
        <Stack.Screen name="trip" />
        <Stack.Screen name="guardian/[shareToken]" />
        <Stack.Screen name="gobareng" />
        <Stack.Screen name="gobareng-tracking" />
        <Stack.Screen name="commute-configure" />
        <Stack.Screen name="trip-summary" />
        <Stack.Screen name="offline-mode" />
      </Stack>
    </>
  );
}
