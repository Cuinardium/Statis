import React, { useState } from 'react';
import { View, Text, TouchableOpacity, Modal, TextInput, Alert, FlatList, ActivityIndicator } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useRouter, useLocalSearchParams } from 'expo-router';
import tw from 'twrnc';
import { useTeam, useUpdateTeam } from '@/hooks/teams.hooks';
import { useTeamMembers, useUpdateTeamMember, useDeleteTeamMember, useAddTeamMember } from '@/hooks/team-members.hooks';
import { useInstitutionMembers } from '@/hooks/institution-members.hooks';
import { useUser, useCurrentUser } from '@/hooks/users.hooks';
import { IconSymbol } from '@/components/ui/IconSymbol';

// Add member item component
const AddMemberItem = ({ 
  member, 
  onAddMember,
  isOnTeam = false
}: { 
  member: any; 
  onAddMember: (userId: number) => void;
  isOnTeam?: boolean;
}) => {
  const { data: user, isLoading } = useUser(member.userId);

  if (isLoading) {
    return (
      <View style={tw`flex-row items-center py-3 px-4 rounded-lg mb-2 bg-gray-700`}>
        <View style={tw`w-6 h-6 rounded-full border-2 border-gray-400 mr-3`} />
        <View style={tw`flex-1`}>
          <Text style={tw`text-white text-lg font-medium`}>Cargando...</Text>
        </View>
      </View>
    );
  }

  return (
    <TouchableOpacity
      onPress={() => !isOnTeam && onAddMember(member.userId)}
      style={tw`flex-row items-center py-3 px-4 rounded-lg mb-2 bg-gray-700 ${isOnTeam ? 'opacity-50' : ''}`}
      disabled={isOnTeam}
    >
      <View style={tw`w-6 h-6 rounded-full border-2 border-gray-400 mr-3 items-center justify-center`}>
        {isOnTeam && <View style={tw`w-3 h-3 rounded-full bg-green-500`} />}
      </View>
      <View style={tw`flex-1`}>
        <Text style={tw`text-white text-lg font-medium`}>
          {user?.name || 'Usuario desconocido'}
        </Text>
      </View>
      {!isOnTeam && <IconSymbol name="plus" size={20} color="#22c55e" />}
    </TouchableOpacity>
  );
};

// Team member item component
const TeamMemberItem = ({ 
  userId, 
  shirtNumber, 
  teamRole, 
  teamId, 
  institutionId,
  onMemberDeleted,
  currentUserRole,
  currentUserId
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
  const [newPlayerNumber, setNewPlayerNumber] = useState(shirtNumber.toString());
  const [newRole, setNewRole] = useState(teamRole);

  const updateMember = useUpdateTeamMember(
    () => {
      setShowEditModal(false);
      Alert.alert('Éxito', 'Miembro del equipo actualizado');
    },
    (error) => {
      Alert.alert('Error', error.message || 'No se pudo actualizar el miembro');
    }
  );

  const deleteMember = useDeleteTeamMember(
    () => {
      setShowDeleteModal(false);
      onMemberDeleted();
      Alert.alert('Éxito', 'Miembro eliminado del equipo');
    },
    (error) => {
      Alert.alert('Error', error.message || 'No se pudo eliminar el miembro');
    }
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
      case 'PLAYER': return 'Jugador';
      case 'GOALKEEPER': return 'Arquero';
      default: return role;
    }
  };

  const getRoleColor = (role: string) => {
    switch (role) {
      case 'PLAYER': return '#10b981'; // emerald green
      case 'GOALKEEPER': return '#3b82f6'; // blue
      default: return '#9ca3af'; // light gray
    }
  };

  const handleUpdate = () => {
    const playerNum = parseInt(newPlayerNumber);
    if (isNaN(playerNum) || playerNum < 1) {
      Alert.alert('Error', 'El número debe ser un entero positivo');
      return;
    }

    updateMember.mutate({ 
      institutionId, 
      teamId, 
      memberId: userId, 
      data: { 
        shirtNumber: playerNum
      } 
    });
  };

  const handleDelete = () => {
    deleteMember.mutate({ institutionId, teamId, memberId: userId });
  };

  // Permission logic
  const isCurrentUser = userId === currentUserId;
  const canEdit = () => {
    if (isCurrentUser) return false; // Can't edit yourself
    if (currentUserRole === 'CREATOR') return true; // Creator can edit anyone
    if (currentUserRole === 'ADMIN') return true; // Admin can edit anyone
    return false;
  };

  const canDelete = () => {
    if (isCurrentUser) return false; // Can't delete yourself
    if (currentUserRole === 'CREATOR') return true; // Creator can delete anyone
    if (currentUserRole === 'ADMIN') return true; // Admin can delete anyone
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
          <Text style={[tw`text-xs font-medium`, { color: getRoleColor(teamRole) }]}>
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
                  {updateMember.isPending ? 'Actualizando...' : 'Actualizar'}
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
                  {deleteMember.isPending ? 'Eliminando...' : 'Eliminar'}
                </Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </>
  );
};

