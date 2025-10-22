import React, { useState } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
} from "react-native";
import Toast from 'react-native-toast-message';
import { SafeAreaView } from "react-native-safe-area-context";
import { useRouter, useLocalSearchParams } from "expo-router";
import tw from "twrnc";
import {
  useInstitutionInvitations,
  useDeleteInvitation,
} from "@/hooks/invitations.hooks";
import InvitationList from "@/components/invitations/InvitationList";
import { IconSymbol } from "@/components/ui/IconSymbol";
import CreateInvitationModal from "@/components/invitations/CreateInvitationModal";
import { AdminOnly } from "@/components/auth/AdminOnly";

export default function ManageInvitations() {
  const router = useRouter();
  const { institutionId: institutionIdStr } = useLocalSearchParams<{
    institutionId: string;
  }>();
  const institutionId = parseInt(institutionIdStr || "0");

  const [isInviteModalVisible, setIsInviteModalVisible] = useState(false);

  const {
    data: invitations,
    isLoading: isLoadingInvitations,
    error: invitationsError,
  } = useInstitutionInvitations(institutionId);
  const pendingInvitations = invitations?.filter(
    (invitation) => invitation.status === "PENDING",
  );

  const deleteInvitation = useDeleteInvitation(
    () => {
      Toast.show({
        type: 'success',
        text1: 'Éxito',
        text2: 'Invitación cancelada'
      });
    },
    (error) => {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: error.message || "No se pudo cancelar la invitación"
      });
    },
  );

  const handleModalOpen = () => {
    setIsInviteModalVisible(true);
  };

  const handleModalClose = () => {
    setIsInviteModalVisible(false);
  };

  return (
    <AdminOnly>
      <SafeAreaView style={tw`flex-1 bg-black`}>
        <View style={tw`flex-1 px-6 py-10`}>
          <View style={tw`flex-row items-center mb-6`}>
            <TouchableOpacity onPress={() => router.back()} style={tw`mr-4`}>
              <IconSymbol name="chevron.left" size={24} color="white" />
            </TouchableOpacity>
            <Text style={tw`text-white text-2xl font-bold`}>Invitaciones</Text>
          </View>

          {isLoadingInvitations ? (
            <View style={tw`flex-1 justify-center items-center`}>
              <ActivityIndicator size="large" color="#22c55e" />
              <Text style={tw`text-white mt-4`}>Cargando invitaciones...</Text>
            </View>
          ) : invitationsError ? (
            <View style={tw`flex-1 justify-center items-center`}>
              <Text style={tw`text-red-400 text-center`}>
                Error al cargar las invitaciones
              </Text>
            </View>
          ) : pendingInvitations && pendingInvitations.length > 0 ? (
            <InvitationList
              invitations={pendingInvitations}
              onCancel={(invitationId) => deleteInvitation.mutate(invitationId)}
              textToShow={"inviteeEmail"}
              isProcessing={deleteInvitation.isPending}
            />
          ) : (
            <View style={tw`flex-1 justify-center items-center`}>
              <Text style={tw`text-gray-400 text-center`}>
                No hay invitaciones pendientes
              </Text>
            </View>
          )}

          <CreateInvitationModal
            visible={isInviteModalVisible}
            onClose={handleModalClose}
            institutionId={institutionId}
          />

          <TouchableOpacity
            style={tw`absolute bottom-6 right-6 w-16 h-16 bg-green-600 rounded-full items-center justify-center shadow-lg`}
            onPress={handleModalOpen}
          >
            <IconSymbol name="plus" size={24} color="white" />
          </TouchableOpacity>
        </View>
      </SafeAreaView>
    </AdminOnly>
  );
}
