import React, { useState } from "react";
import {View, ScrollView, useColorScheme, Pressable, Dimensions} from "react-native";
import { useLocalSearchParams, useRouter } from "expo-router";
import { SafeAreaView } from "react-native-safe-area-context";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedView } from "@/components/shared/ThemedView";

import { useTeamStats } from "@/hooks/stats.hooks";
import { ShotResultGrid } from "@/components/stats/ShotResultGrid";
import { ShotZoneStats } from "@/components/stats/ShotZoneStats";
import { TeamRecordCounter } from "@/components/stats/TeamRecordCounter";
import { GoalkeeperZoneStats } from "@/components/stats/GoalkeeperZoneStats";
import { GoalkeeperResultGrid } from "@/components/stats/GoalkeeperResultGrid";
import { FoulStats } from "@/components/stats/FoulStats";
import { TeamTurnoverStats } from "@/components/stats/TeamTurnoverStats";
import { StatsFallback } from "@/components/stats/StatsFallback";
import { IconSymbol } from "@/components/ui/IconSymbol";
import { useTeam } from "@/hooks/teams.hooks";
import { MatchListModal } from "@/components/stats/MatchListModal";
import { TeamMembersListModal } from "@/components/stats/TeamMembersListModal";
import { Colors } from "@/constants/Colors";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";
import HandballFieldSVG, {SVGZone} from "@/components/shared/handballFieldSVG";
import {ThemedCard} from "@/components/shared/ThemedCard";

export default function TeamStatsScreen() {
  const router = useRouter();

  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  const [isMatchModalVisible, setIsMatchModalVisible] = useState(false);
  const [isMembersModalVisible, setIsMembersModalVisible] = useState(false);

  const params = useLocalSearchParams<{
    teamId: string;
    institutionId: string;
  }>();

  const teamId = params.teamId ? parseInt(params.teamId) : 0;
  const institutionId = params.institutionId
    ? parseInt(params.institutionId)
    : 0;

  const {
    stats,
    isPending: isPendingStats,
    error: statsError,
  } = useTeamStats(institutionId, teamId);
  const { data: team, isPending, error } = useTeam(institutionId, teamId);

  const handleMatchPress = (matchId: number) => {
    router.push({
      pathname: "/(main)/stat/match-stats",
      params: {
        matchId: matchId.toString(),
        teamId: teamId.toString(),
        institutionId: institutionId.toString(),
      },
    });
  };

  const handleMemberPress = (memberId: number) => {
    router.push({
      pathname: "/(main)/stat/member-stats",
      params: {
        memberId: memberId.toString(),
        teamId: teamId.toString(),
        institutionId: institutionId.toString(),
      },
    });
  };

  if (isPending || isPendingStats) {
    return (
      <ThemedView style={tw`flex-1 items-center justify-center`}>
        <ThemedText type={"body_01"}>
          Cargando estadísticas del equipo...
        </ThemedText>
      </ThemedView>
    );
  }

  if (error || statsError) {
    return (
      <ThemedView style={tw`flex-1 items-center justify-center`}>
        <ThemedText type={"body_01"}>
          Error al cargar estadísticas del equipo
        </ThemedText>
      </ThemedView>
    );
  }

  if (!stats) {
    return (
      <ThemedView style={tw`flex-1 items-center justify-center px-6`}>
        <ThemedText type={"body_01"} style={tw`text-center`}>
          {
            "Todavia no hay estadísticas del equipo.\nCuando se carguen para los partidos las vas a poder ver acá."
          }
        </ThemedText>
      </ThemedView>
    );
  }

  return (
    <ThemedView style={tw`flex-1`}>
      <SafeAreaView style={tw`flex-1`}>
        {/* Header */}
        <View style={tw`px-6 py-4 flex-row items-center justify-between`}>
          <View style={tw`flex-row items-center`}>
            <Pressable onPress={() => router.back()}>
              <IconSymbol
                name="chevron.left"
                color={theme.onBackground}
                size={28}
              />
            </Pressable>
            <ThemedText type="title">{team.name}</ThemedText>
          </View>
        </View>

        <ScrollView
          style={tw`flex-1 px-6`}
          showsVerticalScrollIndicator={false}
        >
          {/* Team Record Card */}
          <TeamRecordCounter
            wins={stats.wins}
            losses={stats.losses}
            draws={stats.draws}
            matchesPlayed={stats.matchesPlayed}
          />

          {/* Action Buttons */}
          <View style={tw`flex-row gap-3 mb-4`}>
            {/* View Matches Button */}
            <StatisFilledTextButton
              text={"Ver partidos"}
              onPress={() => setIsMatchModalVisible(true)}
              style={tw`flex-1`}
              />
            

            {/* View Members Button */}
            <StatisFilledTextButton
              text={"Ver miembros"}
              onPress={() => setIsMembersModalVisible(true)}
              style={[tw`flex-1`, {backgroundColor: theme.blue}]}
              />
          </View>

          {/* Shot Zone Stats */}
          {stats.shotZoneStats && stats.shotZoneStats.length > 0 ? (
            <ShotZoneStats shotZoneStats={stats.shotZoneStats} />
          ) : (
            <StatsFallback title="Estadísticas de zona de tiro" />
          )}

          {/* Foul Stats */}
          {stats.foulCount && stats.foulCount.length > 0 ? (
            <FoulStats foulCount={stats.foulCount} />
          ) : (
            <StatsFallback title="Estadísticas de faltas" />
          )}

          {/* Turnover Stats */}
          {stats.turnoverPerMatch !== undefined &&
            stats.turnoverPerMatch !== null ? (
            <TeamTurnoverStats turnoverPerMatch={stats.turnoverPerMatch} />
          ) : (
            <StatsFallback title="Estadísticas de pérdidas" />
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
                const shotResultStats = stats?.shotResultStats ?? [];
                const shotResultStatsRecord: Record<SVGZone, string> =
                    shotResultStats.reduce((acc, { shotResult, goals, misses }) => {
                        acc[shotResult] = `${goals} / ${misses}`;
                        return acc;
                    }, {} as Record<SVGZone, string>);

              return (
                  <ThemedCard style={tw`mb-4`}>
                      <ThemedText type="subtitle" style={tw`mb-4`}>Distribución de tiros (Arco)</ThemedText>
                          <View style={tw`items-center`}>
                            <HandballFieldSVG
                              scale={Dimensions.get("screen").width * .8}
                              zoneStats={shotResultStatsRecord}
                              displayMode={true}
                            />
                          </View>
                </ThemedCard>
              );
            })()
          ) : (
            <StatsFallback title="Estadísticas de resultado de tiro" />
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
            <StatsFallback title="Estadísticas de arquero por zona" />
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
            <StatsFallback title="Estadísticas de arquero por resultado" />
          )}
        </ScrollView>

        {/* Match List Modal */}
        <MatchListModal
          visible={isMatchModalVisible}
          onClose={() => setIsMatchModalVisible(false)}
          teamId={teamId}
          institutionId={institutionId}
          teamName={team?.name || "Equipo"}
          onMatchPress={handleMatchPress}
        />

        {/* Team Members List Modal */}
        <TeamMembersListModal
          visible={isMembersModalVisible}
          onClose={() => setIsMembersModalVisible(false)}
          teamId={teamId}
          institutionId={institutionId}
          teamName={team?.name || "Equipo"}
          onMemberPress={handleMemberPress}
        />
      </SafeAreaView>
    </ThemedView>
  );
}
