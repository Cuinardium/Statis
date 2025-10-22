import React, { useState, useEffect, useRef, useCallback, useMemo } from 'react';
import { View, Text, TouchableOpacity, ScrollView, TextInput, FlatList, ActivityIndicator, useColorScheme } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useRouter, useLocalSearchParams } from 'expo-router';
import tw from 'twrnc';
import Toast from 'react-native-toast-message';
import { IconSymbol } from '@/components/ui/IconSymbol';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';
import { Colors } from '@/constants/Colors';
import { ThemedCard } from '@/components/shared/ThemedCard';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedView } from '@/components/shared/ThemedView';
import { ThemedModal } from '@/components/shared/ThemedModal';
import { ThemedConfirmationModal } from '@/components/shared/ThemedConfirmationModal';
import { HalftimeStatsModal } from '@/components/stats/HalftimeStatsModal';
import { 
  ThemedButton,
  ThemedPlayerCard
} from '@/components/match-input/ThemedMatchComponents';
import { EventsService } from '@/api/events.service';
import { TeamMembersService } from '@/api/team-members.service';
import { UsersService } from '@/api/users.service';
import { MatchesService } from '@/api/matches.service';
import type {
  EventKind,
  ShotResult,
  Zone,
  Sanction,
  FoulType,
  TurnoverReason,
  Side,
  ParticipantRole,
  CreateEventParticipantRequest,
  CreateEventRequest,
  EventDto,
  TeamMemberDto,
  UserDto,
  AssignmentDto
} from '@/api/types';

type Player = {
  id: number;
  number: number;
  name: string;
};

