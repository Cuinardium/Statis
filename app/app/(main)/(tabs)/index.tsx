import React from 'react';
import { View, Text, ActivityIndicator, ScrollView } from 'react-native';
import tw from 'twrnc';
import { useUserInstitution } from '@/hooks/institutions.hooks';
import { useUserTeams } from '@/hooks/teams.hooks';
import { useCurrentUser } from '@/hooks/users.hooks';
import {ThemedCard} from "@/components/shared/ThemedCard";
import {ThemedText} from "@/components/shared/ThemedText";

export default function HomeScreen() {
  const { institution, isPending: isPendingInstitution } = useUserInstitution();
  const { teams: userTeams, isPending: isPendingTeams } = useUserTeams();
  const { data: user, isPending: isPendingUser } = useCurrentUser();

  const loading = isPendingInstitution || isPendingTeams || isPendingUser;

  if (loading) {
    return (
      <View style={tw`flex-1 justify-center items-center bg-black`}>
        <ActivityIndicator size="large" color="#22c55e" />

        <ThemedText type="subtitle" style={tw`text-green-500 mt-4`}>Cargando información...</ThemedText>
      </View>
    );
  }

  return (
    <ScrollView
      contentContainerStyle={tw`flex-1 justify-center items-center bg-black px-6 py-10`}
    >
      {/* Welcome Title */}
      <ThemedText type={"title"} style={tw`text-green-500 mb-8 text-center`}>
        Hola {user?.name ?? 'usuario'}!
      </ThemedText>
      {/* Institution Card */}
      <ThemedCard style={tw`w-full mb-4`}>
        <Text style={tw`text-green-500 text-xl font-bold mb-2 text-center`}>
          Tu Institución
        </Text>
        <Text style={tw`text-white text-center text-lg`}>
          {institution?.name ?? 'Sin institución'}
        </Text>
      </ThemedCard>

      {/* Teams Card */}
      <ThemedCard style={tw`w-full`}>
        <Text style={tw`text-green-500 text-xl font-bold mb-4 text-center`}>
          Tus Equipos
        </Text>
        {userTeams && userTeams.length > 0 ? (
          userTeams.map((team, index) => (
            <View
              key={team.id ?? index}
              style={tw`bg-black border border-gray-700 rounded-xl px-4 py-3 mb-3`}
            >
              <Text style={tw`text-white text-center text-base`}>{team.name}</Text>
            </View>
          ))
        ) : (
          <Text style={tw`text-white text-center`}>No perteneces a ningún equipo.</Text>
        )}
      </ThemedCard>
    </ScrollView>
  );
}
