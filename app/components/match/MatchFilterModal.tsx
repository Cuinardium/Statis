import React from "react";
import { View, Pressable, useColorScheme } from "react-native";
import tw from "twrnc";
import { ThemedModal } from "@/components/shared/ThemedModal";
import { ThemedText } from "@/components/shared/ThemedText";
import { Colors } from "@/constants/Colors";

export type MatchTimeFilter = "past" | "future" | null;
export type MatchTeamFilter = number[];

interface MatchFilterModalProps {
    visible: boolean;
    timeFilter: MatchTimeFilter;
    teamFilter: MatchTeamFilter;
    teams: { id: number; name: string }[];
    onTimeFilterChange: (filter: MatchTimeFilter) => void;
    onTeamFilterChange: (teamIds: MatchTeamFilter) => void;
    onRequestClose: () => void;
}

export const MatchFilterModal: React.FC<MatchFilterModalProps> = ({
                                                                      visible,
                                                                      timeFilter,
                                                                      teamFilter,
                                                                      teams,
                                                                      onTimeFilterChange,
                                                                      onTeamFilterChange,
                                                                      onRequestClose,
                                                                  }) => {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const getColor = (selected: boolean) =>
        selected ? theme.greenChipBackground : theme.card;
    const getTextType = (selected: boolean) =>
        selected ? "body_01_sm" : "body_01";

    const handleTimePress = (opt: MatchTimeFilter) => {
        onTimeFilterChange(timeFilter === opt ? null : opt);
    };

    const handleTeamPress = (teamId: number) => {
        const updated =
            teamFilter.includes(teamId)
                ? teamFilter.filter((id) => id !== teamId)
                : [...teamFilter, teamId];
        onTeamFilterChange(updated);
    };

    return (
        <ThemedModal
            title={"Filtrar Partidos"}
            visible={visible}
            onRequestClose={onRequestClose}
        >
            {/* Time Filter */}
            <ThemedText type={"body_02"} style={tw`mb-2`}>
                Mostrar:
            </ThemedText>
            <View style={tw`mb-4`}>
                {(["future", "past"] as MatchTimeFilter[]).map((opt) => (
                    <Pressable
                        key={opt}
                        onPress={() => handleTimePress(opt)}
                        style={[
                            { backgroundColor: getColor(timeFilter === opt) },
                            tw`flex-row items-center py-3 px-4 rounded-lg mb-2`,
                        ]}
                    >
                        <ThemedText type={getTextType(timeFilter === opt)}>
                            {opt === "future" ? "Próximos partidos" : "Partidos pasados"}
                        </ThemedText>
                    </Pressable>
                ))}
            </View>

            {/* Team Filter */}
            <ThemedText type={"body_02"} style={tw`mb-2`}>
                Equipos:
            </ThemedText>
            <View>
                {teams.map((team) => {
                    const selected = teamFilter.includes(team.id);
                    return (
                        <Pressable
                            key={team.id}
                            onPress={() => handleTeamPress(team.id)}
                            style={[
                                { backgroundColor: getColor(selected) },
                                tw`flex-row items-center py-3 px-4 rounded-lg mb-2`,
                            ]}
                        >
                            <ThemedText type={getTextType(selected)}>{team.name}</ThemedText>
                        </Pressable>
                    );
                })}
            </View>
        </ThemedModal>
    );
};
