import React, {useState} from "react";
import {View, TouchableOpacity, ActivityIndicator, Pressable, useColorScheme} from "react-native";
import tw from "twrnc";
import {InvitationDto} from "@/api/types";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {ThemedConfirmationModal} from "@/components/shared/ThemedConfirmationModal";

interface InvitationCardProps {
    invitation: InvitationDto;
    onAccept?: () => void;
    onDecline?: () => void;
    onCancel?: () => void;
    textToShow: "inviteeEmail" | "institutionName";
    isProcessing: (id: number) => boolean;
}

const InvitationCard: React.FC<InvitationCardProps> = ({
                                                           invitation,
                                                           onAccept,
                                                           onDecline,
                                                           onCancel,
                                                           textToShow,
                                                           isProcessing,
                                                       }) => {
    const text =
        textToShow === "inviteeEmail"
            ? invitation.inviteeEmail
            : textToShow === "institutionName"
                ? invitation.institutionName
                : invitation.id;

    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    const [showDeleteModal, setShowDeleteModal] = useState<boolean>(false);

    return (
        <ThemedCard
            style={tw`p-3 mb-4 flex-row items-center justify-between`}
        >
            <ThemedText type={"subtitle"} style={tw`font-bold ml-1`}>{text}</ThemedText>

            <View style={tw`flex-row items-center`}>
                {onDecline && (
                    <Pressable
                        style={[{backgroundColor: theme.delete}, tw`px-2 py-2 rounded-lg items-center justify-center mr-2`]}
                        onPress={() => onDecline()}
                        disabled={isProcessing(invitation.id)}
                    >
                        {isProcessing(invitation.id) ? (
                            <ActivityIndicator size={20} color={theme.onPrimary}/>
                        ) : (
                            <IconSymbol name="xmark" size={20} color={theme.onPrimary}/>
                        )}
                    </Pressable>
                )}

                {onAccept && (
                    <TouchableOpacity
                        style={[{backgroundColor: theme.primary}, tw`px-2 py-2 rounded-lg items-center justify-center`]}
                        onPress={() => onAccept()}
                        disabled={isProcessing(invitation.id)}
                    >
                        {isProcessing(invitation.id) ? (
                            <ActivityIndicator size="small" color={theme.onPrimary}/>
                        ) : (
                            <IconSymbol name="checkmark" size={20} color={theme.onPrimary}/>
                        )}
                    </TouchableOpacity>
                )}

                {/* Cancel/Delete Button */}
                {onCancel && (
                    <Pressable
                        style={[{backgroundColor: theme.delete}, tw`px-2 py-2 rounded-lg items-center justify-center`]}
                        onPress={() => setShowDeleteModal(true)}
                        disabled={isProcessing(invitation.id)}
                    >
                        {isProcessing(invitation.id) ? (
                            <ActivityIndicator size={20} color={theme.onPrimary}/>
                        ) : (
                            <IconSymbol name="trash" size={20} color={theme.onPrimary}/>
                        )}
                    </Pressable>
                )}
            </View>

            {/* Delete Confirmation Modal */}
            {onCancel &&
                <ThemedConfirmationModal
                    visible={showDeleteModal}
                    title={"¿Estás seguro?"}
                    onRequestClose={() => setShowDeleteModal(false)}
                    onConfirm={() => onCancel()}
                    confirmText={"Eliminar"}
                    confirmVariant={"danger"}
                    message={`Esta acción eliminará la invitacion a ${invitation.inviteeEmail}.`}
                />
            }
        </ThemedCard>
    )
        ;
};

export default InvitationCard;
