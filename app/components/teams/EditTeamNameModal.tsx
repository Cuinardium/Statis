import React, { useState } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  Modal,
  TextInput,
  Alert,
} from "react-native";
import tw from "twrnc";
import { useUpdateTeam } from "@/hooks/teams.hooks";

interface EditTeamNameModalProps {
  visible: boolean;
  institutionId: number | null;
  teamId: number | null;
  currentName: string;
  onClose: () => void;
}

export const EditTeamNameModal: React.FC<EditTeamNameModalProps> = ({
  visible,
  institutionId,
  teamId,
  currentName,
  onClose,
}) => {
  const [newTeamName, setNewTeamName] = useState(currentName);

  const updateTeam = useUpdateTeam(
    () => {
      onClose();
      Alert.alert("Éxito", "Nombre del equipo actualizado");
    },
    (error) => {
      Alert.alert("Error", error.message || "No se pudo actualizar el nombre");
    },
  );

  const handleCancel = () => {
    onClose();
    setNewTeamName("");
  };

  const handleSubmit = () => {
    if (!newTeamName.trim()) {
      Alert.alert("Error", "El nombre no puede estar vacío");
      return;
    }
    if (!institutionId || !teamId) {
      Alert.alert("Error", "No se encontró el equipo");
      return;
    }
    updateTeam.mutate({
      institutionId,
      teamId,
      data: { name: newTeamName.trim() },
    });
  };

  return (
    <Modal
      visible={visible}
      transparent={true}
      animationType="fade"
      onRequestClose={handleCancel}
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
              onPress={handleCancel}
              style={tw`bg-gray-600 px-6 py-3 rounded-lg mr-3`}
            >
              <Text style={tw`text-white font-semibold`}>Cancelar</Text>
            </TouchableOpacity>

            <TouchableOpacity
              onPress={handleSubmit}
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
  );
};
