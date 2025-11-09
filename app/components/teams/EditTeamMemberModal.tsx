import React, { useState } from "react";
import { Modal, View } from "react-native";
import Toast from "react-native-toast-message";
import tw from "twrnc";
import { useUpdateTeamMember } from "@/hooks/team-members.hooks";
import ThemedTextInput from "../shared/ThemedTextInput";
import { ThemedText } from "../shared/ThemedText";
import ThemedButton from "../shared/ThemedButton";
import { TeamRole } from "@/api/types";
import { ThemedConfirmationModal } from "../shared/ThemedConfirmationModal";

interface EditTeamMemberModalProps {
  visible: boolean;
  onClose: () => void;
  shirtNumber: number;
  name: string;
  institutionId: number;
  teamId: number;
  userId: number;
  teamRole: TeamRole;
}

export const EditTeamMemberModal: React.FC<EditTeamMemberModalProps> = ({
  visible,
  onClose,
  shirtNumber,
  name,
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
        type: "success",
        text1: "Éxito",
        text2: "Miembro actualizado",
      });
    },
    (error) => {
      Toast.show({
        type: "error",
        text1: "Error",
        text2: error.message || "No se pudo actualizar el miembro",
      });
    },
  );

  const [errorMessage, setErrorMessage] = useState("");

  const handleUpdate = () => {
    const playerNum = parseInt(newPlayerNumber);
    if (isNaN(playerNum) || playerNum < 1 || playerNum > 99) {
      setErrorMessage("El número debe estar entre 1 y 99");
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

  const handleCancel = () => {
    onClose();
    setNewPlayerNumber(shirtNumber.toString());
    setErrorMessage("");
  };

  return (
    <ThemedConfirmationModal
      visible={visible}
      title={name}
      onRequestClose={handleCancel}
      onConfirm={handleUpdate}
      confirmText={updateMember.isPending ? "Actualizando..." : "Actualizar"}
      confirmVariant={"primary"}
      confirmDisabled={!newPlayerNumber.trim() || newPlayerNumber === shirtNumber.toString()}
    >
      <View>
        <ThemedTextInput
          label={"Número"}
          value={newPlayerNumber}
          onChangeText={setNewPlayerNumber}
          placeholder="Número"
          keyboardType="numeric"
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
