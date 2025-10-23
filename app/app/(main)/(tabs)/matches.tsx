import React from 'react';
import { useRouter } from "expo-router";
import {View, Pressable, FlatList, useColorScheme} from 'react-native';
import tw from 'twrnc';
import {IconSymbol} from "@/components/ui/IconSymbol";
import ThemedMatchRow from "@/components/shared/ThemedMatchRow";
import {useUserRole} from "@/hooks/institution-members.hooks";
import {useUserMatches} from "@/hooks/matches.hooks";
import {useUserTeams} from "@/hooks/teams.hooks";
import {useCurrentUser} from "@/hooks/users.hooks";
import {ThemedText} from "@/components/shared/ThemedText";
import {ThemedView} from "@/components/shared/ThemedView";
import {Colors} from "@/constants/Colors";
import {useUserInstitution} from "@/hooks/institutions.hooks";

export default function MatchesScreen() {
    const router = useRouter();
    const {role, isLoading: isPendingRole} = useUserRole();
    const {teams, isPending: isPendingTeams} = useUserTeams();
    const {matches, isPending: isPendingMatches} = useUserMatches();
    const {data: user, isPending: isPendingUser} = useCurrentUser();
    const {institution, institutionId, isPending: isPendingInstitution} = useUserInstitution();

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

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    if(isPendingRole || isPendingMatches || isPendingTeams || isPendingUser || isPendingInstitution) {
        return (
            <ThemedView style={tw`flex-1 items-center justify-center`}>
                <ThemedText type={"body_01"}>Cargando...</ThemedText>
            </ThemedView>
        );
    }

    const isAdmin = (role === "ADMIN" || role === "CREATOR");

    // Check if user has no teams
    if (!teams || teams.length === 0) {
        if(isAdmin) {
            return (
                <ThemedView style={tw`items-center justify-center px-6`}>
                    <IconSymbol name={"person.2.slash.fill"} color={theme.icon} size={64}/>
                    <ThemedText type="title" style={tw`my-4 text-center`}>
                        {`'${institution?.name}' no tiene equipos`}
                    </ThemedText>
                    <ThemedText type={"body_02"} style={tw`text-center`}>
                        Podes agregar equipos en la tab de org
                    </ThemedText>
                </ThemedView>
            );
        }

        return (
            <ThemedView style={tw`items-center justify-center px-6`}>
                <IconSymbol name={"person.2.slash.fill"} color={theme.icon} size={64}/>
                <ThemedText type="title" style={tw`my-4 text-center`}>
                    {`No perteneces a ningún equipo de '${institution?.name}'`}
                </ThemedText>
                <ThemedText type={"body_02"} style={tw`text-center`}>
                    Un administrador te debe agregar a un equipo para poder ver sus partidos
                </ThemedText>
            </ThemedView>
        );
    }

    // Check if user has no matches
    if (!matches || matches.length === 0) {
        return (
            <ThemedView style={tw`flex-1 items-center justify-center px-6`}>
                {isAdmin? (
                    <View>
                        <ThemedText type="title" style={tw`mb-4 text-center`}>
                            No hay partidos
                        </ThemedText>
                        <ThemedText type={"body_01"} style={tw`text-center mb-6`}>
                            Podes crear partidos desde el botón +
                        </ThemedText>
                    </View>
                ) : (
                    <View>
                        <ThemedText type="title" style={tw`mb-4 text-center`}>
                            No hay partidos para tu/s equipo/s
                        </ThemedText>
                        <ThemedText type={"body_01"} style={tw`text-center mb-6`}>
                            Un administrador debe crear partidos con tu/s equipo/s para poder verlos
                        </ThemedText>
                    </View>
                )}
                {isAdmin &&
                    <Pressable
                        onPress={() => router.push("/match/create")}
                        style={[{backgroundColor: theme.primary}, tw`absolute bottom-6 right-6 rounded-full p-4 shadow-lg`]}
                    >
                        <IconSymbol name="plus" size={28} color={theme.onPrimary} />
                    </Pressable>
                }
            </ThemedView>
        );
    }

    const {past: pastMatches, future: futureMatches} = splitMatchesByDate(matches);

    return (
    <ThemedView>
        <View style={tw`flex-2`}>
            <View style={tw`flex-row items-center justify-between pb-2 px-6 pt-12`}>
                <ThemedText type={"title"} style={tw`text-2xl mb-2`}>
                    Próximamente
                </ThemedText>
                {/*TODO: add action on filter*/}
                <Pressable onPress={() => console.log("Filter pressed")}>
                    <IconSymbol size={28} name="line.3.horizontal.decrease" color={theme.icon} />
                </Pressable>
            </View>
            <FlatList
                data={futureMatches}
                keyExtractor={(item) => item.id.toString()}
                renderItem={({ item }) => (
                    <ThemedMatchRow
                        institutionId={institutionId!}
                        teamId={item.teamId}
                        matchId={item.id}
                        team={`${teams.find((t) => t?.id === item.teamId)?.name}`}
                        opponent={item.opponent}
                        location={item.location}
                        matchDate={new Date(item.datetime)}
                        userId={user?.id!}
                        />
                )}
                ListEmptyComponent={
                    <View style={tw`py-8`}>
                        <ThemedText type={"body_01"} style={tw`text-center`}>
                            No hay partidos próximos
                        </ThemedText>
                    </View>
                }
                showsVerticalScrollIndicator={true}
                contentContainerStyle={tw`px-6 pb-6`}
            />
        </View>

        <View style={[{borderColor: theme.inputBorder}, tw`flex-2 border-t mx-2 mt-2`]}>
            <View style={tw`flex-row justify-between pb-6 px-4 pt-6`}>
                <ThemedText type={"title"} style={tw`text-2xl mb-2`}>
                    Pasados
                </ThemedText>
                {/*TODO: add action on filter*/}
                <Pressable onPress={() => console.log("Filter pressed")}>
                    <IconSymbol size={28} name="line.3.horizontal.decrease" color={theme.icon} />
                </Pressable>
            </View>

            <FlatList
                data={pastMatches}
                keyExtractor={(item) => item.id.toString()}
                renderItem={({ item }) => (
                    <ThemedMatchRow
                        institutionId={institutionId!}
                        teamId={item.teamId}
                        matchId={item.id}
                        team={`${teams.find((t) => t?.id === item.teamId)?.name}`}
                        opponent={item.opponent}
                        location={item.location}
                        matchDate={new Date(item.datetime)}
                        userId={user?.id!}
                    />
                )}
                ListEmptyComponent={
                    <View style={tw`py-8`}>
                        <ThemedText type={"body_02"} style={tw`text-center`}>
                            No hay partidos pasados
                        </ThemedText>
                    </View>
                }
                showsVerticalScrollIndicator={true}
                contentContainerStyle={tw`px-4 pb-20`}
            />
        </View>

        { isAdmin &&
        <Pressable
            onPress={() => router.push("/match/create")}
            style={[{backgroundColor: theme.primary}, tw`absolute bottom-6 right-6 rounded-full p-4 shadow-lg`]}
        >
            <IconSymbol name="plus" size={28} color={theme.onPrimary} />
        </Pressable>
        }

    </ThemedView>
    );
}
