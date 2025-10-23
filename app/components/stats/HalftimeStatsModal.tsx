import React from 'react';
import { View, ScrollView, TouchableOpacity, Modal, useColorScheme } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedView } from '@/components/shared/ThemedView';
import { ThemedCard } from '@/components/shared/ThemedCard';
import { Colors } from '@/constants/Colors';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { useMatchStats } from '@/hooks/stats.hooks';
import { ScoreCounter } from './ScoreCounter';
import { ShotZoneStats } from './ShotZoneStats';
import { ShotResultGrid } from './ShotResultGrid';
import { GoalkeeperZoneStats } from './GoalkeeperZoneStats';
import { GoalkeeperResultGrid } from './GoalkeeperResultGrid';
import { FoulStats } from './FoulStats';
import { TurnoverStats } from './TurnoverStats';
import { StatsFallback } from './StatsFallback';

interface HalftimeStatsModalProps {
  visible: boolean;
  onClose: () => void;
  matchId: number;
  teamId: number;
  institutionId: number;
  homeScore: number;
  awayScore: number;
  registeredEvents?: any[];
  halfDuration?: number;
}

export const HalftimeStatsModal: React.FC<HalftimeStatsModalProps> = ({
  visible,
  onClose,
  matchId,
  teamId,
  institutionId,
  homeScore,
  awayScore,
  registeredEvents = [],
  halfDuration = 30,
}) => {
  const { stats, isPending, error } = useMatchStats(institutionId, teamId, matchId);
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];


  if (isPending) {
    return (
      <Modal visible={visible} transparent animationType="slide">
        <View style={[tw`flex-1`, { backgroundColor: theme.background }]}>
          <SafeAreaView style={tw`flex-1`}>
            <View style={tw`flex-1 items-center justify-center px-6`}>
              <ThemedText type={"body_01"}>Cargando estadísticas del primer tiempo...</ThemedText>
            </View>
          </SafeAreaView>
        </View>
      </Modal>
    );
  }

  if (error) {
    return (
      <Modal visible={visible} transparent animationType="slide">
        <View style={[tw`flex-1`, { backgroundColor: theme.background }]}>
          <SafeAreaView style={tw`flex-1`}>
            <View style={tw`flex-1 items-center justify-center px-6`}>
              <ThemedText type={"body_01"}>Error al cargar estadísticas: {error.message}</ThemedText>
            </View>
          </SafeAreaView>
        </View>
      </Modal>
    );
  }

  if (!stats) {
    return (
      <Modal visible={visible} transparent animationType="slide">
        <View style={[tw`flex-1`, { backgroundColor: theme.background }]}>
          <SafeAreaView style={tw`flex-1`}>
            <View style={tw`flex-1 items-center justify-center px-6`}>
              <ThemedText type={"body_01"}>No hay estadísticas disponibles</ThemedText>
            </View>
          </SafeAreaView>
        </View>
      </Modal>
    );
  }

  return (
    <Modal visible={visible} transparent animationType="slide">
      <View style={[tw`flex-1`, { backgroundColor: theme.background }]}>
        <SafeAreaView style={tw`flex-1`}>
          {/* Header */}
          <View style={tw`px-6 py-4 flex-row items-center justify-between`}>
            <View style={tw`flex-row items-center`}>
              <TouchableOpacity onPress={onClose} style={tw`mr-4`}>
                <IconSymbol name="xmark" size={24} color={theme.onBackground} />
              </TouchableOpacity>
              <ThemedText type="subtitle" style={tw`text-xl`}>Estadísticas del Primer Tiempo</ThemedText>
            </View>
          </View>

          <ScrollView
            style={tw`flex-1 px-6`}
            showsVerticalScrollIndicator={false}
          >
            {/* Score Card */}
            <ScoreCounter
              homeGoals={homeScore}
              awayGoals={awayScore}
            />

            {/* Basic Match Info */}
            <ThemedCard style={tw`mb-4`}>
              <ThemedText type="subtitle" style={tw`mb-2`}>Resumen del Primer Tiempo</ThemedText>
              <ThemedText type={"body_01_sm"} style={tw`mb-1`}>
                Marcador: {homeScore} - {awayScore}
              </ThemedText>
              <ThemedText type={"body_01_sm"} style={tw`mb-1`}>
                Eventos registrados: {registeredEvents?.length || 0}
              </ThemedText>
              <ThemedText type={"body_01_sm"}>
                Duración del primer tiempo: {halfDuration} minutos
              </ThemedText>
            </ThemedCard>

            {/* Shot Zone Stats */}
            {stats.shotZoneStats && stats.shotZoneStats.length > 0 ? (
              <ShotZoneStats shotZoneStats={stats.shotZoneStats} />
            ) : (
              <StatsFallback title="Estadísticas de Zona de Tiro" description="No hay datos de tiros por zona disponibles" />
            )}

            {/* Shot Result Grid */}
            {stats.shotResultStats && stats.shotResultStats.length > 0 ? (
              (() => {
                const outsideStat = stats.shotResultStats.find(
                  (s) => s.shotResult === "OUTSIDE",
                );
                const clankStat = stats.shotResultStats.find(
                  (s) => s.shotResult === "CLANK",
                );
                const outsideThrows = outsideStat ? outsideStat.misses : 0;
                const postHits = clankStat ? clankStat.misses : 0;

                return (
                  <ShotResultGrid
                    shotResultStats={stats.shotResultStats.filter(
                      (s) => !["OUTSIDE", "CLANK"].includes(s.shotResult),
                    )}
                    outsideThrows={outsideThrows}
                    postHits={postHits}
                  />
                );
              })()
            ) : (
              <StatsFallback title="Estadísticas de Resultado de Tiro" />
            )}

            {/* Goalkeeper Zone Stats */}
            {stats.goalkeeperSavesPerShotZone &&
              stats.goalkeeperSavesPerShotZone.length > 0 ? (
              <GoalkeeperZoneStats
                goalkeeperZoneStats={stats.goalkeeperSavesPerShotZone.map(
                  (zone) => ({
                    ...zone,
                    conceded: "goalsAllowed" in zone ? zone.goalsAllowed : 0,
                  }),
                )}
              />
            ) : (
              <StatsFallback title="Estadísticas de Arquero por Zona" />
            )}

            {/* Goalkeeper Result Grid */}
            {stats.goalkeeperSavesPerShotResult &&
              stats.goalkeeperSavesPerShotResult.length > 0 ? (
              <GoalkeeperResultGrid
                goalkeeperShotResultStats={stats.goalkeeperSavesPerShotResult.map(
                  (result) => ({
                    ...result,
                    conceded: "goalsAllowed" in result ? result.goalsAllowed : 0,
                  }),
                )}
              />
            ) : (
              <StatsFallback title="Estadísticas de Arquero por Resultado" />
            )}

            {/* Foul Stats */}
            {stats.foulCount && stats.foulCount.length > 0 ? (
              <FoulStats foulCount={stats.foulCount} />
            ) : (
              <StatsFallback title="Estadísticas de Faltas" />
            )}

            {/* Turnover Stats */}
            {stats.turnovers && stats.turnovers.length > 0 ? (
              <TurnoverStats turnovers={stats.turnovers} />
            ) : (
              <StatsFallback title="Estadísticas de Pérdidas" />
            )}

            {/* Continue Button */}
            <View style={tw`mt-6 mb-8`}>
              <TouchableOpacity
                onPress={onClose}
                style={tw`bg-green-500 px-6 py-4 rounded-lg items-center`}
              >
                <ThemedText type={"body_01_sm"} style={tw`text-lg`}>
                  Continuar Segundo Tiempo
                </ThemedText>
              </TouchableOpacity>
            </View>
          </ScrollView>
        </SafeAreaView>
      </View>
    </Modal>
  );
};
