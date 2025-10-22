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
import { useUpdateInstitution } from "@/hooks/institutions.hooks";

interface EditInstitutionModalProps {
  visible: boolean;
  institutionId: number | null;
  currentName: string;
  onClose: () => void;
}

export const EditInstitutionModal: React.FC<EditInstitutionModalProps> = ({
  visible,
  institutionId,
  currentName,
  onClose,
}) => {
  const [newName, setNewName] = useState("");

  const updateInstitution = useUpdateInstitution(
    () => {
      onClose();
      setNewName("");
      Toast.show({
        type: 'success',
        text1: 'Éxito',
        text2: 'Nombre de la institución actualizado'
      });
    },
    (error) => {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: error.message || "No se pudo actualizar el nombre"
      });
    },
  );

  useEffect(() => {
    if (visible && currentName) {
      setNewName(currentName);
    }
  }, [visible, currentName]);

  const handleCancel = () => {
    onClose();
    setNewName("");
  };

  const [showErrorModal, setShowErrorModal] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  const handleOk = () => {
    if (!newName.trim()) {
      setErrorMessage("El nombre no puede estar vacío");
      setShowErrorModal(true);
      return;
    }
    if (!institutionId) {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: 'No se encontró la institución'
      });
      return;
    }
    updateInstitution.mutate({ institutionId, data: { name: newName.trim() } });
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
                {updateInstitution.isPending ? "Guardando..." : "OK"}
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
