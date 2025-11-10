import React from 'react';
import {View, Modal, FlatList, TouchableOpacity, ActivityIndicator, Pressable, useColorScheme} from 'react-native';
import tw from 'twrnc';
import {ThemedText} from '@/components/shared/ThemedText';
import {useTeamMembers} from '@/hooks/team-members.hooks';
import {IconSymbol} from '@/components/ui/IconSymbol';
import {Colors} from "@/constants/Colors";
import {ThemedModal} from "@/components/shared/ThemedModal";
import theme from "tailwindcss/defaultTheme";

interface TeamMembersListModalProps {
    visible: boolean;
    onClose: () => void;
    teamId: number;
    institutionId: number;
    teamName: string;
    onMemberPress?: (memberId: number) => void;
}

interface MemberRowProps {
    userId: number;
    shirtNumber: number;
    name: string;
    birthDate: string;
    teamRole: 'PLAYER' | 'GOALKEEPER';
    onMemberPress: (memberId: number) => void;
}

const MemberRow: React.FC<MemberRowProps> = ({
                                                 userId,
                                                 shirtNumber,
                                                 name,
                                                 birthDate,
                                                 teamRole,
                                                 onMemberPress
                                             }) => {
    const getRoleText = (role: string) => {
        switch (role) {
            case 'PLAYER':
                return 'Jugador';
            case 'GOALKEEPER':
                return 'Arquero';
            default:
                return role;
        }
    };
    const getRoleColor = (role: string) => {
        switch (role) {
            case "PLAYER":
                return theme.greenChipBackground
            case "GOALKEEPER":
                return theme.blueChipBackground
            default:
                return "text-primary";
        }
    };
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <Pressable
            onPress={() => onMemberPress(userId)}
            style={[{backgroundColor: theme.card}, tw`p-4 rounded-lg mb-3`]}
        >
            <View style={tw`flex-row items-center justify-between`}>
                <View style={tw`flex-1`}>
                    <View style={tw`flex-row items-center`}>
                        <ThemedText type={"body_01"}>
                            {name}
                        </ThemedText>
                    </View>
                    <View style={tw`flex-row items-center mt-1`}>
                        <ThemedText type={"body_01"} style={tw`text-primary font-bold text-sm`}>
                            #{shirtNumber}
                        </ThemedText>
                        <View
                            style={[{backgroundColor: getRoleColor(teamRole)}, tw`rounded-lg ml-1`]}
                        >
                            <ThemedText type={"body_01_sm"} style={tw`mx-2`}>
                                {getRoleText(teamRole)}
                            </ThemedText>
                        </View>
                    </View>
                </View>
                <ThemedText type={"body_01"}>
                    Ver Estadísticas
                </ThemedText>
            </View>
        </Pressable>
    );
};

export const TeamMembersListModal: React.FC<TeamMembersListModalProps> = ({
                                                                              visible,
                                                                              onClose,
                                                                              teamId,
                                                                              teamName,
                                                                              onMemberPress
                                                                          }) => {
    const {data: members, isLoading, error} = useTeamMembers(teamId);

    const handleMemberPress = (memberId: number) => {
        onClose();
        // Navigate to member stats - this will be handled by the parent component
        setTimeout(() => {
            // Use setTimeout to ensure modal closes before navigation
            onMemberPress?.(memberId);
        }, 100);
    };

    const sortedMembers = members?.sort(
        (a, b) => {
            const roleOrder = {GOALKEEPER: 0, PLAYER: 1};
            let comparison = roleOrder[a.teamRole as keyof typeof roleOrder] -
                roleOrder[b.teamRole as keyof typeof roleOrder];
            if (comparison === 0) {
                comparison = a.shirtNumber - b.shirtNumber;
            }
            if (comparison === 0) {
                comparison = a.name.localeCompare(b.name);
            }
            return comparison;
        });

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <ThemedModal
            title={`Miembros - ${teamName}`}
            visible={visible}
            onRequestClose={onClose}
        >

            {/* Content */}
            <View style={tw`max-h-70 overflow-hidden`}>
                {isLoading ? (
                    <View style={tw`justify-center items-center py-4`}>
                        <ActivityIndicator size="large" color={theme.primary}/>
                        <ThemedText type={"body_02"} style={tw`mt-4`}>
                            Cargando miembros...
                        </ThemedText>
                    </View>
                ) : error ? (
                    <View style={tw`justify-center items-center py-10`}>
                        <ThemedText type={"body_02"} style={tw`text-center`}>
                            Error al cargar los partidos
                        </ThemedText>
                    </View>
                ) : sortedMembers && sortedMembers.length > 0 ? (
                    <FlatList
                        data={sortedMembers}
                        keyExtractor={(item) => item.userId.toString()}
                        renderItem={({item}) => (
                            <MemberRow
                                userId={item.userId}
                                name={item.name}
                                birthDate={item.birthDate}
                                shirtNumber={item.shirtNumber}
                                teamRole={item.teamRole}
                                onMemberPress={handleMemberPress}
                            />
                        )}
                        showsVerticalScrollIndicator={false}
                        contentContainerStyle={tw`pb-4`}
                        removeClippedSubviews={false}
                        nestedScrollEnabled
                    />
                ) : (
                    <View style={tw`justify-center items-center py-10`}>
                        <ThemedText type={"body_02"} style={tw`text-center`}>
                            No hay miembros en este equipo
                        </ThemedText>
                    </View>
                )}
            </View>
        </ThemedModal>
    );
};
