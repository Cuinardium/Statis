import React, { useState } from "react";
import {
  View,
  useColorScheme,
} from "react-native";
import Toast from "react-native-toast-message";
import tw from "twrnc";
import {
  useUserInvitations,
  useAcceptInvitation,
  useDeclineInvitation,
} from "@/hooks/invitations.hooks";
import { useCreateInstitution } from "@/hooks/institutions.hooks";
import InvitationList from "@/components/invitations/InvitationList";
import SignOutButton from "@/components/auth/SignOutButton";
import CreateInstitutionModal from "@/components/institutions/CreateInstitutionModal";
import { useCurrentUser } from "@/hooks/users.hooks";
import { WithoutInstitutionOnly } from "@/components/auth/WithoutInstitutionOnly";
import {ThemedView} from "@/components/shared/ThemedView";
import {Colors} from "@/constants/Colors";
import {ThemedText} from "@/components/shared/ThemedText";
import ThemedButton from "@/components/shared/ThemedButton";
import {IconSymbol} from "@/components/ui/IconSymbol";

const WelcomeScreen: React.FC = () => {
  const { data } = useCurrentUser();
  const {
    data: invitations,
    isLoading: isLoadingInvitations,
    error: invitationsError,
  } = useUserInvitations(data?.id);
  const acceptInvitation = useAcceptInvitation(
    () => {
      Toast.show({
        type: "success",
        text1: "Invitación aceptada",
      });
      // Navigate after a short delay to let the user see the success message
    },
    () => {
      Toast.show({
        type: "error",
        text1: "Error al aceptar",
        text2: "No se pudo aceptar la invitación",
      });
    },
  );

  const declineInvitation = useDeclineInvitation(
    () => {
      Toast.show({
        type: "success",
        text1: "Invitación rechazada",
        text2: "La invitación ha sido rechazada",
      });
    },
    () => {
      Toast.show({
        type: "error",
        text1: "Error al rechazar",
        text2: "No se pudo rechazar la invitación",
      });
    },
  );

  // Global loading state for invitation mutations
  const isInvitationProcessing =
    acceptInvitation.isPending || declineInvitation.isPending;
  const createInstitution = useCreateInstitution(
    () => {
      setModalVisible(false);
      Toast.show({
        type: "success",
        text1: "Institución creada",
      });
    },
    () => {
      Toast.show({
        type: "error",
        text1: "Error al crear",
        text2: "No se pudo crear la institución",
      });
    },
  );

  const [isModalVisible, setModalVisible] = useState(false);

  const pendingInvitations = invitations?.filter(
    (inv) => inv.status === "PENDING",
  );

  const handleAcceptInvitation = (invitationId: number) => {
    acceptInvitation.mutate(invitationId);
  };

  const handleDeclineInvitation = (invitationId: number) => {
    declineInvitation.mutate(invitationId);
  };

  const handleCreateInstitution = (name: string) => {
    createInstitution.mutate({ name });
  };

  // Loading states are handled individually in components
  // Note: Mutation errors are now handled via callbacks and toast notifications
  const error = invitationsError;

  const colorScheme = useColorScheme()
  const theme = Colors[colorScheme ?? "dark"];

  return (
    <WithoutInstitutionOnly>
      <ThemedView style={tw`flex-1 py-6`}>
          <View style={tw`flex-1 px-6 pt-12 pb-6 justify-between`}>
            {/* Header Section */}
            <View style={tw`flex-shrink-0`}>
              <View style={tw`items-center mb-6`}>
                <View style={tw`absolute top-0 right-0`}>
                  <SignOutButton />
                </View>
                <View style={[{backgroundColor:theme.greenChipBackground}, tw`p-4 rounded-full mb-4`]}>
                  <IconSymbol name="person.2.fill" size={48} color={theme.primary} />
                </View>
                <ThemedText
                    type={"title"}
                    style={tw`text-center mb-2`}
                >
                  ¡Bienvenido!
                </ThemedText>
                <ThemedText type={"body_02"} style={tw`text-center`}>
                  Para comenzar, únete a una institución existente o crea una nueva
                </ThemedText>
              </View>

              {error && (
                <View
                  style={[{
                    backgroundColor: theme.redChipBackground,
                    borderColor: theme.error
                  },tw`p-4 rounded-xl mb-4 flex-row items-center border`]}
                >
                  <IconSymbol name="exclamationmark.circle.fill" size={20} color={theme.error} />
                  <ThemedText type={"error"} style={tw`ml-3 flex-1`}>
                    {error instanceof Error
                      ? error.message
                      : "Ha ocurrido un error"}
                  </ThemedText>
                </View>
              )}
            </View>

            {/* Content Section */}
            <View style={tw`flex-1 justify-center`}>
              <View style={tw`flex-row items-center mb-4`}>
                <View style={[{backgroundColor:theme.greenChipBackground}, tw`p-2 rounded-lg mr-3`]}>
                  <IconSymbol name="person.2.fill" size={20} color={theme.primary} />
                </View>
                <ThemedText type={"headline_03"}>
                  Invitaciones Pendientes
                </ThemedText>
              </View>

              <View style={tw`max-h-80`}>
                <InvitationList
                  invitations={pendingInvitations ?? []}
                  onAccept={handleAcceptInvitation}
                  onDecline={handleDeclineInvitation}
                  textToShow={"institutionName"}
                  isLoading={isLoadingInvitations}
                  isProcessing={isInvitationProcessing}
                  error={
                    invitationsError instanceof Error
                      ? invitationsError.message
                      : null
                  }
                />
              </View>

              <View style={tw`flex-row items-center my-6`}>
                <View style={[{backgroundColor: theme.inputBorder}, tw`flex-1 h-px`]} />
                <ThemedText type={"body_02"} style={tw` mx-4`}>
                  O
                </ThemedText>
                <View style={[{backgroundColor: theme.inputBorder}, tw`flex-1 h-px`]} />
              </View>

              <View style={tw`flex-row items-center`}>
              <View style={[{backgroundColor:theme.greenChipBackground}, tw` p-2 rounded-lg mr-3`]}>
                <IconSymbol name="building.2.fill" size={28} color={theme.primary} />
              </View>
              <ThemedButton
                style={[{}, tw`items-center flex-1 rounded-lg`]}
                onPress={() => setModalVisible(true)}
              >
                <ThemedText type={"button"} >
                  Crear nueva institución
                </ThemedText>
              </ThemedButton>
              </View>
            </View>
          </View>

        <CreateInstitutionModal
          visible={isModalVisible}
          onClose={() => setModalVisible(false)}
          onSubmit={handleCreateInstitution}
          isLoading={createInstitution.isPending}
        />
      </ThemedView>
    </WithoutInstitutionOnly>
  );
};

export default function Welcome() {
  return <WelcomeScreen />;
}
