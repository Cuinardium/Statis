import React from "react";
import {
  View,
  TouchableOpacity,
  FlatList,
  ActivityIndicator,
} from "react-native";
import { useRouter } from "expo-router";
import { SafeAreaView } from "react-native-safe-area-context";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedView } from "@/components/shared/ThemedView";
import { ThemedCard } from "@/components/shared/ThemedCard";
import { useTeamsByInstitution } from "@/hooks/teams.hooks";
import { useUserInstitution } from "@/hooks/institutions.hooks";
import { TeamDto } from "@/api/types";

export default function StatsScreen() {
  const router = useRouter();
  const { institutionId } = useUserInstitution();

  const {
    data: teams,
    isLoading: isLoadingTeams,
    error: teamsError,
  } = useTeamsByInstitution(institutionId);

  const handleTeamPress = (teamId: number) => {
    router.push({
      pathname: "/(main)/stat/team-stats",
      params: {
        institutionId: institutionId?.toString() || "0",
        teamId: teamId.toString(),
      },
    });
  };

  const renderTeam = ({ item }: { item: TeamDto }) => (
    <TouchableOpacity
      onPress={() => handleTeamPress(item.id)}
      style={tw`bg-gray-800 p-4 rounded-lg border border-gray-700 mb-3`}
    >
      <View style={tw`flex-row items-center justify-between`}>
        <View style={tw`flex-1`}>
          <ThemedText
            type={"body_01"}
            style={tw`text-base font-semibold text-primary`}
          >
            {item.name}
          </ThemedText>
          <ThemedText
            type={"body_01"}
            style={tw`text-sm text-gray-500 dark:text-gray-400 mt-1`}
          >
            ID: {item.id}
          </ThemedText>
        </View>
        <View style={tw`px-3 py-1 rounded-full`}>
          <ThemedText
            type={"body_01"}
            style={tw`text-xs font-semibold text-primary`}
          >
            Ver Estadísticas
          </ThemedText>
        </View>
      </View>
    </TouchableOpacity>
  );

  return (
    <ThemedView style={tw`flex-1`}>
      <SafeAreaView style={tw`flex-1`}>
        {/* Header */}
        <View style={tw`flex-row items-center px-6 py-4`}>
          <ThemedText type="title">Estadísticas</ThemedText>
        </View>

        <View style={tw`flex-1 px-6`}>
          {/* Description Card */}
          <ThemedCard style={tw`mb-6`}>
            <ThemedText type={"body_02"} style={tw`text-sm`}>
              Accede a las estadísticas detalladas de cada equipo de tu
              institución
            </ThemedText>
          </ThemedCard>

          {/* Teams List */}
          <ThemedCard style={tw`flex-1`}>
            <ThemedText type="subtitle" style={tw`mb-4`}>
              Selecciona un Equipo
            </ThemedText>

            {isLoadingTeams ? (
              <View style={tw`flex-1 justify-center items-center`}>
                <ActivityIndicator size="large" color="#22c55e" />
                <ThemedText type={"body_01"} style={tw`mt-4`}>
                  Cargando equipos...
                </ThemedText>
              </View>
            ) : teamsError ? (
              <View style={tw`flex-1 justify-center items-center`}>
                <ThemedText type={"error"} style={tw`text-red-400 text-center`}>
                  Error al cargar los equipos
                </ThemedText>
              </View>
            ) : teams && teams.length > 0 ? (
              <FlatList
                data={teams}
                keyExtractor={(item) => item.id.toString()}
                renderItem={renderTeam}
                showsVerticalScrollIndicator={false}
                contentContainerStyle={tw`pb-4`}
              />
            ) : (
              <View style={tw`items-center py-8`}>
                <ThemedText type={"body_01"} style={tw`text-center`}>
                  No hay equipos en esta institución
                </ThemedText>
              </View>
            )}
          </ThemedCard>
        </View>
      </SafeAreaView>
    </ThemedView>
  );
}
