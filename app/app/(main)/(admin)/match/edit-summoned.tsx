import React, {useEffect, useState} from "react";
import {View, Pressable, useColorScheme, FlatList} from "react-native";
import tw from "twrnc";
import {useLocalSearchParams, useRouter} from "expo-router";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {ThemedText} from "@/components/shared/ThemedText";
import {useAssignPlayerToMatch, useMatchPlayers, useRemovePlayerFromMatch} from "@/hooks/matches.hooks";
import {Colors} from "@/constants/Colors";
import {ThemedView} from "@/components/shared/ThemedView";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {useTeamMembers} from "@/hooks/team-members.hooks";
import {TeamMemberDto} from "@/api/types";
import {TeamMemberItem} from "@/components/teams/TeamMemberItem";
import TeamMemberItemSkeleton from "@/components/shared/ThemedMemberItemSkeleton";

export default function MatchEditSummoned() {
    const router = useRouter();

    const [notSummoned, setNotSummoned] = useState<TeamMemberDto[]>([]);

    const {institutionId, teamId, matchId} = useLocalSearchParams();
    const {matchPlayers, isPending: isPendingMatchPlayers} = useMatchPlayers(+teamId, +matchId);
    const {data: teamMembers, isPending: isPendingTeamMembers} = useTeamMembers(+teamId);

    const {mutate: addPlayer} = useAssignPlayerToMatch();
    const {mutate: removePlayer} = useRemovePlayerFromMatch();

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const handleAdd = ((playerId: number) => {
        if (matchPlayers?.length! >= 16) return;
        addPlayer({institutionId: +institutionId, teamId: +teamId, matchId: +matchId, data: {playerId: playerId}});
    });

    const handleRemove = ((playerId: number) => {
        removePlayer({institutionId: +institutionId, teamId: +teamId, matchId: +matchId, playerId: playerId});
    });

    useEffect(() => {
        if (!matchPlayers || !teamMembers) return;

        const summonedList = matchPlayers.map((p) => (p.userId));
        const summonedIds = new Set(summonedList);

        // If you have all players:
        const notSummonedList = teamMembers.filter(p => !summonedIds.has(p.userId));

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

        notSummonedList.sort(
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

        setNotSummoned(notSummonedList);
    }, [matchPlayers, teamMembers]);


    return (
        <ThemedView safe={true} style={tw`flex-1 px-6 mb-1`}>

            <View style={tw`flex-row items-center justify-between py-4`}>
                <Pressable onPress={() => router.back()}>
                    <IconSymbol name="chevron.left" color={theme.onBackground} size={28}/>
                </Pressable>
                <ThemedText type="title">Convocar</ThemedText>
                <View style={tw`w-7`}/>
            </View>


            <ThemedCard style={tw`flex-1 mb-1`}>
                <View style={tw`flex-row justify-between items-center mb-1`}>
                    <ThemedText type={"subtitle"}>
                        {isPendingMatchPlayers ? 'Convocados - Cargando...' : `Convocados - ${matchPlayers?.length}/16`}
                    </ThemedText>
                </View>
                {isPendingMatchPlayers ? (
                    <FlatList
                        data={[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16]}
                        keyExtractor={(item) => item.toString()}
                        renderItem={() => (
                            <TeamMemberItemSkeleton/>
                        )}
                        showsVerticalScrollIndicator={false}
                        style={tw`flex-1`}
                    />
                ) : (
                    <FlatList
                        data={matchPlayers}
                        keyExtractor={(item) => item.userId.toString()}
                        extraData={matchPlayers?.length}
                        renderItem={({item}) => (
                            <TeamMemberItem
                                userId={item.userId}
                                teamRole={item.teamRole}
                                shirtNumber={item.shirtNumber}
                                name={item.name}
                                birthDate={item.birthDate}
                                teamId={+teamId}
                                institutionId={+institutionId}
                                onUnSummon={() => handleRemove(item.userId)}
                            />
                        )}
                        showsVerticalScrollIndicator={false}
                        style={tw`flex-1`}
                    />
                )}
            </ThemedCard>

            <ThemedCard style={tw`flex-1 mt-1`}>
                <View style={tw`flex-row justify-between items-center mb-1`}>
                    <ThemedText type={"subtitle"}>
                        {isPendingTeamMembers ? 'Fuera de lista - Cargando...' : `Fuera de lista - ${notSummoned.length}`}
                    </ThemedText>
                </View>

                {isPendingTeamMembers ? (
                    <FlatList
                        data={[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16]}
                        keyExtractor={(item) => item.toString()}
                        renderItem={() => (
                            <TeamMemberItemSkeleton/>
                        )}
                        showsVerticalScrollIndicator={false}
                        style={tw`flex-1`}
                    />
                ) : (
                    <FlatList
                        data={notSummoned}
                        keyExtractor={(item) => item.userId.toString()}
                        extraData={notSummoned.length}
                        renderItem={({item}) => (
                            <TeamMemberItem
                                userId={item.userId}
                                teamRole={item.teamRole}
                                shirtNumber={item.shirtNumber}
                                name={item.name}
                                birthDate={item.birthDate}
                                teamId={+teamId}
                                institutionId={+institutionId}
                                onSummon={() => handleAdd(item.userId)}
                                disabled={matchPlayers?.length! >= 16}
                            />
                        )}
                        showsVerticalScrollIndicator={false}
                        style={tw`flex-1`}
                    />
                )}
            </ThemedCard>
        </ThemedView>
    );
}
