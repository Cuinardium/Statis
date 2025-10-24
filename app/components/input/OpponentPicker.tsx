import React, { useState } from 'react';
import { View, Text, TouchableOpacity, TextInput } from 'react-native';
import tw from 'twrnc';
import Toast from 'react-native-toast-message';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedModal } from '@/components/shared/ThemedModal';
import { ThemedButton, ThemedPlayerCard } from '@/components/match-input/ThemedMatchComponents';
import type { PendingEvent, ParticipantRole, EventParticipant } from '@/app/(main)/input/types';

interface OpponentPickerProps {
  role: ParticipantRole;
  label: string;
  color?: string;
  pendingEvent: PendingEvent | null;
  onRemoveParticipant: (role: ParticipantRole, side: 'OURS' | 'OPPONENT') => void;
  onAddOpponent?: (role: ParticipantRole, number: number) => void;
  initialParticipant?: EventParticipant;
}

export const OpponentPicker: React.FC<OpponentPickerProps> = ({
  role,
  label,
  color = 'bg-orange-700',
  pendingEvent,
  onRemoveParticipant,
  onAddOpponent,
  initialParticipant
}) => {
  const [showModal, setShowModal] = useState(false);
  const [opponentNumber, setOpponentNumber] = useState('');

  const existingPlayer = pendingEvent?.participants.find(p => p.role === role && p.side === 'OPPONENT') || initialParticipant;

  const handleAddOpponent = () => {
    if (!opponentNumber) return;
    
    const number = parseInt(opponentNumber);
    if (isNaN(number) || number < 1 || number > 99) {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: 'Ingrese un número válido (1-99)'
      });
      return;
    }

    if (onAddOpponent) {
      onAddOpponent(role, number);
    }
    
    setShowModal(false);
    setOpponentNumber('');
  };

  if (existingPlayer) {
    return (
      <ThemedPlayerCard
        playerName={existingPlayer.displayName || ''}
        onRemove={() => onRemoveParticipant(role, 'OPPONENT')}
      />
    );
  }

  return (
    <>
      <View style={tw`mb-4`}>
        <ThemedText type="body_01_sm" style={tw`mb-2 opacity-60`}>{label}</ThemedText>
        <TouchableOpacity
          onPress={() => setShowModal(true)}
          style={tw`${color} rounded-lg px-4 py-3`}
        >
          <Text style={[tw`font-semibold text-center`, { color: '#ffffff' }]}>
            + Ingresar Número Rival
          </Text>
        </TouchableOpacity>
      </View>

      <ThemedModal
        visible={showModal}
        onClose={() => setShowModal(false)}
        title="Número del Rival"
      >
        <TextInput
          style={[
            tw`rounded-lg px-4 py-3 mb-4 text-lg`,
            { backgroundColor: '#1f2937', color: '#ffffff' }
          ]}
          placeholder="Ej: 7"
          placeholderTextColor="#9ca3af"
          keyboardType="number-pad"
          value={opponentNumber}
          onChangeText={setOpponentNumber}
          maxLength={2}
        />
        <View style={tw`flex-row w-full justify-center`}>
          <ThemedButton 
            onPress={() => setShowModal(false)} 
            title="Cancelar" 
            variant="secondary" 
            style={tw`mr-2`} 
          />
          <ThemedButton 
            onPress={handleAddOpponent} 
            title="Agregar" 
            variant="primary" 
          />
        </View>
      </ThemedModal>
    </>
  );
};