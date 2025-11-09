import React from 'react';
import {Dimensions, View} from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedCard } from '@/components/shared/ThemedCard';
import {type ShotResult, ShotResultStats} from '@/api/types';
import HandballFieldSVG, {SVGZone} from "@/components/shared/handballFieldSVG";


interface ShotResultGridProps {
  shotResultStats: ShotResultStats[];
  outsideThrows?: number;
  postHits?: number;
}

export const ShotResultGrid: React.FC<ShotResultGridProps> = ({ shotResultStats, outsideThrows = 0, postHits = 0 }) => {
  const gridPositions = [
    ['TOP_LEFT', 'TOP_CENTER', 'TOP_RIGHT'],
    ['CENTER_LEFT', 'CENTER', 'CENTER_RIGHT'],
    ['BOTTOM_LEFT', 'BOTTOM_CENTER', 'BOTTOM_RIGHT']
  ];

  return (
    <ThemedCard style={tw`mb-4`}>
      <ThemedText type="subtitle" style={tw`mb-4`}>Distribución de tiros (Arco)</ThemedText>
      <View style={tw`items-center`}>

        {gridPositions.map((row, rowIndex) => (
          <View key={rowIndex} style={tw`flex-row`}>
            {row.map((position) => {
              const stat = shotResultStats.find(s => s.shotResult === position);
              const goals = stat?.goals || 0;
              const misses = stat?.misses || 0;
              const total = goals + misses;
              const percentage = total > 0 ? ((goals / total) * 100).toFixed(0) : 0;
              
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
                    <ThemedText type={"body_01"} style={tw`text-xs text-green-500`}>
                      {percentage}%
                    </ThemedText>
                  )}
                </View>
              );
            })}
          </View>
        ))}
      </View>
      
      {/* Outside throws and post hits */}
      {(outsideThrows > 0 || postHits > 0) && (
        <View style={tw`mt-4 flex-row justify-center items-center`}>
          {outsideThrows > 0 && (
            <ThemedText type={"body_01"} style={tw`text-xs`}>
              Fuera: {outsideThrows}
            </ThemedText>
          )}
          {outsideThrows > 0 && postHits > 0 && (
            <ThemedText type={"body_01"} style={tw`text-xs mx-2`}>•</ThemedText>
          )}
          {postHits > 0 && (
            <ThemedText type={"body_01"} style={tw`text-xs `}>
              Poste: {postHits}
            </ThemedText>
          )}
        </View>
      )}
    </ThemedCard>
  );
};
