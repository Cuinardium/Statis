import React, { useState, useEffect, useRef } from 'react';
import { View, Text, TouchableOpacity, ScrollView, Alert, Modal, TextInput, FlatList } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useRouter } from 'expo-router';
import tw from 'twrnc';
import { IconSymbol } from '@/components/ui/IconSymbol';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';

// Enums matching the API
type EventKind = 'SHOT' | 'SANCTION' | 'FOUL' | 'SUBSTITUTION' | 'TURNOVER' | 'TIMEOUT' | 'THROW_IN';
type ShotResult = 'OUTSIDE' | 'CLANK' | 'TOP_LEFT' | 'TOP_CENTER' | 'TOP_RIGHT' | 
                  'CENTER_LEFT' | 'CENTER' | 'CENTER_RIGHT' | 'BOTTOM_LEFT' | 'BOTTOM_CENTER' | 'BOTTOM_RIGHT';
type Zone = 'LEFT' | 'CENTER_LEFT' | 'CENTER' | 'CENTER_RIGHT' | 'RIGHT' | 'PENALTY_POINT';
type Sanction = 'YELLOW' | 'TWO_MIN' | 'RED' | 'BLUE' | 'DISQUALIFICATION';
type FoulType = 'WALKING' | 'DOUBLE_DRIBBLE' | 'FOOT' | 'THREE_SECONDS' | 'PASSIVE' | 'FOUL' | 'PENALTY';
type TurnoverReason = 'BAD_PASS' | 'BAD_CONTROL';
type Side = 'OURS' | 'OPPONENT';
type ParticipantRole = 'PRIMARY' | 'SECONDARY';

type Player = {
  id: number;
  number: number;
  name: string;
};

type EventParticipant = {
  role: ParticipantRole;
  side: Side;
  userId?: number;
  opponentShirtNumber?: number;
  displayName?: string; // For UI display
};

type PendingEvent = {
  kind: EventKind;
  shotResult?: ShotResult;
  shotZone?: Zone;
  shotConverted?: boolean;
  sanction?: Sanction;
  foulType?: FoulType;
  turnoverReason?: TurnoverReason;
  side?: Side;
  participants: EventParticipant[];
};

type RegisteredEvent = PendingEvent & {
  id: string;
  clockSeconds: number;
};

// Translation helpers
const eventKindLabels: Record<EventKind, string> = {
  SHOT: 'Tiro',
  SANCTION: 'Sanción',
  FOUL: 'Falta',
  SUBSTITUTION: 'Cambio',
  TURNOVER: 'Pérdida',
  TIMEOUT: 'Tiempo Muerto',
  THROW_IN: 'Saque'
};

const zoneLabels: Record<Zone, string> = {
  LEFT: 'Izquierda',
  CENTER_LEFT: 'Centro-Izq',
  CENTER: 'Centro',
  CENTER_RIGHT: 'Centro-Der',
  RIGHT: 'Derecha',
  PENALTY_POINT: '7m'
};

const sanctionLabels: Record<Sanction, string> = {
  YELLOW: 'Amarilla',
  TWO_MIN: '2 Min',
  RED: 'Roja',
  BLUE: 'Azul',
  DISQUALIFICATION: 'Descalificación'
};

const foulTypeLabels: Record<FoulType, string> = {
  WALKING: 'Pasos',
  DOUBLE_DRIBBLE: 'Doble Bote',
  FOOT: 'Pie',
  THREE_SECONDS: '3 Segundos',
  PASSIVE: 'Pasivo',
  FOUL: 'Falta',
  PENALTY: 'Penalti (7m)'
};

const turnoverReasonLabels: Record<TurnoverReason, string> = {
  BAD_PASS: 'Mal Pase',
  BAD_CONTROL: 'Mal Control'
};

