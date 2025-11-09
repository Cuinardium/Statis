import React, {useCallback, useEffect, useRef, useState} from 'react';
import {Dimensions, Pressable, Switch, useColorScheme, View} from 'react-native';
import {useLocalSearchParams, useRouter} from 'expo-router';
import tw from 'twrnc';
import Toast from 'react-native-toast-message';
import {IconSymbol} from '@/components/ui/IconSymbol';
import {Colors} from '@/constants/Colors';
import {ThemedText} from '@/components/shared/ThemedText';
import {ThemedView} from '@/components/shared/ThemedView';
import {ThemedConfirmationModal} from '@/components/shared/ThemedConfirmationModal';
import {HalftimeStatsModal} from '@/components/stats/HalftimeStatsModal';
import {useCreateEvent, useDeleteEvent, useMatchEvents, useUpdateEvent} from '@/hooks/events.hooks';
import {PlayerDetailed } from '@/hooks/team-members.hooks';
import type {
    CreateEventParticipantRequest,
    CreateEventRequest,
    EventDto,
    EventKind,
    FoulType,
    ParticipantRole,
    Sanction,
    ShotResult,
    Side,
    TurnoverReason,
    Zone
} from '@/api/types';
import {ThemedLoader} from '@/components/shared/ThemedLoader';
import ReviewModal from '@/components/input/ReviewModal';
import HandballFieldSVG, {SVGZone} from "@/components/shared/handballFieldSVG";
import PauseModal from "@/components/input/PauseModal";
import {Player} from "@/app/(main)/input/types";
import PlayerSelector from "@/components/input/PlayerSelector";
import Menus, {ATTACK_ACTIONS, DEFENSE_ACTIONS, MENU} from "@/components/input/Menus";
import { useMatchPlayers } from '@/hooks/matches.hooks';

type EventParticipant = CreateEventParticipantRequest & {
    displayName?: string; // For UI display
};

type PendingEvent = {
    id?: number;
    kind: EventKind;
    shotResult?: ShotResult;
    shotZone?: Zone;
    shotConverted?: boolean;
    actionSuccessful?: boolean;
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
    ONE_V_ONE: '1v1',
    BLOCK: 'Bloqueo'
};

const zoneLabels: Record<Zone, string> = {
    INTERIOR_LEFT: 'Izquierda',
    INTERIOR_CENTER_LEFT: 'Centro-Izq',
    INTERIOR_CENTER: 'Centro',
    INTERIOR_CENTER_RIGHT: 'Centro-Der',
    INTERIOR_RIGHT: 'Derecha',
    EXTERIOR_CENTER_LEFT: 'Exterior-Centro-Izq',
    EXTERIOR_CENTER: 'Exterior-Centro',
    EXTERIOR_CENTER_RIGHT: 'Exterior-Centro-Der',
    BEHIND_HALF_COURT: 'Atrás de mitad de cancha',
    PENALTY_POINT: '7m'
};

const sanctionLabels: Record<Sanction, string> = {
    YELLOW: 'Amarilla',
    TWO_MIN: '2 Min',
    RED: 'Roja',
    BLUE: 'Azul',
};

const foulTypeLabels: Record<FoulType, string> = {
    WALKING: 'Pasos',
    DOUBLE_DRIBBLE: 'Doble Bote',
    FOOT: 'Pie',
    THREE_SECONDS: '3 Segundos',
    STEP_IN: "Pisa",
    PASSIVE: 'Pasivo',
    FOUL: 'Falta',
    ATTACK_FOUL: 'Falta de ataque',
    PENALTY: 'Penalti (7m)'
};

