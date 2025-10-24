import React, { useState, useCallback } from 'react';
import { View, Text, TouchableOpacity } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { PlayerPicker } from './PlayerPicker';
import { OpponentPicker } from './OpponentPicker';
import { ThemedButton } from '@/components/match-input/ThemedMatchComponents';
import type { 
  PendingEvent, 
  Player, 
  FoulType, 
  ParticipantRole 
} from '@/app/(main)/input/types';
import Toast from 'react-native-toast-message';

interface FoulFormProps {
  ourPlayers: Player[];
  onSubmit: (event: PendingEvent) => void;
  initialEvent?: PendingEvent;
}

const foulTypeLabels: Record<FoulType, string> = {
  WALKING: 'Pasos',
  DOUBLE_DRIBBLE: 'Doble Bote',
  FOOT: 'Pie',
  THREE_SECONDS: '3 Segundos',
  PASSIVE: 'Pasivo',
  FOUL: 'Falta',
  PENALTY: 'Penalti (7m)'
};

export const FoulForm: React.FC<FoulFormProps> = ({
  ourPlayers,
  onSubmit,
  initialEvent,
}) => {
  const [event, setEvent] = useState<PendingEvent | null>(
    initialEvent || {
      kind: 'FOUL',
      participants: []
    }
  );

  const handlePlayerSelect = useCallback((
    player: Player, 
    role: ParticipantRole, 
    side: 'OURS', 
    replaceExisting: boolean
  ) => {
    const newParticipant = {
      role,
      side,
      userId: player.id,
      displayName: `${player.name} (#${player.number})`
    };
    
    setEvent(prev => {
      if (!prev) return null;
      if (replaceExisting) {
        return {
          ...prev,
          participants: [newParticipant]
        };
      } else {
        return {
          ...prev,
          participants: [
            ...prev.participants.filter((p: any) => p.role !== role),
            newParticipant
          ]
        };
      }
    });
  }, []);

  const handleRemoveParticipant = useCallback((role: ParticipantRole, side: 'OURS' | 'OPPONENT') => {
    setEvent(prev => {
      if (!prev) return null;
      return {
        ...prev,
        participants: prev.participants.filter((p: any) => !(p.role === role && p.side === side))
      };
    });
  }, []);

  const handleAddOpponent = useCallback((role: ParticipantRole, number: number) => {
    const newParticipant = {
      role,
      side: 'OPPONENT' as const,
      opponentShirtNumber: number,
      displayName: `Rival #${number}`
    };

    setEvent(prev => {
      if (!prev) return null;
      return {
        ...prev,
        participants: [
          ...prev.participants.filter((p: any) => p.role !== role),
          newParticipant
        ]
      };
    });
  }, []);

  const validateFoul = (event: PendingEvent): { valid: boolean; error?: string } => {
    if (!event.foulType) return { valid: false, error: 'Selecciona el tipo de falta' };
    if (event.foulType === 'PASSIVE') return { valid: true };
    if (['WALKING', 'DOUBLE_DRIBBLE', 'FOOT', 'THREE_SECONDS'].includes(event.foulType)) {
      if (event.participants.length !== 1) return { valid: false, error: 'Se requiere 1 participante' };
      if (event.participants[0].role !== 'PRIMARY') return { valid: false, error: 'El participante debe ser PRIMARY' };
    } else {
      if (event.participants.length !== 2) return { valid: false, error: 'Se requieren 2 participantes' };
      const hasCommitter = event.participants.some(p => p.side === 'OURS' && p.role === 'PRIMARY');
      const hasVictim = event.participants.some(p => p.side === 'OPPONENT' && p.role === 'SECONDARY');
      if (!hasCommitter || !hasVictim) return { valid: false, error: 'Falta el que comete (nuestro) o la víctima (rival)' };
    }
    return { valid: true };
  };

  const handleSubmit = () => {
    if (!event) return;
    
    const validation = validateFoul(event);
    if (!validation.valid) {
      Toast.show({
        type: 'error',
        text1: 'Error de Validación',
        text2: validation.error
      });
      return;
    }
    
    onSubmit(event);
  };

  const isSimpleFoul = event?.foulType && 
    ['WALKING', 'DOUBLE_DRIBBLE', 'FOOT', 'THREE_SECONDS'].includes(event.foulType);
  const isComplexFoul = event?.foulType && 
    ['FOUL', 'PENALTY'].includes(event.foulType);

  return (
    <View>
      {/* Foul Type */}
      <ThemedText type="subtitle" style={tw`mb-2`}>Tipo de Falta</ThemedText>
      <View style={tw`flex-row flex-wrap mb-4`}>
        {(Object.keys(foulTypeLabels) as FoulType[]).map(foul => (
          <TouchableOpacity
            key={foul}
            onPress={() => setEvent({ ...event!, foulType: foul, participants: [] })}
            style={tw`${event?.foulType === foul ? 'bg-orange-600' : 'bg-gray-700'} rounded-lg px-3 py-2 m-1`}
          >
            <Text style={tw`text-white font-semibold text-xs`}>{foulTypeLabels[foul]}</Text>
          </TouchableOpacity>
        ))}
      </View>

      {/* Simple Foul - 1 participant */}
      {isSimpleFoul && (
<PlayerPicker 
            role="PRIMARY" 
            side="OURS" 
            label="Jugador que Cometió la Falta" 
            replaceExisting 
            ourPlayers={ourPlayers}
            onPlayerSelect={handlePlayerSelect}
            onRemoveParticipant={handleRemoveParticipant}
            pendingEvent={event}
          />
      )}

      {/* Complex Foul - 2 participants */}
      {isComplexFoul && (
        <View>
          <PlayerPicker 
            role="PRIMARY" 
            side="OURS" 
            label="Jugador que Comete (Nuestro)" 
            ourPlayers={ourPlayers}
            onPlayerSelect={handlePlayerSelect}
            onRemoveParticipant={handleRemoveParticipant}
            pendingEvent={event}
          />
          <OpponentPicker 
            role="SECONDARY" 
            label="Jugador Víctima (Rival)" 
            pendingEvent={event}
            onRemoveParticipant={handleRemoveParticipant}
            onAddOpponent={handleAddOpponent}
          />
        </View>
      )}

      {/* Submit Button */}
      <View style={tw`mt-4`}>
        <ThemedButton
          onPress={handleSubmit}
          title={initialEvent ? "Actualizar Falta" : "Registrar Falta"}
          variant="primary"
        />
      </View>
    </View>
  );
};
