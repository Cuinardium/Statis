import React, {useEffect} from "react";
import {View, Pressable, useColorScheme, FlatList} from "react-native";
import tw from "twrnc";
import {useLocalSearchParams, useRouter} from "expo-router";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {ThemedText} from "@/components/shared/ThemedText";
import {useUserTeams} from "@/hooks/teams.hooks";
import {useMatchDetails, useMatchPlayers} from "@/hooks/matches.hooks";
import {Colors} from "@/constants/Colors";
import ThemedMatchRow from "@/components/shared/ThemedMatchRow";
import {useCurrentUser} from "@/hooks/users.hooks";
import {ThemedView} from "@/components/shared/ThemedView";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {useUserRole} from "@/hooks/institution-members.hooks";
import { parseLocalDateTime } from "@/utils/dateUtils";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";
import {TeamMemberItem} from "@/components/teams/TeamMemberItem";
import TeamMemberItemSkeleton from "@/components/shared/ThemedMemberItemSkeleton";

export default function MatchDetailScreen() {
    const router = useRouter();
    const {role: userRole, isLoading: isPendingUserRole} = useUserRole();
    const {institutionId, teamId, matchId} = useLocalSearchParams();
    const {data: user, isPending: isPendingUser} = useCurrentUser();
    const {teams, isPending: isPendingTeams} = useUserTeams();
    const {match, isPending: isPendingMatch} = useMatchDetails(+teamId, +matchId);
    const {matchPlayers, isPending: isPendingMatchPlayers} = useMatchPlayers(+teamId, +matchId);

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    useEffect(() => {
        if (!matchPlayers) return;
        matchPlayers.sort(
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
            }
        );
    }, [matchPlayers]);

    if (isPendingUserRole || isPendingUser || isPendingMatch || isPendingTeams) {
        return (
            <ThemedView style={tw`flex-1 items-center justify-center`}>
                <ThemedText type={"body_01"} >Cargando...</ThemedText>
            </ThemedView>
        );
    }

    const teamName = teams.find((t) => t?.id === match?.teamId)?.name ?? "Desconocido";
    const isAdmin = userRole === "ADMIN" || userRole === "CREATOR";

    function handleEditSummonedPress() {
        router.push({
            pathname: "/match/edit-summoned",
            params: {
                institutionId,
                teamId,
                matchId
            }
        })
    }

    function handleMatchStatisticsPress() {
            router.push({
                pathname: '/(main)/stat/match-stats',
                params: {
                    matchId: matchId as string,
                    teamId: teamId as string,
                    institutionId: institutionId?.toString() || ''
                }
            })
    }

    function handleLoadEventsPress() {
        router.push({
            pathname: '/match/event-load',
            params: {
                institutionId,
                teamId,
                matchId
            }
        })
    }

    return (
        <ThemedView safe={true} style={tw`flex-1 px-6`}>

            <View style={tw`flex-row items-center justify-between py-4`}>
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
                    <View style={tw`flex-row justify-between items-center mb-1 p-1`}>
                        <ThemedText style={tw`my-1`} type={"subtitle"}>
                            Convocados
                        </ThemedText>
                        {
                            isAdmin &&
                            <StatisFilledTextButton
                                text={"Editar lista"}
                                style={tw`py-1 px-2 rounded-lg`}
                                onPress={() => handleEditSummonedPress()}
                            />
                        }
                    </View>

                    {/*TODO: no me convence q no este centrado - entre otras cosas*/}
                    {isPendingMatchPlayers ?
                      (
                        <FlatList
                            data={[1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16]}
                            keyExtractor={(item) => item.toString()}
                            renderItem={() => (
                                <TeamMemberItemSkeleton />
                            )}
                            showsVerticalScrollIndicator={true}
                            style={tw`flex-1`}
                        />
                    )
                      : matchPlayers?.length === 0 ? (
                        <View style={tw`flex-1 items-center justify-center`}>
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
                                <TeamMemberItem
                                    userId={item.userId}
                                    teamRole={item.teamRole}
                                    shirtNumber={item.shirtNumber}
                                    name={item.name}
                                    birthDate={item.birthDate}
                                    teamId={+teamId}
                                    institutionId={+institutionId}
                                />
                            )}
                            showsVerticalScrollIndicator={false}
                            style={tw`flex-1`}
                        />
                    )}

                </ThemedCard>

            </View>

            <StatisFilledTextButton
                text={"Ir a estadísticas del partido"}
                style={tw`my-2`}
                onPress={() => handleMatchStatisticsPress()}
            />

            {
                isAdmin ? (
                    <StatisFilledTextButton
                        text={5 > matchPlayers?.length! ? "Convocá 5 jugadores para cargar eventos" : "Cargar eventos"}
                        style={tw`mb-2`}
                        onPress={() => handleLoadEventsPress()}
                        disabled={5 > matchPlayers?.length!}
                    />
                ) : (
                    <View style={tw`py-3`}/>
                )
            }
        </ThemedView>
    );
}
