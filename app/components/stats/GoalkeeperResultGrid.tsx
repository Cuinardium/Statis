import React from 'react';
import { View } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedCard } from '@/components/shared/ThemedCard';
import { GoalkeeperSavesPerShotResult } from '@/api/types';


interface GoalkeeperResultGridProps {
  goalkeeperShotResultStats: GoalkeeperSavesPerShotResult[];
}

export const GoalkeeperResultGrid: React.FC<GoalkeeperResultGridProps> = ({ goalkeeperShotResultStats }) => {
  const gridPositions = [
    ['TOP_LEFT', 'TOP_CENTER', 'TOP_RIGHT'],
    ['CENTER_LEFT', 'CENTER', 'CENTER_RIGHT'],
    ['BOTTOM_LEFT', 'BOTTOM_CENTER', 'BOTTOM_RIGHT']
  ];

  return (
    <ThemedCard style={tw`mb-6`}>
      <ThemedText type="subtitle" style={tw`mb-4`}>Distribución de Paradas (Arco)</ThemedText>
      <View style={tw`items-center`}>
        {gridPositions.map((row, rowIndex) => (
          <View key={rowIndex} style={tw`flex-row`}>
            {row.map((position) => {
              const stat = goalkeeperShotResultStats.find(s => s.shotResult === position);
              const saves = stat?.saves || 0;
              const conceded = stat?.goalsAllowed || 0;
              const total = saves + conceded;
              const percentage = total > 0 ? ((saves / total) * 100).toFixed(0) : 0;
              
              return (
                <View 
                  key={position}
                  style={[
                    tw`w-24 h-20 border items-center justify-center`,
                    { borderColor: '#6b7280' }
                  ]}
                >
                  <ThemedText type={"body_01"} style={tw`text-xs opacity-60`}>{total > 0 ? total : '-'}</ThemedText>
                  {total > 0 && (
                    <ThemedText type={"body_01"} style={tw`text-xs font-bold text-blue-500`}>
                      {percentage}%
                    </ThemedText>
                  )}
                </View>
              );
            })}
          </View>
        ))}
      </View>
    </ThemedCard>
  );
};
