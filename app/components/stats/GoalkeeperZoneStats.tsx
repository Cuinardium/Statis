import React from 'react';
import { View } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedCard } from '@/components/shared/ThemedCard';
import { GoalkeeperSavesPerShotZone } from '@/api/types';

interface GoalkeeperZoneStatsProps {
  goalkeeperZoneStats: GoalkeeperSavesPerShotZone[];
}

export const GoalkeeperZoneStats: React.FC<GoalkeeperZoneStatsProps> = ({ goalkeeperZoneStats }) => {
  const zoneLabels: Record<string, string> = {
    LEFT: 'Izquierda',
    CENTER_LEFT: 'Centro-Izq',
    CENTER: 'Centro',
    CENTER_RIGHT: 'Centro-Der',
    RIGHT: 'Derecha',
    PENALTY_POINT: '7m'
  };

  return (
    <ThemedCard style={tw`mb-4`}>
      <ThemedText type="subtitle" style={tw`mb-4`}>Paradas por Zona</ThemedText>
      {goalkeeperZoneStats.map((zoneStat, index) => {
        const total = zoneStat.saves + zoneStat.goalsAllowed;
        const percentage = total > 0 ? ((zoneStat.saves / total) * 100).toFixed(0) : 0;
        return (
          <View key={index} style={tw`mb-3`}>
            <View style={tw`flex-row justify-between mb-1`}>
              <ThemedText type={"body_01_sm"} >{zoneLabels[zoneStat.shotZone] || zoneStat.shotZone}</ThemedText>
              <ThemedText type={"body_01_sm"} >
                {zoneStat.saves}/{total} ({percentage}%)
              </ThemedText>
            </View>
            <View style={tw`h-3 bg-gray-300 dark:bg-gray-700 rounded-full overflow-hidden`}>
              <View 
                style={[
                  tw`h-full bg-blue-500`,
                  { width: `${percentage}%` }
                ]} 
              />
            </View>
          </View>
        );
      })}
    </ThemedCard>
  );
};
