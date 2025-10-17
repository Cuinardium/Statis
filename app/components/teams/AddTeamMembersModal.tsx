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

interface InstitutionMember {
  userId: number;
  role: string;
}

interface TeamMember {
  userId: number;
  shirtNumber: number;
  teamRole: string;
}

interface AddTeamMembersModalProps {
  visible: boolean;
  institutionId: number | null;
  teamId: number | null;
  institutionMembers: InstitutionMember[] | undefined;
  teamMembers: TeamMember[] | undefined;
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

  const handleAddMember = (userId: number) => {
    if (!institutionId || !teamId) {
      Alert.alert("Error", "No se encontró el equipo");
      return;
    }
    addTeamMember.mutate({
      institutionId,
      teamId,
      data: {
        userId,
        shirtNumber: 1, // Default shirt number, can be changed later
        role: "PLAYER" as const,
      },
    });
  };

  return (
    <Modal
      visible={visible}
      transparent={true}
      animationType="fade"
      onRequestClose={onClose}
    >
      <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
        <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-md max-h-96`}>
          <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
            Agregar Miembros
          </Text>

          <FlatList
            data={
              institutionMembers?.filter(
                (member) => member.role !== "CREATOR",
              ) || []
            }
            keyExtractor={(item) => item.userId.toString()}
            renderItem={({ item }) => {
              const isOnTeam =
                teamMembers?.some(
                  (teamMember) => teamMember.userId === item.userId,
                ) || false;
              return (
                <AddMemberItem
                  member={item}
                  onAddMember={handleAddMember}
                  isOnTeam={isOnTeam}
                />
              );
            }}
            showsVerticalScrollIndicator={false}
            contentContainerStyle={tw`pb-4`}
          />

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
