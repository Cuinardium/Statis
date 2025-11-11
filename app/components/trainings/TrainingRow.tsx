import React, {useEffect, useMemo, useRef, useState} from "react";
import {View, Pressable, Animated, Easing, ActivityIndicator} from "react-native";
import {useColorScheme} from "react-native";
import Toast from "react-native-toast-message";
import tw from "twrnc";

import {TrainingDto} from "@/api/schemas/training.schemas";
import {ThemedText} from "../shared/ThemedText";
import {Colors} from "@/constants/Colors";
import {useCurrentUser} from "@/hooks/users.hooks";
import {useTeamsByIds} from "@/hooks/teams.hooks";
import {useUserRole} from "@/hooks/institution-members.hooks";
import {
    useCreateTrainingAbsence,
    useDeleteTrainingAbsence,
    useTrainingAbsences, useTrainingMembers,
} from "@/hooks/training-absences.hooks";
import {useDeleteTrainingTemplate} from "@/hooks/training-templates.hooks";
import getIdFromUrl from "@/utils/utils";
import {TrainingPresenceModal} from "@/components/trainings/TrainingPresenceModal";
import {IconSymbol} from "../ui/IconSymbol";
import {ThemedConfirmationModal} from "../shared/ThemedConfirmationModal";
import {ThemedCard} from "@/components/shared/ThemedCard";
import ThemedTextInput from "@/components/shared/ThemedTextInput";
import {parseLocalDate} from "@/utils/dateUtils";
import {TeamMemberDto} from "@/api/schemas/team.schemas";

