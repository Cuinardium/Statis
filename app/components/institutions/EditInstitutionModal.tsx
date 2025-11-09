import React, { useState, useEffect } from "react";
import {
  View,
} from "react-native";
import Toast from 'react-native-toast-message';
import tw from "twrnc";
import { useUpdateInstitution } from "@/hooks/institutions.hooks";
import { ThemedConfirmationModal } from "../shared/ThemedConfirmationModal";
import ThemedTextInput from "../shared/ThemedTextInput";
import { ThemedText } from "../shared/ThemedText";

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
    setNewName(currentName);
    setErrorMessage("");
  };

  const [errorMessage, setErrorMessage] = useState("");

  const handleOk = () => {
    if (!newName.trim()) {
      setErrorMessage("El nombre no puede estar vacío");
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
    <ThemedConfirmationModal
      visible={visible}
      title={"Editar Nombre"}
      onRequestClose={handleCancel}
      onConfirm={handleOk}
      confirmText={updateInstitution.isPending ? "Guardando..." : "Guardar"}
      confirmVariant={"primary"}
      confirmDisabled={!newName.trim() || currentName === newName.trim()}
    >
        <View style={tw`max-h-100`}>

          <ThemedTextInput
            label={"Nombre"}
            value={newName}
            onChangeText={setNewName}
            placeholder="Nombre"
            autoFocus={true}
          />

          {errorMessage ? (
            <ThemedText type="error" style={tw`mt-2 mb-2 ml-2`}>
              {errorMessage}
            </ThemedText>
          ) : (
            <View style={tw`mt-2 ml-2 mb-2 h-5`} />
          )}
      </View>
    </ThemedConfirmationModal>
  );
};
