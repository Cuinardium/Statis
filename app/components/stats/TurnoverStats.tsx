import React from 'react';
import { View } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedCard } from '@/components/shared/ThemedCard';
import { TurnoverCount, TurnoverReason } from '@/api/types';

interface TurnoverStatsProps {
  turnovers: TurnoverCount[];
}

export const TurnoverStats: React.FC<TurnoverStatsProps> = ({ turnovers }) => {
  const turnoverLabels: Record<TurnoverReason, string> = {
    BAD_PASS: 'Mal Pase',
    BAD_CONTROL: 'Mal Control',
    BALL_STEAL: 'Robado'
  };

  return (
    <ThemedCard style={tw`mb-4`}>
      <ThemedText type="subtitle" style={tw`mb-4`}>Pérdidas de balón</ThemedText>
      <View style={tw`flex-row flex-wrap`}>
        {turnovers.map((turnover, index) => (
          <View key={index} style={tw`w-1/2 mb-3`}>
            <ThemedText type={"body_01"} style={tw`text-xs opacity-60`}>
              {turnoverLabels[turnover.reason] || turnover.reason}
            </ThemedText>
            <ThemedText type={"body_01_sm"}>{turnover.count}</ThemedText>
          </View>
        ))}
      </View>
    </ThemedCard>
  );
};