export default function TrainingRow({training}: { training: TrainingDto }) {

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const [isPresenceModalVisible, setPresenceModalVisible] = useState(false);
    const [isReasonModalVisible, setReasonModalVisible] = useState(false);
    const [absenceReason, setAbsenceReason] = useState("");
    const [absenceReasonError, setAbsenceReasonError] = useState<string | null>(null);
    const [isDeleteTemplateModalVisible, setDeleteTemplateModalVisible] = useState(false);
    const [deleteTemplateError, setDeleteTemplateError] = useState<string | null>(null);

    const {data: currentUser} = useCurrentUser();
    const institutionId = currentUser?.institutionUrl
        ? getIdFromUrl(currentUser.institutionUrl)
        : null;

    const {role, isLoading: isLoadingRole} = useUserRole();
    const isAdmin = role === "ADMIN" || role === "CREATOR";

    const {data: absences, isLoading: isLoadingAbsences} = useTrainingAbsences(training.id);

    const currentUserId = currentUser?.id;

    const isCurrentUserAbsent = useMemo(() => {
        if (!currentUserId || !absences) {
            return false;
        }
        return absences.some((absence) => absence.userId === currentUserId);
    }, [absences, currentUserId]);

    const createAbsence = useCreateTrainingAbsence(
        () => {
            setReasonModalVisible(false);
            setAbsenceReason("");
            setAbsenceReasonError(null);
            Toast.show({
                type: "success",
                text1: "Ausencia registrada",
            });
        },
        (error) => {
            setAbsenceReasonError(error.message ?? "No se pudo registrar la ausencia.");
            Toast.show({
                type: "error",
                text1: "Error al registrar ausencia",
                text2: error.message,
            });
        }
    );

    const deleteTemplate = useDeleteTrainingTemplate(
        () => {
            setDeleteTemplateModalVisible(false);
            Toast.show({
                type: "success",
                text1: "Entrenamientos eliminados",
            });
        },
        (error) => {
            Toast.show({
                type: "error",
                text1: "Error al eliminar el entrenamiento",
                text2: error.message,
            });
        }
    );

    const deleteAbsence = useDeleteTrainingAbsence(
        () => {
            Toast.show({
                type: "success",
                text1: "Ausencia cancelada",
            });
        },
        (error) => {
            Toast.show({
                type: "error",
                text1: "Error al cancelar ausencia",
                text2: error.message,
            });
        }
    );

    const {
        data: players,
        isLoading: isLoadingPlayers,
    } = useTrainingMembers(training.id, training.teamIds);

    const playersById = useMemo(() => {
        if (!players) return new Map<number, TeamMemberDto>();
        return new Map(players.map((player) => [player.userId, player]));
    }, [players]);

    const totalGoalkeepers = useMemo(() => {
        if (!players) return 0;
        return players.filter((player) => player.teamRole === "GOALKEEPER").length;
    }, [players]);

    const totalFieldPlayers = useMemo(() => {
        if (!players) return 0;
        return players.filter((player) => player.teamRole !== "GOALKEEPER").length;
    }, [players]);

    const absentPlayers: (TeamMemberDto & { reason?: string })[] = useMemo(() => {
        if (!absences) return [];
        return absences.map((absence) => {
            const player = playersById.get(absence.userId);

            if (player) {
                return {
                    ...player,
                    reason: absence.reason,
                };
            }

            return {
                userId: absence.userId,
                teamId: 0,
                shirtNumber: 0,
                teamRole: "PLAYER" as const,
                name: `Jugador ${absence.userId}`,
                birthDate: "",
                url: "",
                reason: absence.reason,
            };
        });
    }, [absences, playersById]);


    const absentGoalkeepers = absentPlayers.filter((player) => player.teamRole === "GOALKEEPER");
    const absentFieldPlayers = absentPlayers.filter((player) => player.teamRole !== "GOALKEEPER");

    const presentGoalkeepersCount = Math.max(totalGoalkeepers - absentGoalkeepers.length, 0);
    const presentFieldPlayersCount = Math.max(totalFieldPlayers - absentFieldPlayers.length, 0);


    const handleMarkAbsence = () => {
        if (!currentUserId) {
            return;
        }
        setAbsenceReason("");
        setAbsenceReasonError(null);
        setReasonModalVisible(true);
    };

    const handleCancelAbsence = () => {
        if (!currentUserId) {
            return;
        }
        deleteAbsence.mutate({
            trainingId: training.id,
            userId: currentUserId,
        });
    };

    const trainingDate = parseLocalDate(training.date);
    const trainingWeekDay = trainingDate.toLocaleDateString('es-ES', {weekday: 'long'});
    const capitalizedTrainingWeekDay = trainingWeekDay.charAt(0).toUpperCase() + trainingWeekDay.slice(1);
    const trainingDateFormatted = trainingDate.toLocaleDateString('es-ES', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
    });
    const trainingFullWeekDay = useMemo(() => {
        const label = trainingDate.toLocaleDateString('es-ES', {
            weekday: 'long',
        });
        return label.charAt(0).toUpperCase() + label.slice(1);
    }, [trainingDate]);
    const trainingTimeFormatted = useMemo(() => {
        const rawTime = training.time;
        if (!rawTime) {
            return "--:--";
        }
        const parsed = new Date(`1970-01-01T${rawTime}`);
        if (Number.isNaN(parsed.getTime())) {
            return rawTime;
        }
        return parsed.toLocaleTimeString('es-ES', {
            hour: '2-digit',
            minute: '2-digit',
        });
    }, [training.time]);

    // date in utc-3
    const currentDay = new Date(new Date().getTime() - 3 * 60 * 60 * 1000).getDate();

    const trainingDayNumber = trainingDate.getDate();
    const isAbsenceActionDisabled =
        isLoadingAbsences ||
        createAbsence.isPending ||
        deleteAbsence.isPending ||
        isLoadingRole;

    const handleSubmitAbsenceReason = () => {
        if (!currentUserId) {
            return;
        }

        const trimmedReason = absenceReason.trim();
        if (!trimmedReason) {
            setAbsenceReasonError("La razón es obligatoria.");
            return;
        }

        createAbsence.mutate({
            trainingId: training.id,
            data: {
                userId: currentUserId,
                reason: trimmedReason,
            },
        });
    };

    const handleAbsencePress = () => {
        if (isCurrentUserAbsent) {
            handleCancelAbsence();
        } else {
            handleMarkAbsence();
        }
    };

    const handleDeleteTemplate = () => {
        deleteTemplate.mutate(training.trainingTemplateId);
    };

    const fadeAnim = useRef(new Animated.Value(1)).current;
    const SkeletonOpacityStart = 1;
    const SkeletonOpacityTarget = 0.15;
    const SkeletonAnimationTime = 2000;

    const fadeIn = () => {
        const animate = () => {
            Animated.sequence([
                Animated.timing(fadeAnim, {
                    toValue: SkeletonOpacityTarget,
                    duration: SkeletonAnimationTime,
                    easing: Easing.inOut(Easing.ease),
                    useNativeDriver: true,
                }),
                Animated.timing(fadeAnim, {
                    toValue: SkeletonOpacityStart,
                    duration: SkeletonAnimationTime,
                    easing: Easing.inOut(Easing.ease),
                    useNativeDriver: true,
                }),
            ]).start(() => animate());
        };
        animate();
    };

    useEffect(fadeIn, []);


    return (
        <>
            <ThemedCard>
                <View style={tw`flex`}>
                    <View style={tw`flex-row justify-between pb-2`}>
                        <View style={tw`flex-row`}>
                            <ThemedText type={"headline_03"}>{capitalizedTrainingWeekDay}</ThemedText>
                            <View style={[
                                trainingDayNumber === currentDay && {backgroundColor: theme.greenChipBackground},
                                tw`rounded-lg px-1`
                            ]}>
                                <ThemedText type={"headline_03"}>{trainingDayNumber}</ThemedText>
                            </View>
                        </View>
                        <View style={tw`flex-row items-center gap-2`}>
                            {isAdmin ? (
                                <>
                                    {isLoadingPlayers ? (
                                        <View style={tw`flex-row items-center`}>
                                            <Animated.View
                                                style={[
                                                    {
                                                        opacity: fadeAnim,
                                                        backgroundColor: theme.skeletonBackground,
                                                    },
                                                    tw`w-15 h-4 rounded-md`,
                                                ]}
                                            />
                                        </View>
                                        ) : (
                                        <View style={tw`flex-row items-center gap-1`}>
                                            <IconSymbol name={"figure.handball.circle.fill"} color={theme.primary}
                                                        size={16}/>
                                            <ThemedText type={"body_01_sm"}>{presentFieldPlayersCount}</ThemedText>
                                            <IconSymbol name={"hands.and.sparkles"} color={theme.blue} size={16}/>
                                            <ThemedText type={"body_01_sm"}>{presentGoalkeepersCount}</ThemedText>
                                        </View>
                                        )
                                    }
                                    <Pressable onPress={() => setPresenceModalVisible(true)}>
                                        <IconSymbol name={"eye.fill"} color={theme.primary} size={22}/>
                                    </Pressable>
                                    <Pressable onPress={() => {
                                        setDeleteTemplateModalVisible(true);
                                        setDeleteTemplateError(null);
                                    }}>
                                        <IconSymbol name={"trash"} color={theme.delete} size={22}/>
                                    </Pressable>
                                </>
                            ) : (
                                <Pressable
                                    onPress={handleAbsencePress}
                                    disabled={isAbsenceActionDisabled}
                                    style={({pressed}) =>
                                        [
                                            {backgroundColor: isCurrentUserAbsent ? theme.delete : theme.primary},
                                            tw`rounded-lg px-2 py-1 items-center justify-center`,
                                            (pressed || isAbsenceActionDisabled) && tw`opacity-60`
                                        ]
                                    }
                                >
                                    <ThemedText type={"body_02"} style={[{color: theme.onPrimary}, tw`font-semibold`]}>
                                        {isCurrentUserAbsent ? "Cancelar falta" : "Avisar falta"}
                                    </ThemedText>
                                </Pressable>
                            )}
                        </View>
                    </View>
                    <View style={tw`flex-row`}>
                        <View style={tw`flex-1 pr-2`}>
                            <View style={tw`flex-row flex-wrap items-start justify-start gap-1`}>
                                {RenderTeamNames({
                                    institutionId,
                                    teamIds: training.teamIds ?? [],
                                })}
                            </View>
                        </View>
                        <View style={tw`items-end justify-end`}>
                            <ThemedText type={"body_01"}> {trainingDateFormatted}</ThemedText>
                            <ThemedText type={"title"}>{trainingTimeFormatted}</ThemedText>
                        </View>
                    </View>
                </View>
            </ThemedCard>

            {isAdmin ? (
                <TrainingPresenceModal
                    visible={isPresenceModalVisible}
                    onClose={() => setPresenceModalVisible(false)}
                    trainingId={training.id}
                    teamIds={training.teamIds ?? []}
                />
            ) : null}

            <ThemedConfirmationModal
                visible={isReasonModalVisible}
                title={"Avisar ausencia"}
                onRequestClose={() => {
                    setReasonModalVisible(false);
                    setAbsenceReason("");
                    setAbsenceReasonError(null);
                }}
                onConfirm={handleSubmitAbsenceReason}
                confirmText={createAbsence.isPending ? "Enviando..." : "Confirmar"}
                confirmVariant={"primary"}
                confirmDisabled={createAbsence.isPending}
            >
                <View style={tw`max-h-100`}>
                    <ThemedTextInput
                        label={"Contanos por qué no vas a asistir."}
                        autoFocus={true}
                        value={absenceReason}
                        onChangeText={(text) => {
                            setAbsenceReason(text);
                            if (absenceReasonError) {
                                setAbsenceReasonError(null);
                            }
                        }}
                        placeholder="Motivo de la ausencia"
                        placeholderTextColor={theme.textBody02}
                        multiline
                        numberOfLines={4}
                    />

                    {absenceReasonError ? (
                            <ThemedText type="error" style={tw`mt-2 mb-2 ml-2`}>
                                {absenceReasonError}
                            </ThemedText>
                        ) :
                        <View style={tw`mt-2 ml-2 mb-2 h-5`}/>
                    }
                </View>
            </ThemedConfirmationModal>


            <ThemedConfirmationModal
                visible={isDeleteTemplateModalVisible}
                onRequestClose={() => setDeleteTemplateModalVisible(false)}
                onConfirm={handleDeleteTemplate}
                title="Eliminar entrenamientos"
                message={`¿Desea eliminar todos los entrenamientos de los ${trainingFullWeekDay.toLowerCase()} ${trainingDate.getDay() === 6? "s": ""}?`}
                confirmText="Eliminar"
                confirmVariant="danger"
            />
        </>
    );
}

