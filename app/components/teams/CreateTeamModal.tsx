import React, { useState } from "react";
import { View } from "react-native";
import Toast from "react-native-toast-message";
import tw from "twrnc";
import { useCreateTeam } from "@/hooks/teams.hooks";
import ThemedTextInput from "../shared/ThemedTextInput";
import { ThemedText } from "../shared/ThemedText";
import { ThemedConfirmationModal } from "../shared/ThemedConfirmationModal";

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
        type: "success",
        text1: "Éxito",
        text2: "Equipo creado",
      });
    },
    (error) => {
      Toast.show({
        type: "error",
        text1: "Error",
        text2: error.message || "No se pudo crear el equipo",
      });
    },
  );

  const handleCancel = () => {
    onClose();
    setTeamName("");
    setErrorMessage("");
  };

  const [errorMessage, setErrorMessage] = useState("");

  const handleSubmit = () => {
    if (!teamName.trim()) {
      setErrorMessage("El nombre del equipo es requerido");
      return;
    }

    if (!institutionId) {
      setErrorMessage("No se encontró la institución");
      return;
    }

    createTeam.mutate({
      name: teamName.trim(),
      institutionId,
    });
  };

  return (
    <ThemedConfirmationModal
      visible={visible}
      onRequestClose={handleCancel}
      onConfirm={handleSubmit}
      confirmText={createTeam.isPending ? "Creando..." : "Crear"}
      confirmVariant={"primary"}
      confirmDisabled={!teamName.trim() || !institutionId}
      title="Crear Equipo"
    >
      <View style={tw`max-h-100`}>
        <ThemedTextInput
          label="Nombre del equipo"
          value={teamName}
          onChangeText={setTeamName}
          placeholder="Ej: Equipo A"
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
