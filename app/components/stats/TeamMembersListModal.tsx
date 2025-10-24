import React from 'react';
import { View, Modal, FlatList, TouchableOpacity, ActivityIndicator } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { useTeamMembers } from '@/hooks/team-members.hooks';
import { useUser } from '@/hooks/users.hooks';
import { IconSymbol } from '@/components/ui/IconSymbol';

interface TeamMembersListModalProps {
  visible: boolean;
  onClose: () => void;
  teamId: number;
  institutionId: number;
  teamName: string;
  onMemberPress?: (memberId: number) => void;
}

interface MemberRowProps {
  userId: number;
  shirtNumber: number;
  teamRole: 'PLAYER' | 'GOALKEEPER';
  onMemberPress: (memberId: number) => void;
}

const MemberRow: React.FC<MemberRowProps> = ({ 
  userId,
  shirtNumber,
  teamRole,
  onMemberPress 
}) => {
  const { data: user, isLoading } = useUser(userId);

  const getRoleText = (role: string) => {
    switch (role) {
      case 'PLAYER':
        return 'Jugador';
      case 'GOALKEEPER':
        return 'Arquero';
      default:
        return role;
    }
  };
  const getRoleColor = (role: string) => {
    switch (role) {
      case "PLAYER":
        return "text-green-500"
      case "GOALKEEPER":
        return "text-blue-500"
      default:
        return "text-primary";
    }
  };

  if (isLoading) {
    return (
      <View style={tw`bg-gray-800 p-4 rounded-lg border border-gray-700 mb-3`}>
        <View style={tw`flex-row items-center`}>
          <ActivityIndicator size="small" color="#22c55e" />
          <ThemedText type={"body_01"} style={tw`text-gray-400 ml-3`}>Cargando...</ThemedText>
        </View>
      </View>
    );
  }

  if (!user) {
    return (
      <View style={tw`bg-gray-800 p-4 rounded-lg border border-gray-700 mb-3`}>
        <ThemedText type={"body_01"} style={tw`text-gray-400`}>Usuario no encontrado</ThemedText>
      </View>
    );
  }

  return (
    <TouchableOpacity
      onPress={() => onMemberPress(userId)}
      style={tw`bg-gray-800 p-4 rounded-lg border border-gray-700 mb-3`}
    >
      <View style={tw`flex-row items-center justify-between`}>
        <View style={tw`flex-1`}>
          <View style={tw`flex-row items-center`}>
            <ThemedText type={"body_01"} style={tw`text-base font-semibold text-white`}>
              {user?.name}
            </ThemedText>
          </View>
          <View style={tw`flex-row items-center mt-1`}>
              <ThemedText type={"body_01"} style={tw`text-primary font-bold text-sm`}>
                #{shirtNumber}
              </ThemedText>
            <ThemedText type={"body_01"} style={tw`text-sm ${getRoleColor(teamRole)} ml-1 mr-3`}>
              {getRoleText(teamRole)}
            </ThemedText>
          </View>
        </View>
        <View style={tw`bg-primary/10 px-3 py-2 rounded-full`}>
          <ThemedText type={"body_01"} style={tw` text-primary`}>
            Ver Estadísticas
          </ThemedText>
        </View>
      </View>
    </TouchableOpacity>
  );
};

export const TeamMembersListModal: React.FC<TeamMembersListModalProps> = ({
  visible,
  onClose,
  teamId,
  teamName,
  onMemberPress
}) => {
  const { data: members, isLoading, error } = useTeamMembers(teamId);

  const handleMemberPress = (memberId: number) => {
    onClose();
    // Navigate to member stats - this will be handled by the parent component
    setTimeout(() => {
      // Use setTimeout to ensure modal closes before navigation
      onMemberPress?.(memberId);
    }, 100);
  };

  const sortedMembers = members?.sort((a, b) => a.shirtNumber - b.shirtNumber);

  return (
    <Modal
      visible={visible}
      transparent
      animationType="fade"
      onRequestClose={onClose}
    >
      <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
        <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-md max-h-96`}>
          {/* Header */}
          <View style={tw`flex-row items-center justify-between mb-4`}>
            <ThemedText type="subtitle" style={tw`flex-1`}>
              Miembros - {teamName}
            </ThemedText>
            <TouchableOpacity onPress={onClose} style={tw`p-2`}>
              <IconSymbol name="xmark" size={20} color="#9ca3af" />
            </TouchableOpacity>
          </View>

          {/* Content */}
          <View style={tw`max-h-70 overflow-hidden`}>
            {isLoading ? (
              <View style={tw`justify-center items-center py-8`}>
                <ActivityIndicator size="large" color="#22c55e" />
                <ThemedText type={"body_01"} style={tw`text-gray-400 mt-4`}>
                  Cargando miembros...
                </ThemedText>
              </View>
            ) : error ? (
              <View style={tw`justify-center items-center py-8`}>
                <ThemedText type={"error"} style={tw`text-red-400 text-center`}>
                  Error al cargar los miembros
                </ThemedText>
              </View>
            ) : sortedMembers && sortedMembers.length > 0 ? (
              <FlatList
                data={sortedMembers}
                keyExtractor={(item) => item.userId.toString()}
                renderItem={({ item }) => (
                  <MemberRow
                    userId={item.userId}
                    shirtNumber={item.shirtNumber}
                    teamRole={item.teamRole}
                    onMemberPress={handleMemberPress}
                  />
                )}
                showsVerticalScrollIndicator={false}
                contentContainerStyle={tw`pb-4`}
                removeClippedSubviews={false}
                nestedScrollEnabled
              />
            ) : (
              <View style={tw`justify-center items-center py-8`}>
                <ThemedText type={"body_01"} style={tw`text-gray-400 text-center`}>
                  No hay miembros en este equipo
                </ThemedText>
              </View>
            )}
          </View>
        </View>
      </View>
    </Modal>
  );
};
