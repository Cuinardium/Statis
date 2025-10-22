import React, {useEffect, useState} from "react";
import {View, Pressable, useColorScheme, FlatList} from "react-native";
import tw from "twrnc";
import {useLocalSearchParams, useRouter} from "expo-router";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {ThemedText} from "@/components/shared/ThemedText";
import {useAssignPlayerToMatch, useMatchPlayers, useRemovePlayerFromMatch} from "@/hooks/matches.hooks";
import {Colors} from "@/constants/Colors";
import ThemedButton from "@/components/shared/ThemedButton";
import {ThemedView} from "@/components/shared/ThemedView";
import {ThemedCard} from "@/components/shared/ThemedCard";
import ThemedPlayerRow from "@/components/shared/ThemedPlayerRow";
import {useTeamMembers} from "@/hooks/team-members.hooks";

export default function MatchEditSummoned() {
    const router = useRouter();

    const [notSummoned, setNotSummoned] = useState<number[]>([]);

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
        const notSummonedList = teamMembers
            .filter(p => !summonedIds.has(p.userId))
            .map(p => (p.userId));

        setNotSummoned(notSummonedList);
    }, [matchPlayers, teamMembers]);


    if (isPendingTeamMembers || isPendingMatchPlayers) {
        return (
            <ThemedView style={tw`items-center justify-center`}>
                <ThemedText>Cargando...</ThemedText>
            </ThemedView>
        );
    }

    return (
        <ThemedView style={tw`px-6 pb-6`}>

            <View style={tw`flex-row items-center justify-between pt-12 pb-4`}>
                <Pressable onPress={() => router.back()}>
                    <IconSymbol name="chevron.left" color={theme.onBackground} size={28}/>
                </Pressable>
                <ThemedText type="title">Convocar</ThemedText>
                <View style={tw`w-7`}/>
            </View>


            <ThemedCard style={tw`flex-1 mb-1`}>
                <View style={tw`flex-row justify-between align-center items-center mb-1`}>
                    <ThemedText type={"subtitle"}>
                        {`Convocados - ${matchPlayers?.length}/16`}
                    </ThemedText>
                </View>
                <FlatList
                    data={matchPlayers}
                    keyExtractor={(item) => item.userId.toString()}
                    extraData={matchPlayers?.length}
                    renderItem={({ item }) => (
                        <ThemedPlayerRow
                            icon={"clear"}
                            iconColor={theme.error}
                            iconBackgroundColor={theme.redChipBackground}
                            onPress={() => handleRemove(item.userId)}
                            teamId={+teamId}
                            playerId={item.userId}
                        />
                    )}
                    showsVerticalScrollIndicator={true}
                    style={tw`flex-1`}
                />

            </ThemedCard>

            <ThemedCard style={tw`flex-1 mt-1`}>
                <View style={tw`flex-row justify-between align-center items-center mb-1`}>
                    <ThemedText type={"subtitle"}>
                        {`Fuera de lista - ${notSummoned.length}`}
                    </ThemedText>
                </View>

                <FlatList
                    data={notSummoned}
                    keyExtractor={(item) => item.toString()}
                    extraData={notSummoned.length}
                    renderItem={({ item }) => (
                        <ThemedPlayerRow
                            icon={"arrow-upward"}
                            iconColor={theme.primary}
                            iconBackgroundColor={theme.greenChipBackground}
                            onPress={() => handleAdd(item)}
                            disabled={notSummoned.length >= 16}
                            teamId={+teamId}
                            playerId={item}
                        />
                    )}
                    showsVerticalScrollIndicator={true}
                    style={tw`flex-1`}
                />

            </ThemedCard>
        </ThemedView>
    );
}
