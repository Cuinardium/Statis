import React, { useState } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  Modal,
  TextInput,
  Alert,
  FlatList,
  ActivityIndicator,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { useRouter, useLocalSearchParams } from "expo-router";
import tw from "twrnc";
import { useTeam, useUpdateTeam } from "@/hooks/teams.hooks";
import { useAddTeamMember, useTeamMembers } from "@/hooks/team-members.hooks";
import { useInstitutionMembers } from "@/hooks/institution-members.hooks";
import { IconSymbol } from "@/components/ui/IconSymbol";
import { AddMemberItem } from "@/components/teams/AddMemberItem";
import { useCurrentUser } from "@/hooks/users.hooks";
import { TeamMemberItem } from "@/components/teams/TeamMemberItem";

export default function TeamDetailsScreen() {
  const router = useRouter();
  const { institutionId, teamId } = useLocalSearchParams<{
    institutionId: string;
    teamId: string;
  }>();

  const [isEditNameModalVisible, setIsEditNameModalVisible] = useState(false);
  const [newTeamName, setNewTeamName] = useState("");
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
  } = useTeamMembers(parseInt(institutionId || "0"), parseInt(teamId || "0"));

  // Fetch institution members for adding to team
  const { data: institutionMembers } = useInstitutionMembers(
    parseInt(institutionId || "0"),
  );

  // Get current user data
  const { data: currentUser } = useCurrentUser();

  const updateTeam = useUpdateTeam(
    () => {
      setIsEditNameModalVisible(false);
      setNewTeamName("");
      Alert.alert("Éxito", "Nombre del equipo actualizado");
    },
    (error) => {
      Alert.alert("Error", error.message || "No se pudo actualizar el nombre");
    },
  );

  const addTeamMember = useAddTeamMember(
    () => {
      Alert.alert("Éxito", "Miembro agregado al equipo");
    },
    (error) => {
      Alert.alert("Error", error.message || "No se pudo agregar el miembro");
    },
  );

  const handleEditNamePress = () => {
    setNewTeamName(team?.name || "");
    setIsEditNameModalVisible(true);
  };

  const handleEditNameCancel = () => {
    setIsEditNameModalVisible(false);
    setNewTeamName("");
  };

  const handleEditNameSubmit = () => {
    if (!newTeamName.trim()) {
      Alert.alert("Error", "El nombre no puede estar vacío");
      return;
    }
    if (!institutionId || !teamId) {
      Alert.alert("Error", "No se encontró el equipo");
      return;
    }
    updateTeam.mutate({
      institutionId: parseInt(institutionId),
      teamId: parseInt(teamId),
      data: { name: newTeamName.trim() },
    });
  };

  const handleAddMembersPress = () => {
    setIsAddMembersModalVisible(true);
  };

  const handleAddMembersCancel = () => {
    setIsAddMembersModalVisible(false);
  };

  const handleAddMember = (userId: number) => {
    if (!institutionId || !teamId) {
      Alert.alert("Error", "No se encontró el equipo");
      return;
    }
    addTeamMember.mutate({
      institutionId: parseInt(institutionId),
      teamId: parseInt(teamId),
      data: {
        userId,
        shirtNumber: 1, // Default shirt number, can be changed later
        role: "PLAYER" as const,
      },
    });
  };

  // Get current user's role in the institution
  const currentUserMember = institutionMembers?.find(
    (member) => member.userId === currentUser?.id,
  );
  const currentUserRole = currentUserMember?.role;

  if (isLoadingTeam) {
    return (
      <SafeAreaView style={tw`flex-1 bg-black`}>
        <View style={tw`flex-1 justify-center items-center`}>
          <ActivityIndicator size="large" color="#22c55e" />
          <Text style={tw`text-white mt-4`}>Cargando equipo...</Text>
        </View>
      </SafeAreaView>
    );
  }

  if (teamError || !team) {
    return (
      <SafeAreaView style={tw`flex-1 bg-black`}>
        <View style={tw`flex-1 justify-center items-center px-6`}>
          <Text style={tw`text-red-400 text-center text-lg`}>
            Error al cargar el equipo
          </Text>
          <TouchableOpacity
            onPress={() => router.back()}
            style={tw`bg-green-600 px-6 py-3 rounded-lg mt-4`}
          >
            <Text style={tw`text-white font-semibold`}>Volver</Text>
          </TouchableOpacity>
        </View>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={tw`flex-1 bg-black`}>
      <View style={tw`flex-1 px-6 py-10`}>
        {/* Header with back button */}
        <View style={tw`flex-row items-center mb-6`}>
          <TouchableOpacity onPress={() => router.back()} style={tw`mr-4`}>
            <IconSymbol name="chevron.left" size={24} color="white" />
          </TouchableOpacity>
        </View>

        {/* Team Name with Edit Button */}
        <View style={tw`flex-row items-center mb-6`}>
          <Text style={tw`text-white text-2xl font-bold mr-3 flex-1`}>
            {team.name}
          </Text>
          {(currentUserRole === "ADMIN" || currentUserRole === "CREATOR") && (
            <TouchableOpacity onPress={handleEditNamePress}>
              <IconSymbol name="pencil" size={24} color="#22c55e" />
            </TouchableOpacity>
          )}
        </View>

        {/* Divider */}
        <View style={tw`h-px bg-gray-600 mb-6`} />

        {/* Members Title */}
        <Text style={tw`text-white text-xl font-bold mb-4 underline`}>
          Miembros
        </Text>

        {/* Members List */}
        {isLoadingMembers ? (
          <View style={tw`flex-1 justify-center items-center`}>
            <ActivityIndicator size="large" color="#22c55e" />
            <Text style={tw`text-white mt-4`}>Cargando miembros...</Text>
          </View>
        ) : membersError ? (
          <View style={tw`flex-1 justify-center items-center`}>
            <Text style={tw`text-red-400 text-center`}>
              Error al cargar los miembros
            </Text>
          </View>
        ) : teamMembers && teamMembers.length > 0 ? (
          <FlatList
            data={teamMembers}
            keyExtractor={(item) => item.userId.toString()}
            renderItem={({ item }) => (
              <TeamMemberItem
                userId={item.userId}
                shirtNumber={item.shirtNumber}
                teamRole={item.teamRole}
                teamId={parseInt(teamId || "0")}
                institutionId={parseInt(institutionId || "0")}
                currentUserRole={currentUserRole}
                currentUserId={currentUser?.id}
                onMemberDeleted={() => {
                  // The list will automatically refresh due to query invalidation
                }}
              />
            )}
            showsVerticalScrollIndicator={false}
            contentContainerStyle={tw`pb-4`}
          />
        ) : (
          <View style={tw`flex-1 justify-center items-center`}>
            <Text style={tw`text-gray-400 text-center`}>
              No hay miembros en este equipo
            </Text>
          </View>
        )}

        {/* Floating Action Button for Adding Members */}
        {(currentUserRole === "ADMIN" || currentUserRole === "CREATOR") && (
          <TouchableOpacity
            style={tw`absolute bottom-6 right-6 w-16 h-16 bg-green-600 rounded-full items-center justify-center shadow-lg`}
            onPress={handleAddMembersPress}
          >
            <IconSymbol name="plus" size={24} color="white" />
          </TouchableOpacity>
        )}

        {/* Edit Team Name Modal */}
        <Modal
          visible={isEditNameModalVisible}
          transparent={true}
          animationType="fade"
          onRequestClose={handleEditNameCancel}
        >
          <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
            <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
              <Text
                style={tw`text-white text-lg font-semibold mb-4 text-center`}
              >
                Editar Nombre del Equipo
              </Text>

              <TextInput
                value={newTeamName}
                onChangeText={setNewTeamName}
                placeholder="Nombre del equipo"
                placeholderTextColor="#9ca3af"
                style={tw`bg-gray-700 text-white rounded-lg px-4 py-3 mb-6`}
                autoFocus={true}
              />

              <View style={tw`flex-row justify-end space-x-3`}>
                <TouchableOpacity
                  onPress={handleEditNameCancel}
                  style={tw`bg-gray-600 px-6 py-3 rounded-lg mr-3`}
                >
                  <Text style={tw`text-white font-semibold`}>Cancelar</Text>
                </TouchableOpacity>

                <TouchableOpacity
                  onPress={handleEditNameSubmit}
                  disabled={updateTeam.isPending}
                  style={tw`bg-green-600 px-6 py-3 rounded-lg`}
                >
                  <Text style={tw`text-white font-semibold`}>
                    {updateTeam.isPending ? "Guardando..." : "Guardar"}
                  </Text>
                </TouchableOpacity>
              </View>
            </View>
          </View>
        </Modal>

        {/* Add Members Modal */}
        <Modal
          visible={isAddMembersModalVisible}
          transparent={true}
          animationType="fade"
          onRequestClose={handleAddMembersCancel}
        >
          <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
            <View
              style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-md max-h-96`}
            >
              <Text
                style={tw`text-white text-lg font-semibold mb-4 text-center`}
              >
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
                onPress={handleAddMembersCancel}
                style={tw`bg-gray-600 px-6 py-3 rounded-lg mt-4`}
              >
                <Text style={tw`text-white font-semibold text-center`}>
                  Cerrar
                </Text>
              </TouchableOpacity>
            </View>
          </View>
        </Modal>
      </View>
    </SafeAreaView>
  );
}