type EventParticipant = CreateEventParticipantRequest & {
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

// Translation helpers
const eventKindLabels: Record<EventKind, string> = {
  SHOT: 'Tiro',
  SANCTION: 'Sanción',
  FOUL: 'Falta',
  SUBSTITUTION: 'Cambio',
  TURNOVER: 'Pérdida',
  TIMEOUT: 'Tiempo Muerto',
  THROW_IN: 'Lateral'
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
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];
  
  const params = useLocalSearchParams<{
    matchId: string;
    teamId: string;
    institutionId: string;
  }>();

  // Parse route params (optional for testing/demo mode)
  const matchId = params.matchId ? parseInt(params.matchId) : null;
  const teamId = params.teamId ? parseInt(params.teamId) : null;
  const institutionId = params.institutionId ? parseInt(params.institutionId) : null;

  // Timer state
  const [seconds, setSeconds] = useState(0);
  const [isRunning, setIsRunning] = useState(false);
  const intervalRef = useRef<number | null>(null);
  const [halfDuration, setHalfDuration] = useState<20 | 25 | 30>(30);
  
  // Score state
  const [homeScore, setHomeScore] = useState(0);
  const [awayScore, setAwayScore] = useState(0);

  // Players state
  const [ourPlayers, setOurPlayers] = useState<Player[]>([]);
  const [isLoadingPlayers, setIsLoadingPlayers] = useState(false);
  const [fieldedPlayers, setFieldedPlayers] = useState<Player[]>([]);
  const [benchPlayers, setBenchPlayers] = useState<Player[]>([]);

  // Event registration state
  const [selectedEventKind, setSelectedEventKind] = useState<EventKind | null>(null);
  const [pendingEvent, setPendingEvent] = useState<PendingEvent | null>(null);
  const [showOpponentNumberModal, setShowOpponentNumberModal] = useState(false);
  const [opponentNumber, setOpponentNumber] = useState('');
  const [pendingParticipantRole, setPendingParticipantRole] = useState<ParticipantRole | null>(null);

  // Registered events list from API
  const [registeredEvents, setRegisteredEvents] = useState<EventDto[]>([]);
  const [viewMode, setViewMode] = useState<'input' | 'review'>('input');
  const [editingEventId, setEditingEventId] = useState<number | null>(null);
  const [isLoadingEvents, setIsLoadingEvents] = useState(false);
  const [isSavingEvent, setIsSavingEvent] = useState(false);
  
  // Confirmation modals
  const [deleteConfirmModal, setDeleteConfirmModal] = useState<{ visible: boolean; eventId: number | null }>({ 
    visible: false, 
    eventId: null 
  });
  const [finishMatchModal, setFinishMatchModal] = useState(false);
  const [halftimeModal, setHalftimeModal] = useState(false);
  const [hasShownHalftime, setHasShownHalftime] = useState(false);
  const [isMatchFinished, setIsMatchFinished] = useState(false);

  // Timer logic
  useEffect(() => {
    if (isRunning) {
      intervalRef.current = setInterval(() => {
        setSeconds((prev) => prev + 1);
      }, 100);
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

  // Halftime detection
  useEffect(() => {
    if (isRunning && !hasShownHalftime) {
      const halftimeSeconds = halfDuration * 60; // Convert minutes to seconds
      if (seconds >= halftimeSeconds) {
        setHalftimeModal(true);
        setHasShownHalftime(true);
        setIsRunning(false); // Pause the timer during halftime
      }
    }
  }, [seconds, halfDuration, isRunning, hasShownHalftime]);


  // Load players from API on mount
  useEffect(() => {
    loadPlayers();
  }, [matchId, teamId, institutionId]);

  // Load events from API on mount
  useEffect(() => {
    if (matchId && teamId && institutionId) {
      loadEvents();
    }
  }, [matchId, teamId, institutionId]);

  // Load events from API when entering review mode
  useEffect(() => {
    if (viewMode === 'review') {
      loadEvents();
    }
  }, [viewMode]);

  const loadPlayers = async () => {

    if (!institutionId || !teamId || !matchId) {
      return;
    }

    setIsLoadingPlayers(true);
    try {
      // Get team members (has shirtNumber)
      const teamMembers = await TeamMembersService.getTeamMembers(institutionId, teamId);
      
      // Get user details for each member
      const playersWithDetails = await Promise.all(
        teamMembers.map(async (member) => {
          try {
            const user = await UsersService.getUser(member.userId);
            return {
              id: member.userId,
              number: member.shirtNumber,
              name: user.name
            };
          } catch (error) {
            console.error(`Error loading user ${member.userId}:`, error);
            return {
              id: member.userId,
              number: member.shirtNumber,
              name: `Jugador #${member.shirtNumber}`
            };
          }
        })
      );

      setOurPlayers(playersWithDetails);
      
      // Get match assignments to determine who's fielded
      const assignments = await MatchesService.getMatchPlayers(institutionId, teamId, matchId);
      const assignedUserIds = assignments.map((a: AssignmentDto) => a.userId);
      
      // Split into fielded (assigned to match) and bench (not assigned)
      const fielded = playersWithDetails.filter(p => assignedUserIds.includes(p.id));
      const bench = playersWithDetails.filter(p => !assignedUserIds.includes(p.id));
      
      setFieldedPlayers(fielded);
      setBenchPlayers(bench);
    } catch (error) {
      console.error('Error loading players:', error);
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: 'No se pudieron cargar los jugadores del equipo'
      });
    } finally {
      setIsLoadingPlayers(false);
    }
  };

  // Check if timer has reached the limit (full match duration)
  useEffect(() => {
    const fullMatchDuration = halfDuration * 2 * 60; // Convert to seconds
    if (seconds >= fullMatchDuration && isRunning) {
      setIsMatchFinished(true);
      setIsRunning(false);
      Toast.show({
        type: 'info',
        text1: 'Partido Terminado',
        text2: 'El tiempo total del partido ha finalizado',
        visibilityTime: 5000
      });
    }
  }, [seconds, halfDuration, isRunning]);

  const loadEvents = async () => {
    // In demo mode (no match params), use local storage only
    if (!matchId || !teamId || !institutionId) {
      console.log('Demo mode: No match parameters, using local state only');
      return;
    }

    setIsLoadingEvents(true);
    try {
      const events = await EventsService.getMatchEvents(institutionId, teamId, matchId);
      setRegisteredEvents(events);
    } catch (error) {
      console.error('Error loading events:', error);
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: 'No se pudieron cargar los eventos'
      });
    } finally {
      setIsLoadingEvents(false);
    }
  };

  const formatTime = (totalSeconds: number): string => {
    const mins = Math.floor(totalSeconds / 60);
    const secs = Math.floor(totalSeconds % 60);
    return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
  };

  const toggleTimer = () => {
    if (isMatchFinished) return; // Don't allow timer to start if match is finished
    setIsRunning(!isRunning);
  };
  const adjustTime = (amount: number) => {
    if (isMatchFinished) return; // Don't allow time adjustment if match is finished
    setSeconds((prev) => Math.max(0, prev + amount));
  };
  
  const toggleHalfDuration = () => {
    if (isMatchFinished) return; // Don't allow duration change if match is finished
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
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: 'Ingrese un número válido (1-99)'
      });
      return;
    }

    const newParticipant: EventParticipant = {
      role: pendingParticipantRole,
      side: 'OPPONENT',
      opponentShirtNumber: number,
      displayName: `Rival #${number}`
    };

    // Replace existing participant with same role (for substitutions)
    setPendingEvent({
      ...pendingEvent,
      participants: [
        ...pendingEvent.participants.filter(p => p.role !== pendingParticipantRole),
        newParticipant
      ]
    });

    setShowOpponentNumberModal(false);
    setPendingParticipantRole(null);
  };

  const removeParticipant = useCallback((index: number) => {
    setPendingEvent(prev => {
      if (!prev) return null;
      return {
        ...prev,
        participants: prev.participants.filter((_, i) => i !== index)
      };
    });
  }, []);

  // Optimized handlers with useCallback
  const handlePlayerSelect = useCallback((
    player: Player, 
    role: ParticipantRole, 
    side: 'OURS', 
    replaceExisting: boolean
  ) => {
    const newParticipant: EventParticipant = {
      role,
      side,
      userId: player.id,
      displayName: `${player.name} (#${player.number})`
    };
    
    setPendingEvent(prev => {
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
            ...prev.participants.filter(p => p.role !== role),
            newParticipant
          ]
        };
      }
    });
  }, []);

  const handleRemoveParticipant = useCallback((role: ParticipantRole, side: Side) => {
    setPendingEvent(prev => {
      if (!prev) return null;
      return {
        ...prev,
        participants: prev.participants.filter(p => !(p.role === role && p.side === side))
      };
    });
  }, []);

  const submitEvent = async () => {
    if (!pendingEvent) return;

    // Validate based on event kind
    const validation = validateEvent(pendingEvent);
    if (!validation.valid) {
      Toast.show({
        type: 'error',
        text1: 'Error de Validación',
        text2: validation.error
      });
      return;
    }

    setIsSavingEvent(true);
    
    try {
      // If we have match parameters, use API
      if (matchId && teamId && institutionId) {
        // Prepare API request
        const eventRequest: CreateEventRequest = {
          kind: pendingEvent.kind,
          clockSeconds: seconds,
          shotResult: pendingEvent.shotResult,
          shotZone: pendingEvent.shotZone,
          shotConverted: pendingEvent.shotConverted,
          sanction: pendingEvent.sanction,
          foulType: pendingEvent.foulType,
          turnoverReason: pendingEvent.turnoverReason,
          side: pendingEvent.side,
          participants: pendingEvent.participants.map(p => ({
            role: p.role,
            side: p.side,
            userId: p.userId,
            opponentShirtNumber: p.opponentShirtNumber
          }))
        };

      if (editingEventId) {
        // Update existing event via API
        const updatedEvent = await EventsService.updateEvent(
          institutionId,
          teamId,
          matchId,
          editingEventId,
          eventRequest
        );
        setRegisteredEvents(prev =>
          prev.map(evt => evt.id === editingEventId ? updatedEvent : evt)
        );
        Toast.show({
          type: 'success',
          text1: 'Evento Actualizado',
          text2: 'El evento ha sido actualizado correctamente'
        });
        setEditingEventId(null);
      } else {
        // Create new event via API
        const createdEvent = await EventsService.createEvent(
          institutionId,
          teamId,
          matchId,
          eventRequest
        );
        setRegisteredEvents(prev => [...prev, createdEvent]);
        Toast.show({
          type: 'success',
          text1: 'Evento Registrado',
          text2: `${eventKindLabels[pendingEvent.kind]} a los ${formatTime(seconds)}`
        });

        // Update score if it's a goal
        if (pendingEvent.kind === 'SHOT' && pendingEvent.shotConverted) {
          setHomeScore(prev => prev + 1);
        }

        // Handle substitution - update fielded/bench lists
        if (pendingEvent.kind === 'SUBSTITUTION' && pendingEvent.participants[0]?.side === 'OURS') {
          const leaving = pendingEvent.participants.find(p => p.role === 'PRIMARY');
          const entering = pendingEvent.participants.find(p => p.role === 'SECONDARY');
          
          if (leaving && entering && leaving.userId && entering.userId) {
            const leavingPlayer = fieldedPlayers.find(p => p.id === leaving.userId);
            const enteringPlayer = benchPlayers.find(p => p.id === entering.userId);
            
            if (leavingPlayer && enteringPlayer) {
              // Swap players between field and bench
              setFieldedPlayers(prev => 
                prev.map(p => p.id === leavingPlayer.id ? enteringPlayer : p)
              );
              setBenchPlayers(prev => 
                prev.map(p => p.id === enteringPlayer.id ? leavingPlayer : p)
              );
            }
          }
        }
      }
      } else {
        // Demo mode: Use local state only
        console.log('Demo mode: Saving event locally');
        
        if (editingEventId) {
          // Update existing event locally
          setRegisteredEvents(prev =>
            prev.map(evt =>
              evt.id === editingEventId
                ? { 
                    ...evt,
                    kind: pendingEvent.kind,
                    clockSeconds: seconds,
                    shotResult: pendingEvent.shotResult,
                    shotZone: pendingEvent.shotZone,
                    shotConverted: pendingEvent.shotConverted,
                    sanction: pendingEvent.sanction,
                    foulType: pendingEvent.foulType,
                    turnoverReason: pendingEvent.turnoverReason,
                    side: pendingEvent.side,
                    participants: pendingEvent.participants.map(p => ({
                      role: p.role,
                      side: p.side,
                      userId: p.userId,
                      opponentShirtNumber: p.opponentShirtNumber
                    }))
                  }
                : evt
            )
          );
          Toast.show({
            type: 'success',
            text1: 'Evento Actualizado',
            text2: 'Actualizado en modo demo'
          });
          setEditingEventId(null);
        } else {
          // Create new event locally
          const newEvent: EventDto = {
            id: Date.now(), // Use timestamp as temporary ID
            kind: pendingEvent.kind,
            clockSeconds: seconds,
            shotResult: pendingEvent.shotResult,
            shotZone: pendingEvent.shotZone,
            shotConverted: pendingEvent.shotConverted,
            sanction: pendingEvent.sanction,
            foulType: pendingEvent.foulType,
            turnoverReason: pendingEvent.turnoverReason,
            participants: pendingEvent.participants.map(p => ({
              role: p.role,
              side: p.side,
              userId: p.userId,
              opponentShirtNumber: p.opponentShirtNumber
            })),
            url: ''
          };
          setRegisteredEvents(prev => [...prev, newEvent]);
          Toast.show({
            type: 'success',
            text1: 'Evento Registrado',
            text2: `${eventKindLabels[pendingEvent.kind]} (modo demo)`
          });

          // Update score if it's a goal
          if (pendingEvent.kind === 'SHOT' && pendingEvent.shotConverted) {
            setHomeScore(prev => prev + 1);
          }

          // Handle substitution in demo mode - update fielded/bench lists
          if (pendingEvent.kind === 'SUBSTITUTION' && pendingEvent.participants[0]?.side === 'OURS') {
            const leaving = pendingEvent.participants.find(p => p.role === 'PRIMARY');
            const entering = pendingEvent.participants.find(p => p.role === 'SECONDARY');
            
            if (leaving && entering && leaving.userId && entering.userId) {
              const leavingPlayer = fieldedPlayers.find(p => p.id === leaving.userId);
              const enteringPlayer = benchPlayers.find(p => p.id === entering.userId);
              
              if (leavingPlayer && enteringPlayer) {
                // Swap players between field and bench
                setFieldedPlayers(prev => 
                  prev.map(p => p.id === leavingPlayer.id ? enteringPlayer : p)
                );
                setBenchPlayers(prev => 
                  prev.map(p => p.id === enteringPlayer.id ? leavingPlayer : p)
                );
              }
            }
          }
        }
      }

      cancelEvent();
      
      // Timer remains paused after event submission
    } catch (error: any) {
      console.error('Error submitting event:', error);
      Toast.show({
        type: 'error',
        text1: 'Error al Guardar',
        text2: error.response?.data?.message || 'No se pudo guardar el evento'
      });
    } finally {
      setIsSavingEvent(false);
    }
  };

  const deleteEvent = (eventId: number) => {
    setDeleteConfirmModal({ visible: true, eventId });
  };

  const confirmDeleteEvent = async () => {
    const eventId = deleteConfirmModal.eventId;
    if (!eventId) return;

    setDeleteConfirmModal({ visible: false, eventId: null });

    try {
      // If we have match parameters, delete via API
      if (matchId && teamId && institutionId) {
        await EventsService.deleteEvent(institutionId, teamId, matchId, eventId);
      }
      
      // Always remove from local state
      setRegisteredEvents(prev => prev.filter(evt => evt.id !== eventId));
      Toast.show({
        type: 'success',
        text1: 'Éxito',
        text2: 'Evento eliminado'
      });
    } catch (error) {
      console.error('Error deleting event:', error);
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: 'No se pudo eliminar del servidor'
      });
      // Still remove from local state even if API fails
      setRegisteredEvents(prev => prev.filter(evt => evt.id !== eventId));
    }
  };

  const editEvent = (event: EventDto) => {
    setEditingEventId(event.id);
    setSelectedEventKind(event.kind);
    
    // Map EventDto participants to EventParticipant with displayName
    const mappedParticipants: EventParticipant[] = (event.participants || []).map(p => ({
      ...p,
      displayName: p.userId
        ? fieldedPlayers.find(player => player.id === p.userId)?.name ||
          ourPlayers.find(player => player.id === p.userId)?.name || 
          `Jugador #${p.userId}`
        : p.opponentShirtNumber
        ? `Rival #${p.opponentShirtNumber}`
        : 'Desconocido'
    }));

    // Determine side from participants if available
    const determinedSide = mappedParticipants.length > 0 ? mappedParticipants[0].side : undefined;

    setPendingEvent({
      kind: event.kind,
      shotResult: event.shotResult ?? undefined,
      shotZone: event.shotZone ?? undefined,
      shotConverted: event.shotConverted ?? undefined,
      sanction: event.sanction ?? undefined,
      foulType: event.foulType ?? undefined,
      turnoverReason: event.turnoverReason ?? undefined,
      side: determinedSide,
      participants: mappedParticipants
    });
    setViewMode('input');
  };

  const finishMatch = () => {
    if (registeredEvents.length === 0) {
      Toast.show({
        type: 'error',
        text1: 'Sin Eventos',
        text2: 'No hay eventos registrados para este partido'
      });
      return;
    }

    setFinishMatchModal(true);
  };

  const confirmFinishMatch = async () => {
    setFinishMatchModal(false);
    
    // Debugging: Fetch events from API to verify they were saved correctly
    if (matchId && teamId && institutionId) {
      try {
        const apiEvents = await EventsService.getMatchEvents(institutionId, teamId, matchId);
        
        console.log('=== EVENTOS EN LA API ===');
        console.log(`Total de eventos: ${apiEvents.length}`);
        apiEvents.forEach((event, index) => {
          console.log(`\nEvento ${index + 1}:`, {
            id: event.id,
            kind: event.kind,
            clockSeconds: event.clockSeconds,
            participants: event.participants,
            shotZone: event.shotZone,
            shotResult: event.shotResult,
            shotConverted: event.shotConverted,
            sanction: event.sanction,
            foulType: event.foulType,
            turnoverReason: event.turnoverReason
          });
        });
        
        // Show alert with event details
        const eventSummary = apiEvents.map((e, i) => 
          `${i + 1}. ${eventKindLabels[e.kind]} (${e.clockSeconds}s)`
        ).join('\n');
        
        Toast.show({
          type: 'success',
          text1: 'Partido Finalizado',
          text2: `${apiEvents.length} evento(s) verificados en la API`,
          visibilityTime: 4000
        });

        // Show detailed list in console and toast
        console.log('\n=== RESUMEN DE EVENTOS ===');
        console.log(eventSummary);
        
        setTimeout(() => {
          Toast.show({
            type: 'info',
            text1: 'Eventos Registrados',
            text2: 'Ver consola para detalles completos',
            visibilityTime: 3000
          });
        }, 500);

        setTimeout(() => {
          router.back();
        }, 2000);
        
      } catch (error) {
        console.error('Error al verificar eventos:', error);
        Toast.show({
          type: 'error',
          text1: 'Error',
          text2: 'No se pudieron verificar los eventos en la API',
          visibilityTime: 3000
        });
        setTimeout(() => {
          router.back();
        }, 2000);
      }
    } else {
      // Demo mode
      Toast.show({
        type: 'success',
        text1: 'Partido Finalizado',
        text2: `${registeredEvents.length} evento(s) en modo demo`,
        visibilityTime: 3000
      });
      setTimeout(() => {
        router.back();
      }, 1000);
    }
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
  const getEventSummary = (event: EventDto): string => {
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
        // Determine side from participants
        const timeoutSide = event.participants && event.participants.length > 0 
          ? event.participants[0].side 
          : undefined;
        summary += timeoutSide ? ` - ${timeoutSide === 'OURS' ? 'Nuestro' : 'Rival'}` : '';
        break;
    }

    if (event.participants && event.participants.length > 0) {
      const participantNames = event.participants.map(p => 
        p.userId
          ? fieldedPlayers.find(player => player.id === p.userId)?.name || 
            ourPlayers.find(player => player.id === p.userId)?.name || 
            `Jugador #${p.userId}`
          : p.opponentShirtNumber
          ? `Rival #${p.opponentShirtNumber}`
          : 'Desconocido'
      );
      summary += ` - ${participantNames.join(', ')}`;
    }

    return summary;
  };

  // Render review screen
  const renderReviewScreen = () => (
    <View style={tw`flex-1`}>
      <View style={tw`px-6 py-4`}>
        <View style={tw`flex-row items-center justify-between mb-4`}>
          <ThemedText type="subtitle">
            Eventos Registrados ({registeredEvents.length})
          </ThemedText>
          <TouchableOpacity onPress={() => setViewMode('input')}>
            <Text style={tw`text-green-500 font-semibold`}>+ Agregar</Text>
          </TouchableOpacity>
        </View>

        {isLoadingEvents ? (
          <View style={tw`flex-1 justify-center items-center py-20`}>
            <ActivityIndicator size="large" color="#22c55e" />
            <ThemedText style={tw`text-lg mt-4 opacity-60`}>Cargando eventos...</ThemedText>
          </View>
        ) : registeredEvents.length === 0 ? (
          <View style={tw`flex-1 justify-center items-center py-20`}>
            <MaterialIcons name="event-note" size={64} color={theme.icon} />
            <ThemedText style={tw`text-lg mt-4 opacity-60`}>No hay eventos registrados</ThemedText>
            <View style={tw`mt-6`}>
              <ThemedButton
                onPress={() => setViewMode('input')}
                title="Agregar Primer Evento"
                variant="primary"
              />
            </View>
          </View>
        ) : (
          <View>
            <FlatList
              data={registeredEvents.sort((a, b) => a.clockSeconds - b.clockSeconds)}
              keyExtractor={(item) => item.id.toString()}
              renderItem={({ item }) => (
                <ThemedCard style={tw`mb-3`}>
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
                        <ThemedText type="defaultSemiBold" style={tw`text-base`}>
                          {eventKindLabels[item.kind]}
                        </ThemedText>
                      </View>
                      <ThemedText style={tw`text-sm opacity-70`}>
                        {getEventSummary(item)}
                      </ThemedText>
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
                </ThemedCard>
              )}
              showsVerticalScrollIndicator={false}
              contentContainerStyle={tw`pb-32`}
            />

            {/* Floating Submit Button */}
            <View style={[tw`absolute bottom-0 left-0 right-0 p-4 border-t-2`, 
              { 
                backgroundColor: colorScheme === 'dark' ? 'rgba(0, 0, 0, 0.95)' : 'rgba(255, 255, 255, 0.95)',
                borderTopColor: theme.icon 
              }
            ]}>
              <ThemedButton
                onPress={finishMatch}
                title="Terminar Partido"
                variant="primary"
                style={tw`rounded-xl py-3`}
              />
            </View>
          </View>
        )}
      </View>
    </View>
  );

  // Memoized player list for better performance
  const PlayerPicker = useCallback(({ 
    role, 
    side, 
    label, 
    color = 'bg-blue-600',
    replaceExisting = false 
  }: { 
    role: ParticipantRole; 
    side: 'OURS'; 
    label: string; 
    color?: string;
    replaceExisting?: boolean;
  }) => {
    const existingPlayer = pendingEvent?.participants.find(p => p.role === role && p.side === side);

    if (existingPlayer) {
      return (
        <ThemedPlayerCard
          playerName={existingPlayer.displayName || ''}
          onRemove={() => handleRemoveParticipant(role, side)}
        />
      );
    }

    return (
      <View style={tw`mb-4`}>
        <ThemedText style={tw`text-sm mb-2 opacity-60`}>{label}</ThemedText>
        {isLoadingPlayers ? (
          <ActivityIndicator color="#22c55e" />
        ) : fieldedPlayers.length === 0 ? (
          <ThemedText style={tw`text-center opacity-60 py-2`}>
            No hay jugadores convocados para este partido
          </ThemedText>
        ) : (
          <ScrollView horizontal showsHorizontalScrollIndicator={false}>
            {fieldedPlayers.map(player => (
              <TouchableOpacity
                key={player.id}
                onPress={() => handlePlayerSelect(player, role, side, replaceExisting)}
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
  }, [pendingEvent?.participants, fieldedPlayers, isLoadingPlayers, handlePlayerSelect, handleRemoveParticipant]);

  const OpponentPicker = useCallback(({ 
    role, 
    label, 
    color = 'bg-orange-700' 
  }: { 
    role: ParticipantRole; 
    label: string; 
    color?: string;
  }) => {
    const existingPlayer = pendingEvent?.participants.find(p => p.role === role && p.side === 'OPPONENT');

    if (existingPlayer) {
      return (
        <ThemedPlayerCard
          playerName={existingPlayer.displayName || ''}
          onRemove={() => handleRemoveParticipant(role, 'OPPONENT')}
        />
      );
    }

    return (
      <View style={tw`mb-4`}>
        <ThemedText style={tw`text-sm mb-2 opacity-60`}>{label}</ThemedText>
        <TouchableOpacity
          onPress={() => openOpponentModal(role)}
          style={tw`${color} rounded-lg px-4 py-3`}
        >
          <Text style={[tw`font-semibold text-center`, { color: '#ffffff' }]}>
            + Ingresar Número Rival
          </Text>
        </TouchableOpacity>
      </View>
    );
  }, [pendingEvent?.participants, handleRemoveParticipant]);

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

  const renderShotForm = () => {
    return (
      <View>
        {/* Participants */}
            <ThemedText type="subtitle" style={tw`mb-2`}>Participantes</ThemedText>
        
        <PlayerPicker role="PRIMARY" side="OURS" label="Tirador (Nuestro)" color="bg-blue-600" />
        <OpponentPicker role="SECONDARY" label="Defensor (Rival)" />

        {/* Shot Zone */}
            <ThemedText type="subtitle" style={tw`mb-2`}>Zona del Tiro</ThemedText>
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

        {/* Shot Converted - Big prominent buttons */}
            <ThemedText type="subtitle" style={tw`mb-2`}>¿Fue Gol?</ThemedText>
        <View style={tw`flex-row mb-4`}>
          <TouchableOpacity
            onPress={() => setPendingEvent({ 
              ...pendingEvent!, 
              shotConverted: true,
              shotResult: pendingEvent?.shotResult && 
                !['OUTSIDE', 'CLANK'].includes(pendingEvent.shotResult) 
                ? pendingEvent.shotResult 
                : undefined
            })}
            style={tw`${pendingEvent?.shotConverted === true ? 'bg-green-600' : 'bg-gray-700'} rounded-lg px-6 py-4 mr-2 flex-1`}
          >
            <Text style={tw`text-white font-bold text-lg text-center`}>GOL</Text>
          </TouchableOpacity>
          <TouchableOpacity
            onPress={() => setPendingEvent({ 
              ...pendingEvent!, 
              shotConverted: false,
              shotResult: undefined
            })}
            style={tw`${pendingEvent?.shotConverted === false ? 'bg-red-600' : 'bg-gray-700'} rounded-lg px-6 py-4 flex-1`}
          >
            <Text style={tw`text-white font-bold text-lg text-center`}>NO GOL</Text>
          </TouchableOpacity>
        </View>

        {/* Shot Result - Always show goal grid */}
        {pendingEvent?.shotConverted !== undefined && (
          <View>
                 <ThemedText type="defaultSemiBold" style={tw`mb-2`}>Resultado del Tiro</ThemedText>
            
            {/* Goal grid - 3x3 always visible */}
            <View style={tw`items-center mb-4`}>
              <View style={[tw`border-4 rounded-lg p-1`, { borderColor: theme.text, backgroundColor: theme.card }]}>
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
                                shotResult: result as ShotResult
                              })}
                              style={[
                                tw`w-20 h-16 border items-center justify-center`,
                                { borderColor: theme.icon },
                                pendingEvent?.shotResult === result 
                                  ? tw`bg-green-500` 
                                  : { backgroundColor: theme.card }
                              ]}
                            >
                              <ThemedText style={[tw`font-bold text-lg`, pendingEvent?.shotResult === result && tw`text-white`]}>
                                {rowIndex * 3 + row.indexOf(result) + 1}
                              </ThemedText>
                            </TouchableOpacity>
                    ))}
                  </View>
                ))}
              </View>
            </View>

            {/* Additional options for missed shots (Poste y Fuera) - only for NO GOL */}
                {pendingEvent.shotConverted === false && (
                  <View>
                    <ThemedText style={tw`text-sm mb-2 opacity-60`}>O selecciona:</ThemedText>
                <View style={tw`flex-row mb-4`}>
                  <TouchableOpacity
                    onPress={() => setPendingEvent({ 
                      ...pendingEvent!, 
                      shotResult: 'OUTSIDE'
                    })}
                    style={tw`${pendingEvent?.shotResult === 'OUTSIDE' ? 'bg-purple-600' : 'bg-gray-700'} rounded-lg px-4 py-3 mr-2 flex-1`}
                  >
                    <Text style={tw`text-white font-semibold text-center`}>Fuera</Text>
                  </TouchableOpacity>
                  <TouchableOpacity
                    onPress={() => setPendingEvent({ 
                      ...pendingEvent!, 
                      shotResult: 'CLANK'
                    })}
                    style={tw`${pendingEvent?.shotResult === 'CLANK' ? 'bg-purple-600' : 'bg-gray-700'} rounded-lg px-4 py-3 flex-1`}
                  >
                    <Text style={tw`text-white font-semibold text-center`}>Poste</Text>
                  </TouchableOpacity>
                </View>
              </View>
            )}
          </View>
        )}
      </View>
    );
  };

  const renderSanctionForm = () => {
    const sanctionedPlayer = pendingEvent?.participants.find(p => p.role === 'PRIMARY');
    const hasSelectedSide = pendingEvent?.side;

    return (
      <View>
        {/* Team Selection */}
        {!sanctionedPlayer && !hasSelectedSide && (
          <View style={tw`mb-4`}>
                <ThemedText type="subtitle" style={tw`mb-2`}>Jugador Sancionado</ThemedText>
                <ThemedText style={tw`text-sm mb-2 opacity-60`}>Selecciona el equipo del jugador</ThemedText>
            <View style={tw`flex-row`}>
              <TouchableOpacity
                onPress={() => setPendingEvent({ ...pendingEvent!, participants: [], side: 'OURS' })}
                style={tw`bg-blue-600 rounded-lg px-4 py-3 mr-2 flex-1`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Nuestro Equipo</Text>
              </TouchableOpacity>
              <TouchableOpacity
                onPress={() => setPendingEvent({ ...pendingEvent!, participants: [], side: 'OPPONENT' })}
                style={tw`bg-orange-700 rounded-lg px-4 py-3 flex-1`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Rival</Text>
              </TouchableOpacity>
            </View>
          </View>
        )}

        {/* Player pickers based on selected side */}
        {pendingEvent?.side === 'OURS' && (
          <PlayerPicker 
            role="PRIMARY" 
            side="OURS" 
            label="Jugador Sancionado (Nuestro)" 
            color="bg-red-600" 
            replaceExisting 
          />
        )}

        {pendingEvent?.side === 'OPPONENT' && (
          <OpponentPicker role="PRIMARY" label="Jugador Sancionado (Rival)" color="bg-red-600" />
        )}

        {/* Sanction Type */}
        <ThemedText type="subtitle" style={tw`mb-2`}>Tipo de Sanción</ThemedText>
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
  };

  const renderFoulForm = () => {
    const isSimpleFoul = pendingEvent?.foulType && 
      ['WALKING', 'DOUBLE_DRIBBLE', 'FOOT', 'THREE_SECONDS'].includes(pendingEvent.foulType);
    const isComplexFoul = pendingEvent?.foulType && 
      ['FOUL', 'PENALTY'].includes(pendingEvent.foulType);

    return (
      <View>
        {/* Foul Type */}
        <ThemedText type="subtitle" style={tw`mb-2`}>Tipo de Falta</ThemedText>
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

        {/* Simple Foul - 1 participant */}
        {isSimpleFoul && (
          <PlayerPicker 
            role="PRIMARY" 
            side="OURS" 
            label="Jugador que Cometió la Falta" 
            color="bg-orange-600" 
            replaceExisting 
          />
        )}

        {/* Complex Foul - 2 participants */}
        {isComplexFoul && (
          <View>
            <PlayerPicker role="PRIMARY" side="OURS" label="Jugador que Comete (Nuestro)" color="bg-orange-600" />
            <OpponentPicker role="SECONDARY" label="Jugador Víctima (Rival)" />
          </View>
        )}
      </View>
    );
  };

  const renderSubstitutionForm = () => {
    const leavingPlayer = pendingEvent?.participants.find(p => p.role === 'PRIMARY');
    const enteringPlayer = pendingEvent?.participants.find(p => p.role === 'SECONDARY');
    // Check side from pendingEvent.side, not from participants
    const isOurSubstitution = pendingEvent?.side === 'OURS';
    const isOpponentSubstitution = pendingEvent?.side === 'OPPONENT';

    return (
      <View>
        
        {/* Choose team side if not selected */}
        {!isOurSubstitution && !isOpponentSubstitution && (
          <View>
            <Text style={tw`text-gray-400 text-sm mb-2`}>Selecciona el equipo</Text>
            <View style={tw`flex-row mb-4`}>
              <TouchableOpacity
                onPress={() => setPendingEvent({ ...pendingEvent!, participants: [], side: 'OURS' })}
                style={tw`bg-blue-600 rounded-lg px-4 py-3 mr-2 flex-1`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Nuestro Equipo</Text>
              </TouchableOpacity>
              <TouchableOpacity
                onPress={() => setPendingEvent({ ...pendingEvent!, participants: [], side: 'OPPONENT' })}
                style={tw`bg-orange-700 rounded-lg px-4 py-3 flex-1`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Rival</Text>
              </TouchableOpacity>
            </View>
          </View>
        )}

        {/* Our team substitution */}
        {isOurSubstitution && (
          <View>
            <View style={tw`bg-blue-900 border border-blue-500 rounded-lg p-3 mb-4`}>
              <Text style={tw`text-blue-400 font-bold`}>Cambio de Nuestro Equipo</Text>
              <TouchableOpacity
                onPress={() => setPendingEvent({ ...pendingEvent!, participants: [], side: undefined })}
                style={tw`absolute top-2 right-2`}
              >
                <MaterialIcons name="close" size={20} color="#ef4444" />
              </TouchableOpacity>
            </View>

            {/* Player leaving (PRIMARY) */}
            <View style={tw`mb-4`}>
              <Text style={tw`text-white text-base font-bold mb-2`}>
                Jugador que Sale
              </Text>
              {!leavingPlayer ? (
                isLoadingPlayers ? (
                  <ActivityIndicator color="#22c55e" />
                ) : (
                  <ScrollView horizontal showsHorizontalScrollIndicator={false}>
                    {fieldedPlayers.map(player => (
                      <TouchableOpacity
                        key={player.id}
                        onPress={() => handlePlayerSelect(player, 'PRIMARY', 'OURS', false)}
                        style={tw`bg-blue-600 rounded-lg px-3 py-2 mr-2`}
                      >
                        <Text style={tw`text-white font-semibold`}>
                          #{player.number} {player.name}
                        </Text>
                      </TouchableOpacity>
                    ))}
                  </ScrollView>
                )
              ) : (
                <View style={tw`bg-gray-700 rounded-lg p-3`}>
                  <Text style={tw`text-white`}>{leavingPlayer.displayName}</Text>
                </View>
              )}
            </View>

            {/* Player entering (SECONDARY) */}
            <View style={tw`mb-4`}>
              <Text style={tw`text-white text-base font-bold mb-2`}>
                Jugador que Entra
              </Text>
              {!enteringPlayer ? (
                isLoadingPlayers ? (
                  <ActivityIndicator color="#22c55e" />
                ) : (
                  <ScrollView horizontal showsHorizontalScrollIndicator={false}>
                    {benchPlayers.map(player => (
                      <TouchableOpacity
                        key={player.id}
                        onPress={() => handlePlayerSelect(player, 'SECONDARY', 'OURS', false)}
                        style={tw`bg-green-600 rounded-lg px-3 py-2 mr-2`}
                      >
                        <Text style={tw`text-white font-semibold`}>
                          #{player.number} {player.name}
                        </Text>
                      </TouchableOpacity>
                    ))}
                  </ScrollView>
                )
              ) : (
                <View style={tw`bg-gray-700 rounded-lg p-3`}>
                  <Text style={tw`text-white`}>{enteringPlayer.displayName}</Text>
                </View>
              )}
            </View>
          </View>
        )}

        {/* Opponent substitution */}
        {isOpponentSubstitution && (
          <View>
            <View style={tw`bg-orange-900 border border-orange-600 rounded-lg p-3 mb-4`}>
              <Text style={tw`text-orange-400 font-bold`}>Cambio del Rival</Text>
              <TouchableOpacity
                onPress={() => setPendingEvent({ ...pendingEvent!, participants: [], side: undefined })}
                style={tw`absolute top-2 right-2`}
              >
                <MaterialIcons name="close" size={20} color="#ef4444" />
              </TouchableOpacity>
            </View>

            {/* Player leaving (PRIMARY) */}
            <View style={tw`mb-4`}>
              <Text style={tw`text-white text-base font-bold mb-2`}>
                Jugador Rival que Sale
              </Text>
              {!leavingPlayer ? (
                <TouchableOpacity
                  onPress={() => openOpponentModal('PRIMARY')}
                  style={tw`bg-orange-700 rounded-lg px-4 py-3`}
                >
                  <Text style={tw`text-white font-semibold text-center`}>+ Ingresar Número</Text>
                </TouchableOpacity>
              ) : (
                <View style={tw`bg-gray-700 rounded-lg p-3`}>
                  <Text style={tw`text-white`}>{leavingPlayer.displayName}</Text>
                </View>
              )}
            </View>

            {/* Player entering (SECONDARY) */}
            <View style={tw`mb-4`}>
              <Text style={tw`text-white text-base font-bold mb-2`}>
                Jugador Rival que Entra
              </Text>
              {!enteringPlayer ? (
                <TouchableOpacity
                  onPress={() => openOpponentModal('SECONDARY')}
                  style={tw`bg-orange-700 rounded-lg px-4 py-3`}
                >
                  <Text style={tw`text-white font-semibold text-center`}>+ Ingresar Número</Text>
                </TouchableOpacity>
              ) : (
                <View style={tw`bg-gray-700 rounded-lg p-3`}>
                  <Text style={tw`text-white`}>{enteringPlayer.displayName}</Text>
                </View>
              )}
            </View>
          </View>
        )}
      </View>
    );
  };

  const renderTurnoverForm = () => {
    return (
      <View>
        <PlayerPicker 
          role="PRIMARY" 
          side="OURS" 
          label="Jugador que Perdió el Balón" 
          color="bg-purple-600" 
          replaceExisting 
        />

        {/* Turnover Reason */}
        <ThemedText type="subtitle" style={tw`mb-2`}>Razón</ThemedText>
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
  };

  const renderSideSelectionForm = () => (
    <View>
      <ThemedText type="subtitle" style={tw`mb-2`}>Equipo</ThemedText>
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
    <ThemedView style={tw`flex-1`}>
    <SafeAreaView style={tw`flex-1`}>
      {/* Sticky Header */}
      <View style={[tw`border-b-2 px-6 py-3`, { backgroundColor: theme.card, borderColor: theme.icon }]}>
        <View style={tw`flex-row items-center justify-between mb-2`}>
          <View style={tw`flex-row items-center`}>
            <TouchableOpacity onPress={() => router.back()}>
              <IconSymbol name="chevron.left" size={24} color="#22c55e" />
            </TouchableOpacity>
            
            {/* Demo Mode Indicator */}
            {(!matchId || !teamId || !institutionId) && (
              <View style={tw`ml-3 bg-yellow-600 px-2 py-1 rounded`}>
                <Text style={tw`text-white text-xs font-bold`}>DEMO</Text>
              </View>
            )}
          </View>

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
                <ThemedText type="title" style={tw`text-3xl`}>{homeScore}</ThemedText>
                <ThemedText type="title" style={tw`text-2xl mx-4 opacity-50`}>-</ThemedText>
                <ThemedText type="title" style={tw`text-3xl`}>{awayScore}</ThemedText>
              </View>
            </View>

            {/* Timer with Duration Button */}
            <View style={tw`flex-row items-center justify-center mb-2`}>
              <ThemedText type="title" style={tw`text-2xl font-mono mr-3`}>
                {formatTime(seconds)}
              </ThemedText>
              <TouchableOpacity
                onPress={toggleHalfDuration}
                style={tw`bg-gray-800 px-3 py-1.5 rounded-lg ${isMatchFinished ? 'opacity-50' : ''}`}
                disabled={isMatchFinished}
              >
                <Text style={tw`text-green-500 text-sm font-semibold`}>
                  {halfDuration}m
                </Text>
              </TouchableOpacity>
            </View>
            
            {/* Timer Controls */}
            <View style={tw`flex-row items-center justify-center`}>
              {isMatchFinished ? (
                <View style={tw`items-center`}>
                  <ThemedText type="subtitle" style={tw`text-red-500 mb-2`}>
                    Partido Terminado
                  </ThemedText>
                  <ThemedText style={tw`text-sm opacity-70 mb-3`}>
                    Tiempo total: {halfDuration * 2} minutos
                  </ThemedText>
                  <TouchableOpacity
                    onPress={() => {
                      setSeconds(prev => Math.max(0, prev - 60)); // Go back 1 minute
                      setIsMatchFinished(false); // Allow timer to continue
                    }}
                    style={tw`bg-orange-500 px-4 py-2 rounded-lg`}
                  >
                    <Text style={tw`text-white text-sm font-semibold`}>
                      Seguir Cargando
                    </Text>
                  </TouchableOpacity>
                </View>
              ) : (
                <>
                  <TouchableOpacity
                    onPress={() => adjustTime(-10)}
                    style={tw`bg-gray-800 w-10 h-10 rounded-full items-center justify-center`}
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
                    style={tw`bg-gray-800 w-10 h-10 rounded-full items-center justify-center`}
                  >
                    <MaterialIcons name="forward-10" size={20} color="#22c55e" />
                  </TouchableOpacity>
                </>
              )}
            </View>
          </>
        )}

        {/* Score only for review mode */}
        {viewMode === 'review' && (
          <View style={tw`items-center`}>
            <View style={tw`flex-row items-center justify-center`}>
              <ThemedText type="title" style={tw`text-3xl`}>{homeScore}</ThemedText>
              <ThemedText type="title" style={tw`text-2xl mx-4 opacity-50`}>-</ThemedText>
              <ThemedText type="title" style={tw`text-3xl`}>{awayScore}</ThemedText>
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
              <ThemedText type="title" style={tw`mb-4`}>Seleccionar Evento</ThemedText>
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
                  <ThemedText type="title">
                    {eventKindLabels[selectedEventKind]}
                  </ThemedText>
                  {editingEventId && (
                    <Text style={tw`text-blue-400 text-sm mt-1`}>Editando evento</Text>
                  )}
                </View>
                <TouchableOpacity onPress={cancelEvent}>
                  <Text style={tw`text-red-500 font-semibold`}>Cancelar</Text>
                </TouchableOpacity>
              </View>


              {renderEventForm()}

              {/* Submit Button */}
              <View style={tw`mt-4`}>
                <ThemedButton
                  onPress={submitEvent}
                  title={editingEventId ? 'Actualizar Evento' : 'Registrar Evento'}
                  variant={editingEventId ? 'success' : 'primary'}
                  disabled={isSavingEvent}
                  isLoading={isSavingEvent}
                />
              </View>
            </View>
          )}
        </View>
        </ScrollView>
      )}

      {/* Opponent Number Modal */}
      <ThemedModal
        visible={showOpponentNumberModal}
        onClose={() => setShowOpponentNumberModal(false)}
        title="Número del Rival"
      >
        <TextInput
          style={[
            tw`rounded-lg px-4 py-3 mb-4 text-lg`,
            { backgroundColor: theme.inputBackground, color: theme.text }
          ]}
          placeholder="Ej: 7"
          placeholderTextColor={theme.placeholderTextColor}
          keyboardType="number-pad"
          value={opponentNumber}
          onChangeText={setOpponentNumber}
          maxLength={2}
        />
        <View style={tw`flex-row`}>
          <ThemedButton 
            onPress={() => setShowOpponentNumberModal(false)} 
            title="Cancelar" 
            variant="secondary" 
            style={tw`mr-2`} 
          />
          <ThemedButton 
            onPress={addOpponentParticipant} 
            title="Agregar" 
            variant="primary" 
          />
        </View>
      </ThemedModal>

      {/* Delete Event Confirmation Modal */}
      <ThemedConfirmationModal
        visible={deleteConfirmModal.visible}
        onClose={() => setDeleteConfirmModal({ visible: false, eventId: null })}
        onConfirm={confirmDeleteEvent}
        title="Eliminar Evento"
        message="¿Estás seguro de que quieres eliminar este evento?"
        confirmText="Eliminar"
        confirmVariant="danger"
      />

      {/* Finish Match Confirmation Modal */}
      <ThemedConfirmationModal
        visible={finishMatchModal}
        onClose={() => setFinishMatchModal(false)}
        onConfirm={confirmFinishMatch}
        title="Terminar Partido"
        message={`Se han registrado ${registeredEvents.length} evento(s). ¿Deseas finalizar el partido?`}
        confirmText="Finalizar"
        confirmVariant="primary"
      />

      {/* Halftime Stats Modal */}
      {matchId && teamId && institutionId && (
        <HalftimeStatsModal
          visible={halftimeModal}
          onClose={() => {
            setHalftimeModal(false);
            setIsRunning(true); // Resume the timer when closing halftime modal
          }}
          matchId={matchId}
          teamId={teamId}
          institutionId={institutionId}
          homeScore={homeScore}
          awayScore={awayScore}
          registeredEvents={registeredEvents}
          halfDuration={halfDuration}
        />
      )}
    </SafeAreaView>
    </ThemedView>
  );
}
