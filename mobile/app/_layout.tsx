import React, { useEffect } from 'react';
import { ActivityIndicator, StyleSheet, View } from 'react-native';
import { Stack, useRootNavigationState, useRouter, useSegments } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import {
  PlusJakartaSans_500Medium,
  PlusJakartaSans_600SemiBold,
  PlusJakartaSans_700Bold,
  PlusJakartaSans_800ExtraBold,
  useFonts as useJakartaFonts,
} from '@expo-google-fonts/plus-jakarta-sans';
import {
  Inter_400Regular,
  Inter_500Medium,
  Inter_600SemiBold,
  Inter_700Bold,
  useFonts as useInterFonts,
} from '@expo-google-fonts/inter';
import { AuthProvider, isPublicMobileRoute, useAuth } from '../src/core/auth/AuthContext';
import { subscribeSignalMonitor } from '../src/core/network/signalMonitor';
import { useGojekStore } from '../src/store/useGojekStore';
import { Colors } from '../src/theme/tokens';

function RootNavigatorWithAuthGuard() {
  const { isAuthenticated, isLoading } = useAuth();
  const segments = useSegments();
  const router = useRouter();
  const rootNavState = useRootNavigationState();
  const setNetworkSimulation = useGojekStore((s) => s.setNetworkSimulation);

  const [jakartaLoaded, jakartaErr] = useJakartaFonts({
    PlusJakartaSans_500Medium,
    PlusJakartaSans_600SemiBold,
    PlusJakartaSans_700Bold,
    PlusJakartaSans_800ExtraBold,
  });

  const [interLoaded, interErr] = useInterFonts({
    Inter_400Regular,
    Inter_500Medium,
    Inter_600SemiBold,
    Inter_700Bold,
  });

  const fontsReady = (jakartaLoaded || Boolean(jakartaErr)) && (interLoaded || Boolean(interErr));
  const navReady = Boolean(rootNavState?.key);

  useEffect(() => {
    const unsub = subscribeSignalMonitor((snap) => {
      setNetworkSimulation(snap.quality, snap.latencyMs);
    });
    return unsub;
  }, [setNetworkSimulation]);

  useEffect(() => {
    if (!navReady || isLoading || !fontsReady) return;
    const firstSegment = segments[0];
    const onPublicRoute = isPublicMobileRoute(firstSegment);

    if (!isAuthenticated && !onPublicRoute) {
      router.replace('/login');
    } else if (isAuthenticated && firstSegment === 'login') {
      router.replace('/(tabs)');
    }
  }, [fontsReady, isAuthenticated, isLoading, navReady, router, segments]);

  return (
    <View style={{ flex: 1, backgroundColor: Colors.surface }}>
      <StatusBar style="dark" />
      <Stack screenOptions={{ headerShown: false, contentStyle: { backgroundColor: Colors.surface } }}>
        <Stack.Screen name="login" />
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

      {(isLoading || !fontsReady) && (
        <View
          style={[
            StyleSheet.absoluteFill,
            {
              justifyContent: 'center',
              alignItems: 'center',
              backgroundColor: Colors.surface,
              zIndex: 999,
            },
          ]}
        >
          <ActivityIndicator size="large" color={Colors.primary} />
        </View>
      )}
    </View>
  );
}

export default function RootLayout() {
  return (
    <AuthProvider>
      <RootNavigatorWithAuthGuard />
    </AuthProvider>
  );
}
