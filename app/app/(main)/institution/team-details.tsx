import React, {useEffect, useState} from "react";
import {
    View,
    FlatList, useColorScheme, Pressable,
} from "react-native";
import { useRouter, useLocalSearchParams } from "expo-router";
import tw from "twrnc";
import { useTeam } from "@/hooks/teams.hooks";
import { useTeamMembers } from "@/hooks/team-members.hooks";
import { useInstitutionMembers } from "@/hooks/institution-members.hooks";
import { IconSymbol } from "@/components/ui/IconSymbol";
import { useCurrentUser } from "@/hooks/users.hooks";
import { TeamMemberItem } from "@/components/teams/TeamMemberItem";
import { EditTeamNameModal } from "@/components/teams/EditTeamNameModal";
import { AddTeamMembersModal } from "@/components/teams/AddTeamMembersModal";
import { ThemedLoader } from "@/components/shared/ThemedLoader";
import {ThemedText} from "@/components/shared/ThemedText";
import {ThemedView} from "@/components/shared/ThemedView";
import {Colors} from "@/constants/Colors";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";

export default function TeamDetailsScreen() {
  const router = useRouter();
  const { institutionId, teamId } = useLocalSearchParams<{
    institutionId: string;
    teamId: string;
  }>();

  const [isEditNameModalVisible, setIsEditNameModalVisible] = useState(false);
  const [isAddMembersModalVisible, setIsAddMembersModalVisible] =
    useState(false);

  // Fetch team data
  const {
    data: team,
    isLoading: isLoadingTeam,
    error: teamError,
  } = useTeam(parseInt(institutionId || "0"), parseInt(teamId || "0"));

  // Fetch team members
  const {
    data: teamMembers,
    isLoading: isLoadingMembers,
    error: membersError,
  } = useTeamMembers(parseInt(teamId || "0"));

    useEffect(() => {
        if (!teamMembers) return;
        teamMembers.sort(
            (a, b) => {
                const roleOrder = {GOALKEEPER: 0, PLAYER: 1};
                let comparison = roleOrder[a.teamRole as keyof typeof roleOrder] -
                    roleOrder[b.teamRole as keyof typeof roleOrder];
                if (comparison === 0) {
                    comparison = a.shirtNumber - b.shirtNumber;
                }
                if (comparison === 0) {
                    comparison = a.name.localeCompare(b.name);
                }
                return comparison;
            }
        );
    }, [teamMembers]);

  // Fetch institution members for adding to team
  const { data: institutionMembers } = useInstitutionMembers(
    parseInt(institutionId || "0"),
  );

  // Get current user data
  const { data: currentUser } = useCurrentUser();

  const handleEditNamePress = () => {
    setIsEditNameModalVisible(true);
  };

  const handleAddMembersPress = () => {
    setIsAddMembersModalVisible(true);
  };

  // Get current user's role in the institution
  const currentUserMember = institutionMembers?.find(
    (member) => member.userId === currentUser?.id,
  );
  const currentUserRole = currentUserMember?.role;
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

  if (isLoadingTeam) {
    return <ThemedLoader/>
  }

  if (teamError || !team) {
    return (
      <ThemedView style={tw`flex-1`}>
        <View style={tw`flex-1 justify-center items-center px-6`}>
          <ThemedText type={"error"} style={tw`text-center`}>
            Error al cargar el equipo
          </ThemedText>
          <StatisFilledTextButton
              text={"Volver"}
            onPress={() => router.back()}
            style={tw`px-6 py-3 mt-4`}
          />
        </View>
      </ThemedView>
    );
  }


  return (
    <ThemedView safe={true} style={tw`flex-1`}>
      <View style={tw`flex-1 px-6 py-4`}>
        {/* Header with back button */}
        <View style={tw`flex-row items-center justify-between mb-4`}>
            <View style={tw`flex-row justify-start items-center`}>
              <Pressable onPress={() => router.back()} style={tw`mr-4`}>
                <IconSymbol name="chevron.left" size={24} color={theme.icon} />
              </Pressable>
              <ThemedText type={"title"} style={tw`mr-3`}>
                {team.name}
              </ThemedText>
            </View>
          {(currentUserRole === "ADMIN" || currentUserRole === "CREATOR") && (
            <Pressable onPress={handleEditNamePress}>
              <IconSymbol name="pencil" size={24} color={theme.primary} />
            </Pressable>
          )}
        </View>

        {/* Divider */}
        <View style={[{backgroundColor: theme.inputBorder}, tw`h-px mb-6`]} />

        {/* Members List */}
        {isLoadingMembers ? (
          <ThemedLoader/>
        ) : membersError ? (
          <View style={tw`flex-1 justify-center items-center`}>
            <ThemedText type={"error"} style={tw`text-center`}>
              Error al cargar los miembros
            </ThemedText>
          </View>
        ) : teamMembers && teamMembers.length > 0 ? (
          <FlatList
            data={teamMembers}
            keyExtractor={(item) => item.userId.toString()}
            renderItem={({ item }) => (
              <TeamMemberItem
                userId={item.userId}
                shirtNumber={item.shirtNumber}
                name={item.name}
                birthDate={item.birthDate}
                teamRole={item.teamRole}
                teamId={parseInt(teamId || "0")}
                institutionId={parseInt(institutionId || "0")}
                currentUserRole={currentUserRole}
                currentUserId={currentUser?.id}
              />
            )}
            showsVerticalScrollIndicator={false}
            contentContainerStyle={tw`pb-16`}
          />
        ) : (
          <View style={tw`flex-1 justify-center items-center`}>
            <ThemedText type={"body_02"} style={tw`text-center`}>
              No hay miembros en este equipo
            </ThemedText>
          </View>
        )}

        {/* Floating Action Button for Adding Members */}
        {(currentUserRole === "ADMIN" || currentUserRole === "CREATOR") && (
          <Pressable
            style={[{backgroundColor: theme.primary}, tw`absolute bottom-6 right-6 w-16 h-16 rounded-full items-center justify-center shadow-lg`]}
            onPress={handleAddMembersPress}
          >
            <IconSymbol name="plus" size={24} color={theme.onPrimary} />
          </Pressable>
        )}

        {/* Edit Team Name Modal */}
        {(currentUserRole === "ADMIN" || currentUserRole === "CREATOR") && (
          <EditTeamNameModal
            visible={isEditNameModalVisible}
            institutionId={parseInt(institutionId || "0")}
            teamId={parseInt(teamId || "0")}
            currentName={team?.name || ""}
            onClose={() => setIsEditNameModalVisible(false)}
          />
        )}

        {/* Add Members Modal */}
        {(currentUserRole === "ADMIN" || currentUserRole === "CREATOR") && (
          <AddTeamMembersModal
            visible={isAddMembersModalVisible}
            institutionId={parseInt(institutionId || "0")}
            teamId={parseInt(teamId || "0")}
            institutionMembers={institutionMembers}
            teamMembers={teamMembers}
            onClose={() => setIsAddMembersModalVisible(false)}
          />
        )}
      </View>
    </ThemedView>
  );
}
