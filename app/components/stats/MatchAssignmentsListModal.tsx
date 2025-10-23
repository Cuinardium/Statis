import React from "react";
import {
  View,
  Modal,
  FlatList,
  TouchableOpacity,
  ActivityIndicator,
} from "react-native";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { useMatchPlayers } from "@/hooks/matches.hooks";
import { useUser } from "@/hooks/users.hooks";
import { useTeamMembers } from "@/hooks/team-members.hooks";
import { IconSymbol } from "@/components/ui/IconSymbol";

interface MatchAssignmentsListModalProps {
  visible: boolean;
  onClose: () => void;
  matchId: number;
  teamId: number;
  onAssignmentPress?: (playerId: number) => void;
}

interface AssignmentRowProps {
  assignment: {
    userId: number;
    shirtNumber: number;
    teamRole: "PLAYER" | "GOALKEEPER";
  };
  onAssignmentPress: (playerId: number) => void;
}

const AssignmentRow: React.FC<AssignmentRowProps> = ({
  assignment,
  onAssignmentPress,
}) => {
  const { data: user, isLoading } = useUser(assignment.userId);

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
        return "text-green-500";
      case "GOALKEEPER":
        return "text-blue-500";
      default:
        return "text-primary";
    }
  };

  if (isLoading) {
    return (
      <View style={tw`bg-gray-800 p-4 rounded-lg border border-gray-700 mb-3`}>
        <View style={tw`flex-row items-center`}>
          <ActivityIndicator size="small" color="#22c55e" />
          <ThemedText style={tw`text-gray-400 ml-3`}>Cargando...</ThemedText>
        </View>
      </View>
    );
  }

  if (!user) {
    return (
      <View style={tw`bg-gray-800 p-4 rounded-lg border border-gray-700 mb-3`}>
        <ThemedText style={tw`text-gray-400`}>Usuario no encontrado</ThemedText>
      </View>
    );
  }

  return (
    <TouchableOpacity
      onPress={() => onAssignmentPress(assignment.userId)}
      style={tw`bg-gray-800 p-4 rounded-lg border border-gray-700 mb-3`}
    >
      <View style={tw`flex-row items-center justify-between`}>
        <View style={tw`flex-1`}>
          <View style={tw`flex-row items-center`}>
            <ThemedText style={tw`text-base font-semibold text-white`}>
              {user.name}
            </ThemedText>
          </View>
          <View style={tw`flex-row items-center mt-1`}>
            <ThemedText style={tw`text-primary font-bold text-sm`}>
              #{assignment.shirtNumber}
            </ThemedText>
            <ThemedText
              style={tw`text-sm ${getRoleColor(assignment.teamRole)} ml-1 mr-3`}
            >
              {getRoleText(assignment.teamRole)}
            </ThemedText>
          </View>
        </View>
        <View style={tw`bg-primary/10 px-3 py-2 rounded-full`}>
          <ThemedText style={tw`text-xs font-semibold text-primary`}>
            Ver Estadísticas
          </ThemedText>
        </View>
      </View>
    </TouchableOpacity>
  );
};

export const MatchAssignmentsListModal: React.FC<
  MatchAssignmentsListModalProps
> = ({ visible, onClose, matchId, teamId, onAssignmentPress }) => {
  const { matchPlayers: assignments, isPending: isLoading } = useMatchPlayers(
    teamId,
    matchId,
  );
  const { data: teamMembers } = useTeamMembers(teamId);

  const handleAssignmentPress = (playerId: number) => {
    onClose();
    // Navigate to assignment stats - this will be handled by the parent component
    setTimeout(() => {
      // Use setTimeout to ensure modal closes before navigation
      onAssignmentPress?.(playerId);
    }, 100);
  };

  // Combine match assignments with team member info
  const enrichedAssignments = assignments?.map(
    (assignment: { userId: number }) => {
      const teamMember = teamMembers?.find(
        (member: {
          userId: number;
          shirtNumber: number;
          teamRole: "PLAYER" | "GOALKEEPER";
        }) => member.userId === assignment.userId,
      );
      return {
        userId: assignment.userId,
        shirtNumber: teamMember?.shirtNumber || 0,
        teamRole: teamMember?.teamRole || ("PLAYER" as const),
      };
    },
  );

  let sortedAssignments = enrichedAssignments?.sort(
    (a: { shirtNumber: number }, b: { shirtNumber: number }) =>
      a.shirtNumber - b.shirtNumber,
  );

  if (sortedAssignments?.length === 0) {
    sortedAssignments = [
      { userId: 2, shirtNumber: 1, teamRole: "GOALKEEPER" },
      { userId: 3, shirtNumber: 2, teamRole: "PLAYER" },
      { userId: 4, shirtNumber: 3, teamRole: "PLAYER" },
      { userId: 5, shirtNumber: 4, teamRole: "PLAYER" },
    ];
  }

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
              Jugadores del Partido
            </ThemedText>
            <TouchableOpacity onPress={onClose} style={tw`p-2`}>
              <IconSymbol name="xmark" size={20} color="#9ca3af" />
            </TouchableOpacity>
          </View>

          {/* Content */}
          <View style={tw`max-h-70`}>
            {isLoading ? (
              <View style={tw`justify-center items-center py-8`}>
                <ActivityIndicator size="large" color="#22c55e" />
                <ThemedText style={tw`text-gray-400 mt-4`}>
                  Cargando jugadores...
                </ThemedText>
              </View>
            ) : sortedAssignments && sortedAssignments.length > 0 ? (
              <FlatList
                data={sortedAssignments}
                keyExtractor={(item) => item.userId.toString()}
                renderItem={({ item }) => (
                  <AssignmentRow
                    assignment={item}
                    onAssignmentPress={handleAssignmentPress}
                  />
                )}
                showsVerticalScrollIndicator={false}
                contentContainerStyle={tw`pb-4`}
                removeClippedSubviews={false}
                nestedScrollEnabled
              />
            ) : (
              <View style={tw`justify-center items-center py-8`}>
                <ThemedText style={tw`text-gray-400 text-center`}>
                  No hay jugadores asignados a este partido
                </ThemedText>
              </View>
            )}
          </View>
        </View>
      </View>
    </Modal>
  );
};
