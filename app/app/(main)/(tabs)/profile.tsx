import React from "react";
import { View, ScrollView, ActivityIndicator } from "react-native";
import { useCurrentUser } from "@/hooks/users.hooks";
import { useUserInstitution } from "@/hooks/institutions.hooks";
import { useUserTeams } from "@/hooks/teams.hooks";
import { useUserRole } from "@/hooks/institution-members.hooks";
import { translateUserRole } from "@/utils/enumTranslations";
import { parseLocalDate } from "@/utils/dateUtils";
import tw from "twrnc";
import SignOutButton from "@/components/auth/SignOutButton";
import { ThemedView } from "@/components/shared/ThemedView";
import { ThemedCard } from "@/components/shared/ThemedCard";
import { ThemedText } from "@/components/shared/ThemedText";
import { useColorScheme } from "@/hooks/useColorScheme";
import { Colors } from "@/constants/Colors";
import { MaterialIcons } from "@expo/vector-icons";
import { ThemedLoader } from "@/components/shared/ThemedLoader";

export default function ProfileScreen() {
  const { data: user, isPending: isPendingUser } = useCurrentUser();
  const { institution, isPending: isPendingInstitution } = useUserInstitution();
  const { teams: userTeams, isPending: isPendingTeams } = useUserTeams();

  const { role, isLoading: isPendingRole } = useUserRole();
  const isAdmin = role === "ADMIN" || role === "CREATOR";
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];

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
    return <ThemedLoader/>
  }

  const date = parseLocalDate(user.birthDate); // ignores TZ
  const dateStr = date.toLocaleDateString("es-AR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });

  return (
      <ThemedView style={tw`flex-1`}>
        {/* Fixed Header Section */}
        <View style={tw`pt-12 pb-6 px-6`}>
          {/* Sign Out Button - Top Right */}
          <View style={tw`absolute top-12 right-6 z-10`}>
            <SignOutButton />
          </View>

          {/* Profile Header - Fixed */}
          <View style={tw`items-center`}>
            <View
                style={[
                  tw`w-24 h-24 rounded-full items-center justify-center mb-4`,
                  { backgroundColor: `${theme.primary}20` }
                ]}
            >
              <MaterialIcons name="account-circle" size={48} color={theme.primary} />
            </View>

            <ThemedText type="title" style={tw`text-center mb-2`}>
              {user.name}
            </ThemedText>

            <View
                style={[
                  tw`flex-row items-center px-3 py-1 rounded-full`,
                  { backgroundColor: theme.card }
                ]}
            >
              <MaterialIcons name="email" size={14} color={theme.primary} />
              <ThemedText type="body_02" style={tw`ml-2`}>{user.email}</ThemedText>
            </View>
          </View>
        </View>

        {/* Scrollable Content Section */}
        <ScrollView style={tw`flex-1`} showsVerticalScrollIndicator={false}>
          <View style={tw`px-6 pb-6`}>
            {/* Institution Info */}
            <ThemedCard style={tw`mb-6`}>
              <View style={tw`flex-row items-center mb-3`}>
                <View style={[
                  tw`p-2 rounded-lg mr-3`,
                  { backgroundColor: `${theme.primary}20` }
                ]}>
                  <MaterialIcons name="business" size={20} color={theme.primary} />
                </View>
                <ThemedText type="subtitle">
                  Institución
                </ThemedText>
              </View>
              {isPendingInstitution ? (
                  <ActivityIndicator color={theme.primary} size="small" />
              ) : institution ? (
                  <>
                    <ThemedText type="body_01" style={tw`mb-2`}>
                      {institution.name}
                    </ThemedText>
                    <View style={tw`flex-row items-center mb-2`}>
                      <MaterialIcons
                          name={getRoleIcon(role)}
                          size={16}
                          color={isAdmin ? theme.primary : theme.icon}
                      />
                      <ThemedText
                          type="body_02"
                          style={[
                            tw`ml-2`,
                            { color: isAdmin ? theme.primary : theme.textBody02 }
                          ]}
                      >
                        {role ? translateUserRole(role) : "Miembro"}
                      </ThemedText>
                    </View>
                  </>
              ) : (
                  <ThemedText type="body_02">
                    No perteneces a ninguna institución
                  </ThemedText>
              )}
            </ThemedCard>

            {/* Teams Info */}
            <ThemedCard style={tw`mb-6`}>
              <View style={tw`flex-row items-center mb-3`}>
                <View style={[
                  tw`p-2 rounded-lg mr-3`,
                  { backgroundColor: `${theme.primary}20` }
                ]}>
                  <MaterialIcons name="group" size={20} color={theme.primary} />
                </View>
                <ThemedText type="subtitle">{isAdmin ? "Equipos":"Tus equipos"}</ThemedText>
              </View>
              {isPendingTeams ? (
                  <ActivityIndicator color={theme.primary} size="small" />
              ) : userTeams && userTeams.length > 0 ? (
                  userTeams
                      .filter(
                          (team): team is NonNullable<typeof team> =>
                              team !== null && team !== undefined,
                      )
                      .map((team, index) => (
                          <View
                              key={team.id}
                              style={[
                                tw`mb-3 last:mb-0 p-3 rounded-lg ${index > 0 ? "mt-2" : ""}`,
                                { backgroundColor: `${theme.card}50` }
                              ]}
                          >
                            <ThemedText type="body_01_sm">
                              {team.name}
                            </ThemedText>
                          </View>
                      ))
              ) : (
                  <ThemedText type="body_02">
                    {isAdmin ? "Podes agregar equipos en la tab de org" : "No perteneces a ningún equipo"}
                  </ThemedText>
              )}
            </ThemedCard>

            {/* Personal Info */}
            <ThemedCard>
              <View style={tw`flex-row items-center mb-3`}>
                <View style={[
                  tw`p-2 rounded-lg mr-3`,
                  { backgroundColor: `${theme.primary}20` }
                ]}>
                  <MaterialIcons
                      name="calendar-today"
                      size={20}
                      color={theme.primary}
                  />
                </View>
                <ThemedText type="subtitle">
                  Información Personal
                </ThemedText>
              </View>
              <View style={tw`flex-row items-center`}>
                <MaterialIcons name="calendar-today" size={16} color={theme.textBody02} />
                <ThemedText type="body_02" style={tw`ml-2`}>
                  Fecha de nacimiento:
                </ThemedText>
                <ThemedText type="body_02" style={tw`ml-2`}>{dateStr}</ThemedText>
              </View>
            </ThemedCard>
          </View>
        </ScrollView>
      </ThemedView>
  );
}