export default function TeamDetailsScreen() {
  const router = useRouter();
  const { institutionId, teamId } = useLocalSearchParams<{ institutionId: string; teamId: string }>();
  
  const [isEditNameModalVisible, setIsEditNameModalVisible] = useState(false);
  const [newTeamName, setNewTeamName] = useState('');
  const [isAddMembersModalVisible, setIsAddMembersModalVisible] = useState(false);

  // Fetch team data
  const { data: team, isLoading: isLoadingTeam, error: teamError } = useTeam(
    parseInt(institutionId || '0'),
    parseInt(teamId || '0')
  );

  // Fetch team members
  const { data: teamMembers, isLoading: isLoadingMembers, error: membersError } = useTeamMembers(
    parseInt(institutionId || '0'),
    parseInt(teamId || '0')
  );

  // Fetch institution members for adding to team
  const { data: institutionMembers } = useInstitutionMembers(
    parseInt(institutionId || '0')
  );

  // Get current user data
  const { data: currentUser } = useCurrentUser();

  const updateTeam = useUpdateTeam(
    () => {
      setIsEditNameModalVisible(false);
      setNewTeamName('');
      Alert.alert('Éxito', 'Nombre del equipo actualizado');
    },
    (error) => {
      Alert.alert('Error', error.message || 'No se pudo actualizar el nombre');
    }
  );

  const addTeamMember = useAddTeamMember(
    () => {
      Alert.alert('Éxito', 'Miembro agregado al equipo');
    },
    (error) => {
      Alert.alert('Error', error.message || 'No se pudo agregar el miembro');
    }
  );

  const handleEditNamePress = () => {
    setNewTeamName(team?.name || '');
    setIsEditNameModalVisible(true);
  };

  const handleEditNameCancel = () => {
    setIsEditNameModalVisible(false);
    setNewTeamName('');
  };

  const handleEditNameSubmit = () => {
    if (!newTeamName.trim()) {
      Alert.alert('Error', 'El nombre no puede estar vacío');
      return;
    }
    if (!institutionId || !teamId) {
      Alert.alert('Error', 'No se encontró el equipo');
      return;
    }
    updateTeam.mutate({ 
      institutionId: parseInt(institutionId), 
      teamId: parseInt(teamId), 
      data: { name: newTeamName.trim() } 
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
      Alert.alert('Error', 'No se encontró el equipo');
      return;
    }
    addTeamMember.mutate({ 
      institutionId: parseInt(institutionId), 
      teamId: parseInt(teamId), 
      data: { 
        userId, 
        shirtNumber: 1, // Default shirt number, can be changed later
        role: 'PLAYER' as const
      } 
    });
  };

  // Get current user's role in the institution
  const currentUserMember = institutionMembers?.find(member => member.userId === currentUser?.id);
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
          <TouchableOpacity
            onPress={() => router.back()}
            style={tw`mr-4`}
          >
            <IconSymbol name="chevron.left" size={24} color="white" />
          </TouchableOpacity>
        </View>

        {/* Team Name with Edit Button */}
        <View style={tw`flex-row items-center mb-6`}>
          <Text style={tw`text-white text-2xl font-bold mr-3 flex-1`}>
            {team.name}
          </Text>
          {(currentUserRole === 'ADMIN' || currentUserRole === 'CREATOR') && (
            <TouchableOpacity onPress={handleEditNamePress}>
              <IconSymbol name="pencil" size={24} color="#22c55e" />
            </TouchableOpacity>
          )}
        </View>

        {/* Divider */}
        <View style={tw`h-px bg-gray-600 mb-6`} />

        {/* Members Title */}
        <Text style={tw`text-white text-xl font-bold mb-4 underline`}>Miembros</Text>
        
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
                teamId={parseInt(teamId || '0')}
                institutionId={parseInt(institutionId || '0')}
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
        {(currentUserRole === 'ADMIN' || currentUserRole === 'CREATOR') && (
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
              <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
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
                    {updateTeam.isPending ? 'Guardando...' : 'Guardar'}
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
            <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-md max-h-96`}>
              <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
                Agregar Miembros
              </Text>
              
              <FlatList
                data={institutionMembers?.filter(member => 
                  member.role !== 'CREATOR'
                ) || []}
                keyExtractor={(item) => item.userId.toString()}
                renderItem={({ item }) => {
                  const isOnTeam = teamMembers?.some(teamMember => teamMember.userId === item.userId) || false;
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
                <Text style={tw`text-white font-semibold text-center`}>Cerrar</Text>
              </TouchableOpacity>
            </View>
          </View>
        </Modal>
      </View>
    </SafeAreaView>
  );
}
