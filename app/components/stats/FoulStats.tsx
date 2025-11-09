import React from 'react';
import { View } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedCard } from '@/components/shared/ThemedCard';
import { FoulCount, FoulType } from '@/api/types';


interface FoulStatsProps {
  foulCount: FoulCount[];
}

export const FoulStats: React.FC<FoulStatsProps> = ({ foulCount }) => {
  const foulTypeLabels: Record<FoulType, string> = {
    WALKING: 'Pasos',
    DOUBLE_DRIBBLE: 'Doble',
    FOOT: 'Pie',
    THREE_SECONDS: '3 Seg',
    PASSIVE: 'Pasivo',
    FOUL: 'Falta',
    ATTACK_FOUL: 'Falta en Atq.',
    PENALTY: '7m',
    STEP_IN: 'Pisa'
  };

  return (
    <ThemedCard style={tw`mb-4`}>
      <ThemedText type="subtitle" style={tw`mb-4`}>Faltas</ThemedText>
      <View style={tw`flex-row flex-wrap`}>
        {foulCount.map((foul, index) => (
          <View key={index} style={tw`w-1/2 mb-3`}>
            <ThemedText type={"body_01"} style={tw`text-xs opacity-60`}>
              {foulTypeLabels[foul.foulType] || foul.foulType}
            </ThemedText>
            <ThemedText type={"body_01_sm"}>{foul.count}</ThemedText>
          </View>
        ))}
      </View>
    </ThemedCard>
  );
};