export default function MatchInputScreen() {
  const router = useRouter();
  
  // Timer state
  const [seconds, setSeconds] = useState(0);
  const [isRunning, setIsRunning] = useState(false);
  const intervalRef = useRef<number | null>(null);
  const [halfDuration, setHalfDuration] = useState<20 | 25 | 30>(30);
  
  // Score state
  const [homeScore, setHomeScore] = useState(0);
  const [awayScore, setAwayScore] = useState(0);

  // Players state (mock data)
  const [ourPlayers, setOurPlayers] = useState<Player[]>([
    { id: 1, number: 1, name: 'Jugador 1' },
    { id: 2, number: 2, name: 'Jugador 2' },
    { id: 3, number: 3, name: 'Jugador 3' },
    { id: 4, number: 4, name: 'Jugador 4' },
    { id: 5, number: 5, name: 'Jugador 5' },
    { id: 6, number: 6, name: 'Jugador 6' },
    { id: 7, number: 7, name: 'Jugador 7' },
    { id: 8, number: 8, name: 'Jugador 8' },
    { id: 9, number: 9, name: 'Jugador 9' },
    { id: 10, number: 10, name: 'Jugador 10' },
  ]);

  // Event registration state
  const [selectedEventKind, setSelectedEventKind] = useState<EventKind | null>(null);
  const [pendingEvent, setPendingEvent] = useState<PendingEvent | null>(null);
  const [showOpponentNumberModal, setShowOpponentNumberModal] = useState(false);
  const [opponentNumber, setOpponentNumber] = useState('');
  const [pendingParticipantRole, setPendingParticipantRole] = useState<ParticipantRole | null>(null);

  // Registered events list
  const [registeredEvents, setRegisteredEvents] = useState<RegisteredEvent[]>([]);
  const [viewMode, setViewMode] = useState<'input' | 'review'>('input');
  const [editingEventId, setEditingEventId] = useState<string | null>(null);

  // Timer logic
  useEffect(() => {
    if (isRunning) {
      intervalRef.current = setInterval(() => {
        setSeconds((prev) => prev + 1);
      }, 250);
    } else {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
        intervalRef.current = null;
      }
    }
    return () => {
      if (intervalRef.current) clearInterval(intervalRef.current);
    };
  }, [isRunning]);

  // Check if timer has reached the limit (full match duration)
  useEffect(() => {
    const fullMatchDuration = halfDuration * 2 * 60; // Convert to seconds
    if (seconds >= fullMatchDuration && isRunning) {
      setIsRunning(false);
      Alert.alert(
        'Tiempo Terminado',
        'El partido ha finalizado. Revisa los eventos registrados.',
        [
          {
            text: 'Ver Eventos',
            onPress: () => setViewMode('review')
          }
        ]
      );
    }
  }, [seconds, halfDuration, isRunning]);

  const formatTime = (totalSeconds: number): string => {
    const mins = Math.floor(totalSeconds / 60);
    const secs = totalSeconds % 60;
    return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
  };

  const toggleTimer = () => setIsRunning(!isRunning);
  const adjustTime = (amount: number) => setSeconds((prev) => Math.max(0, prev + amount));
  
  const toggleHalfDuration = () => {
    setHalfDuration((prev) => {
      if (prev === 20) return 25;
      if (prev === 25) return 30;
      return 20;
    });
  };

  // Event handlers
  const startNewEvent = (kind: EventKind) => {
    setIsRunning(false);
    setSelectedEventKind(kind);
    setPendingEvent({
      kind,
      participants: []
    });
  };

  const cancelEvent = () => {
    setSelectedEventKind(null);
    setPendingEvent(null);
    setEditingEventId(null);
  };

  const addOurPlayerParticipant = (player: Player, role: ParticipantRole) => {
    if (!pendingEvent) return;
    
    const newParticipant: EventParticipant = {
      role,
      side: 'OURS',
      userId: player.id,
      displayName: `${player.name} (#${player.number})`
    };

    setPendingEvent({
      ...pendingEvent,
      participants: [...pendingEvent.participants, newParticipant]
    });
  };

  const openOpponentModal = (role: ParticipantRole) => {
    setPendingParticipantRole(role);
    setOpponentNumber('');
    setShowOpponentNumberModal(true);
  };

  const addOpponentParticipant = () => {
    if (!pendingEvent || !pendingParticipantRole || !opponentNumber) return;
    
    const number = parseInt(opponentNumber);
    if (isNaN(number) || number < 1 || number > 99) {
      Alert.alert('Error', 'Ingrese un número válido (1-99)');
      return;
    }

    const newParticipant: EventParticipant = {
      role: pendingParticipantRole,
      side: 'OPPONENT',
      opponentShirtNumber: number,
      displayName: `Rival #${number}`
    };

    setPendingEvent({
      ...pendingEvent,
      participants: [...pendingEvent.participants, newParticipant]
    });

    setShowOpponentNumberModal(false);
    setPendingParticipantRole(null);
  };

  const removeParticipant = (index: number) => {
    if (!pendingEvent) return;
    setPendingEvent({
      ...pendingEvent,
      participants: pendingEvent.participants.filter((_, i) => i !== index)
    });
  };

  const submitEvent = () => {
    if (!pendingEvent) return;

    // Validate based on event kind
    const validation = validateEvent(pendingEvent);
    if (!validation.valid) {
      Alert.alert('Error de Validación', validation.error);
      return;
    }

    // Update score if it's a goal
    if (pendingEvent.kind === 'SHOT' && pendingEvent.shotConverted) {
      setHomeScore(prev => prev + 1);
    }

    if (editingEventId) {
      // Update existing event
      setRegisteredEvents(prev =>
        prev.map(evt =>
          evt.id === editingEventId
            ? { ...pendingEvent, id: editingEventId, clockSeconds: seconds }
            : evt
        )
      );
      Alert.alert('Evento Actualizado', 'El evento ha sido actualizado correctamente');
      setEditingEventId(null);
    } else {
      // Add new event
      const newEvent: RegisteredEvent = {
        ...pendingEvent,
        id: Date.now().toString(),
        clockSeconds: seconds
      };
      setRegisteredEvents(prev => [...prev, newEvent]);
      Alert.alert('Evento Registrado', `${eventKindLabels[pendingEvent.kind]} registrado a los ${formatTime(seconds)}`);
    }

    cancelEvent();
  };

  const deleteEvent = (eventId: string) => {
    Alert.alert(
      'Eliminar Evento',
      '¿Estás seguro de que quieres eliminar este evento?',
      [
        { text: 'Cancelar', style: 'cancel' },
        {
          text: 'Eliminar',
          style: 'destructive',
          onPress: () => {
            setRegisteredEvents(prev => prev.filter(evt => evt.id !== eventId));
          }
        }
      ]
    );
  };

  const editEvent = (event: RegisteredEvent) => {
    setEditingEventId(event.id);
    setSelectedEventKind(event.kind);
    setPendingEvent({
      kind: event.kind,
      shotResult: event.shotResult,
      shotZone: event.shotZone,
      shotConverted: event.shotConverted,
      sanction: event.sanction,
      foulType: event.foulType,
      turnoverReason: event.turnoverReason,
      side: event.side,
      participants: event.participants
    });
    setViewMode('input');
  };

  const submitAllToAPI = async () => {
    if (registeredEvents.length === 0) {
      Alert.alert('Sin Eventos', 'No hay eventos para enviar');
      return;
    }

    Alert.alert(
      'Enviar Eventos',
      `¿Confirmas el envío de ${registeredEvents.length} evento(s) al servidor?`,
      [
        { text: 'Cancelar', style: 'cancel' },
        {
          text: 'Enviar',
          onPress: async () => {
            try {
              // TODO: Replace with actual API calls
              console.log('Sending events to API:', registeredEvents);
              
              // Simulate API calls
              for (const event of registeredEvents) {
                // await createEvent(matchId, event);
                console.log('Sending event:', event);
              }

              Alert.alert(
                'Éxito',
                'Todos los eventos han sido enviados correctamente',
                [
                  {
                    text: 'OK',
                    onPress: () => {
                      setRegisteredEvents([]);
                      setViewMode('input');
                    }
                  }
                ]
              );
            } catch (error) {
              Alert.alert('Error', 'Hubo un error al enviar los eventos. Intenta nuevamente.');
              console.error('Error sending events:', error);
            }
          }
        }
      ]
    );
  };

  const validateEvent = (event: PendingEvent): { valid: boolean; error?: string } => {
    switch (event.kind) {
      case 'SHOT':
        if (!event.shotResult) return { valid: false, error: 'Selecciona el resultado del tiro' };
        if (!event.shotZone) return { valid: false, error: 'Selecciona la zona del tiro' };
        if (event.shotConverted === undefined) return { valid: false, error: 'Error en conversión del tiro' };
        if (event.participants.length !== 2) return { valid: false, error: 'Se requieren 2 participantes (tirador y defensor)' };
        const hasShooter = event.participants.some(p => p.side === 'OURS' && p.role === 'PRIMARY');
        const hasDefender = event.participants.some(p => p.side === 'OPPONENT' && p.role === 'SECONDARY');
        if (!hasShooter || !hasDefender) return { valid: false, error: 'Falta tirador (nuestro) o defensor (rival)' };
        return { valid: true };

      case 'SANCTION':
        if (!event.sanction) return { valid: false, error: 'Selecciona el tipo de sanción' };
        if (event.participants.length !== 1) return { valid: false, error: 'Se requiere 1 participante' };
        if (event.participants[0].role !== 'PRIMARY') return { valid: false, error: 'El participante debe ser PRIMARY' };
        return { valid: true };

      case 'FOUL':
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

      case 'SUBSTITUTION':
        if (event.participants.length !== 2) return { valid: false, error: 'Se requieren 2 participantes' };
        if (event.participants[0].side !== event.participants[1].side) {
          return { valid: false, error: 'Los participantes deben ser del mismo equipo' };
        }
        const hasLeaving = event.participants.some(p => p.role === 'PRIMARY');
        const hasEntering = event.participants.some(p => p.role === 'SECONDARY');
        if (!hasLeaving || !hasEntering) {
          return { valid: false, error: 'Falta el jugador que sale (PRIMARY) o entra (SECONDARY)' };
        }
        return { valid: true };

      case 'TURNOVER':
        if (!event.turnoverReason) return { valid: false, error: 'Selecciona la razón de la pérdida' };
        if (event.participants.length !== 1) return { valid: false, error: 'Se requiere 1 participante' };
        if (event.participants[0].role !== 'PRIMARY') return { valid: false, error: 'El participante debe ser PRIMARY' };
        return { valid: true };

      case 'TIMEOUT':
      case 'THROW_IN':
        if (!event.side) return { valid: false, error: 'Selecciona el equipo' };
        return { valid: true };

      default:
        return { valid: false, error: 'Tipo de evento desconocido' };
    }
  };

  // Get event summary text
  const getEventSummary = (event: RegisteredEvent): string => {
    let summary = eventKindLabels[event.kind];
    
    switch (event.kind) {
      case 'SHOT':
        summary += ` - Zona: ${event.shotZone ? zoneLabels[event.shotZone] : '?'}`;
        summary += ` - ${event.shotConverted ? '⚽ GOL' : 'No convertido'}`;
        break;
      case 'SANCTION':
        summary += ` - ${event.sanction ? sanctionLabels[event.sanction] : '?'}`;
        break;
      case 'FOUL':
        summary += ` - ${event.foulType ? foulTypeLabels[event.foulType] : '?'}`;
        break;
      case 'TURNOVER':
        summary += ` - ${event.turnoverReason ? turnoverReasonLabels[event.turnoverReason] : '?'}`;
        break;
      case 'TIMEOUT':
      case 'THROW_IN':
        summary += ` - ${event.side === 'OURS' ? 'Nuestro' : 'Rival'}`;
        break;
    }

    if (event.participants.length > 0) {
      summary += ` - ${event.participants.map(p => p.displayName).join(', ')}`;
    }

    return summary;
  };

  // Render review screen
  const renderReviewScreen = () => (
    <View style={tw`flex-1`}>
      <View style={tw`px-6 py-4`}>
        <View style={tw`flex-row items-center justify-between mb-4`}>
          <Text style={tw`text-white text-2xl font-bold`}>
            Eventos Registrados ({registeredEvents.length})
          </Text>
          <TouchableOpacity onPress={() => setViewMode('input')}>
            <Text style={tw`text-green-500 font-semibold`}>+ Agregar</Text>
          </TouchableOpacity>
        </View>

        {registeredEvents.length === 0 ? (
          <View style={tw`flex-1 justify-center items-center py-20`}>
            <MaterialIcons name="event-note" size={64} color="#4b5563" />
            <Text style={tw`text-gray-400 text-lg mt-4`}>No hay eventos registrados</Text>
            <TouchableOpacity
              onPress={() => setViewMode('input')}
              style={tw`bg-green-600 rounded-lg px-6 py-3 mt-6`}
            >
              <Text style={tw`text-white font-semibold`}>Agregar Primer Evento</Text>
            </TouchableOpacity>
          </View>
        ) : (
          <View>
            <FlatList
              data={registeredEvents.sort((a, b) => a.clockSeconds - b.clockSeconds)}
              keyExtractor={(item) => item.id}
              renderItem={({ item }) => (
                <View style={tw`bg-gray-800 rounded-xl p-4 mb-3`}>
                  <View style={tw`flex-row items-start justify-between`}>
                    <View style={tw`flex-1 mr-3`}>
                      <View style={tw`flex-row items-center mb-2`}>
                        <View style={tw`${
                          item.kind === 'SHOT' ? 'bg-blue-600' :
                          item.kind === 'SANCTION' ? 'bg-red-600' :
                          item.kind === 'FOUL' ? 'bg-orange-600' :
                          item.kind === 'SUBSTITUTION' ? 'bg-green-600' :
                          item.kind === 'TURNOVER' ? 'bg-purple-600' :
                          item.kind === 'TIMEOUT' ? 'bg-yellow-600' :
                          'bg-teal-600'
                        } rounded px-2 py-1 mr-2`}>
                          <Text style={tw`text-white text-xs font-bold`}>
                            {formatTime(item.clockSeconds)}
                          </Text>
                        </View>
                        <Text style={tw`text-white font-bold text-base`}>
                          {eventKindLabels[item.kind]}
                        </Text>
                      </View>
                      <Text style={tw`text-gray-300 text-sm`}>
                        {getEventSummary(item)}
                      </Text>
                    </View>
                    <View style={tw`flex-row`}>
                      <TouchableOpacity
                        onPress={() => editEvent(item)}
                        style={tw`bg-blue-600 rounded-lg p-2 mr-2`}
                      >
                        <MaterialIcons name="edit" size={20} color="white" />
                      </TouchableOpacity>
                      <TouchableOpacity
                        onPress={() => deleteEvent(item.id)}
                        style={tw`bg-red-600 rounded-lg p-2`}
                      >
                        <MaterialIcons name="delete" size={20} color="white" />
                      </TouchableOpacity>
                    </View>
                  </View>
                </View>
              )}
              showsVerticalScrollIndicator={false}
              contentContainerStyle={tw`pb-32`}
            />

            {/* Floating Submit Button */}
            <View style={tw`absolute bottom-0 left-0 right-0 bg-black/90 p-4 border-t-2 border-gray-700`}>
              <TouchableOpacity
                onPress={submitAllToAPI}
                style={tw`bg-green-600 rounded-xl py-4`}
              >
                <Text style={tw`text-white font-bold text-lg text-center`}>
                  Terminar Partido
                </Text>
              </TouchableOpacity>
            </View>
          </View>
        )}
      </View>
    </View>
  );

  // Render event-specific form
  const renderEventForm = () => {
    if (!selectedEventKind || !pendingEvent) return null;

    switch (selectedEventKind) {
      case 'SHOT':
        return renderShotForm();
      case 'SANCTION':
        return renderSanctionForm();
      case 'FOUL':
        return renderFoulForm();
      case 'SUBSTITUTION':
        return renderSubstitutionForm();
      case 'TURNOVER':
        return renderTurnoverForm();
      case 'TIMEOUT':
      case 'THROW_IN':
        return renderSideSelectionForm();
      default:
        return null;
    }
  };

  const renderShotForm = () => (
    <View>
      {/* Participants */}
      <Text style={tw`text-white text-lg font-bold mb-2`}>Participantes</Text>
      
      {/* Shooter (OURS, PRIMARY) */}
      <View style={tw`mb-3`}>
        <Text style={tw`text-gray-400 text-sm mb-1`}>
          Tirador (Nuestro) {pendingEvent?.participants.some(p => p.side === 'OURS' && p.role === 'PRIMARY') && '✓'}
        </Text>
        {!pendingEvent?.participants.some(p => p.side === 'OURS' && p.role === 'PRIMARY') && (
          <ScrollView horizontal showsHorizontalScrollIndicator={false} style={tw`flex-row`}>
            {ourPlayers.map(player => (
              <TouchableOpacity
                key={player.id}
                onPress={() => addOurPlayerParticipant(player, 'PRIMARY')}
                style={tw`bg-blue-600 rounded-lg px-3 py-2 mr-2`}
              >
                <Text style={tw`text-white font-semibold`}>#{player.number}</Text>
              </TouchableOpacity>
            ))}
          </ScrollView>
        )}
      </View>

      {/* Defender (OPPONENT, SECONDARY) */}
      <View style={tw`mb-4`}>
        <Text style={tw`text-gray-400 text-sm mb-1`}>
          Defensor (Rival) {pendingEvent?.participants.some(p => p.side === 'OPPONENT' && p.role === 'SECONDARY') && '✓'}
        </Text>
        {!pendingEvent?.participants.some(p => p.side === 'OPPONENT' && p.role === 'SECONDARY') && (
          <TouchableOpacity
            onPress={() => openOpponentModal('SECONDARY')}
            style={tw`bg-red-600 rounded-lg px-4 py-3`}
          >
            <Text style={tw`text-white font-semibold text-center`}>+ Agregar Rival</Text>
          </TouchableOpacity>
        )}
      </View>

      {/* Shot Zone */}
      <Text style={tw`text-white text-lg font-bold mb-2`}>
        Zona del Tiro {pendingEvent?.shotZone && '✓'}
      </Text>
      <View style={tw`flex-row flex-wrap mb-4`}>
        {(Object.keys(zoneLabels) as Zone[]).map(zone => (
          <TouchableOpacity
            key={zone}
            onPress={() => setPendingEvent({ ...pendingEvent!, shotZone: zone })}
            style={tw`${pendingEvent?.shotZone === zone ? 'bg-green-600' : 'bg-gray-700'} rounded-lg px-3 py-2 m-1`}
          >
            <Text style={tw`text-white font-semibold text-xs`}>{zoneLabels[zone]}</Text>
          </TouchableOpacity>
        ))}
      </View>

      {/* Shot Result (Goal Grid + Outside/Post) */}
      <Text style={tw`text-white text-lg font-bold mb-2`}>
        Resultado {pendingEvent?.shotResult && '✓'}
      </Text>
      
      {/* Non-goal results */}
      <View style={tw`flex-row mb-2`}>
        <TouchableOpacity
          onPress={() => setPendingEvent({ 
            ...pendingEvent!, 
            shotResult: 'OUTSIDE', 
            shotConverted: false 
          })}
          style={tw`${pendingEvent?.shotResult === 'OUTSIDE' ? 'bg-purple-600' : 'bg-gray-700'} rounded-lg px-4 py-2 mr-2 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Fuera</Text>
        </TouchableOpacity>
        <TouchableOpacity
          onPress={() => setPendingEvent({ 
            ...pendingEvent!, 
            shotResult: 'CLANK', 
            shotConverted: false 
          })}
          style={tw`${pendingEvent?.shotResult === 'CLANK' ? 'bg-purple-600' : 'bg-gray-700'} rounded-lg px-4 py-2 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Poste</Text>
        </TouchableOpacity>
      </View>

      {/* Goal grid - 3x3 */}
      <View style={tw`bg-white rounded-lg p-2 mb-4`}>
        {[
          ['TOP_LEFT', 'TOP_CENTER', 'TOP_RIGHT'],
          ['CENTER_LEFT', 'CENTER', 'CENTER_RIGHT'],
          ['BOTTOM_LEFT', 'BOTTOM_CENTER', 'BOTTOM_RIGHT']
        ].map((row, rowIndex) => (
          <View key={rowIndex} style={tw`flex-row`}>
            {row.map((result) => (
              <TouchableOpacity
                key={result}
                onPress={() => setPendingEvent({ 
                  ...pendingEvent!, 
                  shotResult: result as ShotResult, 
                  shotConverted: true 
                })}
                style={tw`flex-1 h-16 border-2 border-gray-800 items-center justify-center ${
                  pendingEvent?.shotResult === result ? 'bg-green-500' : 'bg-gray-200'
                }`}
              >
                <Text style={tw`${pendingEvent?.shotResult === result ? 'text-white' : 'text-gray-600'} text-2xl font-bold`}>
                  ⚽
                </Text>
              </TouchableOpacity>
            ))}
          </View>
        ))}
      </View>
    </View>
  );

  const renderSanctionForm = () => (
    <View>
      {/* Participant */}
      <Text style={tw`text-white text-lg font-bold mb-2`}>Jugador Sancionado</Text>
      <View style={tw`flex-row mb-4`}>
        <TouchableOpacity
          onPress={() => {
            // Select from our players
            Alert.alert('Seleccionar Jugador', 'Implementar selector de jugadores');
          }}
          style={tw`bg-blue-600 rounded-lg px-4 py-3 mr-2 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Nuestro Equipo</Text>
        </TouchableOpacity>
        <TouchableOpacity
          onPress={() => openOpponentModal('PRIMARY')}
          style={tw`bg-red-600 rounded-lg px-4 py-3 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Rival</Text>
        </TouchableOpacity>
      </View>

      {/* Sanction Type */}
      <Text style={tw`text-white text-lg font-bold mb-2`}>Tipo de Sanción</Text>
      <View style={tw`flex-row flex-wrap mb-4`}>
        {(Object.keys(sanctionLabels) as Sanction[]).map(sanction => (
          <TouchableOpacity
            key={sanction}
            onPress={() => setPendingEvent({ ...pendingEvent!, sanction })}
            style={tw`${pendingEvent?.sanction === sanction ? 'bg-red-600' : 'bg-gray-700'} rounded-lg px-3 py-2 m-1`}
          >
            <Text style={tw`text-white font-semibold`}>{sanctionLabels[sanction]}</Text>
          </TouchableOpacity>
        ))}
      </View>
    </View>
  );

  const renderFoulForm = () => (
    <View>
      {/* Foul Type */}
      <Text style={tw`text-white text-lg font-bold mb-2`}>Tipo de Falta</Text>
      <View style={tw`flex-row flex-wrap mb-4`}>
        {(Object.keys(foulTypeLabels) as FoulType[]).map(foul => (
          <TouchableOpacity
            key={foul}
            onPress={() => setPendingEvent({ ...pendingEvent!, foulType: foul, participants: [] })}
            style={tw`${pendingEvent?.foulType === foul ? 'bg-orange-600' : 'bg-gray-700'} rounded-lg px-3 py-2 m-1`}
          >
            <Text style={tw`text-white font-semibold text-xs`}>{foulTypeLabels[foul]}</Text>
          </TouchableOpacity>
        ))}
      </View>

      {/* Participants based on foul type */}
      {pendingEvent?.foulType && pendingEvent.foulType !== 'PASSIVE' && (
        <View>
          <Text style={tw`text-white text-lg font-bold mb-2`}>Participantes</Text>
          {['WALKING', 'DOUBLE_DRIBBLE', 'FOOT', 'THREE_SECONDS'].includes(pendingEvent.foulType) ? (
            <Text style={tw`text-gray-400 text-sm mb-2`}>Selecciona el jugador que cometió la falta</Text>
          ) : (
            <Text style={tw`text-gray-400 text-sm mb-2`}>Selecciona quien comete (nuestro) y la víctima (rival)</Text>
          )}
        </View>
      )}
    </View>
  );

  const renderSubstitutionForm = () => (
    <View>
      <Text style={tw`text-white text-lg font-bold mb-2`}>Cambio</Text>
      <Text style={tw`text-gray-400 text-sm mb-2`}>
        Selecciona el jugador que sale (PRIMARY) y el que entra (SECONDARY)
      </Text>
      <View style={tw`flex-row mb-4`}>
        <TouchableOpacity
          onPress={() => Alert.alert('Nuestro Equipo', 'Implementar selector de cambio')}
          style={tw`bg-blue-600 rounded-lg px-4 py-3 mr-2 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Nuestro Cambio</Text>
        </TouchableOpacity>
        <TouchableOpacity
          onPress={() => Alert.alert('Rival', 'Implementar selector de cambio rival')}
          style={tw`bg-red-600 rounded-lg px-4 py-3 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Cambio Rival</Text>
        </TouchableOpacity>
      </View>
    </View>
  );

  const renderTurnoverForm = () => (
    <View>
      {/* Participant */}
      <Text style={tw`text-white text-lg font-bold mb-2`}>Jugador que Perdió el Balón</Text>
      <ScrollView horizontal showsHorizontalScrollIndicator={false} style={tw`mb-4`}>
        {ourPlayers.map(player => (
          <TouchableOpacity
            key={player.id}
            onPress={() => addOurPlayerParticipant(player, 'PRIMARY')}
            style={tw`${pendingEvent?.participants.some(p => p.userId === player.id) ? 'bg-purple-600' : 'bg-gray-700'} rounded-lg px-3 py-2 mr-2`}
          >
            <Text style={tw`text-white font-semibold`}>#{player.number}</Text>
          </TouchableOpacity>
        ))}
      </ScrollView>

      {/* Turnover Reason */}
      <Text style={tw`text-white text-lg font-bold mb-2`}>Razón</Text>
      <View style={tw`flex-row mb-4`}>
        {(Object.keys(turnoverReasonLabels) as TurnoverReason[]).map(reason => (
          <TouchableOpacity
            key={reason}
            onPress={() => setPendingEvent({ ...pendingEvent!, turnoverReason: reason })}
            style={tw`${pendingEvent?.turnoverReason === reason ? 'bg-purple-600' : 'bg-gray-700'} rounded-lg px-4 py-3 mr-2 flex-1`}
          >
            <Text style={tw`text-white font-semibold text-center`}>{turnoverReasonLabels[reason]}</Text>
          </TouchableOpacity>
        ))}
      </View>
    </View>
  );

  const renderSideSelectionForm = () => (
    <View>
      <Text style={tw`text-white text-lg font-bold mb-2`}>Equipo</Text>
      <View style={tw`flex-row mb-4`}>
        <TouchableOpacity
          onPress={() => setPendingEvent({ ...pendingEvent!, side: 'OURS' })}
          style={tw`${pendingEvent?.side === 'OURS' ? 'bg-blue-600' : 'bg-gray-700'} rounded-lg px-4 py-3 mr-2 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Nuestro</Text>
        </TouchableOpacity>
        <TouchableOpacity
          onPress={() => setPendingEvent({ ...pendingEvent!, side: 'OPPONENT' })}
          style={tw`${pendingEvent?.side === 'OPPONENT' ? 'bg-red-600' : 'bg-gray-700'} rounded-lg px-4 py-3 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Rival</Text>
        </TouchableOpacity>
      </View>
    </View>
  );

  return (
    <SafeAreaView style={tw`flex-1 bg-black`}>
      {/* Sticky Header */}
      <View style={tw`bg-gray-900 border-b-2 border-gray-700 px-6 py-3`}>
        <View style={tw`flex-row items-center justify-between mb-2`}>
          <TouchableOpacity onPress={() => router.back()}>
            <IconSymbol name="chevron.left" size={24} color="#22c55e" />
          </TouchableOpacity>

          {/* Review Button */}
          <TouchableOpacity
            onPress={() => setViewMode(viewMode === 'input' ? 'review' : 'input')}
            style={tw`bg-blue-600 rounded-lg px-3 py-2 relative`}
          >
            <MaterialIcons name="list" size={24} color="white" />
            {registeredEvents.length > 0 && (
              <View style={tw`absolute -top-1 -right-1 bg-red-600 rounded-full w-5 h-5 items-center justify-center`}>
                <Text style={tw`text-white text-xs font-bold`}>
                  {registeredEvents.length}
                </Text>
              </View>
            )}
          </TouchableOpacity>
        </View>

        {/* Score and Timer - only show in input mode */}
        {viewMode === 'input' && (
          <>
            {/* Score */}
            <View style={tw`items-center mb-3`}>
              <View style={tw`flex-row items-center justify-center`}>
                <Text style={tw`text-white text-3xl font-bold`}>{homeScore}</Text>
                <Text style={tw`text-gray-500 text-2xl font-bold mx-4`}>-</Text>
                <Text style={tw`text-white text-3xl font-bold`}>{awayScore}</Text>
              </View>
            </View>

            {/* Timer with Duration Button */}
            <View style={tw`flex-row items-center justify-center mb-2`}>
              <Text style={tw`text-white text-2xl font-bold font-mono mr-3`}>
                {formatTime(seconds)}
              </Text>
              <TouchableOpacity
                onPress={toggleHalfDuration}
                style={tw`bg-gray-700 px-3 py-1.5 rounded-lg`}
              >
                <Text style={tw`text-green-500 text-sm font-semibold`}>
                  {halfDuration}m
                </Text>
              </TouchableOpacity>
            </View>
            
            {/* Timer Controls */}
            <View style={tw`flex-row items-center justify-center`}>
              <TouchableOpacity
                onPress={() => adjustTime(-10)}
                style={tw`bg-gray-700 w-10 h-10 rounded-full items-center justify-center`}
              >
                <MaterialIcons name="replay-10" size={20} color="#22c55e" />
              </TouchableOpacity>

              <TouchableOpacity
                onPress={toggleTimer}
                style={tw`bg-green-600 w-14 h-14 rounded-full items-center justify-center mx-4`}
              >
                <MaterialIcons name={isRunning ? 'pause' : 'play-arrow'} size={32} color="white" />
              </TouchableOpacity>

              <TouchableOpacity
                onPress={() => adjustTime(10)}
                style={tw`bg-gray-700 w-10 h-10 rounded-full items-center justify-center`}
              >
                <MaterialIcons name="forward-10" size={20} color="#22c55e" />
              </TouchableOpacity>
            </View>
          </>
        )}

        {/* Score only for review mode */}
        {viewMode === 'review' && (
          <View style={tw`items-center`}>
            <View style={tw`flex-row items-center justify-center`}>
              <Text style={tw`text-white text-3xl font-bold`}>{homeScore}</Text>
              <Text style={tw`text-gray-500 text-2xl font-bold mx-4`}>-</Text>
              <Text style={tw`text-white text-3xl font-bold`}>{awayScore}</Text>
            </View>
          </View>
        )}
      </View>

      {viewMode === 'review' ? (
        renderReviewScreen()
      ) : (
        <ScrollView style={tw`flex-1`} showsVerticalScrollIndicator={false}>
        <View style={tw`px-6 py-4`}>
          {!selectedEventKind ? (
            // Event Type Selection
            <View>
              <Text style={tw`text-white text-2xl font-bold mb-4`}>Seleccionar Evento</Text>
              <View style={tw`flex-row flex-wrap`}>
                {(Object.keys(eventKindLabels) as EventKind[]).map(kind => {
                  const colors = {
                    SHOT: 'bg-blue-600',
                    SANCTION: 'bg-red-600',
                    FOUL: 'bg-orange-600',
                    SUBSTITUTION: 'bg-green-600',
                    TURNOVER: 'bg-purple-600',
                    TIMEOUT: 'bg-yellow-600',
                    THROW_IN: 'bg-teal-600'
                  };
                  return (
                    <TouchableOpacity
                      key={kind}
                      onPress={() => startNewEvent(kind)}
                      style={tw`${colors[kind]} rounded-lg px-4 py-4 m-2 w-[45%]`}
                    >
                      <Text style={tw`text-white font-bold text-lg text-center`}>
                        {eventKindLabels[kind]}
                      </Text>
                    </TouchableOpacity>
                  );
                })}
              </View>
            </View>
          ) : (
            // Event Form
            <View>
              <View style={tw`flex-row items-center justify-between mb-4`}>
                <View>
                  <Text style={tw`text-white text-2xl font-bold`}>
                    {eventKindLabels[selectedEventKind]}
                  </Text>
                  {editingEventId && (
                    <Text style={tw`text-blue-400 text-sm mt-1`}>Editando evento</Text>
                  )}
                </View>
                <TouchableOpacity onPress={cancelEvent}>
                  <Text style={tw`text-red-500 font-semibold`}>Cancelar</Text>
                </TouchableOpacity>
              </View>

              {/* Show selected participants */}
              {pendingEvent && pendingEvent.participants.length > 0 && (
                <View style={tw`bg-gray-800 rounded-lg p-3 mb-4`}>
                  <Text style={tw`text-green-400 font-bold mb-2`}>Participantes:</Text>
                  {pendingEvent.participants.map((p, i) => (
                    <View key={i} style={tw`flex-row items-center justify-between mb-1`}>
                      <Text style={tw`text-white`}>
                        {p.displayName} ({p.role === 'PRIMARY' ? 'Principal' : 'Secundario'})
                      </Text>
                      <TouchableOpacity onPress={() => removeParticipant(i)}>
                        <MaterialIcons name="close" size={20} color="#ef4444" />
                      </TouchableOpacity>
                    </View>
                  ))}
                </View>
              )}

              {renderEventForm()}

              {/* Submit Button */}
              <TouchableOpacity
                onPress={submitEvent}
                style={tw`${editingEventId ? 'bg-blue-600' : 'bg-green-600'} rounded-lg py-4 mt-4`}
              >
                <Text style={tw`text-white font-bold text-lg text-center`}>
                  {editingEventId ? 'Actualizar Evento' : 'Registrar Evento'}
                </Text>
              </TouchableOpacity>
            </View>
          )}
        </View>
        </ScrollView>
      )}

      {/* Opponent Number Modal */}
      <Modal
        visible={showOpponentNumberModal}
        transparent
        animationType="slide"
        onRequestClose={() => setShowOpponentNumberModal(false)}
      >
        <View style={tw`flex-1 justify-center items-center bg-black/80`}>
          <View style={tw`bg-gray-800 rounded-xl p-6 w-80`}>
            <Text style={tw`text-white text-xl font-bold mb-4`}>Número del Rival</Text>
            <TextInput
              style={tw`bg-gray-700 text-white rounded-lg px-4 py-3 mb-4 text-lg`}
              placeholder="Ej: 7"
              placeholderTextColor="#9ca3af"
              keyboardType="number-pad"
              value={opponentNumber}
              onChangeText={setOpponentNumber}
              maxLength={2}
            />
            <View style={tw`flex-row`}>
              <TouchableOpacity
                onPress={() => setShowOpponentNumberModal(false)}
                style={tw`bg-gray-600 rounded-lg px-4 py-3 mr-2 flex-1`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Cancelar</Text>
              </TouchableOpacity>
              <TouchableOpacity
                onPress={addOpponentParticipant}
                style={tw`bg-green-600 rounded-lg px-4 py-3 flex-1`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Agregar</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </SafeAreaView>
  );
}
