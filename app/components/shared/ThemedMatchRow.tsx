// components/HeaderRow.js
import {View, Text, Pressable, useColorScheme} from "react-native";
import tw from "twrnc";
import {IconSymbol} from "../ui/IconSymbol";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {useRouter} from "expo-router";
import {useMatchPlayers} from "@/hooks/matches.hooks";
import {useUserRole} from "@/hooks/institution-members.hooks";


type ThemedMatchRowProps = {
    pressable?: boolean;
    teamId: number;
    matchId: number;
    team: string;
    opponent: string;
    location: string;
    matchDate: Date;
    userId: number;
};

export default function ThemedMatchRow({
                                            pressable = true,
                                           teamId,
                                           matchId,
                                           team,
                                           opponent,
                                           location,
                                           matchDate,
                                           userId,
                                       }: ThemedMatchRowProps) {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    const router = useRouter();
    const {role, isLoading:isPendingUserRole} = useUserRole();
    const {matchPlayers, isPending:isPendingMatchPlayers} = useMatchPlayers(teamId, matchId);


    if(isPendingMatchPlayers || isPendingUserRole) {
        return <ThemedCard/>;
    }

    const iconSize = 20;

    const isAdmin = role === "ADMIN" || role === "CREATOR";
    const listComplete = Array.isArray(matchPlayers) && matchPlayers.length === 16;
    const listCompleteStatusText = listComplete ? "LISTA COMPLETA":"LISTA INCOMPLETA";
    // TODO: use theme colors
    const listCompleteBackground = listComplete ? "rgba(34, 197, 94, 0.2)" : "rgba(255, 223, 0, 0.2)";

    const onPlayerList = Array.isArray(matchPlayers) && matchPlayers.some(p => p.userId === userId);
    const onPlayerListStatusText = onPlayerList ? "CONVOCADO" : "NO CONVOCADO"
    // TODO: use theme colors
    const onPlayerListBackground = onPlayerList ? "rgba(34, 197, 94, 0.2)" : "rgba(255, 223, 0, 0.2)";

    const formatedMatchDate = matchDate.toLocaleDateString('en-GB', {
        day: '2-digit',
        month: '2-digit',
        year: '2-digit'
    });

    const formatedMatchTime = new Intl.DateTimeFormat('en-US', {
        hour: '2-digit',
        minute: '2-digit',
        hour12: false // Use 24-hour format
    }).format(matchDate);

    const title = team + " vs " + opponent

    return (
        <Pressable onPress={pressable? () =>
            router.push({
                pathname: "/match/match-detail",
                params: {
                    teamId,
                    matchId
                }
            }):()=>{}
        }>
            <ThemedCard style={tw`mb-2`}>
                <View style={tw`flex`}>
                    <View style={tw`flex-row justify-between`}>
                        <ThemedText type={"subtitle"}>
                            {title}
                        </ThemedText>
                        {pressable && isAdmin && <View style={tw`flex-row`}>
                            {/*// TODO: add action on button*/}
                            <Pressable onPress={() => console.log("edit - pressed")}>
                                <IconSymbol name={"pencil"} color={theme.primary} size={24}/>
                            </Pressable>
                            <View style={tw`px-1`}/>
                            {/*TODO: add action on button*/}
                            <Pressable onPress={() => console.log("delete - pressed")}>
                                <IconSymbol name={"trash"} color={theme.error} size={24}/>
                            </Pressable>
                        </View>
                        }
                    </View>
                    <View style={tw`flex-row justify-between`}>
                        <View style={tw`flex`}>
                            <View style={[tw`flex-row py-2 rounded-lg items-center `]}>
                                <IconSymbol name={"location"} color={theme.icon} size={iconSize}/>
                                <ThemedText style={tw`pl-2`}>{location}</ThemedText>
                            </View>
                            <View style={tw`flex-row`}>
                                {!isAdmin && <View
                                    style={[{backgroundColor: onPlayerListBackground}, tw`rounded-lg`]}>
                                    <ThemedText style={tw`px-2 py-1`}>{onPlayerListStatusText}</ThemedText>
                                </View>
                                }
                                {isAdmin && <View
                                    style={[{backgroundColor: listCompleteBackground}, tw`rounded-lg`]}>
                                    <ThemedText style={tw`px-2 py-1`}>{listCompleteStatusText}</ThemedText>
                                </View>
                                }
                                <View/>
                            </View>
                        </View>
                        <View style={tw`items-end justify-end`}>
                            <ThemedText> {formatedMatchDate}</ThemedText>
                            <ThemedText type={"title"}>{formatedMatchTime}</ThemedText>
                        </View>
                    </View>
                </View>
            </ThemedCard>
        </Pressable>
    );
}
