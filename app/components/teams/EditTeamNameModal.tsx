import React, { useState } from "react";
import { View } from "react-native";
import Toast from "react-native-toast-message";
import tw from "twrnc";
import { useUpdateTeam } from "@/hooks/teams.hooks";
import { ThemedConfirmationModal } from "../shared/ThemedConfirmationModal";
import ThemedTextInput from "../shared/ThemedTextInput";
import { ThemedText } from "../shared/ThemedText";

interface EditTeamNameModalProps {
  visible: boolean;
  institutionId: number;
  teamId: number;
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
      Toast.show({
        type: "success",
        text1: "Éxito",
        text2: "Nombre del equipo actualizado",
      });
    },
    (error) => {
      Toast.show({
        type: "error",
        text1: "Error",
        text2: error.message || "No se pudo actualizar el nombre",
      });
    },
  );

  const handleCancel = () => {
    onClose();
    setNewTeamName(currentName);
    setErrorMessage("");
  };

  const [errorMessage, setErrorMessage] = useState("");

  const handleSubmit = () => {
    if (!newTeamName.trim()) {
      setErrorMessage("El nombre no puede estar vacío");
      return;
    }

    updateTeam.mutate({
      institutionId,
      teamId,
      data: { name: newTeamName.trim() },
    });
  };

  return (
    <ThemedConfirmationModal
      visible={visible}
      title={"Editar Nombre"}
      onRequestClose={handleCancel}
      onConfirm={handleSubmit}
      confirmText={updateTeam.isPending ? "Guardando..." : "Guardar"}
      confirmVariant={"primary"}
      confirmDisabled={!newTeamName.trim() || currentName === newTeamName.trim()}
    >
      <View style={tw`max-h-100`}>
        <ThemedTextInput
          label={"Nombre"}
          value={newTeamName}
          onChangeText={setNewTeamName}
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
