import React from "react";
import {View, Pressable, useColorScheme} from "react-native";
import tw from "twrnc";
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
import {useMatchEvents} from "@/hooks/events.hooks";
import {ThemedView} from "@/components/shared/ThemedView";

export default function MatchDetailScreen() {
    const router = useRouter();
    const {teamId, matchId} = useLocalSearchParams();
    const {data: user, isPending: isPendingUser} = useCurrentUser();
    const {teams, isPending: isPendingTeams} = useUserTeams();
    const {match, isPending: isPendingMatch} = useMatchDetails(+teamId, +matchId);
    const {matchPlayers, isPending: isPendingMatchPlayers} = useMatchPlayers(+teamId, +matchId);
    const {institutionId, isPending: isPendingInstitution} = useUserInstitution();
    const {events, isPending: isPendingEvents} = useMatchEvents(
        institutionId || 0,
        +teamId,
        +matchId
    );

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    if (isPendingUser || isPendingMatch || isPendingTeams || isPendingMatchPlayers || isPendingInstitution || isPendingEvents) {
        return (
            <ThemedView style={tw`items-center justify-center`}>
                <ThemedText>Cargando...</ThemedText>
            </ThemedView>
        );
    }

    const teamName = teams.find((t) => t?.id === match?.teamId)?.name ?? "Desconocido";
    const hasEvents = events && events.length > 0;

    return (
        <ThemedView style={tw`px-6`}>

            <View style={tw`flex-row items-center justify-between pt-12 pb-4`}>
                <Pressable onPress={() => router.back()}>
                    <IconSymbol name="chevron.left" color={theme.onBackground} size={28}/>
                </Pressable>
                <ThemedText type="title">Detalle del Partido</ThemedText>
                <View style={tw`w-7`}/>
            </View>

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
                onPress={() => {
                    if (hasEvents) {
                        router.push({
                            pathname: '/(main)/stats',
                            params: {
                                matchId: matchId as string,
                                teamId: teamId as string,
                                institutionId: institutionId?.toString() || ''
                            }
                        });
                    } else {
                        router.push({
                            pathname: '/(main)/input',
                            params: {
                                matchId: matchId as string,
                                teamId: teamId as string,
                                institutionId: institutionId?.toString() || ''
                            }
                        });
                    }
                }}
            >
                <ThemedText style={{color: theme.onPrimary}}>
                    {hasEvents ? 'Estadísticas de partido' : 'Cargar información de partido'}
                </ThemedText>
            </ThemedButton>
        </ThemedView>
    );
}
