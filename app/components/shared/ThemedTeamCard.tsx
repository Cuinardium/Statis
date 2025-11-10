import React, {useState} from 'react';
import {View, Pressable, useColorScheme, StyleProp, ViewStyle} from 'react-native';
import {MaterialIcons} from '@expo/vector-icons';
import {Colors} from '@/constants/Colors';
import {ThemedText} from './ThemedText';
import tw from 'twrnc';
import {IconSymbol} from "@/components/ui/IconSymbol";
import {ThemedConfirmationModal} from "@/components/shared/ThemedConfirmationModal";

interface ThemedTeamCardProps {
    teamName: string;
    onPress: () => void;
    onDelete?: () => void;
    style?: StyleProp<ViewStyle>;
}

export function ThemedTeamCard({
                                   teamName,
                                   onPress,
                                   onDelete,
                                   style,
                               }: ThemedTeamCardProps) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    const [showConfirmDelete, setShowConfirmDelete] = useState<boolean>(false);

    return (
        <>
            <Pressable
                style={({pressed}): StyleProp<ViewStyle> => [
                    {
                        backgroundColor: pressed ? `${theme.card}80` : theme.card,
                        paddingVertical: 16,
                        paddingHorizontal: 16,
                        borderRadius: 12,
                        borderWidth: 1,
                        borderColor: theme.inputBorder,
                        marginBottom: 16,
                    },
                    style
                ]}
                onPress={onPress}
            >
                <View style={tw`flex-row items-center justify-between`}>
                    <View style={tw`flex-1 flex-row items-center`}>
                        {/* Team Icon */}
                        <View style={[
                            tw`w-12 h-12 rounded-full items-center justify-center mr-4`,
                            {backgroundColor: `${theme.primary}20`}
                        ]}>
                            <MaterialIcons
                                name="sports-handball"
                                size={24}
                                color={theme.primary}
                            />
                        </View>

                        {/* Team Info */}
                        <View style={tw`flex-1`}>
                            <ThemedText type="body_01_sm" style={tw`mb-1`}>
                                {teamName}
                            </ThemedText>
                        </View>
                    </View>

                    {/* Arrow Icon */}
                    <View style={[
                        tw`w-8 h-8 rounded-full items-center justify-center`,
                        {backgroundColor: `${theme.primary}15`}
                    ]}>
                        <MaterialIcons
                            name="arrow-forward-ios"
                            size={16}
                            color={theme.primary}
                        />
                    </View>
                    {onDelete && <Pressable style={[
                        tw`w-8 h-8 rounded-full items-center justify-center`,
                        ]}
                                            onPress={() => setShowConfirmDelete(true)}
                        >
                        <IconSymbol
                            name="trash"
                            size={20}
                            color={theme.delete}
                        />
                    </Pressable>}
                </View>
            </Pressable>
            {
                onDelete &&
                <ThemedConfirmationModal
                    visible={showConfirmDelete}
                    onRequestClose={() => setShowConfirmDelete(false)}
                    onConfirm={onDelete}
                    confirmVariant={"danger"}
                    confirmText={"Eliminar"}
                    title={"¿Estás seguro?"}
                    message={`Esta acción eliminará permanentemente el equipo ${teamName} de la institución.`}
                />
            }
        </>
    );
}