function RenderTeamNames({
                             institutionId,
                             teamIds,
                         }: {
    institutionId: number | null;
    teamIds: number[];
}) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const teams = useTeamsByIds(institutionId, teamIds);

    if (!teamIds || teamIds.length === 0) {
        return (
            <ThemedText key="no-teams" type="body_01_sm" style={tw`text-center`}>
                Sin equipos asignados
            </ThemedText>
        );
    }


    if (teams.isPending) {
        return (
            <>
                {teamIds.map((tId) => (
                    <View
                        key={tId}
                        style={[
                            { backgroundColor: theme.greenChipBackground },
                            tw`flex-row px-2 py-1 rounded-full items-center justify-between gap-1`,
                        ]}
                    >
                        <ActivityIndicator color={theme.primary} />
                    </View>
                ))}
            </>
        );
    }

    const sortedTeams = teams.data
        .sort((a, b) => a!.name.localeCompare(b!.name));

    return (
        <>
            {sortedTeams.map((t) => (
                <View
                    key={t!.id}
                    style={[
                        { backgroundColor: theme.greenChipBackground },
                        tw`flex-row px-2 py-1 rounded-full items-center justify-between gap-1`,
                    ]}
                >
                    <ThemedText type="body_01_sm">{t!.name}</ThemedText>
                </View>
            ))}
        </>
    );
}

