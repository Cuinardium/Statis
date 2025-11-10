import React, {useState} from "react";
import {
    View,
    Text,
    TouchableOpacity, Pressable, useColorScheme,
} from "react-native";
import Toast from 'react-native-toast-message';
import {SafeAreaView} from "react-native-safe-area-context";
import {useRouter, useLocalSearchParams} from "expo-router";
import tw from "twrnc";
import {
    useInstitutionInvitations,
    useDeleteInvitation,
} from "@/hooks/invitations.hooks";
import InvitationList from "@/components/invitations/InvitationList";
import {IconSymbol} from "@/components/ui/IconSymbol";
import CreateInvitationModal from "@/components/invitations/CreateInvitationModal";
import {ThemedLoader} from "@/components/shared/ThemedLoader";
import {ThemedView} from "@/components/shared/ThemedView";
import {Colors} from "@/constants/Colors";
import {ThemedText} from "@/components/shared/ThemedText";

export default function ManageInvitations() {
    const router = useRouter();
    const {institutionId: institutionIdStr} = useLocalSearchParams<{
        institutionId: string;
    }>();
    const institutionId = parseInt(institutionIdStr || "0");

    const [isInviteModalVisible, setIsInviteModalVisible] = useState(false);

    const {
        data: invitations,
        isLoading: isLoadingInvitations,
        error: invitationsError,
    } = useInstitutionInvitations(institutionId);
    const pendingInvitations = invitations
        ?.filter((invitation) => invitation.status === "PENDING")
        ?.sort((a, b) => {
            return a.inviteeEmail.localeCompare(b.inviteeEmail);
        });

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
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    return (
        <ThemedView safe={true} style={tw`flex-1`}>
            <View style={tw`flex-1 px-6 pt-4`}>
                <View style={tw`flex-row items-center mb-6`}>
                    <Pressable onPress={() => router.back()} style={tw`mr-4`}>
                        <IconSymbol name="chevron.left" size={24} color={theme.icon}/>
                    </Pressable>
                    <ThemedText type={"title"}>Invitaciones</ThemedText>
                </View>

                {isLoadingInvitations ? (
                    <ThemedLoader/>
                ) : invitationsError ? (
                    <View style={tw`flex-1 justify-center items-center`}>
                        <ThemedText type={"error"} style={tw` text-center`}>
                            Error al cargar las invitaciones
                        </ThemedText>
                    </View>
                ) : pendingInvitations && pendingInvitations.length > 0 ? (
                    <View style={tw`flex-1 pb-20`}>
                        <InvitationList
                            invitations={pendingInvitations}
                            onCancel={(invitationId) => deleteInvitation.mutate(invitationId)}
                            textToShow={"inviteeEmail"}
                            synchronousUpdate={false}
                        />
                    </View>
                ) : (
                    <View style={tw`flex-1 justify-center items-center`}>
                        <ThemedText type={"body_02"} style={tw`text-center`}>
                            No hay invitaciones pendientes
                        </ThemedText>
                    </View>
                )}

                <CreateInvitationModal
                    visible={isInviteModalVisible}
                    onClose={handleModalClose}
                    institutionId={institutionId}
                />


                <Pressable
                    onPress={handleModalOpen}
                    style={[
                        {backgroundColor: theme.primary},
                        tw`absolute bottom-6 right-6 rounded-full p-4 shadow-lg`,
                    ]}
                >
                    <IconSymbol name="plus" size={28} color={theme.onPrimary}/>
                </Pressable>
            </View>
        </ThemedView>
    );
}
