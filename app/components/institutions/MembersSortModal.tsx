import React from "react";
import {View, Text, TouchableOpacity, Modal, Pressable, useColorScheme} from "react-native";
import tw from "twrnc";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {ThemedModal} from "@/components/shared/ThemedModal";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";

export type SortBy = "name" | "role";
export type SortOrder = "asc" | "desc";

interface MembersSortModalProps {
    visible: boolean;
    sortBy: SortBy;
    sortOrder: SortOrder;
    onSortByChange: (sortBy: SortBy) => void;
    onSortOrderChange: (sortOrder: SortOrder) => void;
    onRequestClose: () => void;
}

export const MembersSortModal: React.FC<MembersSortModalProps> = ({
                                                                      visible,
                                                                      sortBy,
                                                                      sortOrder,
                                                                      onSortByChange,
                                                                      onSortOrderChange,
                                                                      onRequestClose,
                                                                  }) => {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const getColorSort = (option: string)=> {
        return option === sortBy || option === sortOrder ? theme.greenChipBackground : theme.card;
    }

    const getTextTypeSort = (option: string) => {
        return option === sortBy || option === sortOrder ? "body_01_sm":"body_01";
    }

    return (
        <ThemedModal
            title={"Ordenar Miembros"}
            visible={visible}
            onRequestClose={onRequestClose}
        >
            {/* Sort By Options */}
            <ThemedText type={"body_02"} style={tw`mb-2`}>Ordenar por:</ThemedText>
            <View style={tw`mb-2`}>
                <Pressable
                    onPress={() => onSortByChange("role")}
                    style={[{backgroundColor: getColorSort("role")}, tw`flex-row items-center py-3 px-4 rounded-lg mb-2`]}
                >
                    <ThemedText type={getTextTypeSort("role")}>Rol</ThemedText>
                </Pressable>
                <Pressable
                    onPress={() => onSortByChange("name")}
                    style={[{backgroundColor: getColorSort("name")}, tw`flex-row items-center py-3 px-4 rounded-lg mb-2`]}
                >
                    <ThemedText type={getTextTypeSort("name")}>Nombre</ThemedText>
                </Pressable>
            </View>

            {/* Sort Order Options */}
            <ThemedText type={"body_02"} style={tw`mb-2`}>Orden:</ThemedText>
            <View>
                <Pressable
                    onPress={() => onSortOrderChange("asc")}
                    style={[{backgroundColor: getColorSort("asc")}, tw`flex-row items-center py-3 px-4 rounded-lg mb-2`]}
                >
                    <ThemedText type={getTextTypeSort("asc")}>Ascendente</ThemedText>
                </Pressable>
                <Pressable
                    onPress={() => onSortOrderChange("desc")}
                    style={[{backgroundColor: getColorSort("desc")}, tw`flex-row items-center py-3 px-4 rounded-lg mb-2`]}
                >
                    <ThemedText type={getTextTypeSort("desc")}>Descendente</ThemedText>
                </Pressable>
            </View>
        </ThemedModal>
    );
};
