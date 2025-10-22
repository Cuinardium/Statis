import React, {useCallback, useEffect, useState} from "react";
import {View, Pressable, useColorScheme, FlatList} from "react-native";
import tw from "twrnc";
import {useLocalSearchParams, useRouter} from "expo-router";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {ThemedText} from "@/components/shared/ThemedText";
import {useMatchPlayers} from "@/hooks/matches.hooks";
import {Colors} from "@/constants/Colors";
import ThemedButton from "@/components/shared/ThemedButton";
import {ThemedView} from "@/components/shared/ThemedView";
import {ThemedCard} from "@/components/shared/ThemedCard";
import ThemedPlayerRow from "@/components/shared/ThemedPlayerRow";
import {useTeamMembers} from "@/hooks/team-members.hooks";

export default function MatchEditSummoned() {
    const router = useRouter();

    const [summoned, setSummoned] = useState<{playerId:number}[]>([]);
    const [notSummoned, setNotSummoned] = useState<{playerId:number}[]>([]);

    const {teamId, matchId} = useLocalSearchParams();
    const {matchPlayers, isPending: isPendingMatchPlayers} = useMatchPlayers(+teamId, +matchId);
    const {data: teamMembers, isPending: isPendingTeamMembers} = useTeamMembers(+teamId);

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const handleAdd = useCallback((playerId: number) => {
        if (summoned.length >= 16) return;
        setNotSummoned(prev => prev.filter(p => p.playerId !== playerId));
        setSummoned(prev => [...prev, { playerId }]);
    }, [summoned.length]);

    const handleRemove = useCallback((playerId: number) => {
        setSummoned(prev => prev.filter(p => p.playerId !== playerId));
        setNotSummoned(prev => [...prev, { playerId }]);
    }, []);


    useEffect(() => {
        if (!matchPlayers || !teamMembers) return;

        const summonedList = matchPlayers.map((p) => ({ playerId: p.userId }));
        const summonedIds = new Set(summonedList.map(p => p.playerId));

        // If you have all players:
        const notSummonedList = teamMembers
            .filter(p => !summonedIds.has(p.userId))
            .map(p => ({ playerId: p.userId }));

        setSummoned(summonedList);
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
        <ThemedView style={tw`px-6`}>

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
                        {`Convocados ${summoned.length}/16`}
                    </ThemedText>
                </View>
                <FlatList
                    data={summoned}
                    keyExtractor={(item) => item.playerId.toString()}
                    extraData={summoned.length}
                    renderItem={({ item }) => (
                        <ThemedPlayerRow
                            icon={"clear"}
                            iconColor={theme.error}
                            iconBackgroundColor={theme.redChipBackground}
                            onPress={() => handleRemove(item.playerId)}
                            teamId={+teamId}
                            playerId={item.playerId!}
                        />
                    )}
                    showsVerticalScrollIndicator={true}
                    style={tw`flex-1`}
                />

            </ThemedCard>

            <ThemedCard style={tw`flex-1 mt-1`}>
                <View style={tw`flex-row justify-between align-center items-center mb-1`}>
                    <ThemedText type={"subtitle"}>
                        {`Fuera de lista ${notSummoned.length}`}
                    </ThemedText>
                </View>
                <FlatList
                    data={notSummoned}
                    keyExtractor={(item) => item.playerId.toString()}
                    extraData={notSummoned.length}
                    renderItem={({ item }) => (
                        <ThemedPlayerRow
                            icon={"arrow-upward"}
                            iconColor={theme.primary}
                            iconBackgroundColor={theme.greenChipBackground}
                            onPress={() => handleAdd(item.playerId)}
                            disabled={summoned.length === 16}
                            teamId={+teamId}
                            playerId={item.playerId!}
                        />
                    )}
                    showsVerticalScrollIndicator={true}
                    style={tw`flex-1`}
                />

            </ThemedCard>



            <ThemedButton
                style={tw`mb-6 items-center`}
                onPress={() => console.log(`Summoned: ${summoned}\nNOT Summoned ${notSummoned}`)}
            >
                <ThemedText style={{color: theme.onPrimary}} type={"defaultSemiBold"}>
                    Confirmar lista
                </ThemedText>
            </ThemedButton>
        </ThemedView>
    );
}
