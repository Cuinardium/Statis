import React, { useState } from "react";
import { ScrollView, View, Pressable, TextInput } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { useColorScheme } from "react-native";
import tw from "twrnc";
import Toast from "react-native-toast-message";

import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedView } from "@/components/shared/ThemedView";
import { useTrainings } from "@/hooks/trainings.hooks";
import TrainingRow from "@/components/trainings/TrainingRow";
import { Colors } from "@/constants/Colors";
import { useUserRole } from "@/hooks/institution-members.hooks";
import { useUserInstitution } from "@/hooks/institutions.hooks";
import { useTeamsByInstitution } from "@/hooks/teams.hooks";
import { useCreateTrainingTemplate } from "@/hooks/training-templates.hooks";
import { TeamDto, CreateTrainingTemplateRequest } from "@/api/types";
import { ThemedModal } from "@/components/shared/ThemedModal";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";
import StatisTextButton from "@/components/buttons/StatisTextButton";

const DAY_OPTIONS = [
    { label: "Lunes", value: "MONDAY" },
    { label: "Martes", value: "TUESDAY" },
    { label: "Miércoles", value: "WEDNESDAY" },
    { label: "Jueves", value: "THURSDAY" },
    { label: "Viernes", value: "FRIDAY" },
    { label: "Sábado", value: "SATURDAY" },
    { label: "Domingo", value: "SUNDAY" },
] as const;

type CreateTrainingTemplateModalProps = {
    visible: boolean;
    onClose: () => void;
    teams: TeamDto[] | undefined;
    isSubmitting: boolean;
    onSubmit: (data: CreateTrainingTemplateRequest) => void;
    errorMessage?: string | null;
    isLoadingTeams: boolean;
};

