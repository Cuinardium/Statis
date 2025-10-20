import React from "react";
import {View, Pressable} from "react-native";
import tw from "twrnc";
import {StatusBar} from "expo-status-bar";
import {useLocalSearchParams, useRouter} from "expo-router";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {ThemedText} from "@/components/shared/ThemedText";
import {useUserTeams} from "@/hooks/teams.hooks";
import {useMatchDetails, useMatchPlayers} from "@/hooks/matches.hooks";
import {Colors} from "@/constants/Colors";
import ThemedButton from "@/components/shared/ThemedButton";
import ThemedMatchRow from "@/components/shared/ThemedMatchRow";
import {useCurrentUser} from "@/hooks/users.hooks";
import {useUserInstitution} from "@/hooks/institutions.hooks";

export default function MatchDetailScreen() {
    const router = useRouter();
    const {teamId, matchId} = useLocalSearchParams();
    const {data: user, isPending: isPendingUser} = useCurrentUser();
    const {teams, isPending: isPendingTeams} = useUserTeams();
    const {match, isPending: isPendingMatch} = useMatchDetails(+teamId, +matchId);
    const {matchPlayers, isPending: isPendingMatchPlayers} = useMatchPlayers(+teamId, +matchId);
    const {institutionId, isPending: isPendingInstitution} = useUserInstitution();

    const colorScheme = "dark";
    const theme = Colors[colorScheme ?? "dark"];

    if (isPendingUser || isPendingMatch || isPendingTeams || isPendingMatchPlayers || isPendingInstitution) {
        return (
            <View style={tw`flex-1 bg-black items-center justify-center`}>
                <ThemedText>Cargando...</ThemedText>
            </View>
        );
    }

    const teamName = teams.find((t) => t?.id === match?.teamId)?.name ?? "Desconocido";

    return (
        <View style={tw`flex-1 bg-black px-6`}>
            <StatusBar style="light"/>

            {/* Header */}
            <View style={tw`flex-row items-center justify-between pt-12 pb-4`}>
                <Pressable onPress={() => router.back()}>
                    <IconSymbol name="chevron.left" color="white" size={28}/>
                </Pressable>
                <ThemedText type="title">Detalle del Partido</ThemedText>
                <View style={tw`w-7`}/> {/* spacer for layout symmetry */}
            </View>

            {/* Content */}
            <View style={tw`flex-1`}>
                <ThemedMatchRow
                    pressable={false}
                    teamId={match?.teamId!}
                    matchId={match?.id!}
                    team={teamName}
                    opponent={match?.opponent!}
                    location={match?.location!}
                    matchDate={new Date(match?.datetime!)}
                    userId={user?.id!}
                />

            </View>

            <ThemedButton
                style={tw`mb-6 items-center`}
                onPress={() => router.push({
                    pathname: '/(main)/input',
                    params: {
                        matchId: matchId as string,
                        teamId: teamId as string,
                        institutionId: institutionId?.toString() || ''
                    }
                })}
            >
                <ThemedText>
                    Cargar informacion de partido
                </ThemedText>
            </ThemedButton>
        </View>
    );
}
