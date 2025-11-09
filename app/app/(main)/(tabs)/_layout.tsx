import {Tabs} from 'expo-router';
import React from 'react';
import {Platform} from 'react-native';

import {HapticTab} from '@/components/navigation/HapticTab';
import {IconSymbol} from '@/components/ui/IconSymbol';
import TabBarBackground from '@/components/navigation/TabBarBackground';
import {WithinstitutionOnly} from '@/components/auth/WithinstitutionOnly';
import {useColorScheme} from '@/hooks/useColorScheme';
import {Colors} from '@/constants/Colors';
import {useSafeAreaInsets} from "react-native-safe-area-context";

export default function TabLayout() {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    const insets = useSafeAreaInsets()

    return (
        <WithinstitutionOnly>
            <Tabs
                screenOptions={{
                    headerShown: false,
                    tabBarButton: HapticTab,
                    tabBarBackground: TabBarBackground,

                    // ✅ Colores temáticos
                    tabBarActiveTintColor: (theme as any).tabIconSelected || (theme as any).tabIconActive || theme.primary,
                    tabBarInactiveTintColor: (theme as any).tabIconInactive || (theme as any).tabIconDefault || theme.icon,

                    tabBarStyle: {
                        backgroundColor: theme.background,
                        borderTopWidth: 0,
                        paddingBottom: insets.bottom,
                        paddingTop: 0,
                    },
                }}
            >
                <Tabs.Screen
                    name="stats"
                    options={{
                        title: 'Stats',
                        tabBarIcon: ({color}) => (
                            <IconSymbol size={28} name="chart.bar.fill" color={color}/>
                        ),
                    }}
                />
                <Tabs.Screen name="training" options={{
          title: 'Entrenamientos',
          tabBarIcon: ({ color }) => (
            <IconSymbol size={30} name="figure.run" color={color} />
          ),
        }} />
        <Tabs.Screen
                    name="matches"
                    options={{
                      title:  'Partidos',
                      tabBarIcon: ({color}) => (
                        <IconSymbol size={28} name="figure.handball.circle.fill" color={color}/>
                      ),
                    }}
                />
                <Tabs.Screen
                    name="institution"
                    options={{
                        title: 'Institución',
                        tabBarIcon: ({color}) => (
                            <IconSymbol size={28} name="building.2.fill" color={color}/>
                        ),
                    }}
                />
                <Tabs.Screen
                    name="profile"
                    options={{
                        title:  'Perfil',
                        tabBarIcon: ({color}) => (
                            <IconSymbol size={28} name="person.fill" color={color}/>
                        ),
                    }}
                />
            </Tabs>
        </WithinstitutionOnly>
    );
}
