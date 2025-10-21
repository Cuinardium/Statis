import React from 'react';
import { View, ScrollView, ActivityIndicator, Dimensions } from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { SafeAreaView } from 'react-native-safe-area-context';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedView } from '@/components/shared/ThemedView';
import { ThemedCard } from '@/components/shared/ThemedCard';
import { useMatchStats } from '@/hooks/stats.hooks';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { TouchableOpacity } from 'react-native';

export default function StatsScreen() {
  const router = useRouter();
  const params = useLocalSearchParams<{
    matchId: string;
    teamId: string;
    institutionId: string;
  }>();

  const matchId = params.matchId ? parseInt(params.matchId) : 0;
  const teamId = params.teamId ? parseInt(params.teamId) : 0;
  const institutionId = params.institutionId ? parseInt(params.institutionId) : 0;

  const { stats: apiStats, isPending, error } = useMatchStats(institutionId, teamId, matchId);

  // Mock data for preview/testing
  const mockStats = {
    homeGoals: 28,
    awayGoals: 24,
    shotZoneStats: [
      { shotZone: 'LEFT', goals: 4, misses: 3 },
      { shotZone: 'CENTER_LEFT', goals: 6, misses: 2 },
      { shotZone: 'CENTER', goals: 3, misses: 4 },
      { shotZone: 'CENTER_RIGHT', goals: 5, misses: 1 },
      { shotZone: 'RIGHT', goals: 3, misses: 2 },
      { shotZone: 'PENALTY_POINT', goals: 7, misses: 1 }
    ],
    shotResultStats: [
      { shotResult: 'TOP_LEFT', goals: 3, misses: 1 },
      { shotResult: 'TOP_CENTER', goals: 2, misses: 2 },
      { shotResult: 'TOP_RIGHT', goals: 4, misses: 0 },
      { shotResult: 'CENTER_LEFT', goals: 5, misses: 1 },
      { shotResult: 'CENTER', goals: 1, misses: 3 },
      { shotResult: 'CENTER_RIGHT', goals: 6, misses: 2 },
      { shotResult: 'BOTTOM_LEFT', goals: 3, misses: 2 },
      { shotResult: 'BOTTOM_CENTER', goals: 2, misses: 1 },
      { shotResult: 'BOTTOM_RIGHT', goals: 2, misses: 1 }
    ],
    goalkeeperSavesPerShotZone: [],
    goalkeeperSavesPerShotResult: [],
    foulCount: [
      { foulType: 'WALKING', count: 3 },
      { foulType: 'DOUBLE_DRIBBLE', count: 2 },
      { foulType: 'FOUL', count: 5 },
      { foulType: 'PENALTY', count: 2 },
      { foulType: 'PASSIVE', count: 1 }
    ],
    turnovers: [
      { reason: 'BAD_PASS', count: 8 },
      { reason: 'BAD_CONTROL', count: 4 }
    ]
  };

  // Use mock data if no real stats available
  const stats = mockStats;
  // const stats = apiStats;

  // Debug logging
  console.log('Stats data:', stats);
  console.log('Shot Zone Stats:', stats?.shotZoneStats);
  console.log('Foul Count:', stats?.foulCount);
  console.log('Turnovers:', stats?.turnovers);

  if (isPending) {
    return (
      <ThemedView style={tw`flex-1 items-center justify-center`}>
        <ActivityIndicator size="large" color="#22c55e" />
        <ThemedText style={tw`mt-4`}>Cargando estadísticas...</ThemedText>
      </ThemedView>
    );
  }

  const zoneLabels: Record<string, string> = {
    LEFT: 'Izquierda',
    CENTER_LEFT: 'Centro-Izq',
    CENTER: 'Centro',
    CENTER_RIGHT: 'Centro-Der',
    RIGHT: 'Derecha',
    PENALTY_POINT: '7m'
  };

  const foulTypeLabels: Record<string, string> = {
    WALKING: 'Pasos',
    DOUBLE_DRIBBLE: 'Doble',
    FOOT: 'Pie',
    THREE_SECONDS: '3 Seg',
    PASSIVE: 'Pasivo',
    FOUL: 'Falta',
    PENALTY: '7m'
  };

  const turnoverLabels: Record<string, string> = {
    BAD_PASS: 'Mal Pase',
    BAD_CONTROL: 'Mal Control'
  };

  return (
    <ThemedView style={tw`flex-1`}>
      <SafeAreaView style={tw`flex-1`}>
        {/* Header */}
        <View style={tw`px-6 py-4 flex-row items-center justify-between`}>
          <View style={tw`flex-row items-center`}>
            <TouchableOpacity onPress={() => router.back()}>
              <IconSymbol name="chevron.left" size={24} color="#22c55e" />
            </TouchableOpacity>
            <ThemedText type="title" style={tw`ml-4`}>Estadísticas del Partido</ThemedText>
          </View>
          {!apiStats && (
            <View style={tw`bg-yellow-600 px-2 py-1 rounded`}>
              <ThemedText style={tw`text-white text-xs font-bold`}>DEMO</ThemedText>
            </View>
          )}
        </View>

        <ScrollView style={tw`flex-1 px-6`} showsVerticalScrollIndicator={false}>
          {/* Score Card */}
          <ThemedCard style={tw`mb-4`}>
            <ThemedText type="subtitle" style={tw`mb-4 text-center`}>Resultado Final</ThemedText>
            <View style={tw`flex-row justify-around items-center`}>
              <View style={tw`items-center`}>
                <ThemedText style={tw`text-sm mb-2`}>Local</ThemedText>
                <ThemedText type="title" style={tw`text-green-500`}>{stats.homeGoals}</ThemedText>
              </View>
              <ThemedText type="title" style={tw`opacity-50`}>-</ThemedText>
              <View style={tw`items-center`}>
                <ThemedText style={tw`text-sm mb-2`}>Visitante</ThemedText>
                <ThemedText type="title" style={tw`text-red-500`}>{stats.awayGoals}</ThemedText>
              </View>
            </View>
          </ThemedCard>

          {/* Shot Zone Stats */}
          {stats.shotZoneStats && stats.shotZoneStats.length > 0 && (
            <ThemedCard style={tw`mb-4`}>
              <ThemedText type="subtitle" style={tw`mb-4`}>Tiros por Zona</ThemedText>
              {stats.shotZoneStats.map((zoneStat, index) => {
                const total = zoneStat.goals + zoneStat.misses;
                const percentage = total > 0 ? ((zoneStat.goals / total) * 100).toFixed(0) : 0;
                return (
                  <View key={index} style={tw`mb-3`}>
                    <View style={tw`flex-row justify-between mb-1`}>
                      <ThemedText style={tw`text-sm`}>{zoneLabels[zoneStat.shotZone] || zoneStat.shotZone}</ThemedText>
                      <ThemedText style={tw`text-sm`}>
                        {zoneStat.goals}/{total} ({percentage}%)
                      </ThemedText>
                    </View>
                    <View style={tw`h-3 bg-gray-300 dark:bg-gray-700 rounded-full overflow-hidden`}>
                      <View 
                        style={[
                          tw`h-full bg-green-500`,
                          { width: `${percentage}%` }
                        ]} 
                      />
                    </View>
                  </View>
                );
              })}
            </ThemedCard>
          )}

          {/* Foul Stats */}
          {stats.foulCount && stats.foulCount.length > 0 && (
            <ThemedCard style={tw`mb-4`}>
              <ThemedText type="subtitle" style={tw`mb-4`}>Faltas</ThemedText>
              <View style={tw`flex-row flex-wrap`}>
                {stats.foulCount.map((foul, index) => (
                  <View key={index} style={tw`w-1/2 mb-3`}>
                    <ThemedText style={tw`text-xs opacity-60`}>
                      {foulTypeLabels[foul.foulType] || foul.foulType}
                    </ThemedText>
                    <ThemedText type="defaultSemiBold">{foul.count}</ThemedText>
                  </View>
                ))}
              </View>
            </ThemedCard>
          )}

          {/* Turnover Stats */}
          {stats.turnovers && stats.turnovers.length > 0 && (
            <ThemedCard style={tw`mb-4`}>
              <ThemedText type="subtitle" style={tw`mb-4`}>Pérdidas de Balón</ThemedText>
              <View style={tw`flex-row flex-wrap`}>
                {stats.turnovers.map((turnover, index) => (
                  <View key={index} style={tw`w-1/2 mb-3`}>
                    <ThemedText style={tw`text-xs opacity-60`}>
                      {turnoverLabels[turnover.reason] || turnover.reason}
                    </ThemedText>
                    <ThemedText type="defaultSemiBold">{turnover.count}</ThemedText>
                  </View>
                ))}
              </View>
            </ThemedCard>
          )}

          {/* Shot Result Grid */}
          {stats.shotResultStats && stats.shotResultStats.length > 0 && (
            <ThemedCard style={tw`mb-6`}>
              <ThemedText type="subtitle" style={tw`mb-4`}>Distribución de Tiros (Arco)</ThemedText>
              <View style={tw`items-center`}>
                {[
                  ['TOP_LEFT', 'TOP_CENTER', 'TOP_RIGHT'],
                  ['CENTER_LEFT', 'CENTER', 'CENTER_RIGHT'],
                  ['BOTTOM_LEFT', 'BOTTOM_CENTER', 'BOTTOM_RIGHT']
                ].map((row, rowIndex) => (
                  <View key={rowIndex} style={tw`flex-row`}>
                    {row.map((position) => {
                      const stat = stats.shotResultStats.find(s => s.shotResult === position);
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
                          <ThemedText style={tw`text-xs opacity-60`}>{total > 0 ? total : '-'}</ThemedText>
                          {total > 0 && (
                            <ThemedText style={tw`text-xs font-bold text-green-500`}>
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
          )}
        </ScrollView>
      </SafeAreaView>
    </ThemedView>
  );
}

