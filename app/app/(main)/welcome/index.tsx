import React, { useState } from "react";
import {
  View,
  Text,
  KeyboardAvoidingView,
  Platform,
  TouchableOpacity
} from "react-native";
import { useRouter } from "expo-router";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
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
import { SafeAreaView } from "react-native-safe-area-context";

const WelcomeScreen: React.FC = () => {
  const router = useRouter();
  const { data } = useCurrentUser();
  const {
    data: invitations,
    isLoading: isLoadingInvitations,
    error: invitationsError,
  } = useUserInvitations(data?.id);
   const acceptInvitation = useAcceptInvitation(
     () => {
       Toast.show({
         type: 'success',
         text1: 'Invitación aceptada',
       });
       // Navigate after a short delay to let the user see the success message
       setTimeout(() => {
         router.replace("/(main)/(tabs)");
       }, 1500);
     },
     () => {
       Toast.show({
         type: 'error',
         text1: 'Error al aceptar',
         text2: 'No se pudo aceptar la invitación'
       });
     }
   );

   const declineInvitation = useDeclineInvitation(
     () => {
       Toast.show({
         type: 'success',
         text1: 'Invitación rechazada',
         text2: 'La invitación ha sido rechazada'
       });
     },
     () => {
       Toast.show({
         type: 'error',
         text1: 'Error al rechazar',
         text2: 'No se pudo rechazar la invitación'
       });
     }
   );

  // Global loading state for invitation mutations
  const isInvitationProcessing = acceptInvitation.isPending || declineInvitation.isPending;
   const createInstitution = useCreateInstitution(
     () => {
       setModalVisible(false);
       Toast.show({
         type: 'success',
         text1: 'Institución creada',
       });
       // Navigate after a short delay to let the user see the success message
       setTimeout(() => {
         router.replace("/(main)/(tabs)");
       }, 1500);
     },
     () => {
       Toast.show({
         type: 'error',
         text1: 'Error al crear',
         text2: 'No se pudo crear la institución'
       });
     }
   );

   const [isModalVisible, setModalVisible] = useState(false);

   const pendingInvitations = invitations?.filter((inv) => inv.status === 'PENDING');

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

  return (
    <WithoutInstitutionOnly>
      <SafeAreaView style={tw`flex-1 bg-black`}>
      <KeyboardAvoidingView
        style={tw`flex-1`}
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        keyboardVerticalOffset={Platform.OS === 'ios' ? 40 : 0}
      >
        <View style={tw`flex-1 px-6 pt-12 pb-6 justify-between`}>
          {/* Header Section */}
          <View style={tw`flex-shrink-0`}>
            <View style={tw`items-center mb-6 relative`}>
              <View style={tw`absolute top-0 right-0`}>
                <SignOutButton />
              </View>
              <View style={tw`bg-green-500/20 p-4 rounded-full mb-4`}>
                <MaterialIcons name="people" size={48} color="#22c55e" />
              </View>
              <Text style={tw`text-white text-3xl font-bold text-center mb-2`}>
                ¡Bienvenido!
              </Text>
              <Text style={tw`text-gray-300 text-lg text-center leading-6`}>
                Para comenzar, únete a una institución existente o crea una nueva
              </Text>
            </View>

            {error && (
              <View
                style={tw`bg-red-900/30 p-4 rounded-xl mb-4 flex-row items-center border border-red-500/30`}
              >
                <MaterialIcons name="error" size={20} color="#ef4444" />
                <Text style={tw`text-red-400 ml-3 flex-1`}>
                  {error instanceof Error
                    ? error.message
                    : "Ha ocurrido un error"}
                </Text>
              </View>
            )}
          </View>

          {/* Content Section */}
          <View style={tw`flex-1 justify-center`}>
            <View style={tw`flex-row items-center mb-4`}>
              <View style={tw`bg-green-500/20 p-2 rounded-lg mr-3`}>
                <MaterialIcons name="people" size={20} color="#22c55e" />
              </View>
              <Text style={tw`text-white text-xl font-semibold`}>
                Invitaciones Pendientes
              </Text>
            </View>

            <InvitationList
              invitations={pendingInvitations ?? []}
              onAccept={handleAcceptInvitation}
              onDecline={handleDeclineInvitation}
              isLoading={isLoadingInvitations}
              isProcessing={isInvitationProcessing}
              error={
                invitationsError instanceof Error
                  ? invitationsError.message
                  : null
              }
            />

            <View style={tw`flex-row items-center my-6`}>
              <View style={tw`flex-1 h-px bg-gray-700`} />
              <Text style={tw`text-gray-400 mx-4 text-sm font-medium`}>O</Text>
              <View style={tw`flex-1 h-px bg-gray-700`} />
            </View>

            <TouchableOpacity
              style={tw`bg-green-500/20 p-4 rounded-xl flex-row items-center justify-center`}
              onPress={() => setModalVisible(true)}
            >
              <View style={tw`bg-green-500/20 p-2 rounded-lg mr-3`}>
                <MaterialIcons name="business" size={20} color="#22c55e" />
              </View>
              <Text style={tw`text-white text-xl font-semibold`}>
                Crear Nueva Institución
              </Text>
            </TouchableOpacity>
          </View>
        </View>
      </KeyboardAvoidingView>

      <CreateInstitutionModal
        visible={isModalVisible}
        onClose={() => setModalVisible(false)}
        onSubmit={handleCreateInstitution}
        onSuccess={() => {
          // This will be called when the institution is created successfully
          // The form will clear its input through this callback
        }}
        isLoading={createInstitution.isPending}
        error={
          createInstitution.error instanceof Error
            ? createInstitution.error.message
            : null
        }
      />
      </SafeAreaView>
    </WithoutInstitutionOnly>
  );
}

export default function Welcome() {
  return <WelcomeScreen />;
}
