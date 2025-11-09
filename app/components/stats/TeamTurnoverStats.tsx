import React from 'react';
import { View } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedCard } from '@/components/shared/ThemedCard';

interface TeamTurnoverStatsProps {
  turnoverPerMatch: number;
}

export const TeamTurnoverStats: React.FC<TeamTurnoverStatsProps> = ({ turnoverPerMatch }) => {
  return (
    <ThemedCard style={tw`mb-4`}>
      <ThemedText type="subtitle" style={tw`mb-4`}>Pérdidas de balón</ThemedText>
      <View style={tw`items-center`}>
        <ThemedText type={"body_01"} style={tw`text-3xl font-bold text-primary`}>
          {turnoverPerMatch.toFixed(1)}
        </ThemedText>
        <ThemedText type={"body_01_sm"} style={tw`opacity-60 mt-1`}>
          Promedio por partido
        </ThemedText>
      </View>
    </ThemedCard>
  );
};