const turnoverReasonLabels: Record<TurnoverReason, string> = {
    BAD_PASS: 'Mal Pase',
    BAD_CONTROL: 'Mal Control',
    BALL_STEAL: 'Robo de pelota'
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
    const { matchPlayers: ourPlayers, isPending: isLoadingPlayers } = useMatchPlayers(
        teamId,
        matchId
    );

    // Event registration state
    const [selectedEventKind, setSelectedEventKind] = useState<EventKind | null>(null);
    const [eventReq, setPendingEvent] = useState<PendingEvent | null>(null);
    //const [showOpponentNumberModal, setShowOpponentNumberModal] = useState(false);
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
                text2: 'El evento se ha registrado correctamente',
                visibilityTime: 1000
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
    const [deleteConfirmModal, setDeleteConfirmModal] = useState<{ visible: boolean; eventId: number | null, clientId?: number }>({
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

        //setShowOpponentNumberModal(false);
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
                    data: eventRequest,
                    clientId: -Date.now()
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
            if (event.kind === 'SANCTION' && (event.sanction === 'TWO_MIN' || event.sanction === "RED" || event.sanction === "BLUE")) {
                // Pause timer for 2-minute, red && blue sanctions (don't resume automatically)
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

    const deleteEvent = (eventId: number, clientId?: number) => {
        setDeleteConfirmModal({ visible: true, eventId, clientId });
    };

    const confirmDeleteEvent = async () => {
        const eventId = deleteConfirmModal.eventId;
        const clientId = deleteConfirmModal.clientId;
        if (!eventId) return;

        setDeleteConfirmModal({ visible: false, eventId: null, clientId: undefined });

        // Use mutation hook to delete event
        deleteEventMutation.mutate({
            institutionId: institutionId as number,
            teamId: teamId as number,
            matchId: matchId as number,
            eventId: eventId,
            clientId: clientId
        });
    };

    const editEvent = (event: EventDto) => {
        setEditingEventId(event.id);
        setSelectedEventKind(event.kind);

        // Map EventDto participants to EventParticipant with displayName
        const mappedParticipants: EventParticipant[] = (event.participants || []).map(p => ({
            ...p,
            displayName: p.userId
                ? ourPlayers?.find(player => player.userId === p.userId)?.name ||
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
                    ? ourPlayers?.find(player => player.userId === p.userId)?.name ||
                    `Jugador #${p.userId}`
                    : p.opponentShirtNumber
                        ? `Rival #${p.opponentShirtNumber}`
                        : 'Desconocido'
            );
            summary += ` - ${participantNames.join(', ')}`;
        }

        return summary;
    };

    const [shotResultZone, setShotResultZone] = useState<ShotResult | null>(null);
    const [shotTakingZone, setShotTakingZone] = useState<SVGZone | null>(null);
    const [isGoalKeeper, setIsGoalKeeper] = useState<boolean>(false);
    const [selectedPlayer, setSelectedPlayer] = useState<Player | null>(null);
    const [isVisiblePauseModal, setIsVisiblePauseModal] = useState<boolean>(false);

    const [selectedMenu, setSelectedMenu] = useState<MENU | null>(null);

    const handleShowMenu = (menu: MENU) => {
        setSelectedMenu((prev) => (prev === menu ? null : menu));
    };

    const isSelectedPlayer = (player: Player) => {
        return selectedPlayer === player;
    };

    const handleSelectPlayer = (player: Player) => {
        setSelectedPlayer((prev) => (prev === player ? null : player))
    };

    if (isLoadingPlayers || !ourPlayers) {
        return <ThemedLoader/>
    }

    const handleSanction = (sanction: Sanction) => {
        submitEvent({
            kind: 'SANCTION',
            side: "OURS",
            sanction: sanction,
            participants: [{role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId}]
        })
        setSelectedMenu(null);
        setSelectedPlayer(null);
    };

    const handleDefense = (defenseAction: DEFENSE_ACTIONS) => {
        switch (defenseAction) {
            // TODO: thisones
            case DEFENSE_ACTIONS.BLOCKED_SHOT:
                submitEvent((
                  {
                    kind: "BLOCK",
                    actionSuccessful: true,
                    participants: [
                      { role: "PRIMARY", side : "OURS", userId: selectedPlayer?.userId },
                      { role: "SECONDARY", side: "OPPONENT", opponentShirtNumber: 0 }
                    ]
                  }
                ))
                break;
            case DEFENSE_ACTIONS.LOST_1v1:
                submitEvent((
                  {
                    kind: "ONE_V_ONE",
                    actionSuccessful: false,
                    participants: [
                      { role: "SECONDARY", side : "OURS", userId: selectedPlayer?.userId },
                      { role: "PRIMARY", side: "OPPONENT", opponentShirtNumber: 0 }
                    ]
                  }
                ))
                break;
            case DEFENSE_ACTIONS.STOLE_BALL:
                submitEvent((
                  {
                    kind: "TURNOVER",
                    turnoverReason: "BALL_STEAL",
                    participants: [
                      { role: "SECONDARY", side : "OURS", userId: selectedPlayer?.userId },
                      { role: "PRIMARY", side: "OPPONENT", opponentShirtNumber: 0 }
                    ]
                  }
                ))
                break;

            case DEFENSE_ACTIONS.CONCEDED_PENALTY:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "PENALTY",
                        participants: [
                            {role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId},    // Victimario
                            {role: "SECONDARY", side: "OPPONENT", opponentShirtNumber: 0}   // Victima
                        ]
                    }
                )
                break;
            case DEFENSE_ACTIONS.CAUSED_FREE_THROW:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "FOUL",
                        participants: [
                            {role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId},    // Victimario
                            {role: "SECONDARY", side: "OPPONENT", opponentShirtNumber: 0}   // Victima
                        ]
                    }
                )
                break;
            case DEFENSE_ACTIONS.WON_ATTACK_FOUL:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "ATTACK_FOUL",
                        participants: [
                            {role: "PRIMARY", side: "OPPONENT", opponentShirtNumber: 0},    // Victimario
                            {role: "SECONDARY", side: "OURS", userId: selectedPlayer?.userId},  // Victima
                        ]
                    }
                )
                break;
        }
        setSelectedMenu(null);
        setSelectedPlayer(null);
    };

    const handleAttack = (attackAction: ATTACK_ACTIONS) => {
        switch (attackAction) {
            case ATTACK_ACTIONS.GOT_BLOCKED:
                submitEvent((
                  {
                    kind: "BLOCK",
                    actionSuccessful: true,
                    participants: [
                      { role: "SECONDARY", side : "OURS", userId: selectedPlayer?.userId },
                      { role: "PRIMARY", side: "OPPONENT", opponentShirtNumber: 0 }
                    ]
                  }
                ))
                break;
            case ATTACK_ACTIONS.WON_1v1:
                submitEvent((
                  {
                    kind: "ONE_V_ONE",
                    actionSuccessful: true,
                    participants: [
                      { role: "PRIMARY", side : "OURS", userId: selectedPlayer?.userId },
                      { role: "SECONDARY", side: "OPPONENT", opponentShirtNumber: 0 }
                    ]
                  }
                ))
                break;
            case ATTACK_ACTIONS.THREE_SECONDS:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "THREE_SECONDS",
                        participants: [
                            {role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId}
                        ]
                    }
                )
                break;
            case ATTACK_ACTIONS.FOOT:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "FOOT",
                        participants: [
                            {role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId}
                        ]
                    })
                break;
            case ATTACK_ACTIONS.STEPS:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "WALKING",
                        participants: [
                            {role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId}
                        ]
                    }
                )
                break;
            case ATTACK_ACTIONS.OBTAINED_PENALTY:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "PENALTY",
                        participants: [
                            {role: "SECONDARY", side: "OURS", userId: selectedPlayer?.userId},  // Victima
                            {role: "PRIMARY", side: "OPPONENT", opponentShirtNumber: 0}     // Victimario
                        ]
                    }
                )
                break;
            case ATTACK_ACTIONS.BAD_PASS:
                submitEvent(
                    {
                        kind: "TURNOVER",
                        turnoverReason: "BAD_PASS",
                        participants: [
                            {role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId},
                        ]
                    }
                )
                break;
            case ATTACK_ACTIONS.BAD_CONTROL:
                submitEvent(
                    {
                        kind: "TURNOVER",
                        turnoverReason: "BAD_CONTROL",
                        participants: [
                            {role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId},
                        ]
                    }
                )
                break;
            case ATTACK_ACTIONS.ATTACK_FOUL:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "ATTACK_FOUL",
                        participants: [
                            {role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId},    // Victimario
                            {role: "SECONDARY", side: "OPPONENT", opponentShirtNumber: 0},  // Victima
                        ]
                    }
                )
                break;
            case ATTACK_ACTIONS.OBTAINED_FREE_THROW:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "FOUL",
                        participants: [
                            {role: "SECONDARY", side: "OURS", userId: selectedPlayer?.userId},  // Victima
                            {role: "PRIMARY", side: "OPPONENT", opponentShirtNumber: 0},    // Victimario
                        ]
                    }
                )
                break;
            case ATTACK_ACTIONS.DOUBLE_DRIBBLING:
                submitEvent(
                    {
                        kind: "FOUL",
                        foulType: "DOUBLE_DRIBBLE",
                        participants: [
                            {role: "PRIMARY", side: "OURS", userId: selectedPlayer?.userId},
                        ]
                    }
                )
                break;
        }
        setSelectedMenu(null);
        setSelectedPlayer(null);
    };

    const handleShotEvent = (shotConverted: boolean)=> {
        if(shotTakingZone === 'AREA_6M') {
            const participant: EventParticipant = isGoalKeeper
                ? {
                    role: "PRIMARY",
                    side: "OPPONENT",
                    opponentShirtNumber: 0
                } : {
                    role: "PRIMARY",
                    side: "OURS",
                    userId: selectedPlayer?.userId
                };
            submitEvent(
                {
                    kind: "FOUL",
                    foulType: "STEP_IN",
                    participants: [
                        participant
                    ]
                })
            return;
        }
        submitEvent(
            {
                shotResult: shotResultZone!,
                shotZone: shotTakingZone!,
                kind: "SHOT",
                participants: [
                    {role: isGoalKeeper? "SECONDARY" : "PRIMARY", side: "OURS", userId: selectedPlayer?.userId},
                    {role: isGoalKeeper? "PRIMARY" : "SECONDARY", side: "OPPONENT", opponentShirtNumber: 0}
                ],
                shotConverted: shotConverted
            }
        )
        // reset selections
        setShotResultZone(null);
        setShotTakingZone(null);
        setSelectedPlayer(null);
    }

    return (
        <ThemedView style={tw`flex-1 py-6`}>
            {/* Header */}
            <View style={tw`px-6 pt-4`}>
                <View style={tw`flex-row items-center justify-between mb-2`}>
                    <View style={tw`flex-1 flex-row items-center justify-between`}>
                            {/* Go back arrow */}
                            <Pressable onPress={() => router.back()}>
                                <IconSymbol name="chevron.left" size={28} color={theme.icon} />
                            </Pressable>

                            {/* Goal score */}
                            <View style={tw`flex-row`}>
                                <ThemedText type="title" style={{color: theme.primary}}>{homeScore}</ThemedText>
                                <ThemedText type="title" style={tw`mx-1`}>-</ThemedText>
                                <ThemedText type="title" style={{color: theme.delete}}>{awayScore}</ThemedText>
                            </View>
                    </View>


                    {/* Play pause time control button */}
                    <Pressable
                        onPress={() => {
                            toggleTimer();
                            if(isRunning) {
                                setIsVisiblePauseModal(true)
                            }
                        }}
                        style={[{backgroundColor: theme.primary}, tw`rounded-xl items-center justify-center mx-2 py-2 px-4`]}
                    >
                        <IconSymbol name={isRunning ? 'pause.fill': 'play.fill'} size={16} color={theme.onPrimary}/>
                    </Pressable>


                    <View style={tw`flex-1 flex-row items-center justify-between`}>
                        {/* Timer with Duration Button */}
                        <ThemedText type="headline_02" style={tw`font-mono`}>
                            {formatTime(seconds)}
                        </ThemedText>

                        {/*TODO: saco esto? - selector 20 / 25 / 30 min */}
                        {/* <TouchableOpacity
                                onPress={toggleHalfDuration}
                                style={tw`bg-gray-800 px-3 py-1.5 rounded-lg ${isMatchFinished ? 'opacity-50' : ''}`}
                                disabled={isMatchFinished}
                            >
                                <Text style={tw`text-green-500 text-sm font-semibold`}>
                                    {halfDuration}m
                                </Text>
                            </TouchableOpacity>
                            */}


                        {/* Review events button */}
                        <Pressable
                            onPress={() => setShowReviewModal(!showReviewModal)}
                            style={[{backgroundColor: theme.primary}, tw`rounded-lg px-2 py-1`]}
                        >
                            <IconSymbol name="list.bullet" size={24} color={theme.onPrimary} />
                            {/* Width changes with registeredEvents.length to acomodate for the hundreds*/}
                            {
                                registeredEvents.length > 0 && (
                                <View style={
                                    [
                                        {backgroundColor: theme.delete},
                                        tw`absolute -top-3 -right-3 rounded-full 
                                        w-${registeredEvents.length > 99 ? '8':'6'} 
                                        h-5 items-center justify-center`
                                    ]
                                }>
                                    <ThemedText type={"body_01_sm"} style={{color: theme.onPrimary}}>
                                        {registeredEvents.length}
                                    </ThemedText>
                                </View>
                            )}
                        </Pressable>
                    </View>
                </View>
            </View>




            <View style={tw`relative`}>
                {/* SVG field */}
                <HandballFieldSVG
                    scale={Dimensions.get("screen").width}
                    selectedShotResultZone={shotResultZone}
                    onSelectShotResultZone={(zone: ShotResult)=> {
                        setShotResultZone((prev: ShotResult | null) => prev === zone ? null : zone)
                    }}
                    selectedShotTakingZone={shotTakingZone}
                    onSelectShotTakingZone={(zone: SVGZone)=> {
                        setShotTakingZone((prev: SVGZone | null) => prev === zone ? null : zone)
                    }}
                />

                {/* Overlay (conditionally visible) */}
                {selectedMenu && !!selectedPlayer && (
                    <View
                        style={[
                            tw`absolute top-0 left-0 right-0 bottom-0 items-center gap-1`,
                            {
                                backgroundColor: theme.card,
                                justifyContent: "flex-start", paddingTop: 10
                            },
                        ]}
                    >
                        <Menus
                            selectedMenu={selectedMenu}
                            handleSanction={handleSanction}
                            handleDefense={handleDefense}
                            handleAttack={handleAttack}
                        />

                    </View>
                )}
            </View>


            <View style={tw`flex-row items-center justify-between px-3 min-h-16`}>
                {/* --- LEFT SECTION: MENUS --- */}
                <View style={tw`flex-1 items-center`}>
                    {!!selectedPlayer &&
                        <View style={tw`flex-row flex-1 items-center gap-4`}>
                            <Pressable onPress={() => handleShowMenu(MENU.SANCTION)}>
                                <IconSymbol
                                    name="rectangle.portrait.on.rectangle.portrait"
                                    color={selectedMenu === MENU.SANCTION ? theme.primary : theme.icon}
                                />
                            </Pressable>

                            <Pressable onPress={() => handleShowMenu(MENU.DEFENSE)}>
                                <IconSymbol
                                    name="shield.fill"
                                    color={selectedMenu === MENU.DEFENSE ? theme.primary : theme.icon}
                                />
                            </Pressable>

                            <Pressable onPress={() => handleShowMenu(MENU.ATTACK)}>
                                <IconSymbol
                                    name="dot.scope"
                                    color={selectedMenu === MENU.ATTACK ? theme.primary : theme.icon}
                                />
                            </Pressable>
                        </View>
                    }
                </View>

                {/* GOAL / NO GOAL / STEP_IN / OUTSIDE  */}
                <View style={tw`flex-row flex-1 items-center justify-center gap-4 pt-3`}>
                    { !!selectedPlayer && ((!!shotResultZone && !!shotTakingZone) || (shotTakingZone === 'AREA_6M')) &&
                        ( (shotTakingZone === 'AREA_6M' || shotResultZone === 'CLANK' || shotResultZone === 'OUTSIDE') ?
                                <Pressable
                                    style={tw`flex items-center`}
                                    onPress={() => handleShotEvent(false)}
                                >
                                    <IconSymbol name={isGoalKeeper ? "hand.thumbsup.fill": "hand.thumbsdown.fill"} color={theme.icon} />
                                    <ThemedText type={"body_02"}> {shotTakingZone === 'AREA_6M' ? "PISA":"AFUERA"} </ThemedText>
                                </Pressable>
                            :
                                <>
                                    <Pressable
                                        style={tw`flex items-center justify-center`}
                                        onPress={() => handleShotEvent(isGoalKeeper)}
                                    >
                                        <IconSymbol name="hand.thumbsdown.fill" color={theme.icon} />
                                        <ThemedText type={"body_02"}> {isGoalKeeper? "GOL":"NO GOL"} </ThemedText>
                                    </Pressable>

                                    <Pressable
                                        style={tw`flex items-center justify-center`}
                                        onPress={()=>handleShotEvent(!isGoalKeeper)}
                                    >
                                        <IconSymbol name="hand.thumbsup.fill" color={theme.icon} />
                                        <ThemedText type={"body_02"}> {isGoalKeeper? "NO GOL":"GOL"} </ThemedText>
                                    </Pressable>
                                </>
                    )
                    }
                </View>

                {/* PLAYER / GOALKEEPER - SWITCH*/}
                <View style={tw`flex-row flex-1 items-center justify-center gap-1`}>
                    {!!selectedPlayer &&
                        <>
                            <IconSymbol name={"figure.handball.circle.fill"} color={ isGoalKeeper ? theme.icon:theme.primary}/>
                            <Switch
                                trackColor={{ false: theme.greenChipBackground, true: theme.blueChipBackground }}
                                thumbColor={isGoalKeeper ? 'blue' : theme.primary500}
                                ios_backgroundColor={theme.greenChipBackground}
                                onValueChange={() => setIsGoalKeeper((prev) => !prev)}
                                value={isGoalKeeper}
                            />
                            <IconSymbol name={"hands.and.sparkles"} color={isGoalKeeper ? 'blue':theme.icon}/>
                        </>
                    }
                </View>
            </View>


            <View style={tw`flex-1`}/>

            <PlayerSelector
                selectedPlayer={selectedPlayer}
                players={ourPlayers}
                onPressPlayer={(player: PlayerDetailed) => {
                    handleSelectPlayer(player);
                    setIsGoalKeeper(player.teamRole === "GOALKEEPER");
                }}
            />


                {/* Opponent Number Modal */}
                {/*<ThemedModal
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
                </ThemedModal>*/}

                {/* Delete Event Confirmation Modal */}
                <ThemedConfirmationModal
                    visible={deleteConfirmModal.visible}
                    onRequestClose={() => setDeleteConfirmModal({ visible: false, eventId: null })}
                    onConfirm={confirmDeleteEvent}
                    title="Eliminar Evento"
                    message="¿Estás seguro de que quieres eliminar este evento?"
                    confirmText="Eliminar"
                    confirmVariant="danger"
                />

                {/* Finish Match Confirmation Modal */}
                <ThemedConfirmationModal
                    visible={finishMatchModal}
                    onRequestClose={() => setFinishMatchModal(false)}
                    onConfirm={confirmFinishMatch}
                    title="Terminar partido"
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

                <PauseModal
                    visible={isVisiblePauseModal}
                    isVisibleHalfTimeButton={seconds < 30*60}
                    onSetHalfTime={() => {
                        setSeconds(30*60);
                        setHalftimeModal(true);
                        setHasShownHalftime(true);
                    }}
                    onSetFinishTime={() => setFinishMatchModal(true)}
                    setIsVisible={setIsVisiblePauseModal}
                    onSubmitEvent={submitEvent}
                    toggleTimer={toggleTimer}
                />

        </ThemedView>
    );
}
