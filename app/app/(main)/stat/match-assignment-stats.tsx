import React from "react";
import { View, ScrollView, Pressable, useColorScheme } from "react-native";
import { useLocalSearchParams, useRouter } from "expo-router";
import { SafeAreaView } from "react-native-safe-area-context";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedView } from "@/components/shared/ThemedView";
import { useMatchAssignmentStats } from "@/hooks/stats.hooks";
import { ShotZoneStats } from "@/components/stats/ShotZoneStats";
import { ShotResultGrid } from "@/components/stats/ShotResultGrid";
import { GoalkeeperZoneStats } from "@/components/stats/GoalkeeperZoneStats";
import { GoalkeeperResultGrid } from "@/components/stats/GoalkeeperResultGrid";
import { FoulStats } from "@/components/stats/FoulStats";
import { TurnoverStats } from "@/components/stats/TurnoverStats";
import { StatsFallback } from "@/components/stats/StatsFallback";
import { IconSymbol } from "@/components/ui/IconSymbol";
import { useMatchPlayers } from "@/hooks/matches.hooks";
import { ThemedCard } from "@/components/shared/ThemedCard";
import { TeamRole } from "@/api/types";
import { Colors } from "@/constants/Colors";

export default function MatchAssignmentStatsScreen() {
  const router = useRouter();
  const params = useLocalSearchParams<{
    playerId: string;
    matchId: string;
    teamId: string;
    institutionId: string;
  }>();

  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  const playerId = params.playerId ? parseInt(params.playerId) : 0;
  const matchId = params.matchId ? parseInt(params.matchId) : 0;
  const teamId = params.teamId ? parseInt(params.teamId) : 0;
  const institutionId = params.institutionId
    ? parseInt(params.institutionId)
    : 0;

  const { stats, isPending, error } = useMatchAssignmentStats(
    institutionId,
    teamId,
    matchId,
    playerId,
  );
  const { matchPlayers: matchPlayers, isPending: isLoadingMatchPlayers } =
    useMatchPlayers(teamId, matchId);

  // Get team member info for shirt number and role
  const player = matchPlayers?.find(
    (member: { userId: number; shirtNumber: number; teamRole: string }) =>
      member.userId === playerId,
  );

  if (isPending || isLoadingMatchPlayers || !stats || !player) {
    return (
      <ThemedView style={tw`flex-1 items-center justify-center`}>
        <ThemedText type={"body_01"}>
          Cargando estadísticas del jugador...
        </ThemedText>
      </ThemedView>
    );
  }

  if (error) {
    return (
      <ThemedView style={tw`flex-1 items-center justify-center`}>
        <ThemedText type={"body_01"}>
          Error al cargar estadísticas del jugador
        </ThemedText>
      </ThemedView>
    );
  }

  const getRoleText = (role: TeamRole) => {
    switch (role) {
      case "PLAYER":
        return "Jugador";
      case "GOALKEEPER":
        return "Arquero";
    }
  };

  const getRoleColor = (role: TeamRole) => {
    switch (role) {
      case "PLAYER":
        return theme.greenChipBackground;
      case "GOALKEEPER":
        return theme.blueChipBackground;
    }
  };

  const saves = stats.goalkeeperSavesPerShotZone.reduce(
    (totalSaves, zoneStat) => totalSaves + zoneStat.saves,
    0,
  );

  return (
    <ThemedView style={tw`flex-1`}>
      <SafeAreaView style={tw`flex-1`}>
        {/* Header */}
        <View style={tw`px-6 py-4 flex-row items-center justify-between`}>
          <View style={tw`flex-row items-center`}>
            <Pressable onPress={() => router.back()} style={tw`mr-4`}>
              <IconSymbol
                name="chevron.left"
                size={28}
                color={theme.onBackground}
              />
            </Pressable>
            <View>
              <ThemedText type="title">{player?.name}</ThemedText>
              <View style={tw`flex-row items-center mt-1`}>
                <View style={tw`px-2 py-1 mr-2`}>
                  <ThemedText type={"body_01_sm"} style={tw`font-bold text-xs`}>
                    #{player?.shirtNumber || 0}
                  </ThemedText>
                </View>

                <View
                  style={[
                    { backgroundColor: getRoleColor(player.teamRole) },
                    tw`rounded-lg ml-1`,
                  ]}
                >
                  <ThemedText type={"body_01_sm"} style={tw`mx-2`}>
                    {getRoleText(player.teamRole)}
                  </ThemedText>
                </View>
              </View>
            </View>
          </View>
        </View>

        <ScrollView
          style={tw`flex-1 px-6`}
          showsVerticalScrollIndicator={false}
        >
          {/* Stats Summary Card */}
          <ThemedCard style={tw`mb-4`}>
            <View style={tw`flex-row justify-between items-center mb-4`}>
              <ThemedText type={"body_01_sm"} style={tw`text-lg`}>
                Resumen del Partido
              </ThemedText>
            </View>
            <View style={tw`flex-row justify-around`}>
              <View style={tw`items-center`}>
                <ThemedText type={"body_01"} style={tw`text-2xl font-bold`}>
                  {player.teamRole === "PLAYER" ? stats?.goals || 0 : saves}
                </ThemedText>
                <ThemedText type={"body_02"} style={tw`font-bold`}>
                  {player.teamRole === "PLAYER" ? "Goles" : "Paradas"}
                </ThemedText>
              </View>
            </View>
          </ThemedCard>

          {/* Shot Zone Stats - Only for Players */}
          {player?.teamRole !== "GOALKEEPER" && stats && (
            <>
              {stats.shotZoneGoalPercentage &&
                stats.shotZoneGoalPercentage.length > 0 ? (
                <ShotZoneStats shotZoneStats={stats.shotZoneGoalPercentage} />
              ) : (
                <StatsFallback title="Estadísticas de Zona de Tiro" />
              )}

              {stats.shotResultGoalPercentage &&
                stats.shotResultGoalPercentage.length > 0 ? (
                (() => {
                  const outsideStat = stats.shotResultGoalPercentage.find(
                    (s) => s.shotResult === "OUTSIDE",
                  );
                  const clankStat = stats.shotResultGoalPercentage.find(
                    (s) => s.shotResult === "CLANK",
                  );
                  const outsideThrows = outsideStat ? outsideStat.misses : 0;
                  const postHits = clankStat ? clankStat.misses : 0;

                  return (
                    <ShotResultGrid
                      shotResultStats={stats.shotResultGoalPercentage.filter(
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
            </>
          )}

          {/* Goalkeeper Stats - Only for Goalkeepers */}
          {player?.teamRole === "GOALKEEPER" && stats && (
            <>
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

              {stats.goalkeeperSavesPerShotResult &&
                stats.goalkeeperSavesPerShotResult.length > 0 ? (
                <GoalkeeperResultGrid
                  goalkeeperShotResultStats={stats.goalkeeperSavesPerShotResult.map(
                    (result) => ({
                      ...result,
                      conceded:
                        "goalsAllowed" in result ? result.goalsAllowed : 0,
                    }),
                  )}
                />
              ) : (
                <StatsFallback title="Estadísticas de Arquero por Resultado" />
              )}
            </>
          )}

          {/* Foul Stats */}
          {stats && (
            <>
              {stats.foulCount && stats.foulCount.length > 0 ? (
                <FoulStats foulCount={stats.foulCount} />
              ) : (
                <StatsFallback title="Estadísticas de Faltas" />
              )}

              {stats.turnovers && stats.turnovers.length > 0 ? (
                <TurnoverStats turnovers={stats.turnovers} />
              ) : (
                <StatsFallback title="Estadísticas de Pérdidas" />
              )}
            </>
          )}
        </ScrollView>
      </SafeAreaView>
    </ThemedView>
  );
}
