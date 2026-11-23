import React from 'react';
import { Tabs } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../../src/theme/tokens';

export default function TabLayout() {
  return (
    <Tabs
      screenOptions={{
        headerShown: false,
        tabBarActiveTintColor: Colors.primary,
        tabBarInactiveTintColor: Colors.textSecondary,
        tabBarStyle: {
          height: 64,
          paddingBottom: 8,
          paddingTop: 6,
          backgroundColor: '#FFFFFF',
          borderTopColor: Colors.border,
        },
        tabBarLabelStyle: {
          fontSize: 11,
          fontWeight: '700',
        },
      }}
    >
      <Tabs.Screen
        name="index"
        options={{
          title: 'Beranda',
          tabBarIcon: ({ color, size }) => (
            <Ionicons name="home" size={size} color={String(color ?? Colors.textSecondary)} />
          ),
        }}
      />
      <Tabs.Screen
        name="commute"
        options={{
          title: 'GoCommute',
          tabBarIcon: ({ color, size }) => (
            <Ionicons name="calendar" size={size} color={String(color ?? Colors.textSecondary)} />
          ),
        }}
      />
      <Tabs.Screen
        name="gogreen"
        options={{
          title: 'GoGreen',
          tabBarIcon: ({ color, size }) => (
            <Ionicons name="leaf" size={size} color={String(color ?? Colors.textSecondary)} />
          ),
        }}
      />
      <Tabs.Screen
        name="profile"
        options={{
          title: 'Profil',
          tabBarIcon: ({ color, size }) => (
            <Ionicons
              name="shield-checkmark"
              size={size}
              color={String(color ?? Colors.textSecondary)}
            />
          ),
        }}
      />
      {/* Hide unused template route if still present */}
      <Tabs.Screen name="two" options={{ href: null }} />
    </Tabs>
  );
}
