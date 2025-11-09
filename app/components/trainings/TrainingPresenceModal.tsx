import React, { useMemo } from "react";
import { ScrollView, View, Pressable } from "react-native";
import tw from "twrnc";
import { useColorScheme } from "react-native";
import { useQuery } from "@tanstack/react-query";

import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedModal } from "@/components/shared/ThemedModal";
import { Colors } from "@/constants/Colors";
import { useTrainingAbsences } from "@/hooks/training-absences.hooks";
import { useUserInstitution } from "@/hooks/institutions.hooks";
import { TeamMembersService } from "@/api/team-members.service";
import { UsersService } from "@/api/users.service";
import { IconSymbol } from "@/components/ui/IconSymbol";
import StatisTextButton from "@/components/buttons/StatisTextButton";

type TrainingPresenceModalProps = {
    visible: boolean;
    onClose: () => void;
    trainingId: number;
    teamIds: number[];
};

type PlayerInfo = {
    userId: number;
    name: string;
    number?: number;
    role: "PLAYER" | "GOALKEEPER" | string;
};

export function TrainingPresenceModal({
    visible,
    onClose,
    trainingId,
    teamIds,
}: TrainingPresenceModalProps) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "light"];
    const { institutionId } = useUserInstitution();

    const { data: absences, isLoading: isLoadingAbsences } = useTrainingAbsences(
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
    } = useQuery({
        queryKey: ["training-presence-modal", institutionId, trainingId, teamIds.sort().join(",")],
        enabled: visible && Boolean(institutionId) && Boolean(trainingId) && teamIds.length > 0,
        queryFn: async (): Promise<PlayerInfo[]> => {
            if (!institutionId) {
                throw new Error("Falta el ID de la institución");
            }

            const membersPerTeam = await Promise.all(
                teamIds.map(async (teamId) => {
                    const members = await TeamMembersService.getTeamMembers(institutionId, teamId);
                    return members.map((member) => ({
                        userId: member.userId,
                        role: member.teamRole,
                        number: member.shirtNumber,
                    }));
                })
            );

            const flattened = membersPerTeam.flat();
            const uniqueMembers = new Map<number, PlayerInfo>();

            for (const member of flattened) {
                if (!uniqueMembers.has(member.userId)) {
                    try {
                        const user = await UsersService.getUser(member.userId);
                        uniqueMembers.set(member.userId, {
                            userId: member.userId,
                            name: user.name ?? `Jugador #${member.number ?? ""}`,
                            number: member.number,
                            role: member.role,
                        });
                    } catch {
                        uniqueMembers.set(member.userId, {
                            userId: member.userId,
                            name: `Jugador #${member.number ?? ""}`,
                            number: member.number,
                            role: member.role,
                        });
                    }
                }
            }

            return Array.from(uniqueMembers.values());
        },
    });

    const playersById = useMemo(() => {
        if (!players) return new Map<number, PlayerInfo>();
        return new Map(players.map((player) => [player.userId, player]));
    }, [players]);

    const totalGoalkeepers = useMemo(() => {
        if (!players) return 0;
        return players.filter((player) => player.role === "GOALKEEPER").length;
    }, [players]);

    const totalFieldPlayers = useMemo(() => {
        if (!players) return 0;
        return players.filter((player) => player.role !== "GOALKEEPER").length;
    }, [players]);

    const absentPlayers = useMemo(() => {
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
                name: `Jugador ${absence.userId}`,
                role: "PLAYER",
                reason: absence.reason,
            };
        });
    }, [absences, playersById]);

    const absentGoalkeepers = absentPlayers.filter((player) => player.role === "GOALKEEPER");
    const absentFieldPlayers = absentPlayers.filter((player) => player.role !== "GOALKEEPER");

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
                            Arqueros: {presentGoalkeepersCount} · Jugadores: {presentFieldPlayersCount}
                        </ThemedText>
                    </View>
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
                </ScrollView>
                )}
            <View style={tw`flex-row justify-end mt-4`}>
                <StatisTextButton text="Cerrar" onPress={onClose} />
            </View>
        </ThemedModal>
    );
}

type PresenceSectionProps = {
    title: string;
    players: (PlayerInfo & { reason?: string })[];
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
        <View style={tw`gap-3`}>
            <ThemedText type="subtitle">{title}</ThemedText>
            {players.length === 0 ? (
                <ThemedText type="body_02">No hay jugadores ausentes.</ThemedText>
            ) : (
                <View style={tw`gap-3`}>
                    {players.map((player) => (
                        <View
                            key={player.userId}
                            style={tw.style(
                                "flex-row items-center justify-between px-4 py-3 rounded-xl",
                                { backgroundColor: chipColor }
                            )}
                        >
                            <View style={tw`flex-row items-center gap-3`}>
                                <IconSymbol name={iconName} size={22} color={iconColor} />
                                <View>
                                    <ThemedText type="body_01">{player.name}</ThemedText>
                                    {player.number ? (
                                        <ThemedText type="body_02">
                                            #{player.number.toString().padStart(2, "0")}
                                        </ThemedText>
                                    ) : null}
                                    {player.reason ? (
                                        <ThemedText type="body_02" style={tw`text-xs text-gray-500`}>
                                            {player.reason}
                                        </ThemedText>
                                    ) : null}
                                </View>
                            </View>
                            <ThemedText type="body_02" style={tw`text-xs uppercase text-gray-500`}>
                                {player.role === "GOALKEEPER" ? "Arquero" : "Jugador"}
                            </ThemedText>
                        </View>
                    ))}
                </View>
            )}
        </View>
    );
}

