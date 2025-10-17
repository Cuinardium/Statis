import React, { useState } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  Modal,
  TextInput,
  Alert,
  ActivityIndicator,
} from "react-native";
import tw from "twrnc";
import {
  useUpdateTeamMember,
  useDeleteTeamMember,
} from "@/hooks/team-members.hooks";
import { useUser } from "@/hooks/users.hooks";
import { IconSymbol } from "@/components/ui/IconSymbol";

// Team member item component
export const TeamMemberItem = ({
  userId,
  shirtNumber,
  teamRole,
  teamId,
  institutionId,
  onMemberDeleted,
  currentUserRole,
  currentUserId,
}: {
  userId: number;
  shirtNumber: number;
  teamRole: string;
  teamId: number;
  institutionId: number;
  onMemberDeleted: () => void;
  currentUserRole?: string;
  currentUserId?: number;
}) => {
  const { data: user, isLoading } = useUser(userId);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [newPlayerNumber, setNewPlayerNumber] = useState(
    shirtNumber.toString(),
  );
  const [newRole, setNewRole] = useState(teamRole);

  const updateMember = useUpdateTeamMember(
    () => {
      setShowEditModal(false);
      Alert.alert("Éxito", "Miembro del equipo actualizado");
    },
    (error) => {
      Alert.alert("Error", error.message || "No se pudo actualizar el miembro");
    },
  );

  const deleteMember = useDeleteTeamMember(
    () => {
      setShowDeleteModal(false);
      onMemberDeleted();
      Alert.alert("Éxito", "Miembro eliminado del equipo");
    },
    (error) => {
      Alert.alert("Error", error.message || "No se pudo eliminar el miembro");
    },
  );

  if (isLoading) {
    return (
      <View style={tw`flex-row items-center py-3 mb-2`}>
        <ActivityIndicator size="small" color="#22c55e" />
        <Text style={tw`text-white ml-3`}>Cargando...</Text>
      </View>
    );
  }

  if (!user) {
    return (
      <View style={tw`flex-row items-center py-3 mb-2`}>
        <Text style={tw`text-gray-400`}>Usuario no encontrado</Text>
      </View>
    );
  }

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
        return "#10b981"; // emerald green
      case "GOALKEEPER":
        return "#3b82f6"; // blue
      default:
        return "#9ca3af"; // light gray
    }
  };

  const handleUpdate = () => {
    const playerNum = parseInt(newPlayerNumber);
    if (isNaN(playerNum) || playerNum < 1) {
      Alert.alert("Error", "El número debe ser un entero positivo");
      return;
    }

    updateMember.mutate({
      institutionId,
      teamId,
      memberId: userId,
      data: {
        shirtNumber: playerNum,
      },
    });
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
          <Text style={tw`text-white text-lg font-bold`}>{shirtNumber}</Text>
        </View>

        <View style={tw`flex-1 ml-4`}>
          <Text style={tw`text-white text-lg font-medium`}>{user.name}</Text>
        </View>

        <View style={tw`bg-gray-700 px-3 py-1 rounded-full mr-3`}>
          <Text
            style={[tw`text-xs font-medium`, { color: getRoleColor(teamRole) }]}
          >
            {getRoleText(teamRole)}
          </Text>
        </View>

        {/* Action Buttons */}
        <View style={tw`flex-row items-center space-x-2`}>
          {/* Edit Button */}
          {showEditButton && (
            <TouchableOpacity
              onPress={() => setShowEditModal(true)}
              style={tw`p-2`}
            >
              <IconSymbol name="pencil" size={20} color="#22c55e" />
            </TouchableOpacity>
          )}

          {/* Delete Button */}
          {showDeleteButton && (
            <TouchableOpacity
              onPress={() => setShowDeleteModal(true)}
              style={tw`p-2`}
            >
              <IconSymbol name="xmark" size={20} color="#ef4444" />
            </TouchableOpacity>
          )}
        </View>
      </View>

      {/* Edit Modal */}
      <Modal
        visible={showEditModal}
        transparent={true}
        animationType="fade"
        onRequestClose={() => setShowEditModal(false)}
      >
        <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
          <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
            <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
              Editar Miembro
            </Text>

            <Text style={tw`text-gray-300 mb-2`}>Número de jugador</Text>
            <TextInput
              value={newPlayerNumber}
              onChangeText={setNewPlayerNumber}
              placeholder="Número"
              placeholderTextColor="#9ca3af"
              keyboardType="numeric"
              style={tw`bg-gray-700 text-white rounded-lg px-4 py-3 mb-6`}
            />

            <View style={tw`flex-row justify-end space-x-3`}>
              <TouchableOpacity
                onPress={() => setShowEditModal(false)}
                style={tw`bg-gray-600 px-6 py-3 rounded-lg mr-3`}
              >
                <Text style={tw`text-white font-semibold`}>Cancelar</Text>
              </TouchableOpacity>

              <TouchableOpacity
                onPress={handleUpdate}
                disabled={updateMember.isPending}
                style={tw`bg-green-600 px-6 py-3 rounded-lg`}
              >
                <Text style={tw`text-white font-semibold`}>
                  {updateMember.isPending ? "Actualizando..." : "Actualizar"}
                </Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>

      {/* Delete Confirmation Modal */}
      <Modal
        visible={showDeleteModal}
        transparent={true}
        animationType="fade"
        onRequestClose={() => setShowDeleteModal(false)}
      >
        <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
          <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
            <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
              ¿Estás seguro?
            </Text>
            <Text style={tw`text-gray-300 text-center mb-6`}>
              Esta acción eliminará permanentemente a {user.name} del equipo.
            </Text>

            <View style={tw`flex-row justify-end space-x-3`}>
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
    </>
  );
};
