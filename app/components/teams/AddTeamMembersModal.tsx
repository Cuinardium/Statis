import React from "react";
import {
  View,
  Text,
  TouchableOpacity,
  Modal,
  FlatList,
  Alert,
} from "react-native";
import tw from "twrnc";
import { useAddTeamMember } from "@/hooks/team-members.hooks";
import { AddMemberItem } from "@/components/teams/AddMemberItem";
import { ThemedText } from "../shared/ThemedText";
import { InstitutionMemberDto, TeamMemberDto, TeamRole } from "@/api/types";

interface AddTeamMembersModalProps {
  visible: boolean;
  institutionId: number;
  teamId: number;
  institutionMembers: InstitutionMemberDto[] | undefined;
  teamMembers: TeamMemberDto[] | undefined;
  onClose: () => void;
}

export const AddTeamMembersModal: React.FC<AddTeamMembersModalProps> = ({
  visible,
  institutionId,
  teamId,
  institutionMembers,
  teamMembers,
  onClose,
}) => {
  const addTeamMember = useAddTeamMember(
    () => {
      Alert.alert("Éxito", "Miembro agregado al equipo");
    },
    (error) => {
      Alert.alert("Error", error.message || "No se pudo agregar el miembro");
    },
  );

  const handleAddMember = (
    userId: number,
    currentMembers: TeamMemberDto[],
    role: TeamRole,
  ) => {
    // Extract and sort all assigned shirt numbers
    const assigned = [
      ...new Set(currentMembers.map((m) => m.shirtNumber)),
    ].sort((a, b) => a - b);

    // Find the smallest missing positive number starting from 1
    let shirtNumber = 1;
    for (const num of assigned) {
      if (num === shirtNumber) shirtNumber++;
      else if (num > shirtNumber) break;
    }

    addTeamMember.mutate({
      institutionId,
      teamId,
      data: {
        userId,
        shirtNumber,
        role,
      },
    });
  };

  const membersToAdd =
    institutionMembers?.filter(
      (member) =>
        member.role !== "CREATOR" &&
        !teamMembers?.some((teamMember) => teamMember.userId === member.userId),
    ) || [];

  return (
    <Modal
      visible={visible}
      transparent={true}
      animationType="fade"
      onRequestClose={onClose}
    >
      <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
        <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-md max-h-96`}>
          <ThemedText style={tw`text-lg font-semibold mb-4 text-center`}>
            Agregar Miembros
          </ThemedText>

          {membersToAdd.length > 0 ? (
            <FlatList
              data={membersToAdd}
              keyExtractor={(item) => item.userId.toString()}
              renderItem={({ item }) => {
                const isOnTeam =
                  teamMembers?.some(
                    (teamMember) => teamMember.userId === item.userId,
                  ) || false;
                return (
                  <AddMemberItem
                    member={item}
                    onAddMember={(memberId, role) => handleAddMember(memberId, teamMembers ?? [], role)}
                    isOnTeam={isOnTeam}
                  />
                );
              }}
              showsVerticalScrollIndicator={false}
              contentContainerStyle={tw`pb-4`}
            />
          ) : (
            <ThemedText style={tw`text-center`}>
              No hay miembros para agregar
            </ThemedText>
          )}

          <TouchableOpacity
            onPress={onClose}
            style={tw`bg-gray-600 px-6 py-3 rounded-lg mt-4`}
          >
            <Text style={tw`text-white font-semibold text-center`}>Cerrar</Text>
          </TouchableOpacity>
        </View>
      </View>
    </Modal>
  );
};
