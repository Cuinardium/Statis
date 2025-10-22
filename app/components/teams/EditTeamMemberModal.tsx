import React, { useState } from "react";
import {
  Modal,
  View,
  Alert,
  TouchableOpacity,
} from "react-native";
import Toast from 'react-native-toast-message';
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
      Toast.show({
        type: 'success',
        text1: 'Éxito',
        text2: 'Miembro del equipo actualizado'
      });
    },
    (error) => {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: error.message || "No se pudo actualizar el miembro"
      });
    },
  );

  const [showErrorModal, setShowErrorModal] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  const handleUpdate = () => {
    const playerNum = parseInt(newPlayerNumber);
    if (isNaN(playerNum) || playerNum < 1) {
      setErrorMessage("El número debe ser un entero positivo");
      setShowErrorModal(true);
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
        <View style={tw`bg-gray-800 rounded-lg p-6 `}>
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
        </View>
      </View>

      {/* Error Modal */}
      <Modal
        visible={showErrorModal}
        transparent={true}
        animationType="fade"
        onRequestClose={() => setShowErrorModal(false)}
      >
        <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
          <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
            <ThemedText type="subtitle" style={tw`text-center mb-4`}>
              Error
            </ThemedText>
            <ThemedText style={tw`text-center mb-6`}>
              {errorMessage}
            </ThemedText>

            <View style={tw`flex-row`}>
              <TouchableOpacity
                onPress={() => setShowErrorModal(false)}
                style={tw`bg-gray-600 px-6 py-3 rounded-lg flex-1 mr-2`}
              >
                <ThemedText style={tw`text-center font-semibold`}>Aceptar</ThemedText>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </Modal>
  );
};
