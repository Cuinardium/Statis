import React from "react";
import { View, Text, ScrollView, ActivityIndicator } from "react-native";
import { MaterialIcons } from "@expo/vector-icons";
import { useCurrentUser } from "@/hooks/users.hooks";
import { useUserInstitution } from "@/hooks/institutions.hooks";
import { useUserTeams } from "@/hooks/teams.hooks";
import { useUserRole } from "@/hooks/institution-members.hooks";
import { translateUserRole } from "@/utils/enumTranslations";
import { parseLocalDate } from "@/utils/dateUtils";
import tw from "twrnc";
import SignOutButton from "@/components/auth/SignOutButton";
import { StatusBar } from "expo-status-bar";
import { ThemedCard } from "@/components/shared/ThemedCard";
import { ThemedText } from "@/components/shared/ThemedText";

export default function ProfileScreen() {
  const { data: user, isPending: isPendingUser } = useCurrentUser();
  const { institution, isPending: isPendingInstitution } = useUserInstitution();
  const { teams: userTeams, isPending: isPendingTeams } = useUserTeams();

  const { role, isLoading: isPendingRole } = useUserRole();
  const isAdmin = role === "ADMIN" || role === "CREATOR";

  const getRoleIcon = (role?: string) => {
    switch (role) {
      case "CREATOR":
        return "create";
      case "ADMIN":
        return "sports";
      case "MEMBER":
      default:
        return "person";
    }
  };

  if (isPendingUser || isPendingRole || !user) {
    return (
      <View style={tw`flex-1 items-center justify-center bg-black`}>
        <ActivityIndicator size="large" color="#22c55e" />
        <Text style={tw`text-green-500 text-lg mt-4`}>Cargando perfil...</Text>
      </View>
    );
  }

  const date = parseLocalDate(user.birthDate); // ignores TZ
  const dateStr = date.toLocaleDateString("es-AR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });

  return (
    <View style={tw`flex-1 bg-black`}>
      <StatusBar style="light" />

      {/* Fixed Header Section */}
      <View style={tw`pt-12 pb-6 px-6`}>
        {/* Sign Out Button - Top Right */}
        <View style={tw`absolute top-12 right-6 z-10`}>
          <SignOutButton />
        </View>

        {/* Profile Header - Fixed */}
        <View style={tw`items-center`}>
          <View
            style={tw`w-24 h-24 bg-green-500/20 rounded-full items-center justify-center mb-4`}
          >
            <MaterialIcons name="account-circle" size={48} color="#22c55e" />
          </View>

          <Text style={tw`text-white text-2xl font-bold text-center mb-2`}>
            {user.name}
          </Text>

          <View
            style={tw`flex-row items-center bg-gray-900 px-3 py-1 rounded-full`}
          >
            <MaterialIcons name="email" size={14} color="#9ca3af" />
            <Text style={tw`text-gray-400 text-sm ml-2`}>{user.email}</Text>
          </View>
        </View>
      </View>

      {/* Scrollable Content Section */}
      <ScrollView style={tw`flex-1`} showsVerticalScrollIndicator={false}>
        <View style={tw`px-6 pb-6`}>
          {/* Institution Info */}
          <ThemedCard style={tw`mb-6`}>
            <View style={tw`flex-row items-center mb-3`}>
              <View style={tw`bg-green-500/20 p-2 rounded-lg mr-3`}>
                <MaterialIcons name="business" size={20} color="#22c55e" />
              </View>
              <Text style={tw`text-white text-lg font-semibold`}>
                Institución
              </Text>
            </View>
            {isPendingInstitution ? (
              <ActivityIndicator size="small" color="#22c55e" />
            ) : institution ? (
              <>
                <Text style={tw`text-gray-300 text-base mb-2`}>
                  {institution.name}
                </Text>
                <View style={tw`flex-row items-center mb-2`}>
                  <MaterialIcons
                    name={getRoleIcon(role)}
                    size={16}
                    color={isAdmin ? "#22c55e" : "#9ca3af"}
                  />
                  <Text
                    style={tw`text-sm ml-2 font-medium ${isAdmin ? "text-green-500" : "text-gray-400"
                      }`}
                  >
                    {role ? translateUserRole(role) : "Miembro"}
                  </Text>
                </View>
              </>
            ) : (
              <Text style={tw`text-gray-400 text-sm`}>
                No perteneces a ninguna institución
              </Text>
            )}
          </ThemedCard>

          {/* Teams Info */}
          <ThemedCard style={tw`mb-6`}>
            <View style={tw`flex-row items-center mb-3`}>
              <View style={tw`bg-green-500/20 p-2 rounded-lg mr-3`}>
                <MaterialIcons name="group" size={20} color="#22c55e" />
              </View>
              <Text style={tw`text-white text-lg font-semibold`}>Equipos</Text>
            </View>
            {isPendingTeams ? (
              <ActivityIndicator size="small" color="#22c55e" />
            ) : userTeams && userTeams.length > 0 ? (
              userTeams
                .filter(
                  (team): team is NonNullable<typeof team> =>
                    team !== null && team !== undefined,
                )
                .map((team, index) => (
                  <View
                    key={team.id}
                    style={tw`mb-3 last:mb-0 p-3 bg-gray-900/30 rounded-lg ${index > 0 ? "mt-2" : ""}`}
                  >
                    <Text style={tw`text-gray-300 text-base font-medium`}>
                      {team.name}
                    </Text>
                  </View>
                ))
            ) : !isAdmin ? (
              <ThemedText type={"body_01_sm"}>
                Podes agregar equipos en la tab de org
              </ThemedText>
            ) : (
              <ThemedText type={"body_01_sm"}>
                No perteneces a ningún equipo
              </ThemedText>
            )}
          </ThemedCard>

          {/* Personal Info */}
          <ThemedCard>
            <View style={tw`flex-row items-center mb-3`}>
              <View style={tw`bg-green-500/20 p-2 rounded-lg mr-3`}>
                <MaterialIcons
                  name="calendar-today"
                  size={20}
                  color="#22c55e"
                />
              </View>
              <Text style={tw`text-white text-lg font-semibold`}>
                Información Personal
              </Text>
            </View>
            <View style={tw`flex-row items-center`}>
              <MaterialIcons name="calendar-today" size={16} color="#9ca3af" />
              <Text style={tw`text-gray-400 text-sm ml-2`}>
                Fecha de nacimiento:
              </Text>
              <Text style={tw`text-gray-300 text-sm ml-2`}>{dateStr}</Text>
            </View>
          </ThemedCard>
        </View>
      </ScrollView>
    </View>
  );
}
