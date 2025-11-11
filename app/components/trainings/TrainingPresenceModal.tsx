import React, {useMemo} from "react";
import {ScrollView, View, useColorScheme} from "react-native";
import tw from "twrnc";
import {ThemedText} from "@/components/shared/ThemedText";
import {ThemedModal} from "@/components/shared/ThemedModal";
import {Colors} from "@/constants/Colors";
import {useTrainingAbsences, useTrainingMembers} from "@/hooks/training-absences.hooks";
import {useUserInstitution} from "@/hooks/institutions.hooks";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {TeamMemberDto} from "@/api/schemas/team.schemas";

type TrainingPresenceModalProps = {
    visible: boolean;
    onClose: () => void;
    trainingId: number;
    teamIds: number[];
};

export function TrainingPresenceModal({
                                          visible,
                                          onClose,
                                          trainingId,
                                          teamIds,
                                      }: TrainingPresenceModalProps) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "light"];
    const {institutionId} = useUserInstitution();

    const {data: absences, isLoading: isLoadingAbsences} = useTrainingAbsences(
        visible ? trainingId : undefined
    );

    const absenceUserIds = useMemo(() => {
        if (!absences) return new Set<number>();
        return new Set(absences.map((absence) => absence.userId));
    }, [absences]);

    const {
        data: players,
        isLoading: isLoadingPlayers,
        error: playersError,
    } = useTrainingMembers(institutionId, trainingId, teamIds);

    const playersById = useMemo(() => {
        if (!players) return new Map<number, TeamMemberDto>();
        return new Map(players.map((player) => [player.userId, player]));
    }, [players]);

    const totalGoalkeepers = useMemo(() => {
        if (!players) return 0;
        return players.filter((player) => player.teamRole === "GOALKEEPER").length;
    }, [players]);

    const totalFieldPlayers = useMemo(() => {
        if (!players) return 0;
        return players.filter((player) => player.teamRole !== "GOALKEEPER").length;
    }, [players]);

    const absentPlayers: (TeamMemberDto & { reason?: string })[] = useMemo(() => {
        if (!absences) return [];
        return absences.map((absence) => {
            const player = playersById.get(absence.userId);

            if (player) {
                return {
                    ...player,
                    reason: absence.reason,
                };
            }

            return {
                userId: absence.userId,
                teamId: 0,
                shirtNumber: 0,
                teamRole: "PLAYER" as const,
                name: `Jugador ${absence.userId}`,
                birthDate: "",
                url: "",
                reason: absence.reason,
            };
        });
    }, [absences, playersById]);


    const absentGoalkeepers = absentPlayers.filter((player) => player.teamRole === "GOALKEEPER");
    const absentFieldPlayers = absentPlayers.filter((player) => player.teamRole !== "GOALKEEPER");

    const presentGoalkeepersCount = Math.max(totalGoalkeepers - absentGoalkeepers.length, 0);
    const presentFieldPlayersCount = Math.max(totalFieldPlayers - absentFieldPlayers.length, 0);

    const isLoading = isLoadingAbsences || isLoadingPlayers;

    return (
        <ThemedModal visible={visible} onRequestClose={onClose} title="Ausencias">
            {teamIds.length === 0 ? (
                <ThemedText type="body_01">
                    Este entrenamiento no tiene equipos asociados.
                </ThemedText>
            ) : isLoading ? (
                <ThemedText type="body_01">Cargando jugadores...</ThemedText>
            ) : playersError ? (
                <ThemedText type="body_01">
                    Hubo un problema para cargar los jugadores. Intentalo nuevamente.
                </ThemedText>
            ) : (
                <ScrollView style={tw`max-h-96`} showsVerticalScrollIndicator={false} contentContainerStyle={tw`gap-4`}>
                    <View style={tw`mb-2`}>
                        <ThemedText type="body_01" style={tw`font-bold`}>
                            Presentes
                        </ThemedText>
                        <ThemedText type="body_02">
                            Arqueros: {presentGoalkeepersCount} - Jugadores: {presentFieldPlayersCount}
                        </ThemedText>
                    </View>
                    <View style={tw`gap-2`}>
                        <ThemedText type="body_01" style={tw`font-bold`}>
                            Ausentes
                        </ThemedText>
                        <PresenceSection
                            title={`Arqueros (${absentGoalkeepers.length})`}
                            players={absentGoalkeepers}
                            iconName="hands.and.sparkles"
                            iconColor={theme.delete}
                            chipColor={theme.redChipBackground}
                        />
                        <PresenceSection
                            title={`Jugadores de campo (${absentFieldPlayers.length})`}
                            players={absentFieldPlayers}
                            iconName="figure.handball.circle.fill"
                            iconColor={theme.delete}
                            chipColor={theme.redChipBackground}
                        />
                    </View>
                </ScrollView>
            )}
        </ThemedModal>
    );
}

type PresenceSectionProps = {
    title: string;
    players: (TeamMemberDto & { reason?: string })[];
    iconName: Parameters<typeof IconSymbol>[0]["name"];
    iconColor: string;
    chipColor: string;
};

function PresenceSection({
                             title,
                             players,
                             iconName,
                             iconColor,
                             chipColor,
                         }: PresenceSectionProps) {
    return (
        <View style={tw`gap-2`}>
            <ThemedText type="body_02">{title}</ThemedText>
            {players.length === 0 ? (
                <ThemedText type="body_02" style={tw`pl-2`}>No hay jugadores ausentes.</ThemedText>
            ) : (
                <View style={tw`gap-2`}>
                    {players.sort((a,b) => 
                        a.name.localeCompare(b.name)
                    ).map((player) => (
                        <View
                            key={player.userId}
                            style={tw.style(
                                "flex-row items-center justify-between px-4 py-3 rounded-xl",
                                {backgroundColor: chipColor}
                            )}
                        >
                            <View style={tw`flex-row items-center gap-3`}>
                                <IconSymbol name={iconName} size={22} color={iconColor}/>
                                <View>
                                    <ThemedText type="body_01">{player.name}</ThemedText>
                                    {player.reason ? (
                                        <ThemedText type="body_02" style={tw`text-xs text-gray-500`}>
                                            {player.reason}
                                        </ThemedText>
                                    ) : null}
                                </View>
                            </View>
                        </View>
                    ))}
                </View>
            )}
        </View>
    );
}

