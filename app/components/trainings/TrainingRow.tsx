import { useMemo, useState } from "react";
import { View, Pressable, TextInput } from "react-native";
import { useColorScheme } from "react-native";
import Toast from "react-native-toast-message";
import tw from "twrnc";

import { TrainingDto } from "@/api/schemas/training.schemas";
import { ThemedText } from "../shared/ThemedText";
import { ThemedView } from "../shared/ThemedView";
import { Colors } from "@/constants/Colors";
import { useCurrentUser } from "@/hooks/users.hooks";
import { useTeam } from "@/hooks/teams.hooks";
import { useUserRole } from "@/hooks/institution-members.hooks";
import {
    useCreateTrainingAbsence,
    useDeleteTrainingAbsence,
    useTrainingAbsences,
} from "@/hooks/training-absences.hooks";
import { useDeleteTrainingTemplate } from "@/hooks/training-templates.hooks";
import getIdFromUrl from "@/utils/utils";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";
import { TrainingPresenceModal } from "@/components/trainings/TrainingPresenceModal";
import StatisTextButton from "@/components/buttons/StatisTextButton";
import { ThemedModal } from "@/components/shared/ThemedModal";
import { IconSymbol } from "../ui/IconSymbol";
import { ThemedConfirmationModal } from "../shared/ThemedConfirmationModal";

