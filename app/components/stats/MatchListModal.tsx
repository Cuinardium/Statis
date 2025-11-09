import React from 'react';
import {View, Modal, FlatList, TouchableOpacity, ActivityIndicator, useColorScheme, Pressable} from 'react-native';
import tw from 'twrnc';
import {ThemedText} from '@/components/shared/ThemedText';

import {useMatchesByTeam} from '@/hooks/matches.hooks';
import {IconSymbol} from '@/components/ui/IconSymbol';
import {ThemedModal} from "@/components/shared/ThemedModal";
import {Colors} from "@/constants/Colors";

interface MatchListModalProps {
    visible: boolean;
    onClose: () => void;
    teamId: number;
    institutionId: number;
    teamName: string;
    onMatchPress?: (matchId: number) => void;
}

interface MatchStatsRowProps {
    match: {
        id: number;
        opponent: string;
        datetime: string;
        location: string;
    };
    onMatchPress: (matchId: number) => void;
}

const MatchStatsRow: React.FC<MatchStatsRowProps> = ({
                                                         match,
                                                         onMatchPress
                                                     }) => {
    const formatDate = (dateString: string) => {
        const date = new Date(dateString);
        return date.toLocaleDateString('es-ES', {
            day: '2-digit',
            month: '2-digit',
            year: '2-digit'
        });
    };

    const formatTime = (dateString: string) => {
        const date = new Date(dateString);
        return date.toLocaleTimeString('es-ES', {
            hour: '2-digit',
            minute: '2-digit',
            hour12: false
        });
    };
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <Pressable
            onPress={() => onMatchPress(match.id)}
            style={[{backgroundColor: theme.card}, tw`p-4 rounded-lg mb-3`]}
        >
            <View style={tw`flex-row items-center justify-between`}>
                <View style={tw`flex-1`}>
                    <ThemedText type={"body_01_sm"} style={tw`mb-1`}>
                        vs {match.opponent}
                    </ThemedText>
                    <View style={tw`flex-row items-center`}>
                        <ThemedText type={"body_02"}>
                            {`${formatDate(match.datetime)} - ${formatTime(match.datetime)}`}
                        </ThemedText>
                    </View>
                </View>
                <ThemedText type={"body_01"}>
                    Ver estadísticas
                </ThemedText>
            </View>
        </Pressable>
    );
};

export const MatchListModal: React.FC<MatchListModalProps> = ({
                                                                  visible,
                                                                  onClose,
                                                                  teamId,
                                                                  institutionId,
                                                                  teamName,
                                                                  onMatchPress
                                                              }) => {
    const {data: matches, isLoading, error} = useMatchesByTeam(institutionId, teamId);

    const handleMatchPress = (matchId: number) => {
        onClose();
        // Navigate to match stats - this will be handled by the parent component
        setTimeout(() => {
            // Use setTimeout to ensure modal closes before navigation
            onMatchPress?.(matchId);
        }, 100);
    };

    const now = new Date();
    const pastMatches = matches?.filter(match => new Date(match.datetime) <= now);
    const sortedMatches = pastMatches?.sort((a, b) =>
        new Date(b.datetime).getTime() - new Date(a.datetime).getTime()
    );

    // Debug: Log the matches data
    console.log('MatchListModal - matches:', matches);
    console.log('MatchListModal - isLoading:', isLoading);
    console.log('MatchListModal - error:', error);
    console.log('MatchListModal - sortedMatches:', sortedMatches);
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <ThemedModal
            title={`Partidos - ${teamName}`}
            visible={visible}
            onRequestClose={onClose}
        >
            {/* Content */}
            <View style={tw`max-h-70 overflow-hidden`}>
                {isLoading ? (
                    <View style={tw`justify-center items-center py-4`}>
                        <ActivityIndicator size="large" color={theme.primary}/>
                        <ThemedText type={"body_02"} style={tw`mt-4`}>
                            Cargando partidos...
                        </ThemedText>
                    </View>
                ) : error ? (
                    <View style={tw`justify-center items-center py-10`}>
                        <ThemedText type={"body_02"} style={tw`text-center`}>
                            Error al cargar los partidos
                        </ThemedText>
                    </View>
                ) : sortedMatches && sortedMatches.length > 0 ? (
                    <FlatList
                        data={sortedMatches}
                        keyExtractor={(item) => item.id.toString()}
                        renderItem={({item}) => (
                            <MatchStatsRow
                                match={item}
                                onMatchPress={handleMatchPress}
                            />
                        )}
                        showsVerticalScrollIndicator={false}
                        contentContainerStyle={tw`pb-4`}
                        removeClippedSubviews={false}
                        nestedScrollEnabled
                    />
                ) : (
                    <View style={tw`justify-center items-center py-10`}>
                        <ThemedText type={"body_02"} style={tw`text-center`}>
                            No hay partidos disponibles para este equipo
                        </ThemedText>
                    </View>
                )}
            </View>
        </ThemedModal>
    );
};
