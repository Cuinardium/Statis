import React from 'react';
import { useRouter } from "expo-router";
import {View, Text, Pressable, FlatList} from 'react-native';
import tw from 'twrnc';
import { StatusBar } from 'expo-status-bar';
import {IconSymbol} from "@/components/ui/IconSymbol";
import ThemedMatchRow from "@/components/shared/ThemedMatchRow";
import {useUserRole} from "@/hooks/institution-members.hooks";
import {useMatchPlayers, useUserMatches} from "@/hooks/matches.hooks";
import {useUserTeams} from "@/hooks/teams.hooks";
import {useCurrentUser} from "@/hooks/users.hooks";
import {ThemedText} from "@/components/shared/ThemedText";

export default function MatchesScreen() {
    const router = useRouter();
    const {role, isLoading} = useUserRole();
    const {teams, isPending: isPendingTeams, error} = useUserTeams();
    const {matches, isPending: isPendingMatches} = useUserMatches();
    const {data: user, isPending: isPendingUser} = useCurrentUser();

    type Match = {
        id: number;
        opponent: string;
        datetime: string;
        location: string;
        teamId: number;
        url: string;
    };

    function splitMatchesByDate(matches: Match[] = []) {
        const todayMidnight = new Date();
        todayMidnight.setHours(0, 0, 0, 0);

        const past: Match[] = [];
        const future: Match[] = [];

        for (const match of matches) {
            const matchDate = new Date(match.datetime);
            if (matchDate > todayMidnight) {
                future.push(match);
            } else {
                past.push(match);
            }
        }

        // Optional: sort
        past.sort((a, b) => new Date(b.datetime).getTime() - new Date(a.datetime).getTime());
        future.sort((a, b) => new Date(a.datetime).getTime() - new Date(b.datetime).getTime());

        return { past, future };
    }


    if(isPendingMatches || isPendingTeams || isPendingUser) {
        return (
            <View style={tw`flex-1 bg-black items-center justify-center`}>
                <ThemedText>Cargando...</ThemedText>
            </View>
        );
    }

    const {past: pastMatches, future: futureMatches} = splitMatchesByDate(matches);

    return (
    <View style={tw`flex-1 bg-black`}>
        <StatusBar style="light"/>
        <View style={tw`flex-2`}>
            <View style={tw`flex-row items-center justify-between px-6 pb-2 pt-12`}>
                <Text style={tw`text-white text-2xl font-bold mb-2`}>
                    Próximamente
                </Text>
                {/*TODO: add action on filter*/}
                <Pressable onPress={() => console.log("Filter pressed")}>
                    <IconSymbol size={28} name="line.3.horizontal.decrease" color={"gray"} />
                </Pressable>
            </View>
            <FlatList
                data={futureMatches}
                keyExtractor={(item) => item.id.toString()}
                renderItem={({ item }) => (
                    <ThemedMatchRow
                        teamId={item.teamId}
                        matchId={item.id}
                        team={`${teams.find((t) => t?.id === item.teamId)?.name}`}
                        opponent={item.opponent}
                        location={item.location}
                        matchDate={new Date(item.datetime)}
                        userId={user?.id!}
                        />
                )}
                showsVerticalScrollIndicator={true}
                contentContainerStyle={tw`px-6 pb-6`}
            />
        </View>

        <View style={tw`flex-2 border-t border-gray-800`}>
            <View style={tw`flex-row justify-between px-6 pb-6 pt-6`}>
                <Text style={tw`text-white text-2xl font-bold mb-2`}>
                    Pasados
                </Text>
                {/*TODO: add action on filter*/}
                <Pressable onPress={() => console.log("Filter pressed")}>
                    <IconSymbol size={28} name="line.3.horizontal.decrease" color={"gray"} />
                </Pressable>
            </View>

            <FlatList
                data={pastMatches}
                keyExtractor={(item) => item.id.toString()}
                renderItem={({ item }) => (
                    <ThemedMatchRow
                        teamId={item.teamId}
                        matchId={item.id}
                        team={`${teams.find((t) => t?.id === item.teamId)?.name}`}
                        opponent={item.opponent}
                        location={item.location}
                        matchDate={new Date(item.datetime)}
                        userId={user?.id!}
                    />
                )}
                showsVerticalScrollIndicator={true}
                contentContainerStyle={tw`px-6 pb-20`}
            />
        </View>

        { !isLoading && (role === "ADMIN" || role === "CREATOR") &&
        <Pressable
            onPress={() => router.push("/match/match-create")}
            style={tw`absolute bottom-6 right-6 bg-gray-800 rounded-full p-4 shadow-lg`}
        >
            <IconSymbol name="plus" size={28} color="white" />
        </Pressable>
        }

    </View>
    );
}
