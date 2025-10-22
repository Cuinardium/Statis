import React, { useState } from "react";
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
import { useCreateInvitation } from "@/hooks/invitations.hooks";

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
  const [showErrorModal, setShowErrorModal] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  const createInvitation = useCreateInvitation(
    () => {
      onClose();
      setInviteEmail("");
      setEmailError("");
      Toast.show({
        type: 'success',
        text1: 'Éxito',
        text2: 'Invitación enviada'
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
          type: 'error',
          text1: 'Error',
          text2: error.message || "No se pudo enviar la invitación"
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

    if (!institutionId) {
      setErrorMessage("No se encontró la institución");
      setShowErrorModal(true);
      return;
    }

    setEmailError("");
    createInvitation.mutate({
      inviteeEmail: inviteEmail.trim(),
      institutionId,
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
        <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
          <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
            Invitar a la Organización
          </Text>

          <Text style={tw`text-gray-300 mb-2`}>Email del usuario</Text>
          <TextInput
            value={inviteEmail}
            onChangeText={setInviteEmail}
            placeholder="usuario@ejemplo.com"
            placeholderTextColor="#9ca3af"
            style={tw`bg-gray-700 text-white rounded-lg px-4 py-3 mb-2`}
            keyboardType="email-address"
            autoCapitalize="none"
            autoFocus={true}
          />

          {emailError ? (
            <Text style={tw`text-red-400 text-sm mb-4`}>{emailError}</Text>
          ) : null}

          <View style={tw`flex-row`}>
            <TouchableOpacity
              onPress={onClose}
              style={tw`bg-gray-600 px-6 py-3 rounded-lg flex-1 mr-2`}
            >
              <Text style={tw`text-white font-semibold text-center`}>Cancelar</Text>
            </TouchableOpacity>

            <TouchableOpacity
              onPress={handleInviteSend}
              disabled={createInvitation.isPending}
              style={tw`bg-green-600 px-6 py-3 rounded-lg flex-1`}
            >
              <Text style={tw`text-white font-semibold text-center`}>
                {createInvitation.isPending ? "Enviando..." : "Enviar"}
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
}