export default function TrainingScreen() {
    const colorScheme = useColorScheme();
    const themeColors = Colors[colorScheme ?? "light"];

    const [isTemplateModalVisible, setTemplateModalVisible] = useState(false);
    const [modalError, setModalError] = useState<string | null>(null);

    const { data: trainingsData, isLoading: isLoadingTrainings } = useTrainings();
    const trainings = trainingsData ?? [];

    const { role, isLoading: isLoadingRole } = useUserRole();
    const isAdmin = role === "ADMIN" || role === "CREATOR";

    const { institutionId } = useUserInstitution();
    const { data: teamsData, isLoading: isLoadingTeams } = useTeamsByInstitution(institutionId);

    const createTemplate = useCreateTrainingTemplate(
        () => {
            Toast.show({
                type: "success",
                text1: "Entrenamiento creado",
            });
            setTemplateModalVisible(false);
            setModalError(null);
        },
        (error) => {
            setModalError(error.message ?? "No se pudo crear el entrenamiento.");
        }
    );

    const handleSubmitTemplate = (payload: CreateTrainingTemplateRequest) => {
        setModalError(null);
        createTemplate.mutate(payload);
    };

    return (
        <SafeAreaView style={tw`flex-1`}>
            <ThemedView style={tw`flex-1 w-full px-5 py-5 flex-col justify-between`}>
                <ThemedText type="title">Entrenamientos</ThemedText>
                <ScrollView showsVerticalScrollIndicator={false} style={tw`flex-1 w-full mt-5`}>
                    {isLoadingTrainings ? (
                        <ThemedText type="body_01">Cargando entrenamientos...</ThemedText>
                    ) : (() => {
                        const today = new Date();
                        today.setHours(0, 0, 0, 0);
                        const monthFormatter = new Intl.DateTimeFormat("es-ES", { month: "long" });

                        const sortedTrainings = [...trainings].sort(
                            (a, b) => new Date(a.date).getTime() - new Date(b.date).getTime()
                        );

                        const filteredTrainings = sortedTrainings.filter((training) => {
                            const trainingDate = new Date(training.date);
                            trainingDate.setHours(0, 0, 0, 0);
                            return trainingDate.getTime() >= today.getTime();
                        });

                        const monthGroupsMap = new Map<
                            string,
                            { key: string; label: string; monthStart: number; trainings: typeof trainings }
                        >();

                        filteredTrainings.forEach((training) => {
                            const trainingDate = new Date(training.date);
                            if (Number.isNaN(trainingDate.getTime())) {
                                return;
                            }

                            const monthKey = `${trainingDate.getFullYear()}-${String(
                                trainingDate.getMonth() + 1
                            ).padStart(2, "0")}`;

                            if (!monthGroupsMap.has(monthKey)) {
                                monthGroupsMap.set(monthKey, {
                                    key: monthKey,
                                    label: monthFormatter.format(trainingDate),
                                    monthStart: new Date(
                                        trainingDate.getFullYear(),
                                        trainingDate.getMonth(),
                                        1
                                    ).getTime(),
                                    trainings: [],
                                });
                            }

                            monthGroupsMap.get(monthKey)!.trainings.push(training);
                        });

                        const monthGroups = Array.from(monthGroupsMap.values()).sort(
                            (a, b) => a.monthStart - b.monthStart
                        );

                        const upcomingTraining = filteredTrainings.find((training) => {
                            const trainingDate = new Date(training.date);
                            trainingDate.setHours(0, 0, 0, 0);
                            return trainingDate.getTime() >= today.getTime();
                        });

                        const upcomingMonthKey = upcomingTraining
                            ? `${new Date(upcomingTraining.date).getFullYear()}-${String(
                                  new Date(upcomingTraining.date).getMonth() + 1
                              ).padStart(2, "0")}`
                            : undefined;

                        const currentMonthIndex =
                            upcomingMonthKey !== undefined
                                ? monthGroups.findIndex((group) => group.key === upcomingMonthKey)
                                : -1;

                        const orderedMonthGroups =
                            currentMonthIndex > 0
                                ? [
                                      monthGroups[currentMonthIndex],
                                      ...monthGroups.slice(currentMonthIndex + 1),
                                      ...monthGroups.slice(0, currentMonthIndex),
                                  ]
                                : monthGroups;

                        if (!orderedMonthGroups.length) {
                            return (
                                <ThemedText type="body_01">
                                    No hay entrenamientos programados.
                                </ThemedText>
                            );
                        }

                        return orderedMonthGroups.map((group) => (
                            <React.Fragment key={group.key}>
                                <ThemedText type="subtitle" style={tw`mt-6 mb-2`}>
                                    {group.label.charAt(0).toUpperCase() + group.label.slice(1)}
                                </ThemedText>
                                <View style={tw`gap-4`}>
                                    {group.trainings.map((training) => (
                                        <TrainingRow key={training.id} training={training} />
                                    ))}
                                </View>
                            </React.Fragment>
                        ));
                    })()}
                </ScrollView>

                {isAdmin && !isLoadingRole ? (
                    <>
                        <Pressable
                            onPress={() => setTemplateModalVisible(true)}
                            style={tw.style(
                                "absolute bottom-8 right-6 w-14 h-14 rounded-full items-center justify-center shadow-lg",
                                { backgroundColor: themeColors.primary }
                            )}
                            accessibilityLabel="Crear entrenamiento"
                        >
                            <ThemedText type="headline_03" style={{ color: themeColors.onPrimary }}>
                                +
                            </ThemedText>
                        </Pressable>

                        <CreateTrainingTemplateModal
                            visible={isTemplateModalVisible}
                            onClose={() => {
                                setTemplateModalVisible(false);
                                setModalError(null);
                            }}
                            teams={teamsData}
                            isSubmitting={createTemplate.isPending}
                            onSubmit={handleSubmitTemplate}
                            errorMessage={modalError}
                            isLoadingTeams={isLoadingTeams}
                        />
                    </>
                ) : null}
            </ThemedView>
        </SafeAreaView>
    );
}

