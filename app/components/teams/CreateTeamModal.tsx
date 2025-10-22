import React, { useState, useEffect } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  Modal,
  TextInput,
  Alert,
} from "react-native";
import Toast from 'react-native-toast-message';
import tw from "twrnc";
import { useCreateTeam } from "@/hooks/teams.hooks";

interface CreateTeamModalProps {
  visible: boolean;
  institutionId: number | null;
  onClose: () => void;
}

export const CreateTeamModal: React.FC<CreateTeamModalProps> = ({
  visible,
  institutionId,
  onClose,
}) => {
  const [teamName, setTeamName] = useState("");

  const createTeam = useCreateTeam(
    () => {
      onClose();
      setTeamName("");
      Toast.show({
        type: 'success',
        text1: 'Éxito',
        text2: 'Equipo creado'
      });
    },
    (error) => {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: error.message || "No se pudo crear el equipo"
      });
    },
  );

  useEffect(() => {
    if (visible) {
      setTeamName("");
    }
  }, [visible]);

  const handleCancel = () => {
    onClose();
    setTeamName("");
  };

  const [showErrorModal, setShowErrorModal] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  const handleSubmit = () => {
    if (!teamName.trim()) {
      setErrorMessage("El nombre del equipo es requerido");
      setShowErrorModal(true);
      return;
    }

    if (!institutionId) {
      setErrorMessage("No se encontró la institución");
      setShowErrorModal(true);
      return;
    }

    createTeam.mutate({
      name: teamName.trim(),
      institutionId,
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
            Crear Equipo
          </Text>

          <Text style={tw`text-gray-300 mb-2`}>Nombre del equipo</Text>
          <TextInput
            value={teamName}
            onChangeText={setTeamName}
            placeholder="Ej: Equipo A"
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
              disabled={createTeam.isPending}
              style={tw`bg-green-600 px-6 py-3 rounded-lg`}
            >
              <Text style={tw`text-white font-semibold`}>
                {createTeam.isPending ? "Creando..." : "Crear"}
              </Text>
            </TouchableOpacity>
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
            <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
              Error
            </Text>
            <Text style={tw`text-gray-300 text-center mb-6`}>
              {errorMessage}
            </Text>

            <View style={tw`flex-row`}>
              <TouchableOpacity
                onPress={() => setShowErrorModal(false)}
                style={tw`bg-gray-600 px-6 py-3 rounded-lg flex-1 mr-2`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Aceptar</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </Modal>
  );
};
