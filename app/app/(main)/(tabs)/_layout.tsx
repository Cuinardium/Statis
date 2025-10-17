import { Tabs } from 'expo-router';
import React from 'react';
import { Platform } from 'react-native';

import { HapticTab } from '@/components/navigation/HapticTab';
import { IconSymbol } from '@/components/ui/IconSymbol';
import TabBarBackground from '@/components/navigation/TabBarBackground';
import { WithinstitutionOnly } from '@/components/auth/WithinstitutionOnly';

export default function TabLayout() {
  return (
    <WithinstitutionOnly>
      <Tabs
        screenOptions={{
          headerShown: false,
          tabBarButton: HapticTab,
          tabBarBackground: TabBarBackground,

          // ✅ Colores personalizados
          tabBarActiveTintColor: '#22c55e', // verde sobrio (equiv. a Tailwind green-500/600)
          tabBarInactiveTintColor: '#9ca3af', // gris (equiv. a Tailwind gray-400)

          tabBarStyle: {
            backgroundColor: '#000000', // fondo negro
            borderTopWidth: 0,
            paddingBottom: Platform.OS === 'android' ? 8 : 16,
            paddingTop: 8,
          },
        }}
      >
        <Tabs.Screen
          name="index"
          options={{
            title: 'Inicio',
            tabBarIcon: ({ color }) => (
              <IconSymbol size={28} name="house.fill" color={color} />
            ),
          }}
        />
        <Tabs.Screen
          name="organizations"
          options={{
            title: 'Orgs',
            tabBarIcon: ({ color }) => (
              <IconSymbol size={28} name="building.2.fill" color={color} />
            ),
          }}
        />
        <Tabs.Screen
          name="profile"
          options={{
            title:'Perfil',
            tabBarIcon: ({ color }) => (
              <IconSymbol size={28} name="person.fill" color={color} />
            ),
          }}
        />
        <Tabs.Screen
          name="matches"
          options={{
              title:'Partidos',
              tabBarIcon: ({ color }) => (
                  <IconSymbol size={28} name="figure.handball.circle.fill" color={color} />
              ),
          }}
        />
        <Tabs.Screen
            name="match/create-match"
            options={{href: null}}      // prevents it from showing in the tab-bar
        />
      </Tabs>
    </WithinstitutionOnly>
  );
}
