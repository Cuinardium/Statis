import React, { useState } from "react";
import { View } from "react-native";
import Toast from "react-native-toast-message";
import tw from "twrnc";
import { useCreateInvitation } from "@/hooks/invitations.hooks";
import { ThemedText } from "../shared/ThemedText";
import ThemedTextInput from "../shared/ThemedTextInput";
import { ThemedConfirmationModal } from "../shared/ThemedConfirmationModal";

interface CreateInvitationModalProps {
  visible: boolean;
  onClose: () => void;
  institutionId: number;
}

export default function CreateInvitationModal({
  visible,
  onClose,
  institutionId,
}: CreateInvitationModalProps) {
  const [inviteEmail, setInviteEmail] = useState("");
  const [emailError, setEmailError] = useState("");

  const createInvitation = useCreateInvitation(
    () => {
      onClose();
      setInviteEmail("");
      setEmailError("");
      Toast.show({
        type: "success",
        text1: "Éxito",
        text2: "Invitación enviada",
      });
    },
    (error: any) => {
      if (error.response?.status === 409) {
        setEmailError("El usuario ya fue invitado");
      } else if (error.response?.status === 404) {
        setEmailError("El usuario no existe");
      } else if (
        error.message?.includes("not found") ||
        error.message?.includes("does not exist")
      ) {
        setEmailError("El usuario no existe");
      } else {
        Toast.show({
          type: "error",
          text1: "Error",
          text2: error.message || "No se pudo enviar la invitación",
        });
      }
    },
  );

  const handleInviteSend = () => {
    if (!inviteEmail.trim()) {
      setEmailError("El email es requerido");
      return;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(inviteEmail.trim())) {
      setEmailError("Ingresa un email válido");
      return;
    }

    setEmailError("");
    createInvitation.mutate({
      inviteeEmail: inviteEmail.trim().toLowerCase(),
      institutionId,
    });
  };

  return (
    <ThemedConfirmationModal
      visible={visible}
      title={"Invitar a la Institución"}
      onRequestClose={onClose}
      onConfirm={handleInviteSend}
      confirmText={createInvitation.isPending ? "Enviando..." : "Enviar"}
      confirmVariant={"primary"}
      confirmDisabled={!inviteEmail.trim()}
    >
      <View style={tw`max-h-100`}>
        <ThemedTextInput
          label={"Email del usuario"}
          value={inviteEmail}
          onChangeText={setInviteEmail}
          placeholder="usuario@ejemplo.com"
          keyboardType="email-address"
          autoCapitalize="none"
          autoFocus={true}
        />

        {emailError ? (
          <ThemedText type="error" style={tw`mt-2 mb-2 ml-2`}>
            {emailError}
          </ThemedText>
        ) : (
          <View style={tw`mt-2 ml-2 mb-2 h-5`} />
        )}
      </View>
    </ThemedConfirmationModal>
  );
}
