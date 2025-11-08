import React, { useState } from "react";
import {
    View,
    Text,
    TouchableOpacity,
    Modal, useColorScheme, Pressable,
} from "react-native";
import Toast from 'react-native-toast-message';
import tw from "twrnc";
import { useDeleteTeamMember } from "@/hooks/team-members.hooks";
import { IconSymbol } from "@/components/ui/IconSymbol";
import { EditTeamMemberModal } from "./EditTeamMemberModal";
import { TeamRole } from "@/api/types";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";

// Team member item component
export const TeamMemberItem = ({
  userId,
  shirtNumber,
  teamRole,
  name,
  birthDate,
  teamId,
  institutionId,
  currentUserRole,
  currentUserId,
}: {
  userId: number;
  shirtNumber: number;
  teamRole: TeamRole;
  name: string;
  birthDate: string;
  teamId: number;
  institutionId: number;
  currentUserRole?: string;
  currentUserId?: number;
}) => {
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteModal, setShowDeleteModal] = useState(false);

  const deleteMember = useDeleteTeamMember(
    () => {
      setShowDeleteModal(false);
      Toast.show({
        type: 'success',
        text1: 'Éxito',
        text2: 'Miembro eliminado del equipo'
      });
    },
    (error) => {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: error.message || "No se pudo eliminar el miembro"
      });
    },
  );
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

  const getRoleText = (role: string) => {
    switch (role) {
      case "PLAYER":
        return "Jugador";
      case "GOALKEEPER":
        return "Arquero";
      default:
        return role;
    }
  };

  const getRoleColor = (role: string) => {
    switch (role) {
      case "PLAYER":
        return theme.greenChipBackground; // emerald green
      case "GOALKEEPER":
        return theme.blueChipBackground; // blue
    }
  };

  const handleDelete = () => {
    deleteMember.mutate({ institutionId, teamId, memberId: userId });
  };

  // Permission logic
  const isCurrentUser = userId === currentUserId;
  const canEdit = () => {
    if (isCurrentUser) return false; // Can't edit yourself
    if (currentUserRole === "CREATOR") return true; // Creator can edit anyone
    if (currentUserRole === "ADMIN") return true; // Admin can edit anyone
    return false;
  };

  const canDelete = () => {
    if (isCurrentUser) return false; // Can't delete yourself
    if (currentUserRole === "CREATOR") return true; // Creator can delete anyone
    if (currentUserRole === "ADMIN") return true; // Admin can delete anyone
    return false;
  };

  const showEditButton = canEdit();
  const showDeleteButton = canDelete();

  return (
    <>
      <View style={tw`flex-row items-center py-3 mb-2`}>
        <View style={tw`w-8 items-center`}>
            <ThemedText type={"subtitle"} style={tw`font-bold`} >{shirtNumber}</ThemedText>
        </View>

        <View style={tw`flex-1 ml-2`}>
            <ThemedText type={"subtitle"} style={tw`font-bold`}>{name}</ThemedText>
        </View>

          <View
              style={[{backgroundColor: getRoleColor(teamRole)}, tw`rounded-lg ml-1`]}
          >
              <ThemedText type={"body_01_sm"} style={tw`mx-2`}>
                  {getRoleText(teamRole)}
              </ThemedText>
          </View>

        {/* Action Buttons */}
        <View style={tw`flex-row items-center`}>
          {/* Edit Button */}
          {showEditButton && (
            <Pressable
              onPress={() => setShowEditModal(true)}
              style={tw`p-2`}
            >
              <IconSymbol name="pencil" size={20} color={theme.primary} />
            </Pressable>
          )}

          {/* Delete Button */}
          {showDeleteButton && (
            <Pressable
              onPress={() => setShowDeleteModal(true)}
              style={tw`p-2`}
            >
              <IconSymbol name="xmark" size={20} color={theme.delete} />
            </Pressable>
          )}
        </View>
      </View>

      {/* Edit Modal */}
      {showEditButton && (
        <EditTeamMemberModal
          visible={showEditModal}
          onClose={() => setShowEditModal(false)}
          shirtNumber={shirtNumber}
          institutionId={institutionId}
          teamId={teamId}
          userId={userId}
          teamRole={teamRole}
        />
      )}

      {/* Delete Confirmation Modal */}
      {showDeleteButton && (
        <Modal
          visible={showDeleteModal}
          transparent={true}
          animationType="fade"
          onRequestClose={() => setShowDeleteModal(false)}
        >
          <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
            <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
              <Text
                style={tw`text-white text-lg font-semibold mb-4 text-center`}
              >
                ¿Estás seguro?
              </Text>
              <Text style={tw`text-gray-300 text-center mb-6`}>
                Esta acción eliminará permanentemente a {name} del equipo.
              </Text>

              <View style={tw`flex-row justify-center`}>
                <TouchableOpacity
                  onPress={() => setShowDeleteModal(false)}
                  style={tw`bg-gray-600 px-6 py-3 rounded-lg mr-3`}
                >
                  <Text style={tw`text-white font-semibold`}>Cancelar</Text>
                </TouchableOpacity>

                <TouchableOpacity
                  onPress={handleDelete}
                  disabled={deleteMember.isPending}
                  style={tw`bg-red-600 px-6 py-3 rounded-lg`}
                >
                  <Text style={tw`text-white font-semibold`}>
                    {deleteMember.isPending ? "Eliminando..." : "Eliminar"}
                  </Text>
                </TouchableOpacity>
              </View>
            </View>
          </View>
        </Modal>
      )}
    </>
  );
};
