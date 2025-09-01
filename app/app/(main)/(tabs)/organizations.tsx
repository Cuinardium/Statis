import React, { useState } from 'react';
import { View, Text, TouchableOpacity, Modal, TextInput, Alert, FlatList, ActivityIndicator } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import tw from 'twrnc';
import { useUserInstitution, useUpdateInstitution } from '@/hooks/institutions.hooks';
import { useInstitutionMembers, useUpdateInstitutionMember, useDeleteInstitutionMember } from '@/hooks/institution-members.hooks';
import { useUser, useCurrentUser } from '@/hooks/users.hooks';
import { IconSymbol } from '@/components/ui/IconSymbol';

// Original create functionality (commented out for reference):
/*
import { useCreateInstitution, useUserInstitution } from '@/hooks/institutions.hooks';
import { useCreateTeam } from '@/hooks/teams.hooks';
import { Picker } from '@react-native-picker/picker';
import React, { useState } from 'react';
import { Alert, Text, TextInput, TouchableOpacity, View } from 'react-native';
import tw from 'twrnc';
// import { useCreateTeam } from '@/hooks/teams';

export default function CreateScreen() {
  const [type, setType] = useState<'institution' | 'team' | null>(null);
  const [orgName, setOrgName] = useState('');
  const [teamName, setTeamName] = useState('');

  const {institution: userInsitution} = useUserInstitution();

  const createInstitution = useCreateInstitution();
  const createTeam = useCreateTeam();

  const handleSubmit = async () => {
    try {
      if (type === 'institution') {
        if (!orgName) return Alert.alert('Error', 'Por favor ingresa el nombre de la institución');
        await createInstitution.mutateAsync({ name: orgName });
        Alert.alert("Listo!", "Institucion creada");
      }

      if (type === 'team') {
        if (!teamName) return Alert.alert('Error', 'Por favor completa todos los campos');
        await createTeam.mutateAsync({ name: teamName, institutionId: userInsitution.id });
        Alert.alert("Listo!", "Equipo creado");
      }
    } catch (e: any) {
      if (e.response?.data?.code === "ALREADY_IN_INSTITUTION") {
        Alert.alert("Error", "El usuario ya es parte de una institución");
      } else {
        Alert.alert("Error", e.response?.data?.message || "Ocurrió un error inesperado");
      }
    }
  };

  return (
    <View style={tw`flex-1 bg-black px-6 py-10`}>
      <Text style={tw`text-white text-2xl font-bold mb-6 text-center`}>Crear</Text>

      <Text style={tw`text-white mb-2`}>¿Qué quieres crear?</Text>
      <View style={tw`bg-white rounded-lg mb-6`}>
        <Picker
          selectedValue={type}
          onValueChange={(val: any) => setType(val)}
        >
          <Picker.Item label="Seleccionar..." value={null} />
          <Picker.Item label="Institución" value="institution" />
          <Picker.Item label="Equipo" value="team" />
        </Picker>
      </View>

      {type === 'institution' && (
        <>
          <Text style={tw`text-white mb-2`}>Nombre de la institución</Text>
          <TextInput
            value={orgName}
            onChangeText={setOrgName}
            placeholder="Ej: Colegio San Martín"
            style={tw`bg-white rounded-lg px-4 py-3 mb-4`}
          />
        </>
      )}

      {type === 'team' && (
        <>
          <Text style={tw`text-white mb-2`}>Nombre del equipo</Text>
          <TextInput
            value={teamName}
            onChangeText={setTeamName}
            placeholder="Ej: Equipo de Ciencias"
            style={tw`bg-white rounded-lg px-4 py-3 mb-4`}
          />
        </>
      )}

      <TouchableOpacity
        onPress={handleSubmit}
        disabled={!type}
        style={tw`bg-green-600 py-3 rounded-lg`}
      >
        <Text style={tw`text-black text-center font-semibold`}>
          Crear
        </Text>
      </TouchableOpacity>
    </View>
  );
}
*/

