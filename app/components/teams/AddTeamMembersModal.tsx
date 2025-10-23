import React from "react";
import {
  View,
  Text,
  TouchableOpacity,
  Modal,
  FlatList,
} from "react-native";
import Toast from 'react-native-toast-message';
import tw from "twrnc";
import { useAddTeamMember } from "@/hooks/team-members.hooks";
import { AddMemberItem } from "@/components/teams/AddMemberItem";
import { ThemedText } from "../shared/ThemedText";
import { IconSymbol } from "@/components/ui/IconSymbol";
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
      Toast.show({
        type: 'success',
        text1: 'Éxito',
        text2: 'Miembro agregado al equipo'
      });
    },
    (error: any) => {
      let errorMessage = "No se pudo agregar el miembro";
      
      // Check for specific error codes
      if (error.response?.status === 409) {
        const errorCode = error.response?.data?.code;
        if (errorCode === 'USER_ALREADY_IN_TEAM') {
          errorMessage = "Este usuario ya es miembro del equipo";
        } else if (errorCode === 'USER_IS_NOT_MEMBER') {
          errorMessage = "Solo usuarios con rol MEMBER pueden ser agregados a equipos.\nLos ADMIN y CREATOR no pueden ser jugadores.";
        } else {
          errorMessage = "Conflicto: " + (error.response?.data?.message || error.message);
        }
      } else {
        errorMessage = error.message || errorMessage;
      }
      
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: errorMessage
      });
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
        // Only MEMBER role can be added to teams (not ADMIN or CREATOR)
        member.role === "MEMBER" &&
        // Don't show users already in the team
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
          <ThemedText type={"body_01_sm"} style={tw`text-lg mb-4 text-center`}>
            Agregar Miembros
          </ThemedText>

          {membersToAdd.length > 0 ? (
            <>
              <View style={tw`mb-2`}>
                <ThemedText type={"body_02"} style={tw`text-xs text-center mb-2`}>
                  Seleccione el rol que quiere asignar al miembro:
                </ThemedText>
                <View style={tw`flex-row items-center justify-center mb-2`}>
                  <View style={tw`flex-row items-center mx-2`}>
                    <IconSymbol
                      name="figure.handball.circle.fill"
                      size={16}
                      color="#22c55e"
                    />
                    <ThemedText type={"body_01"} style={tw`ml-1 text-green-400 text-xs`}>
                      Jugador
                    </ThemedText>
                  </View>
                  <View style={tw`flex-row items-center mx-2`}>
                    <IconSymbol
                      name="hands.and.sparkles"
                      size={16}
                      color="#3b82f6"
                    />
                    <ThemedText type={"body_01"} style={tw`ml-1 text-blue-400 text-xs`}>
                      Arquero
                    </ThemedText>
                  </View>
                </View>
              </View>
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
                      onAddMember={(memberId, role) =>
                        handleAddMember(memberId, teamMembers ?? [], role)
                      }
                      isOnTeam={isOnTeam}
                    />
                  );
                }}
                showsVerticalScrollIndicator={false}
                contentContainerStyle={tw`pb-4`}
              />
            </>
          ) : (
            <ThemedText type={"body_01"} style={tw`text-center`}>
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
