import React from "react";
import {View, Pressable, useColorScheme, FlatList} from "react-native";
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
import {ThemedView} from "@/components/shared/ThemedView";
import {ThemedCard} from "@/components/shared/ThemedCard";
import ThemedPlayerRow from "@/components/shared/ThemedPlayerRow";
import {useUserRole} from "@/hooks/institution-members.hooks";
import { logger } from "@/utils/logger";
import { parseLocalDateTime } from "@/utils/dateUtils";

export default function MatchDetailScreen() {
    const router = useRouter();
    const {role, isLoading: isPendingUserRole} = useUserRole();
    const {institutionId, teamId, matchId} = useLocalSearchParams();
    const {data: user, isPending: isPendingUser} = useCurrentUser();
    const {teams, isPending: isPendingTeams} = useUserTeams();
    const {match, isPending: isPendingMatch} = useMatchDetails(+teamId, +matchId);
    const {matchPlayers, isPending: isPendingMatchPlayers} = useMatchPlayers(+teamId, +matchId);

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    if (isPendingUserRole || isPendingUser || isPendingMatch || isPendingTeams || isPendingMatchPlayers) {
        return (
            <ThemedView style={tw`items-center justify-center`}>
                <ThemedText type={"body_01"} >Cargando...</ThemedText>
            </ThemedView>
        );
    }

    const teamName = teams.find((t) => t?.id === match?.teamId)?.name ?? "Desconocido";
    const isAdmin = role === "ADMIN" || role === "CREATOR";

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
                    institutionId={+institutionId}
                    pressable={false}
                    teamId={match?.teamId!}
                    matchId={match?.id!}
                    team={teamName}
                    opponent={match?.opponent!}
                    location={match?.location!}
                    matchDate={parseLocalDateTime(match?.datetime!)}
                    userId={user?.id!}
                />

                <ThemedCard style={tw`flex-2`}>
                    <View style={tw`flex-row justify-between align-center items-center mb-1 p-1`}>
                        <ThemedText style={tw`my-1`} type={"subtitle"}>
                            Convocados
                        </ThemedText>
                        {isAdmin && <ThemedButton
                            onPress={() => router.push({
                                pathname: "/match/edit-summoned",
                                params: {
                                    institutionId,
                                    teamId,
                                    matchId
                                }
                            })}
                            style={tw`items-center m-0 py-1 px-2`}
                        >
                            <ThemedText style={{color: theme.onPrimary}} type={"body_01_sm"}>
                                Editar lista
                            </ThemedText>
                        </ThemedButton>
                        }
                    </View>

                    {/*TODO: no me convence q no este centrado - entre otras cosas*/}
                    {matchPlayers?.length === 0 ? (
                        <View style={tw`flex-1 items-center align-center justify-center`}>
                            <IconSymbol name="rectangle.3.group" size={64} color={theme.icon} />
                            <ThemedText type={"body_01_sm"}>
                                Aún no hay jugadores convocados
                            </ThemedText>
                            {isAdmin && (
                                <ThemedText type={"body_02"} style={tw`text-center mt-2`}>
                                    Toca “Editar lista” para agregar convocados.
                                </ThemedText>
                            )}
                        </View>
                    ) : (
                        <FlatList
                            data={matchPlayers}
                            keyExtractor={(item) => item.userId.toString()}
                            renderItem={({ item }) => (
                                <ThemedPlayerRow teamId={+teamId} playerId={item.userId} />
                            )}
                            showsVerticalScrollIndicator={true}
                            style={tw`flex-1`}
                        />
                    )}

                </ThemedCard>

            </View>


            <ThemedButton
                style={tw`mb-0 mt-2 items-center`}
                onPress={() => {
                        router.push({
                            pathname: '/(main)/stat/match-stats',
                            params: {
                                matchId: matchId as string,
                                teamId: teamId as string,
                                institutionId: institutionId?.toString() || ''
                            }
                        });
                }}
            >
                <ThemedText type={"body_01"} style={{color: theme.onPrimary}}>
                    Ir a estadísticas del partido
                </ThemedText>
            </ThemedButton>

            {isAdmin && <ThemedButton
                style={tw`mb-6 items-center`}
                onPress={() => {
                        router.push({
                            pathname: '/(main)/input',
                            params: {
                                matchId: matchId as string,
                                teamId: teamId as string,
                                institutionId: institutionId?.toString() || ''
                            }
                        });
                }}
            >
                <ThemedText type={"button"} style={{color: theme.onPrimary}}>
                    Cargar eventos
                </ThemedText>
            </ThemedButton>
            }
            {!isAdmin && <View style={tw`py-3`}/>}
        </ThemedView>
    );
}
