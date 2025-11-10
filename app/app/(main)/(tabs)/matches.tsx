import React, {useEffect, useState} from "react";
import {useRouter} from "expo-router";
import {View, Pressable, FlatList, useColorScheme} from "react-native";
import tw from "twrnc";
import {IconSymbol} from "@/components/ui/IconSymbol";
import ThemedMatchRow from "@/components/shared/ThemedMatchRow";
import {useUserRole} from "@/hooks/institution-members.hooks";
import {useInstitutionMatches} from "@/hooks/matches.hooks";
import {useTeamsByInstitution, useUserTeams} from "@/hooks/teams.hooks";
import {useCurrentUser} from "@/hooks/users.hooks";
import {ThemedText} from "@/components/shared/ThemedText";
import {ThemedView} from "@/components/shared/ThemedView";
import {Colors} from "@/constants/Colors";
import {useUserInstitution} from "@/hooks/institutions.hooks";
import {MatchFilterModal, MatchTeamFilter, MatchTimeFilter} from "@/components/match/MatchFilterModal";

export default function MatchesScreen() {
    const router = useRouter();
    const {role, isLoading: isPendingRole} = useUserRole();
    const {data: user, isPending: isPendingUser} = useCurrentUser();
    const {
        institution,
        institutionId,
        isPending: isPendingInstitution,
    } = useUserInstitution();
    const {data: teams, isLoading: isLoadingTeams} =
        useTeamsByInstitution(institutionId);
    const {matches, isPending: isPendingMatches} =
        useInstitutionMatches(institutionId);
    const {teams: userTeams, isPending: isPendingUserTeams} = useUserTeams();

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];
    const [showFilter, setShowFilter] = useState(false);
    const [timeFilter, setTimeFilter] = useState<MatchTimeFilter>("future");
    const [teamFilter, setTeamFilter] = useState<MatchTeamFilter>([]);

    useEffect(() => {
        if (!isPendingUserTeams && userTeams && self) {
            const userTeamIds = userTeams.map((t) => t!.id);
            const isAdmin = role === "ADMIN" || role === "CREATOR";

            setTeamFilter((prev) => {
                if (isAdmin) {
                    return prev.length === 0 ? prev : [];
                }

                const same =
                    prev.length === userTeamIds.length &&
                    prev.every((id) => userTeamIds.includes(id));

                return same ? prev : userTeamIds;
            });
        }
    }, [isLoadingTeams, isPendingUserTeams, userTeams?.length, role]);




    const handleFilterPress = () => {
        setShowFilter(true);
    };

    if (
        isPendingRole ||
        isPendingMatches ||
        isLoadingTeams ||
        isPendingUser ||
        isPendingInstitution ||
        isPendingUserTeams
    ) {
        return (
            <ThemedView style={tw`flex-1 items-center justify-center`}>
                <ThemedText type={"body_01"}>Cargando...</ThemedText>
            </ThemedView>
        );
    }

    const isAdmin = role === "ADMIN" || role === "CREATOR";

    // Check if user has no teams
    if (!teams || teams.length === 0) {
        if (isAdmin) {
            return (
                <ThemedView style={tw`flex-1 items-center justify-center px-6`}>
                    <IconSymbol
                        name={"person.2.slash.fill"}
                        color={theme.icon}
                        size={64}
                    />
                    <ThemedText type="headline_02" style={tw`my-4 text-center`}>
                        {`'${institution?.name}' no tiene equipos`}
                    </ThemedText>
                    <ThemedText type={"body_02"} style={tw`text-center`}>
                        Podes agregar equipos en la tab Institución
                    </ThemedText>
                </ThemedView>
            );
        }

        return (
            <ThemedView style={tw`flex-1 items-center justify-center px-6`}>
                <IconSymbol name={"person.2.slash.fill"} color={theme.icon} size={64}/>
                <ThemedText type="headline_03" style={tw`my-4 text-center`}>
                    {`No perteneces a ningún equipo de '${institution?.name}'`}
                </ThemedText>
                <ThemedText type={"body_02"} style={tw`text-center`}>
                    Un administrador te debe agregar a un equipo para poder ver sus
                    partidos
                </ThemedText>
            </ThemedView>
        );
    }

    // Check if user has no matches
    if (!matches || matches.length === 0) {
        return (
            <ThemedView style={tw`flex-1 items-center justify-center px-6`}>
                {isAdmin ? (
                    <View>
                        <ThemedText type="headline_03" style={tw`mb-4 text-center`}>
                            No hay partidos
                        </ThemedText>
                        <ThemedText type={"body_02"} style={tw`text-center mb-6`}>
                            Podes crear partidos desde el botón +
                        </ThemedText>
                    </View>
                ) : (
                    <View>
                        <ThemedText type="headline_03" style={tw`mb-4 text-center`}>
                            No hay partidos para tu/s equipo/s
                        </ThemedText>
                        <ThemedText type={"body_02"} style={tw`text-center mb-6`}>
                            Un administrador debe crear partidos con tu/s equipo/s para poder
                            verlos
                        </ThemedText>
                    </View>
                )}
                {isAdmin && (
                    <Pressable
                        onPress={() => router.push("/match/create")}
                        style={[
                            {backgroundColor: theme.primary},
                            tw`absolute bottom-6 right-6 rounded-full p-4 shadow-lg`,
                        ]}
                    >
                        <IconSymbol name="plus" size={28} color={theme.onPrimary}/>
                    </Pressable>
                )}
            </ThemedView>
        );
    }


    const filteredMatches = matches.filter((m) => {
        const matchDate = new Date(m.datetime);
        const now = new Date();

        const matchTimeCondition =
            !timeFilter ||
            (timeFilter === "future" && matchDate >= now) ||
            (timeFilter === "past" && matchDate < now);

        const matchTeamCondition =
            teamFilter.length === 0 || teamFilter.includes(m.teamId);

        return matchTimeCondition && matchTeamCondition;
    }).sort((a,b) => {
        const comp = new Date(a.datetime).getTime() - new Date(b.datetime).getTime();
        if(timeFilter === "past") {
            return -comp;
        }
        return comp;
    });

    return (
        <ThemedView style={tw`flex-1`}>
                <View style={tw`pb-2 px-6 pt-12`}>
                    <ThemedText type={"title"} style={tw`mb-2`}>
                        Partidos
                    </ThemedText>
                    <View style={tw`flex-row justify-between items-start`}>
                        {/* Chips */}
                        <View style={[tw`flex-1 flex-row flex-wrap gap-2`]}>
                            {timeFilter && (

                                <View
                                    style={[
                                        { backgroundColor: theme.greenChipBackground },
                                        tw`pl-3 pr-2 py-1 rounded-full`,
                                    ]}
                                >
                                    <Pressable onPress={() => setTimeFilter(null)}
                                    style={tw`flex-row items-center justify-between gap-1`}>
                                        <ThemedText type="body_01">
                                            {timeFilter === "future" ? "Próximos" : "Pasados"}
                                        </ThemedText>
                                        <IconSymbol name="xmark" color={theme.text} size={16} />
                                    </Pressable>
                                </View>
                            )}

                            {teamFilter.map((id) => {
                                const team = teams.find((t) => t.id === id);
                                if (!team) return null;

                                return (
                                    <View
                                        key={id}
                                        style={[
                                            { backgroundColor: theme.greenChipBackground },
                                            tw`pl-3 pr-2 py-1 rounded-full`,
                                        ]}
                                    >
                                        <Pressable
                                            onPress={() =>
                                                setTeamFilter((prev) => prev.filter((teamId) => teamId !== id))
                                            }
                                            style={tw`flex-row items-center justify-between gap-1`}>
                                            <ThemedText type="body_01">{team.name}</ThemedText>
                                            <IconSymbol name="xmark" color={theme.text} size={16} />
                                        </Pressable>
                                    </View>
                                );
                            })}
                        </View>

                        {/* Filter Icon aligned to top */}
                        <View style={tw`ml-2 mb-1`}>
                            <Pressable onPress={handleFilterPress}>
                                <IconSymbol
                                    size={26}
                                    name="line.3.horizontal.decrease"
                                    color={theme.icon}
                                />
                            </Pressable>
                        </View>
                    </View>


                </View>

                <FlatList
                    data={filteredMatches}
                    keyExtractor={(item) => item.id.toString()}
                    renderItem={({item}) => (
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
                                No hay partidos
                            </ThemedText>
                        </View>
                    }
                    showsVerticalScrollIndicator={false}
                    contentContainerStyle={tw`px-6 pb-20`}
                />

            {isAdmin && (
                <Pressable
                    onPress={() => router.push("/match/create")}
                    style={[
                        {backgroundColor: theme.primary},
                        tw`absolute bottom-6 right-6 rounded-full p-4 shadow-lg`,
                    ]}
                >
                    <IconSymbol name="plus" size={28} color={theme.onPrimary}/>
                </Pressable>
            )}

            <MatchFilterModal
                visible={showFilter}
                timeFilter={timeFilter}
                teamFilter={teamFilter}
                teams={teams}
                onTimeFilterChange={setTimeFilter}
                onTeamFilterChange={setTeamFilter}
                onRequestClose={() => setShowFilter(false)}
            />

        </ThemedView>
    );
}