function CreateTrainingTemplateModal({
    visible,
    onClose,
    teams,
    isSubmitting,
    onSubmit,
    errorMessage,
    isLoadingTeams,
}: CreateTrainingTemplateModalProps) {
    const colorScheme = useColorScheme();
    const themeColors = Colors[colorScheme ?? "light"];

    const [selectedDay, setSelectedDay] = useState<typeof DAY_OPTIONS[number]["value"]>(DAY_OPTIONS[0].value);
    const [time, setTime] = useState("");
    const [selectedTeams, setSelectedTeams] = useState<number[]>([]);
    const [localError, setLocalError] = useState<string | null>(null);

    React.useEffect(() => {
        if (!visible) {
            setSelectedDay(DAY_OPTIONS[0].value);
            setTime("");
            setSelectedTeams([]);
            setLocalError(null);
        }
    }, [visible]);

    const toggleTeam = (teamId: number) => {
        setSelectedTeams((prev) =>
            prev.includes(teamId) ? prev.filter((id) => id !== teamId) : [...prev, teamId]
        );
    };

    const handleSubmit = () => {
        setLocalError(null);
        const trimmedTime = time.trim();
        if (!trimmedTime) {
            setLocalError("El horario es obligatorio (formato HH:MM).");
            return;
        }
        if (!/^\d{2}:\d{2}$/.test(trimmedTime)) {
            setLocalError("El horario debe tener formato HH:MM.");
            return;
        }
        if (selectedTeams.length === 0) {
            setLocalError("Debes seleccionar al menos un equipo.");
            return;
        }

        onSubmit({
            day: selectedDay,
            time: trimmedTime,
            teams: selectedTeams,
        });
    };

    const combinedError = errorMessage ?? localError;

    return (
        <ThemedModal visible={visible} onRequestClose={onClose} title="Crear entrenamiento">
            <View style={tw`-mt-4`}>
                <View style={tw`flex-row justify-between items-center mb-4`}>
                    <ThemedText type="title">Crear entrenamiento</ThemedText>
                    <Pressable onPress={onClose} hitSlop={12}>
                        <ThemedText type="headline_03">×</ThemedText>
                    </Pressable>
                </View>

                <ThemedText type="subtitle" style={tw`mb-2`}>
                    Día de la semana
                </ThemedText>
                <View style={tw`flex-row flex-wrap gap-2 mb-4`}>
                    {DAY_OPTIONS.map((option) => {
                        const isSelected = selectedDay === option.value;
                        return (
                            <Pressable
                                key={option.value}
                                onPress={() => setSelectedDay(option.value)}
                                style={tw.style(
                                    "px-3 py-2 rounded-lg",
                                    isSelected
                                        ? { backgroundColor: themeColors.primary }
                                        : { backgroundColor: themeColors.card }
                                )}
                            >
                                <ThemedText
                                    type="body_01"
                                    style={
                                        isSelected
                                            ? { color: themeColors.onPrimary }
                                            : { color: themeColors.text }
                                    }
                                >
                                    {option.label}
                                </ThemedText>
                            </Pressable>
                        );
                    })}
                </View>

                <ThemedText type="subtitle" style={tw`mb-2`}>
                    Horario (HH:MM)
                </ThemedText>
                <TextInput
                    value={time}
                    onChangeText={setTime}
                    placeholder="Ej: 19:30"
                    placeholderTextColor={themeColors.textBody02}
                    style={tw.style("rounded-xl px-3 py-2 mb-4", {
                        borderWidth: 1,
                        borderColor: themeColors.inputBorder,
                        backgroundColor: themeColors.inputBackground,
                        color: themeColors.text,
                    })}
                    keyboardType="numbers-and-punctuation"
                    maxLength={5}
                />

                <ThemedText type="subtitle" style={tw`mb-2`}>
                    Equipos
                </ThemedText>
                {isLoadingTeams ? (
                    <ThemedText type="body_02" style={tw`mb-4`}>
                        Cargando equipos...
                    </ThemedText>
                ) : teams && teams.length > 0 ? (
                    <View style={tw`gap-2 mb-4`}>
                        {teams.map((team) => {
                            const isSelected = selectedTeams.includes(team.id);
                            return (
                                <Pressable
                                    key={team.id}
                                    onPress={() => toggleTeam(team.id)}
                                    style={tw.style(
                                        "px-3 py-3 rounded-xl border",
                                        isSelected
                                            ? {
                                                  borderColor: themeColors.primary,
                                                  backgroundColor: themeColors.card,
                                              }
                                            : { borderColor: themeColors.inputBorder }
                                    )}
                                >
                                    <ThemedText type="body_01">
                                        {team.name}
                                    </ThemedText>
                                    {isSelected ? (
                                        <ThemedText type="body_02" style={tw`text-xs text-gray-500`}>
                                            Seleccionado
                                        </ThemedText>
                                    ) : null}
                                </Pressable>
                            );
                        })}
                    </View>
                ) : (
                    <ThemedText type="body_02" style={tw`mb-4`}>
                        No se encontraron equipos en tu institución.
                    </ThemedText>
                )}

                {combinedError ? (
                    <ThemedText type="body_02" style={tw`mb-4 text-red-500`}>
                        {combinedError}
                    </ThemedText>
                ) : null}

                <View style={tw`flex-row mt-4 gap-3`}>
                    <StatisTextButton
                        text="Cancelar"
                        onPress={onClose}
                        disabled={isSubmitting}
                        style={({ pressed }) =>
                            tw.style(
                                "flex-1 items-center justify-center py-3 rounded-xl border",
                                {
                                    borderColor: themeColors.inputBorder,
                                    backgroundColor: themeColors.card,
                                },
                                (pressed || isSubmitting) && tw`opacity-50`
                            )
                        }
                    />
                    <StatisFilledTextButton
                        text={isSubmitting ? "Guardando..." : "Crear entrenamiento"}
                        onPress={handleSubmit}
                        disabled={isSubmitting}
                        style={tw`flex-1`}
                    />
                </View>
            </View>
        </ThemedModal>
    );
}

