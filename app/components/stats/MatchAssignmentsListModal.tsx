import React from "react";
import {
    View,
    FlatList,
    ActivityIndicator, Pressable, useColorScheme,
} from "react-native";
import tw from "twrnc";
import {ThemedText} from "@/components/shared/ThemedText";
import {useMatchPlayers} from "@/hooks/matches.hooks";
import {Colors} from "@/constants/Colors";
import {ThemedModal} from "@/components/shared/ThemedModal";

interface MatchAssignmentsListModalProps {
    visible: boolean;
    onClose: () => void;
    matchId: number;
    teamId: number;
    onAssignmentPress?: (playerId: number) => void;
}

interface AssignmentRowProps {
    assignment: {
        userId: number;
        shirtNumber: number;
        name: string;
        birthDate: string;
        teamRole: "PLAYER" | "GOALKEEPER";
    };
    onAssignmentPress: (playerId: number) => void;
}

const AssignmentRow: React.FC<AssignmentRowProps> = ({
                                                         assignment,
                                                         onAssignmentPress,
                                                     }) => {
    const getRoleText = (role: string) => {
        switch (role) {
            case "PLAYER":
                return "Jugador";
            case "GOALKEEPER":
                return "Arquero";
            default:
                return role;
        }
    };

    const getRoleColor = (role: string) => {
        switch (role) {
            case "PLAYER":
                return theme.greenChipBackground;
            case "GOALKEEPER":
                return theme.blueChipBackground;
        }
    };
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    return (
        <Pressable
            onPress={() => onAssignmentPress(assignment.userId)}
            style={[{backgroundColor: theme.card, borderColor: theme.inputBorder}, tw`p-4 rounded-lg mb-3`]}
        >
            <View style={tw`flex-row items-center justify-between`}>
                <View style={tw`flex-1`}>
                    <View style={tw`flex-row items-center`}>
                        <ThemedText type={"body_01_sm"}>
                            {assignment.name}
                        </ThemedText>
                    </View>
                    <View style={tw`flex-row items-center mt-1`}>
                        <ThemedText type={"body_01_sm"}>
                            #{assignment.shirtNumber}
                        </ThemedText>
                        <View
                            style={[{backgroundColor: getRoleColor(assignment.teamRole)}, tw`rounded-lg ml-1`]}
                        >
                            <ThemedText type={"body_01_sm"} style={tw`mx-2`}>
                                {getRoleText(assignment.teamRole)}
                            </ThemedText>
                        </View>
                    </View>
                </View>
                <ThemedText type={"body_01"}>
                    Ver estadísticas
                </ThemedText>
            </View>
        </Pressable>
    );
};

export const MatchAssignmentsListModal: React.FC<
    MatchAssignmentsListModalProps
> = ({visible, onClose, matchId, teamId, onAssignmentPress}) => {
    const {matchPlayers: assignments, isPending: isLoading} = useMatchPlayers(
        teamId,
        matchId,
    );
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    const handleAssignmentPress = (playerId: number) => {
        onClose();
        // Navigate to assignment stats - this will be handled by the parent component
        setTimeout(() => {
            // Use setTimeout to ensure modal closes before navigation
            onAssignmentPress?.(playerId);
        }, 100);
    };


    let sortedAssignments = assignments?.sort(
        (a, b) =>
        {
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
        }
    );

    return (
        <ThemedModal
            title={"Jugadores del Partido"}
            visible={visible}
            onRequestClose={onClose}
        >
            {/* Content */}
            <View style={tw`max-h-70`}>
                {isLoading ? (
                    <View style={tw`justify-center items-center py-8`}>
                        <ActivityIndicator size="large" color={theme.icon}/>
                        <ThemedText type={"body_01"} style={tw`mt-4`}>
                            Cargando jugadores...
                        </ThemedText>
                    </View>
                ) : sortedAssignments && sortedAssignments.length > 0 ? (
                    <FlatList
                        data={sortedAssignments}
                        keyExtractor={(item) => item.userId.toString()}
                        renderItem={({item}) => (
                            <AssignmentRow
                                assignment={item}
                                onAssignmentPress={handleAssignmentPress}
                            />
                        )}
                        showsVerticalScrollIndicator={false}
                        contentContainerStyle={tw`pb-4`}
                        removeClippedSubviews={false}
                        nestedScrollEnabled
                    />
                ) : (
                    <View style={tw`justify-center items-center py-8`}>
                        <ThemedText type={"body_02"} style={tw`text-center`}>
                            No hay jugadores asignados a este partido
                        </ThemedText>
                    </View>
                )}
            </View>
        </ThemedModal>
    );
};