export default function TrainingRow({ training }: { training: TrainingDto }) {

    const colours = useColorScheme();
    const themeColors = Colors[colours ?? 'light'];
    const [isPresenceModalVisible, setPresenceModalVisible] = useState(false);
    const [isReasonModalVisible, setReasonModalVisible] = useState(false);
    const [absenceReason, setAbsenceReason] = useState("");
    const [absenceReasonError, setAbsenceReasonError] = useState<string | null>(null);
    const [isDeleteTemplateModalVisible, setDeleteTemplateModalVisible] = useState(false);

    const { data: currentUser } = useCurrentUser();
    const institutionId = currentUser?.institutionUrl
        ? getIdFromUrl(currentUser.institutionUrl)
        : null;

    const { role, isLoading: isLoadingRole } = useUserRole();
    const isAdmin = role === "ADMIN" || role === "CREATOR";

    const { data: absences, isLoading: isLoadingAbsences } = useTrainingAbsences(training.id);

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

    const trainingDate = new Date(training.date);
    const trainingWeekDay = trainingDate.toLocaleDateString('es-ES', { weekday: 'short' });
    const trainingDay = trainingDate.toLocaleDateString('es-ES', { day: '2-digit' });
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

    const currentDay = new Date().getDate();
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

    return (
        <View style={tw`my-2`}>
            <ThemedView
                style={tw.style('flex-col gap-4 px-4 py-4 rounded-xl', { backgroundColor: themeColors.card })}
            >
                <View style={tw`flex-row gap-6 items-center`}>
                    <View style={tw`flex-col items-center justify-center`}>
                        <ThemedText type="subtitle">{trainingWeekDay}</ThemedText>
                        <View
                            style={tw.style(
                                'rounded-xl mt-1 px-3 py-2',
                                trainingDayNumber === currentDay && { backgroundColor: themeColors.primary }
                            )}
                        >
                            <ThemedText type="headline_03">{trainingDay}</ThemedText>
                        </View>
                    </View>
                    <View style={tw`flex-1 flex-row items-center justify-between gap-4`}>
                    <View style={tw`flex-1`}>
                        <View style={tw`items-center gap-1`}>
                            {renderTeamNames({
                                institutionId,
                                teamIds: training.teamIds ?? [],
                            })}
                        </View>
                        </View>
                        <View style={tw`flex-col items-end gap-1`}>
                            <ThemedText type="body_01">{trainingDateFormatted}</ThemedText>
                            <ThemedText type="headline_03">{trainingTimeFormatted}</ThemedText>
                        </View>
                    </View>
                </View>
            </ThemedView>

            <View style={tw`mt-3 gap-2`}>
                {!isAdmin && currentUserId ? (
                    isLoadingAbsences ? (
                        <ThemedText type="body_02" style={tw`text-center`}>
                            Cargando estado...
                        </ThemedText>
                    ) : (
                        <Pressable
                            onPress={handleAbsencePress}
                            disabled={isAbsenceActionDisabled}
                            style={({ pressed }) =>
                                tw.style(
                                    'rounded-xl py-3 px-4',
                                    isCurrentUserAbsent
                                        ? {
                                            borderWidth: 1,
                                            borderColor: themeColors.delete,
                                            backgroundColor: themeColors.card,
                                        }
                                        : {
                                            backgroundColor: themeColors.delete,
                                        },
                                    (pressed || isAbsenceActionDisabled) && tw`opacity-60`
                                )
                            }
                        >
                            <ThemedText
                                type="button"
                                style={tw.style(
                                    'text-center',
                                    isCurrentUserAbsent ? { color: themeColors.delete } : { color: themeColors.onPrimary }
                                )}
                            >
                                {isCurrentUserAbsent ? "Cancelar ausencia" : "Avisar ausencia"}
                            </ThemedText>
                        </Pressable>
                    )
                ) : null}

                {isAdmin ? (
                    <StatisFilledTextButton
                        text="Ver ausentes"
                        onPress={() => setPresenceModalVisible(true)}
                    />
                ) : null}

                {isAdmin ? (
                    <Pressable
                        onPress={() => {
                            setDeleteTemplateModalVisible(true);
                        }}
                        style={({ pressed }) =>
                            tw.style("mt-2", pressed && tw`opacity-60`)
                        }
                    >
                        <View style={tw`flex-row items-center justify-center gap-2`}>
                            <IconSymbol name="trash" size={18} color={themeColors.delete} />
                            <ThemedText type="body_02" style={{ color: themeColors.delete }}>
                                Eliminar
                            </ThemedText>
                        </View>
                    </Pressable>
                ) : null}
            </View>

            {isAdmin ? (
                <TrainingPresenceModal
                    visible={isPresenceModalVisible}
                    onClose={() => setPresenceModalVisible(false)}
                    trainingId={training.id}
                    teamIds={training.teamIds ?? []}
                />
            ) : null}

            <ThemedModal
                visible={isReasonModalVisible}
                onRequestClose={() => {
                    setReasonModalVisible(false);
                    setAbsenceReason("");
                    setAbsenceReasonError(null);
                }}
                title="Avisar ausencia"
            >
                <ThemedText type="body_01" style={tw`mb-2`}>
                    Contanos por qué no vas a asistir.
                </ThemedText>
                <TextInput
                    value={absenceReason}
                    onChangeText={(text) => {
                        setAbsenceReason(text);
                        if (absenceReasonError) {
                            setAbsenceReasonError(null);
                        }
                    }}
                    placeholder="Motivo de la ausencia"
                    placeholderTextColor={themeColors.textBody02}
                    multiline
                    numberOfLines={4}
                    style={tw.style('rounded-xl px-3 py-2', {
                        borderWidth: 1,
                        borderColor: absenceReasonError ? themeColors.delete : themeColors.inputBorder,
                        color: themeColors.text,
                        backgroundColor: themeColors.inputBackground,
                        textAlignVertical: 'top',
                    })}
                />
                {absenceReasonError ? (
                    <ThemedText type="body_02" style={tw`mt-2 text-red-500`}>
                        {absenceReasonError}
                    </ThemedText>
                ) : null}
                <View style={tw`flex-row mt-4 gap-3`}>
                    <StatisTextButton
                        text="Cancelar"
                        onPress={() => {
                            setReasonModalVisible(false);
                            setAbsenceReason("");
                            setAbsenceReasonError(null);
                        }}
                        disabled={createAbsence.isPending}
                        style={({ pressed }) =>
                            tw.style(
                                "flex-1 items-center justify-center py-3 rounded-xl border",
                                {
                                    borderColor: themeColors.inputBorder,
                                    backgroundColor: themeColors.card,
                                },
                                (pressed || createAbsence.isPending) && tw`opacity-50`
                            )
                        }
                    />
                    <StatisFilledTextButton
                        text={createAbsence.isPending ? "Enviando..." : "Confirmar ausencia"}
                        onPress={handleSubmitAbsenceReason}
                        disabled={createAbsence.isPending}
                        style={tw`flex-1`}
                    />
                </View>
            </ThemedModal>

            <ThemedConfirmationModal
                visible={isDeleteTemplateModalVisible}
                onRequestClose={() => setDeleteTemplateModalVisible(false)}
                onConfirm={handleDeleteTemplate}
                title="Eliminar entrenamientos"
                message={`¿Desea eliminar todos los entrenamientos de los ${trainingFullWeekDay.toLowerCase()}s?`}
                confirmText="Eliminar"
                confirmVariant="danger"
            />
        </View>
    );
}

function renderTeamNames({
    institutionId,
    teamIds,
}: {
    institutionId: number | null;
    teamIds: number[];
}) {
    if (!teamIds || teamIds.length === 0) {
        return [
            <ThemedText key="no-teams" type="body_01" style={tw`text-center`}>
                Sin equipos asignados
            </ThemedText>,
        ];
    }

    const uniqueTeamIds = Array.from(new Set(teamIds));

    if (!institutionId) {
        return uniqueTeamIds.map((teamId) => (
            <ThemedText key={teamId} type="body_01" style={tw`text-center`}>
                Equipo {teamId}
            </ThemedText>
        ));
    }

    return uniqueTeamIds.map((teamId) => (
        <TeamName key={teamId} institutionId={institutionId} teamId={teamId} />
    ));
}

function TeamName({
    institutionId,
    teamId,
}: {
    institutionId: number;
    teamId: number;
}) {
    const { data: team, isPending } = useTeam(institutionId, teamId);

    const name = isPending ? "Cargando..." : team?.name ?? `Equipo ${teamId}`;

    return (
        <ThemedText type="headline_03" style={tw`text-center`}>
            {name}
        </ThemedText>
    );
}
