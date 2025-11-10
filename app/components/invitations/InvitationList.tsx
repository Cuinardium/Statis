import React, {useState} from "react";
import {View, FlatList, ActivityIndicator, useColorScheme} from "react-native";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import {InvitationDto} from "@/api/types";
import InvitationCard from "../invitations/InvitationCard";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {Colors} from "@/constants/Colors";
import {ThemedText} from "@/components/shared/ThemedText";
import {IconSymbol} from "@/components/ui/IconSymbol";

interface InvitationListProps {
    invitations: InvitationDto[];
    onAccept?: (invitationId: number) => void;
    onDecline?: (invitationId: number) => void;
    onCancel?: (invitationId: number) => void;
    textToShow: "inviteeEmail" | "institutionName";
    isLoading?: boolean;
    error?: string | null;
    synchronousUpdate?: boolean;
}

const InvitationList: React.FC<InvitationListProps> = ({
                                                           invitations,
                                                           onAccept,
                                                           onDecline,
                                                           onCancel,
                                                           textToShow,
                                                           isLoading = false,
                                                           error = null,
                                                           synchronousUpdate = true
                                                       }) => {
    const handleAccept = (id: number) => {
        setProssesing((prev) => [id, ...prev]);

        onAccept?.(id);
        setProssesing((prev) => prev.filter((institutionId) => institutionId === id))

    };

    const handleDecline = (id: number) => {
        setProssesing((prev) => [id, ...prev]);

        onDecline?.(id);
        setProssesing((prev) => prev.filter((institutionId) => institutionId === id))

    };

    const handleCancel = (id: number) => {
        setProssesing((prev) => [id, ...prev]);
        onCancel?.(id);
        setProssesing((prev) => prev.filter((institutionId) => institutionId === id))
    };

    const [prossesing, setProssesing] = useState<number[]>([]);

    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    if (isLoading) {
        return (
            <ThemedCard
                style={tw`p-8 items-center justify-center`}
            >
                <ActivityIndicator size="large" color={theme.primary}/>
                <ThemedText type={"body_01"} style={tw`mt-3`}>Cargando invitaciones...</ThemedText>
            </ThemedCard>
        );
    }

    if (error) {
        return (
            <ThemedCard
                style={[{
                    backgroundColor: theme.redChipBackground,
                    borderColor: theme.error
                }, tw`p-8 items-center justify-center border`]}
            >
                <IconSymbol name='exclamationmark.circle.fill' size={24} color={theme.error}/>
                <ThemedText type={"error"} style={tw`mt-2 text-center`}>Error: {error}</ThemedText>
            </ThemedCard>
        );
    }

    if (invitations.length === 0) {
        return (
            <ThemedCard
                style={tw`p-8 items-center justify-center`}
            >
                <View style={[{backgroundColor: theme.playerBackground}, tw` p-4 rounded-full mb-4`]}>
                    <IconSymbol name="envelope.fill" size={32} color={theme.icon}/>
                </View>
                <ThemedText type={"subtitle"} style={tw`text-center mb-2`}>
                    No tenes invitaciones pendientes
                </ThemedText>
                <ThemedText type={"body_02"} style={tw`text-center`}>
                    Podes crear una nueva institución presionando el botón
                </ThemedText>
            </ThemedCard>
        );
    }

    return (
        <View style={tw`w-full`}>
            <FlatList
                data={invitations}
                keyExtractor={(item) => item.id.toString()}
                showsVerticalScrollIndicator={true}
                renderItem={({item}) => (
                    <InvitationCard
                        invitation={item}
                        onAccept={onAccept ? () => handleAccept(item.id) : undefined}
                        onDecline={onDecline ? () => handleDecline(item.id) : undefined}
                        onCancel={onCancel ? () => handleCancel(item.id) : undefined}
                        textToShow={textToShow}
                        isProcessing={(id: number) => (synchronousUpdate && prossesing.length !== 0) || prossesing.some((institutionId) => institutionId===id)}
                    />
                )}
            />
        </View>
    );
};

export default InvitationList;
