import React from "react";
import {
  View,
  FlatList,
  ScrollView,
  ActivityIndicator,
} from "react-native";
import { useRouter } from "expo-router";
import { SafeAreaView } from "react-native-safe-area-context";
import { MaterialIcons } from "@expo/vector-icons";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedView } from "@/components/shared/ThemedView";
import { ThemedCard } from "@/components/shared/ThemedCard";
import { ThemedTeamCard } from "@/components/shared/ThemedTeamCard";
import { useTeamsByInstitution } from "@/hooks/teams.hooks";
import { useUserInstitution } from "@/hooks/institutions.hooks";
import { TeamDto } from "@/api/types";
import { useColorScheme } from "@/hooks/useColorScheme";
import { Colors } from "@/constants/Colors";

export default function StatsScreen() {
  const router = useRouter();
  const { institutionId } = useUserInstitution();
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];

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
    <ThemedTeamCard
      teamName={item.name}
      teamId={item.id}
      onPress={() => handleTeamPress(item.id)}
    />
  );

  return (
    <ThemedView style={tw`flex-1`}>
      <SafeAreaView style={tw`flex-1`}>
        {/* Header */}
        <View style={tw`px-6 py-6`}>
          <View style={tw`flex-row items-center mb-2`}>
            <View style={[
              tw`w-10 h-10 rounded-full items-center justify-center mr-3`,
              { backgroundColor: `${theme.primary}20` }
            ]}>
              <MaterialIcons 
                name="analytics" 
                size={24} 
                color={theme.primary} 
              />
            </View>
            <ThemedText type="title">Estadísticas</ThemedText>
          </View>
          <ThemedText type="body_02" style={tw`ml-13`}>
            Análisis detallado de rendimiento
          </ThemedText>
        </View>

        <ScrollView style={tw`flex-1`} showsVerticalScrollIndicator={false}>
          <View style={tw`px-6`}>
            {/* Description Card */}
            <ThemedCard style={tw`mb-6`}>
              <View style={tw`flex-row items-start`}>
                <MaterialIcons 
                  name="info" 
                  size={20} 
                  color={theme.primary} 
                  style={tw`mr-3 mt-1`}
                />
                <View style={tw`flex-1`}>
                  <ThemedText type="body_01_sm" style={tw`mb-2`}>
                    Estadísticas de Equipos
                  </ThemedText>
                  <ThemedText type="body_02">
                    Accede a las estadísticas detalladas de cada equipo de tu institución. 
                    Visualiza rendimiento, comparativas y métricas clave.
                  </ThemedText>
                </View>
              </View>
            </ThemedCard>

            {/* Teams Section */}
            <ThemedCard style={tw`mb-6`}>
              <View style={tw`flex-row items-center mb-4`}>
                <MaterialIcons 
                  name="groups" 
                  size={20} 
                  color={theme.primary} 
                  style={tw`mr-2`}
                />
                <ThemedText type="subtitle">
                  Equipos Disponibles
                </ThemedText>
              </View>

              {isLoadingTeams ? (
                <View style={tw`py-12 items-center`}>
                  <ActivityIndicator size="large" color={theme.primary} />
                  <ThemedText type="body_01" style={tw`mt-4`}>
                    Cargando equipos...
                  </ThemedText>
                </View>
              ) : teamsError ? (
                <View style={tw`py-12 items-center`}>
                  <View style={[
                    tw`w-16 h-16 rounded-full items-center justify-center mb-4`,
                    { backgroundColor: `${theme.error}20` }
                  ]}>
                    <MaterialIcons 
                      name="error" 
                      size={32} 
                      color={theme.error} 
                    />
                  </View>
                  <ThemedText type="error" style={tw`text-center mb-2`}>
                    Error al cargar los equipos
                  </ThemedText>
                  <ThemedText type="body_02" style={tw`text-center`}>
                    Intenta nuevamente más tarde
                  </ThemedText>
                </View>
              ) : teams && teams.length > 0 ? (
                <FlatList
                  data={teams}
                  keyExtractor={(item) => item.id.toString()}
                  renderItem={renderTeam}
                  showsVerticalScrollIndicator={false}
                  scrollEnabled={false}
                  contentContainerStyle={tw`pb-2`}
                />
              ) : (
                <View style={tw`py-12 items-center`}>
                  <View style={[
                    tw`w-16 h-16 rounded-full items-center justify-center mb-4`,
                    { backgroundColor: `${theme.icon}20` }
                  ]}>
                    <MaterialIcons 
                      name="sports-handball" 
                      size={32} 
                      color={theme.icon} 
                    />
                  </View>
                  <ThemedText type="body_01_sm" style={tw`text-center mb-2`}>
                    No hay equipos disponibles
                  </ThemedText>
                  <ThemedText type="body_02" style={tw`text-center`}>
                    Esta institución aún no tiene equipos registrados
                  </ThemedText>
                </View>
              )}
            </ThemedCard>
          </View>
        </ScrollView>
      </SafeAreaView>
    </ThemedView>
  );
}