// Component for individual member item
const MemberItem = ({ 
  userId, 
  role, 
  institutionId, 
  onMemberDeleted,
  currentUserRole,
  currentUserId
}: { 
  userId: number; 
  role: string; 
  institutionId: number;
  onMemberDeleted: () => void;
  currentUserRole?: string;
  currentUserId?: number;
}) => {
  const { data: user, isLoading } = useUser(userId);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [showPromoteModal, setShowPromoteModal] = useState(false);

  const updateMember = useUpdateInstitutionMember(
    () => {
      setShowPromoteModal(false);
      Alert.alert('Éxito', 'Rol del miembro actualizado');
    },
    (error) => {
      Alert.alert('Error', error.message || 'No se pudo actualizar el rol');
    }
  );

  const deleteMember = useDeleteInstitutionMember(
    () => {
      setShowDeleteModal(false);
      onMemberDeleted();
      Alert.alert('Éxito', 'Miembro eliminado');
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
      case 'CREATOR': return 'Creador';
      case 'ADMIN': return 'Administrador';
      case 'MEMBER': return 'Miembro';
      default: return role;
    }
  };

  const getRoleColor = (role: string) => {
    switch (role) {
      case 'CREATOR': return '#fbbf24'; // bright amber/gold
      case 'ADMIN': return '#3b82f6'; // blue
      case 'MEMBER': return '#10b981'; // emerald green
      default: return '#9ca3af'; // light gray
    }
  };

  const handlePromote = () => {
    const newRole = role === 'MEMBER' ? 'ADMIN' : 'MEMBER';
    updateMember.mutate({ institutionId, userId, data: { role: newRole as any } });
  };

  const handleDelete = () => {
    deleteMember.mutate({ institutionId, userId });
  };

  // Permission logic
  const isCurrentUser = userId === currentUserId;
  const canPromote = () => {
    if (isCurrentUser) return false; // Can't promote/demote yourself
    if (currentUserRole === 'CREATOR') return true; // Creator can promote/demote anyone
    if (currentUserRole === 'ADMIN' && role === 'MEMBER') return true; // Admin can only promote members
    return false;
  };

  const canDemote = () => {
    if (isCurrentUser) return false; // Can't promote/demote yourself
    if (currentUserRole === 'CREATOR') return true; // Creator can promote/demote anyone
    if (currentUserRole === 'ADMIN' && role === 'ADMIN') return false; // Admin can't demote other admins
    return false;
  };

  const canDelete = () => {
    if (isCurrentUser) return false; // Can't delete yourself
    if (currentUserRole === 'CREATOR') return true; // Creator can delete anyone
    if (currentUserRole === 'ADMIN' && role === 'MEMBER') return true; // Admin can delete members
    return false;
  };

  const showPromoteButton = canPromote();
  const showDemoteButton = canDemote();
  const showDeleteButton = canDelete();

  return (
    <>
      <View style={tw`flex-row items-center py-3 mb-2`}>
        <View style={tw`flex-1`}>
          <Text style={tw`text-white text-lg font-medium`}>{user.name}</Text>
        </View>
        
        <View style={tw`bg-gray-700 px-3 py-1 rounded-full mr-3`}>
          <Text style={[tw`text-xs font-medium`, { color: getRoleColor(role) }]}>
            {getRoleText(role)}
          </Text>
        </View>

        {/* Action Buttons */}
        <View style={tw`flex-row items-center space-x-2`}>
          {/* Promote Button */}
          {showPromoteButton && (
            <TouchableOpacity
              onPress={() => setShowPromoteModal(true)}
              style={tw`p-2`}
            >
              <IconSymbol 
                name="chevron.up" 
                size={20} 
                color="#22c55e" 
              />
            </TouchableOpacity>
          )}

          {/* Demote Button */}
          {showDemoteButton && (
            <TouchableOpacity
              onPress={() => setShowPromoteModal(true)}
              style={tw`p-2`}
            >
              <IconSymbol 
                name="chevron.down" 
                size={20} 
                color="#f59e0b" 
              />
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
              Esta acción eliminará permanentemente a {user.name} de la organización.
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

      {/* Promote/Demote Modal */}
      <Modal
        visible={showPromoteModal}
        transparent={true}
        animationType="fade"
        onRequestClose={() => setShowPromoteModal(false)}
      >
        <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
          <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
            <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
              Cambiar Rol
            </Text>
            <Text style={tw`text-gray-300 text-center mb-6`}>
              {role === 'MEMBER' 
                ? `¿Promover a ${user.name} a Administrador?`
                : `¿Degradar a ${user.name} a Miembro?`
              }
            </Text>
            
            <View style={tw`flex-row justify-end space-x-3`}>
              <TouchableOpacity
                onPress={() => setShowPromoteModal(false)}
                style={tw`bg-gray-600 px-6 py-3 rounded-lg mr-3`}
              >
                <Text style={tw`text-white font-semibold`}>Cancelar</Text>
              </TouchableOpacity>
              
              <TouchableOpacity
                onPress={handlePromote}
                disabled={updateMember.isPending}
                style={tw`bg-green-600 px-6 py-3 rounded-lg`}
              >
                <Text style={tw`text-white font-semibold`}>
                  {updateMember.isPending ? 'Actualizando...' : 'Confirmar'}
                </Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </>
  );
};

export default function OrganizationsScreen() {
  const { institution, institutionId } = useUserInstitution();
  const [isEditModalVisible, setIsEditModalVisible] = useState(false);
  const [newName, setNewName] = useState('');
  const [activeTab, setActiveTab] = useState<'organization' | 'equipo'>('organization');

  // Fetch institution members
  const { data: members, isLoading: isLoadingMembers, error: membersError } = useInstitutionMembers(
    institutionId || 0
  );

  // Get current user data to determine their role
  const { data: currentUser } = useCurrentUser();
  
  // Find current user's role in the institution
  const currentUserMember = members?.find(member => member.userId === currentUser?.id);
  const currentUserRole = currentUserMember?.role;

  const updateInstitution = useUpdateInstitution(
    () => {
      setIsEditModalVisible(false);
      setNewName('');
      Alert.alert('Éxito', 'Nombre de la institución actualizado');
    },
    (error) => {
      Alert.alert('Error', error.message || 'No se pudo actualizar el nombre');
    }
  );

  const handleEditPress = () => {
    setNewName(institution?.name || '');
    setIsEditModalVisible(true);
  };

  const handleCancel = () => {
    setIsEditModalVisible(false);
    setNewName('');
  };

  const handleOk = () => {
    if (!newName.trim()) {
      Alert.alert('Error', 'El nombre no puede estar vacío');
      return;
    }
    if (!institutionId) {
      Alert.alert('Error', 'No se encontró la institución');
      return;
    }
    updateInstitution.mutate({ institutionId, data: { name: newName.trim() } });
  };

  return (
    <SafeAreaView style={tw`flex-1 bg-black`}>
      <View style={tw`flex-1 px-6 py-10`}>
        {/* Organization Name Header */}
        <View style={tw`flex-row items-center mb-6`}>
          <Text style={tw`text-white text-2xl font-bold mr-3`}>
            {institution?.name || 'Cargando...'}
          </Text>
          <TouchableOpacity onPress={handleEditPress}>
            <IconSymbol name="pencil" size={24} color="#22c55e" />
          </TouchableOpacity>
        </View>

        {/* Divider */}
        <View style={tw`h-px bg-gray-600 mb-6`} />

        {/* Tabs */}
        <View style={tw`mb-6`}>
          <View style={tw`flex-row items-center`}>
            <TouchableOpacity
              onPress={() => setActiveTab('organization')}
              style={tw`flex-1 items-center`}
            >
              <Text style={tw`text-white text-lg font-medium`}>
                Organización
              </Text>
            </TouchableOpacity>
            
            {/* Vertical Divider */}
            <View style={tw`h-12 w-px bg-gray-600 mx-4`} />
            
            <TouchableOpacity
              onPress={() => setActiveTab('equipo')}
              style={tw`flex-1 items-center`}
            >
              <Text style={tw`text-white text-lg font-medium`}>
                Equipo
              </Text>
            </TouchableOpacity>
          </View>
          
          {/* Underlines */}
          <View style={tw`flex-row`}>
            <View style={tw`flex-1`}>
              <View style={tw`h-0.5 w-full mt-2`}>
                {activeTab === 'organization' && (
                  <View style={tw`h-0.5 bg-green-500 w-full`} />
                )}
              </View>
            </View>
            
            {/* Spacer for vertical divider */}
            <View style={tw`w-px mx-4`} />
            
            <View style={tw`flex-1`}>
              <View style={tw`h-0.5 w-full mt-2`}>
                {activeTab === 'equipo' && (
                  <View style={tw`h-0.5 bg-green-500 w-full`} />
                )}
              </View>
            </View>
          </View>
        </View>

        {/* Tab Content */}
        <View style={tw`flex-1`}>
          {activeTab === 'organization' ? (
            <View style={tw`flex-1`}>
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
              ) : members && members.length > 0 ? (
                <FlatList
                  data={members}
                  keyExtractor={(item) => item.userId.toString()}
                  renderItem={({ item }) => (
                    <MemberItem 
                      userId={item.userId} 
                      role={item.role} 
                      institutionId={institutionId || 0}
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
                    No hay miembros en esta organización
                  </Text>
                </View>
              )}
            </View>
          ) : (
            <View style={tw`flex-1 justify-center items-center`}>
              <Text style={tw`text-white text-lg`}>Equipo content goes here</Text>
            </View>
          )}
        </View>

      {/* Edit Modal */}
      <Modal
        visible={isEditModalVisible}
        transparent={true}
        animationType="fade"
        onRequestClose={handleCancel}
      >
        <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
          <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
            <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
              Editar Nombre
            </Text>
            
            <TextInput
              value={newName}
              onChangeText={setNewName}
              placeholder="Nombre"
              placeholderTextColor="#9ca3af"
              style={tw`bg-gray-700 text-white rounded-lg px-4 py-3 mb-6`}
              autoFocus={true}
            />
            
            <View style={tw`flex-row justify-end space-x-3`}>
              <TouchableOpacity
                onPress={handleCancel}
                style={tw`bg-gray-600 px-6 py-3 rounded-lg mr-3`}
              >
                <Text style={tw`text-white font-semibold`}>Cancelar</Text>
              </TouchableOpacity>
              
              <TouchableOpacity
                onPress={handleOk}
                disabled={updateInstitution.isPending}
                style={tw`bg-green-600 px-6 py-3 rounded-lg`}
              >
                <Text style={tw`text-black font-semibold`}>
                  {updateInstitution.isPending ? 'Guardando...' : 'OK'}
                </Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
      </View>
    </SafeAreaView>
  );
}
