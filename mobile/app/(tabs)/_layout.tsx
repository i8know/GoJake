import React from 'react';
import { Tabs } from 'expo-router';
import { Ionicons } from '@expo/vector-icons';
import { Colors, Fonts } from '../../src/theme/tokens';

export default function TabLayout() {
  return (
    <Tabs
      screenOptions={{
        headerShown: false,
        tabBarActiveTintColor: Colors.primaryDeep,
        tabBarInactiveTintColor: Colors.textSecondary,
        tabBarStyle: {
          height: 66,
          paddingBottom: 9,
          paddingTop: 7,
          backgroundColor: 'rgba(249,249,255,0.96)',
          borderTopWidth: 1,
          borderTopColor: '#E9EDFF',
          elevation: 10,
        },
        tabBarLabelStyle: {
          fontSize: 11,
          fontFamily: Fonts.headingSemiBold,
        },
      }}
    >
      <Tabs.Screen
        name="index"
        options={{
          title: 'Beranda',
          tabBarIcon: ({ color, size, focused }) => (
            <Ionicons
              name={focused ? 'home' : 'home-outline'}
              size={size}
              color={String(color ?? Colors.textSecondary)}
            />
          ),
        }}
      />
      <Tabs.Screen
        name="commute"
        options={{
          title: 'GoCommute',
          tabBarIcon: ({ color, size, focused }) => (
            <Ionicons
              name={focused ? 'bus' : 'bus-outline'}
              size={size}
              color={String(color ?? Colors.textSecondary)}
            />
          ),
        }}
      />
      <Tabs.Screen
        name="gogreen"
        options={{
          title: 'GoGreen',
          tabBarIcon: ({ color, size, focused }) => (
            <Ionicons
              name={focused ? 'leaf' : 'leaf-outline'}
              size={size}
              color={String(color ?? Colors.textSecondary)}
            />
          ),
        }}
      />
      <Tabs.Screen
        name="profile"
        options={{
          title: 'Profil',
          tabBarIcon: ({ color, size, focused }) => (
            <Ionicons
              name={focused ? 'shield-checkmark' : 'shield-checkmark-outline'}
              size={size}
              color={String(color ?? Colors.textSecondary)}
            />
          ),
        }}
      />
      <Tabs.Screen name="two" options={{ href: null }} />
    </Tabs>
  );
}
