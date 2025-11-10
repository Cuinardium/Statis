import tw from "twrnc";
import {Pressable, useColorScheme, View} from "react-native";
import {ThemedText} from "@/components/shared/ThemedText";
import React from "react";
import {Player} from "@/app/(main)/input/types";
import {Colors} from "@/constants/Colors";
import {PlayerDetailed} from "@/hooks/team-members.hooks";


interface PlayerSelectorProps {
    selectedPlayer: Player | null;
    players: PlayerDetailed[];
    onPressPlayer: (player: PlayerDetailed) => void;
}

export default function PlayerSelector ({selectedPlayer, players, onPressPlayer}:PlayerSelectorProps)  {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    const selectedColor = (player: PlayerDetailed) => {
        return player.teamRole === "GOALKEEPER" ? theme.blue : theme.primary;
    }

    return (
        <View style={tw`flex justify-center px-4 items-center`}>
            <View style={tw`w-full`}>
                {/* HEADER */}
                <View style={[{borderColor: theme.inputBorder}, tw`flex-row items-center justify-between mb-2 pb-2 border-b-2`]}>
                    <ThemedText type="body_01_sm">Jugadores</ThemedText>
                    <ThemedText type={"body_01"}>
                        {!!selectedPlayer ? `${selectedPlayer.shirtNumber} - ${selectedPlayer.name}` : "¡Selecciona un jugador!"}
                    </ThemedText>

                </View>

                {/* PLAYERS */}
                <View
                    style={tw`flex-row flex-wrap justify-start`}
                >
                    {players.sort((a,b) => {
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
                    }).map((player) => (
                        <Pressable
                            key={player.userId}
                            style={[
                                tw`rounded-md items-center justify-center m-1`,
                                {
                                    width: "10%",
                                    aspectRatio: 1,
                                    backgroundColor:
                                        player.userId === selectedPlayer?.userId
                                            ? selectedColor(player)
                                            : player.teamRole === "GOALKEEPER"?theme.blueChipBackground:theme.greenChipBackground,
                                    borderColor: player.userId === selectedPlayer?.userId ? selectedColor(player) : theme.inputBorder,
                                },
                            ]}
                            onPress={() => onPressPlayer(player)}
                        >
                            <ThemedText type="body_01_sm" style={player.userId === selectedPlayer?.userId ? {color: theme.onPrimary}:{}}>
                                {player.shirtNumber}
                            </ThemedText>
                        </Pressable>
                    ))}
                </View>
            </View>
        </View>
    );
}
