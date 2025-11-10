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
import { ThemedLoader } from "@/components/shared/ThemedLoader";
import {IconSymbol} from "@/components/ui/IconSymbol";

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
        return "pencil";
      case "ADMIN":
        return "shield.fill";
      case "MEMBER":
      default:
        return "person.fill";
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
              <IconSymbol name="person.fill" size={48} color={theme.primary} />
            </View>

            <ThemedText type="title" style={tw`text-center pb-4`}>
              {user.name}
            </ThemedText>

            <View
                style={[
                  tw`flex-row items-center px-3 py-1 rounded-full`,
                  { backgroundColor: theme.card }
                ]}
            >
              <IconSymbol name="envelope.fill" size={14} color={theme.primary} />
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
                  <IconSymbol name="building.2.fill" size={20} color={theme.primary} />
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
                    <View style={tw`flex-row items-center`}>
                      <IconSymbol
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
                  <IconSymbol name="rectangle.3.group" size={20} color={theme.primary} />
                </View>
                <ThemedText type="subtitle">{isAdmin ? "Equipos":"Tus equipos"}</ThemedText>
              </View>
              {isPendingTeams ? (
                  <ActivityIndicator color={theme.primary} size="small" />
              ) : userTeams && userTeams.length > 0 ? (
                  <View style={tw`gap-2`}>
                      {userTeams
                          .filter(
                              (team): team is NonNullable<typeof team> =>
                                  team !== null && team !== undefined,
                          ).sort((a,b) => a.name.localeCompare(b.name))
                          .map((team, index) => (
                              <View
                                  key={team.id}
                                  style={[
                                      tw`p-3 rounded-lg`,
                                      {backgroundColor: theme.card}
                                  ]}
                              >
                                  <ThemedText type="body_01_sm">
                                      {team.name}
                                  </ThemedText>
                              </View>
                          )
                      )}
                  </View>
              ) : (
                  <ThemedText type="body_02">
                    {isAdmin ? "Podes agregar equipos en la tab de institución" : "No perteneces a ningún equipo"}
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
                  <IconSymbol
                      name="calendar"
                      size={20}
                      color={theme.primary}
                  />
                </View>
                <ThemedText type="subtitle">
                  Información Personal
                </ThemedText>
              </View>
              <View style={tw`flex-row items-center`}>
                <ThemedText type="body_02">
                    {`Fecha de nacimiento: ${dateStr}`}
                </ThemedText>
              </View>
            </ThemedCard>
          </View>
        </ScrollView>
      </ThemedView>
  );
}