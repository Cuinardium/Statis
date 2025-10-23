import React from 'react';
import { View, Pressable, useColorScheme, StyleProp, ViewStyle } from 'react-native';
import { MaterialIcons } from '@expo/vector-icons';
import { Colors } from '@/constants/Colors';
import { ThemedText } from './ThemedText';
import tw from 'twrnc';

interface ThemedTeamCardProps {
  teamName: string;
  teamId: number;
  onPress: () => void;
  style?: StyleProp<ViewStyle>;
}

export function ThemedTeamCard({ 
  teamName, 
  teamId, 
  onPress, 
  style 
}: ThemedTeamCardProps) {
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];

  return (
    <Pressable 
      style={({ pressed }): StyleProp<ViewStyle> => [
        {
          backgroundColor: pressed ? `${theme.card}80` : theme.card,
          paddingVertical: 16,
          paddingHorizontal: 16,
          borderRadius: 12,
          borderWidth: 1,
          borderColor: theme.inputBorder,
          marginBottom: 16,
        },
        style
      ]}
      onPress={onPress}
    >
      <View style={tw`flex-row items-center justify-between`}>
        <View style={tw`flex-1 flex-row items-center`}>
          {/* Team Icon */}
          <View style={[
            tw`w-12 h-12 rounded-full items-center justify-center mr-4`,
            { backgroundColor: `${theme.primary}20` }
          ]}>
            <MaterialIcons 
              name="sports-handball" 
              size={24} 
              color={theme.primary} 
            />
          </View>
          
          {/* Team Info */}
          <View style={tw`flex-1`}>
            <ThemedText type="body_01_sm" style={tw`mb-1`}>
              {teamName}
            </ThemedText>
            <ThemedText type="body_02">
              ID: {teamId}
            </ThemedText>
          </View>
        </View>
        
        {/* Arrow Icon */}
        <View style={[
          tw`w-8 h-8 rounded-full items-center justify-center`,
          { backgroundColor: `${theme.primary}15` }
        ]}>
          <MaterialIcons 
            name="arrow-forward-ios" 
            size={16} 
            color={theme.primary} 
          />
        </View>
      </View>
    </Pressable>
  );
}
