import React from 'react';
import { View } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedCard } from '@/components/shared/ThemedCard';

interface ScoreCounterProps {
  homeGoals: number;
  awayGoals: number;
}

export const ScoreCounter: React.FC<ScoreCounterProps> = ({ homeGoals, awayGoals }) => {
  return (
    <ThemedCard style={tw`mb-4`}>
      <ThemedText type="subtitle" style={tw`mb-4 text-center`}>Resultado Final</ThemedText>
      <View style={tw`flex-row justify-around items-center`}>
        <View style={tw`items-center`}>
          <ThemedText type={"body_01_sm"} style={tw`mb-2`}>Local</ThemedText>
          <ThemedText type="title" style={tw`text-green-500`}>{homeGoals}</ThemedText>
        </View>
        <ThemedText type="title" style={tw`opacity-50`}>-</ThemedText>
        <View style={tw`items-center`}>
          <ThemedText type={"body_01_sm"} style={tw`mb-2`}>Visitante</ThemedText>
          <ThemedText type="title" style={tw`text-red-500`}>{awayGoals}</ThemedText>
        </View>
      </View>
    </ThemedCard>
  );
};