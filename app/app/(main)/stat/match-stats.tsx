import React from "react";
import { View, ScrollView, TouchableOpacity, useColorScheme } from "react-native";
import { useLocalSearchParams, useRouter } from "expo-router";
import { SafeAreaView } from "react-native-safe-area-context";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedView } from "@/components/shared/ThemedView";
import { useMatchStats } from "@/hooks/stats.hooks";
import { ScoreCounter } from "@/components/stats/ScoreCounter";
import { FoulStats } from "@/components/stats/FoulStats";
import { TurnoverStats } from "@/components/stats/TurnoverStats";
import { StatsFallback } from "@/components/stats/StatsFallback";
import { IconSymbol } from "@/components/ui/IconSymbol";
import { useMatch } from "@/hooks/matches.hooks";
import { MatchAssignmentsListModal } from "@/components/stats/MatchAssignmentsListModal";
import { Colors } from "@/constants/Colors";
import { useTeam } from "@/hooks/teams.hooks";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";
import { ShotStats } from "@/components/stats/ShotStats";
import { GoalkeeperStats } from "@/components/stats/GoalkeeperStats";

export default function MatchStatsScreen() {
  const router = useRouter();
  const [isAssignmentsModalVisible, setIsAssignmentsModalVisible] = React.useState(false);
  const params = useLocalSearchParams<{
    matchId: string;
    teamId: string;
    institutionId: string;
  }>();

  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  console.log('params', params);

  const matchId = params.matchId ? parseInt(params.matchId) : 0;
  const teamId = params.teamId ? parseInt(params.teamId) : 0;
  const institutionId = params.institutionId
    ? parseInt(params.institutionId)
    : 0;

  const { data: team } = useTeam(institutionId, teamId);

  const { stats, isPending, error } = useMatchStats(
    institutionId,
    teamId,
    matchId,
  );
  const {
    data: match,
    isPending: isPendingMatch,
    error: matchError,
  } = useMatch(institutionId, teamId, matchId);

  console.log('match', match);
  console.log('stats', stats);
  

  const handleAssignmentPress = (playerId: number) => {
    router.push({
      pathname: "/(main)/stat/match-assignment-stats",
      params: {
        playerId: playerId.toString(),
        matchId: matchId.toString(),
        teamId: teamId.toString(),
        institutionId: institutionId.toString(),
      },
    });
  };

  if (isPending || isPendingMatch || !stats || !match) {
    return (
      <ThemedView style={tw`flex-1 items-center justify-center`}>
        <ThemedText type={"body_01"} >Cargando estadísticas...</ThemedText>
      </ThemedView>
    );
  }

  if (error || matchError) {
    return (
      <ThemedView style={tw`flex-1 items-center justify-center`}>
        <ThemedText type={"body_01"} >Error al cargar estadísticas</ThemedText>
      </ThemedView>
    );
  }

  return (
    <ThemedView style={tw`flex-1`}>
      <SafeAreaView style={tw`flex-1`}>
        {/* Header */}
        <View style={tw`px-6 py-4 flex-row items-center justify-between`}>
          <View style={tw`flex-row items-center`}>
            <TouchableOpacity onPress={() => router.back()} style={tw`mr-4`}>
              <IconSymbol name="chevron.left" size={24} color={theme.primary} />
            </TouchableOpacity>
            <ThemedText type="headline_02">{team?.name || ''} vs {match?.opponent}</ThemedText>
          </View>
        </View>

        <ScrollView
          style={tw`flex-1 px-6`}
          showsVerticalScrollIndicator={false}
        >
          {/* Score Card */}
          <ScoreCounter
            homeGoals={stats.homeGoals}
            awayGoals={stats.awayGoals}
          />

          {/* View Assignments Button */}
          <StatisFilledTextButton
            text={"Ver jugadores"}
            onPress={() => setIsAssignmentsModalVisible(true)}
            style={[tw`flex-1 mb-4`, {backgroundColor: theme.blue}]}
            />

          {/* Shot Stats */}
          {(stats.shotResultStats && stats.shotResultStats.length > 0) ||
            (stats.shotZoneStats && stats.shotZoneStats.length > 0) ? (
            <ShotStats
              shotZoneStats={stats.shotZoneStats}
              shotResultStats={stats.shotResultStats}
            />
          ) : (
            <StatsFallback title="Estadísticas de tiros" />
          )}

          {/* Goalkeeper Stats */}
          {(stats.goalkeeperSavesPerShotZone &&
            stats.goalkeeperSavesPerShotZone.length > 0) ||
            (stats.goalkeeperSavesPerShotResult &&
              stats.goalkeeperSavesPerShotResult.length > 0) ? (
            <GoalkeeperStats
              shotZoneStats={stats.goalkeeperSavesPerShotZone}
              shotResultStats={stats.goalkeeperSavesPerShotResult}
            />
          ) : (
            <StatsFallback title="Estadísticas de arquero por zona" />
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
        </ScrollView>

        {/* Match Assignments List Modal */}
        <MatchAssignmentsListModal
          visible={isAssignmentsModalVisible}
          onClose={() => setIsAssignmentsModalVisible(false)}
          matchId={matchId}
          teamId={teamId}
          onAssignmentPress={handleAssignmentPress}
        />
      </SafeAreaView>
    </ThemedView>
  );
}
