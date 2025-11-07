import React from 'react';
import { View, Modal, FlatList, TouchableOpacity, ActivityIndicator } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';

import { useMatchesByTeam } from '@/hooks/matches.hooks';
import { IconSymbol } from '@/components/ui/IconSymbol';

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

  return (
    <TouchableOpacity
      onPress={() => onMatchPress(match.id)}
      style={tw`bg-gray-800 p-4 rounded-lg border border-gray-700 mb-3`}
    >
      <View style={tw`flex-row items-center justify-between`}>
        <View style={tw`flex-1`}>
          <ThemedText type={"body_01"} style={tw`text-base font-semibold text-primary mb-1`}>
            vs {match.opponent}
          </ThemedText>
          <View style={tw`flex-row items-center`}>
            <IconSymbol name="calendar" size={14} color="#9ca3af" />
            <ThemedText type={"body_01"} style={tw`text-sm text-gray-400 ml-1 mr-3`}>
              {formatDate(match.datetime)}
            </ThemedText>
            <IconSymbol name="clock" size={14} color="#9ca3af" />
            <ThemedText type={"body_01"} style={tw`text-sm text-gray-400 ml-1`}>
              {formatTime(match.datetime)}
            </ThemedText>
          </View>
        </View>
        <View style={tw`bg-primary/10 px-3 py-2 rounded-full`}>
          <ThemedText type={"body_01"} style={tw`text-xs font-semibold text-primary`}>
            Ver Estadísticas
          </ThemedText>
        </View>
      </View>
    </TouchableOpacity>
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
  const { data: matches, isLoading, error } = useMatchesByTeam(institutionId, teamId);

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

  return (
    <Modal
      visible={visible}
      transparent
      animationType="fade"
      onRequestClose={onClose}
    >
      <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
        <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-md max-h-96`}>
          {/* Header */}
          <View style={tw`flex-row items-center justify-between mb-4`}>
            <ThemedText type="subtitle" style={tw`flex-1`}>
              Partidos - {teamName}
            </ThemedText>
            <TouchableOpacity onPress={onClose} style={tw`p-2`}>
              <IconSymbol name="xmark" size={20} color="#9ca3af" />
            </TouchableOpacity>
          </View>

          {/* Content */}
          <View style={tw`max-h-70 overflow-hidden`}>
            {isLoading ? (
              <View style={tw`justify-center items-center py-8`}>
                <ActivityIndicator size="large" color="#22c55e" />
                <ThemedText type={"body_01"} style={tw`text-gray-400 mt-4`}>
                  Cargando partidos...
                </ThemedText>
              </View>
            ) : error ? (
              <View style={tw`justify-center items-center py-8`}>
                <ThemedText type={"body_01"} style={tw`text-red-400 text-center`}>
                  Error al cargar los partidos
                </ThemedText>
              </View>
            ) : sortedMatches && sortedMatches.length > 0 ? (
              <FlatList
                data={sortedMatches}
                keyExtractor={(item) => item.id.toString()}
                renderItem={({ item }) => (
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
              <View style={tw`justify-center items-center py-8`}>
                <ThemedText type={"body_01"} style={tw`text-gray-400 text-center`}>
                  No hay partidos disponibles para este equipo
                </ThemedText>
              </View>
            )}
          </View>
        </View>
      </View>
    </Modal>
  );
};
