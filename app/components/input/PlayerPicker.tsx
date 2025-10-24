import React from 'react';
import { View, Text, TouchableOpacity, ScrollView } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedPlayerCard } from '@/components/match-input/ThemedMatchComponents';
import type { Player, PendingEvent, ParticipantRole, EventParticipant } from '@/app/(main)/input/types';

interface PlayerPickerProps {
  role: ParticipantRole;
  side: 'OURS';
  label: string;
  color?: string;
  replaceExisting?: boolean;
  ourPlayers: Player[];
  onPlayerSelect: (player: Player, role: ParticipantRole, side: 'OURS', replaceExisting: boolean) => void;
  onRemoveParticipant: (role: ParticipantRole, side: 'OURS' | 'OPPONENT') => void;
  pendingEvent: PendingEvent | null;
  initialParticipant?: EventParticipant;
}

export const PlayerPicker: React.FC<PlayerPickerProps> = ({
  role,
  side,
  label,
  color = 'bg-blue-600',
  replaceExisting = false,
  ourPlayers,
  onPlayerSelect,
  onRemoveParticipant,
  pendingEvent,
  initialParticipant
}) => {
  const existingPlayer = pendingEvent?.participants.find(p => p.role === role && p.side === side) || initialParticipant;

  if (existingPlayer) {
    return (
      <ThemedPlayerCard
        playerName={existingPlayer.displayName || ''}
        onRemove={() => onRemoveParticipant(role, side)}
      />
    );
  }

  return (
    <View style={tw`mb-4`}>
      <ThemedText type="body_01_sm" style={tw`mb-2 opacity-60`}>{label}</ThemedText>
      { ourPlayers.length === 0 ? (
        <ThemedText type="body_02" style={tw`text-center py-2`}>
          No hay jugadores convocados para este partido
        </ThemedText>
      ) : (
        <ScrollView horizontal showsHorizontalScrollIndicator={false}>
          {ourPlayers.map(player => (
            <TouchableOpacity
              key={player.id}
              onPress={() => onPlayerSelect(player, role, side, replaceExisting)}
              style={tw`${color} rounded-lg px-3 py-2 mr-2`}
            >
              <Text style={[tw`font-semibold`, { color: '#ffffff' }]}>
                #{player.number} {player.name}
              </Text>
            </TouchableOpacity>
          ))}
        </ScrollView>
      )}
    </View>
  );
};
