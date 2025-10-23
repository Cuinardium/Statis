import React from 'react';
import { View } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedCard } from '@/components/shared/ThemedCard';

interface TeamRecordCounterProps {
  wins: number;
  losses: number;
  draws: number;
  matchesPlayed: number;
}

export const TeamRecordCounter: React.FC<TeamRecordCounterProps> = ({ wins, losses, draws, matchesPlayed }) => {
  const winPercentage = matchesPlayed > 0 ? ((wins / matchesPlayed) * 100).toFixed(1) : '0.0';

  return (
    <ThemedCard style={tw`mb-4`}>
      <View style={tw`flex-row justify-around items-center mb-4`}>
        <View style={tw`items-center`}>
          <ThemedText type={"body_01_sm"} style={tw` mb-2`}>Victorias</ThemedText>
          <ThemedText type="title" style={tw`text-green-500`}>{wins}</ThemedText>
        </View>
        <View style={tw`items-center`}>
          <ThemedText type={"body_01_sm"} style={tw` mb-2`}>Empates</ThemedText>
          <ThemedText type="title" style={tw`text-yellow-500`}>{draws}</ThemedText>
        </View>
        <View style={tw`items-center`}>
          <ThemedText type={"body_01_sm"} style={tw`mb-2`}>Derrotas</ThemedText>
          <ThemedText type="title" style={tw`text-red-500`}>{losses}</ThemedText>
        </View>
      </View>
      <View style={tw`items-center pt-3 border-t border-gray-300 dark:border-gray-700`}>
        <ThemedText type={"body_01_sm"} style={tw` opacity-60`}>
          Partidos jugados: {matchesPlayed} ({winPercentage}% victorias)
        </ThemedText>
      </View>
    </ThemedCard>
  );
};
