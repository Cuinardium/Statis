import React from 'react';
import { View, StyleSheet } from 'react-native';
import { useColorScheme } from '@/hooks/useColorScheme';
import { Colors } from '@/constants/Colors';

// This is a shim for web and Android where the tab bar is generally opaque.
export default function ThemedTabBarBackground() {
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];
  
  return (
    <View 
      style={[
        StyleSheet.absoluteFill,
        { backgroundColor: theme.background }
      ]} 
    />
  );
}

export function useBottomTabOverflow() {
  return 0;
}
