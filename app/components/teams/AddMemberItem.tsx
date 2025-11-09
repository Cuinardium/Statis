import React from "react";
import {View, Text, TouchableOpacity, useColorScheme, Pressable} from "react-native";
import tw from "twrnc";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {InstitutionMemberDto, TeamRole} from "@/api/types";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";

export const AddMemberItem = ({
                                  member,
                                  onAddMember,
                              }: {
    member: InstitutionMemberDto;
    onAddMember: (userId: number, role: TeamRole) => void;
}) => {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <View
            style={[{backgroundColor: theme.card}, tw`flex-row items-center py-3 px-4 rounded-lg mb-2`]}
        >
            <View style={tw`flex-1`}>
                <ThemedText type={"subtitle"} style={tw`font-bold`}>
                    {member?.name || "Usuario desconocido"}
                </ThemedText>
            </View>

            <View style={tw`flex-row items-center`}>
                <Pressable
                    onPress={() => onAddMember(member.userId, "PLAYER")}
                    style={[{backgroundColor: theme.primary}, tw`w-7 h-7 rounded-full items-center justify-center mx-1`]}
                    accessibilityLabel="Agregar como jugador"
                >
                    <IconSymbol name="figure.handball.circle.fill" size={16} color={theme.onPrimary}/>
                </Pressable>
                <Pressable
                    onPress={() => onAddMember(member.userId, "GOALKEEPER")}
                    style={[{backgroundColor: theme.blue}, tw`w-7 h-7 rounded-full items-center justify-center mx-1`]}
                    accessibilityLabel="Agregar como arquero"
                >
                    <IconSymbol name="hands.and.sparkles" size={16} color={theme.onPrimary}/>
                </Pressable>
            </View>

        </View>
    );
};
