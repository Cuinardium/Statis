import React, { useState, useEffect, useRef, useCallback} from 'react';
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
} from '@/components/match-input/ThemedMatchComponents';
import { useMatchEvents, useCreateEvent, useUpdateEvent, useDeleteEvent } from '@/hooks/events.hooks';
import { useMatchAssignedPlayersWithDetails } from '@/hooks/team-members.hooks';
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
} from '@/api/types';
import { ShotForm } from '@/components/input/ShotForm';
import { SanctionForm } from '@/components/input/SanctionForm';
import { FoulForm } from '@/components/input/FoulForm';
import { SubstitutionForm } from '@/components/input/SubstitutionForm';
import { TurnoverForm } from '@/components/input/TurnoverForm';
import { SideSelectionForm } from '@/components/input/SideSelectionForm';
import { ThemedLoader } from '@/components/shared/ThemedLoader';
import ReviewModal from '@/components/input/ReviewModal';


type EventParticipant = CreateEventParticipantRequest & {
    displayName?: string; // For UI display
};

type PendingEvent = {
    id?: number;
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
    THROW_IN: 'Lateral',
    TIMEOUT: 'Tiempo Muerto',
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

    // Players state - using hooks (only players assigned to the match)
    const { data: ourPlayers, isPending: isLoadingPlayers } = useMatchAssignedPlayersWithDetails(
        teamId,
        matchId
    );

    // Event registration state
    const [selectedEventKind, setSelectedEventKind] = useState<EventKind | null>(null);
    const [eventReq, setPendingEvent] = useState<PendingEvent | null>(null);
    const [showOpponentNumberModal, setShowOpponentNumberModal] = useState(false);
    const [opponentNumber, setOpponentNumber] = useState('');
    const [pendingParticipantRole, setPendingParticipantRole] = useState<ParticipantRole | null>(null);

    // Registered events list from API - using hooks
    const { events: registeredEvents = [], isPending: isLoadingEvents } = useMatchEvents(
        institutionId as number,
        teamId as number,
        matchId as number
    );
    // const [viewMode, setViewMode] = useState<'input' | 'review'>('input');\
    const [showReviewModal, setShowReviewModal] = useState(false);
    const [editingEventId, setEditingEventId] = useState<number | null>(null);

    // Event mutation hooks
    const createEventMutation = useCreateEvent(
        () => {
            cancelEvent();
            Toast.show({
                type: 'success',
                text1: 'Evento Registrado',
                text2: 'El evento se ha registrado correctamente'
            });
        },
        (error) => {
            Toast.show({
                type: 'error',
                text1: 'Error',
                text2: error.message || 'No se pudo registrar el evento'
            });
        }
    );

    const updateEventMutation = useUpdateEvent(
        () => {
            cancelEvent();
            Toast.show({
                type: 'success',
                text1: 'Evento Actualizado',
                text2: 'El evento se ha actualizado correctamente'
            });
        },
        (error) => {
            Toast.show({
                type: 'error',
                text1: 'Error',
                text2: error.message || 'No se pudo actualizar el evento'
            });
        }
    );

    const deleteEventMutation = useDeleteEvent(
        () => {
            Toast.show({
                type: 'success',
                text1: 'Evento Eliminado',
                text2: 'El evento se ha eliminado correctamente'
            });
        },
        (error) => {
            Toast.show({
                type: 'error',
                text1: 'Error',
                text2: error.message || 'No se pudo eliminar el evento'
            });
        }
    );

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
            }, 1000);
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


    // Data loading is now handled by hooks automatically

    // Calculate initial score from existing events
    useEffect(() => {
        if (registeredEvents.length > 0) {
            let homeGoals = 0;
            let awayGoals = 0;

            registeredEvents.forEach((event: EventDto) => {
                if (event.kind === 'SHOT' && event.shotConverted) {
                    // Find the shooter to determine which team scored
                    const shooter = event.participants?.find((p: any) => p.role === 'PRIMARY');
                    if (shooter?.side === 'OURS') {
                        homeGoals++;
                    } else if (shooter?.side === 'OPPONENT') {
                        awayGoals++;
                    }
                }
            });

            setHomeScore(homeGoals);
            setAwayScore(awayGoals);
        }
    }, [registeredEvents]);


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


    const formatTime = useCallback((totalSeconds: number): string => {
        const mins = Math.floor(totalSeconds / 60);
        const secs = Math.floor(totalSeconds % 60);
        return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
    }, []);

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
        // Only pause timer for TIMEOUT events
        if (kind === 'TIMEOUT') {
            setIsRunning(false);
        }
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


    const addOpponentParticipant = () => {
        if (!eventReq || !pendingParticipantRole || !opponentNumber) return;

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
            ...eventReq,
            participants: [
                ...eventReq.participants.filter(p => p.role !== pendingParticipantRole),
                newParticipant
            ]
        });

        setShowOpponentNumberModal(false);
        setPendingParticipantRole(null);
    };


    const submitEvent = async (event: PendingEvent) => {

        if (!event) return;

        const eventRequest: CreateEventRequest = {...event, clockSeconds: seconds}

        try {
            if (editingEventId) {
                // Update existing event
                updateEventMutation.mutate({
                    institutionId: institutionId as number,
                    teamId: teamId as number,
                    matchId: matchId as number,
                    eventId: editingEventId,
                    data: eventRequest
                });
                setEditingEventId(null);
            } else {
                // Create new event
                createEventMutation.mutate({
                    institutionId: institutionId as number,
                    teamId: teamId as number,
                    matchId: matchId as number,
                    data: eventRequest
                });

                // Update score if it's a goal
                if (eventRequest.kind === 'SHOT' && eventRequest.shotConverted) {
                    // Determine which team scored based on the shooter's side
                    const shooter = eventRequest.participants?.find(p => p.role === 'PRIMARY');
                    if (shooter?.side === 'OURS') {
                        setHomeScore(prev => prev + 1);
                    } else if (shooter?.side === 'OPPONENT') {
                        setAwayScore(prev => prev + 1);
                    }
                }
            }

            // Handle timer based on event type
            if (event.kind === 'SANCTION' && event.sanction === 'TWO_MIN') {
                // Pause timer for 2-minute sanctions (don't resume automatically)
                setIsRunning(false);
            }
            // For TIMEOUT and all other events, timer remains in current state

        } catch (error: any) {
            Toast.show({
                type: 'error',
                text1: 'Error al Guardar',
                text2: error.response?.data?.message || 'No se pudo guardar el evento'
            });
        } finally {
        }
    };

    const deleteEvent = (eventId: number) => {
        setDeleteConfirmModal({ visible: true, eventId });
    };

    const confirmDeleteEvent = async () => {
        const eventId = deleteConfirmModal.eventId;
        if (!eventId) return;

        setDeleteConfirmModal({ visible: false, eventId: null });

        // Use mutation hook to delete event
        deleteEventMutation.mutate({
            institutionId: institutionId as number,
            teamId: teamId as number,
            matchId: matchId as number,
            eventId: eventId
        });
    };

    const editEvent = (event: EventDto) => {
        setEditingEventId(event.id);
        setSelectedEventKind(event.kind);

        // Map EventDto participants to EventParticipant with displayName
        const mappedParticipants: EventParticipant[] = (event.participants || []).map(p => ({
            ...p,
            displayName: p.userId
                ? ourPlayers?.find(player => player.id === p.userId)?.name ||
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

        setShowReviewModal(false);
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

        Toast.show({
            type: 'success',
            text1: 'Partido Finalizado',
            text2: `${registeredEvents.length} evento(s) registrados`,
            visibilityTime: 3000
        });

        setTimeout(() => {
            router.back();
        }, 1000);
    };

    // Get event summary text
    const getEventSummary = (event: EventDto): string => {
        let summary = eventKindLabels[event.kind];

        switch (event.kind) {
            case 'SHOT':
                // Determine shooter side from participants
                const shooterSide = event.participants && event.participants.length > 0
                    ? event.participants.find(p => p.role === 'PRIMARY')?.side
                    : undefined;
                summary += ` - ${shooterSide === 'OURS' ? 'Nuestro' : 'Rival'}`;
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
                    ? ourPlayers?.find(player => player.id === p.userId)?.name ||
                    `Jugador #${p.userId}`
                    : p.opponentShirtNumber
                        ? `Rival #${p.opponentShirtNumber}`
                        : 'Desconocido'
            );
            summary += ` - ${participantNames.join(', ')}`;
        }

        return summary;
    };


    if (isLoadingPlayers || !ourPlayers) {
        return <ThemedLoader/>
    }

    // Render event-specific form
    const renderEventForm = () => {
        if (!selectedEventKind || !eventReq) return null;

        const initialEvent = editingEventId ? { ...eventReq, id: editingEventId } : undefined;

        switch (selectedEventKind) {
            case 'SHOT':
                return <ShotForm ourPlayers={ourPlayers} onSubmit={submitEvent} initialEvent={initialEvent}/>;
            case 'SANCTION':
                return <SanctionForm ourPlayers={ourPlayers} onSubmit={submitEvent} initialEvent={initialEvent}/>;
            case 'FOUL':
                return <FoulForm ourPlayers={ourPlayers} onSubmit={submitEvent} initialEvent={initialEvent}/>;
            case 'SUBSTITUTION':
                return <SubstitutionForm ourPlayers={ourPlayers} onSubmit={submitEvent} initialEvent={initialEvent}/>;
            case 'TURNOVER':
                return <TurnoverForm ourPlayers={ourPlayers} onSubmit={submitEvent} initialEvent={initialEvent}/>;
            case 'TIMEOUT':
                return <SideSelectionForm eventKind='TIMEOUT' onSubmit={submitEvent} initialEvent={initialEvent}/>;
            case 'THROW_IN':
                return <SideSelectionForm eventKind='THROW_IN' onSubmit={submitEvent} initialEvent={initialEvent}/>;
            default:
                return null;
        }
    };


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
                            onPress={() => setShowReviewModal(!showReviewModal)}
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
                                <ThemedText  type={"body_01_sm"} style={tw` opacity-70 mb-3`}>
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
                </View>

                <ScrollView style={tw`flex-1`} showsVerticalScrollIndicator={false}>
                    <View style={tw`px-6 py-4`}>
                        {!selectedEventKind ? (
                            // Event Type Selection
                            <View>
                                <ThemedText type="title" style={tw`mb-4`}>Seleccionar Evento</ThemedText>
                                <View style={tw`flex-row flex-wrap w-full gap-2 justify-center`}>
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
                                                style={tw`${colors[kind]} rounded-lg py-4 m-2 w-[40%]`}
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
                            </View>
                        )}
                    </View>
                </ScrollView>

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
                    <View style={tw`flex-row w-full justify-center`}>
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

                <ReviewModal
                    registeredEvents={registeredEvents}
                    setShowReviewModal={setShowReviewModal}
                    isLoadingEvents={isLoadingEvents}
                    formatTime={formatTime}
                    visible={showReviewModal}
                    deleteEvent={deleteEvent}
                    editEvent={editEvent}
                    finishMatch={finishMatch}
                    eventKindLabels={eventKindLabels}
                    getEventSummary={getEventSummary}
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
