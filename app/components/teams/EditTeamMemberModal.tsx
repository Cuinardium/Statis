import React, { useState } from "react";
import {
  Modal,
  View,
  Alert,
} from "react-native";
import tw from "twrnc";
import { useUpdateTeamMember } from "@/hooks/team-members.hooks";
import ThemedTextInput from "../shared/ThemedTextInput";
import { ThemedText } from "../shared/ThemedText";
import ThemedButton from "../shared/ThemedButton";
import { ThemedView } from "../shared/ThemedView";
import { TeamRole } from "@/api/types";

interface EditTeamMemberModalProps {
  visible: boolean;
  onClose: () => void;
  shirtNumber: number;
  institutionId: number;
  teamId: number;
  userId: number;
  teamRole: TeamRole;
}

export const EditTeamMemberModal: React.FC<EditTeamMemberModalProps> = ({
  visible,
  onClose,
  shirtNumber,
  institutionId,
  teamId,
  userId,
}) => {
  const [newPlayerNumber, setNewPlayerNumber] = useState(
    shirtNumber.toString(),
  );

  const updateMember = useUpdateTeamMember(
    () => {
      onClose();
      Alert.alert("Éxito", "Miembro del equipo actualizado");
    },
    (error) => {
      Alert.alert("Error", error.message || "No se pudo actualizar el miembro");
    },
  );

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

  return (
    <Modal
      visible={visible}
      transparent={true}
      animationType="fade"
      onRequestClose={onClose}
    >
      <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
        <ThemedView style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
          <ThemedText style={tw`text-lg font-semibold mb-4 text-center`}>
            Editar Miembro
          </ThemedText>

          <ThemedText style={tw`mb-2`}>Número de jugador</ThemedText>
          <ThemedTextInput
            value={newPlayerNumber}
            onChangeText={setNewPlayerNumber}
            placeholder="Número"
            keyboardType="numeric"
          />

          <View style={tw`flex-row justify-end space-x-3`}>
            <ThemedButton
              onPress={onClose}
              style={tw`bg-gray-600 px-6 py-3 mr-3`}
            >
              <ThemedText style={tw`font-semibold`}>Cancelar</ThemedText>
            </ThemedButton>

            <ThemedButton
              onPress={handleUpdate}
              disabled={updateMember.isPending}
              style={tw`px-6 py-3`}
            >
              <ThemedText style={tw`font-semibold`}>
                {updateMember.isPending ? "Actualizando..." : "Actualizar"}
              </ThemedText>
            </ThemedButton>
          </View>
        </ThemedView>
      </View>
    </Modal>
  );
};
