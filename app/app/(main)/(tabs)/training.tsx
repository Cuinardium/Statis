import React from "react";
import { useRouter } from "expo-router";
import { ScrollView } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedView } from "@/components/shared/ThemedView";
import { useTrainings } from "@/hooks/trainings.hooks";
import { TrainingDto } from "@/api/schemas/training.schemas";
import TrainingRow from "@/components/trainings/TrainingRow";


export default function TrainingScreen() {
    const router = useRouter();

    //   const { data: trainings, isLoading: isLoadingTrainings } = useTrainings();
    const isLoadingTrainings = false;
    const trainings = [
        {
            id: 1,
            date: "2025-11-07",
            time: "10:00",
            trainingTemplateId: 1,
            teamIds: [52]
        },
        {
            id: 2,
            date: "2025-12-20",
            time: "11:00",
            trainingTemplateId: 2,
            teamIds: [52, 27]
        },
        {
            id: 3,
            date: "2025-01-03",
            time: "12:00",
            trainingTemplateId: 3,
            teamIds: [27]
        },
    ] as TrainingDto[];


    return (
        <SafeAreaView style={tw`flex-1`}>
            <ThemedView style={tw`flex-1 w-full px-5 py-5 flex-col justify-between`}>
                <ThemedText type="title">Entrenamientos</ThemedText>
                <ScrollView style={tw`flex-1 w-full mt-10`}>
                    {isLoadingTrainings ? (
                        <ThemedText type="body_01">Cargando entrenamientos...</ThemedText>
                    ) : (() => {
                        const today = new Date();
                        today.setHours(0, 0, 0, 0);
                        const monthFormatter = new Intl.DateTimeFormat("es-ES", { month: "long" });

                        const sortedTrainings = [...(trainings ?? [])].sort(
                            (a, b) => new Date(a.date).getTime() - new Date(b.date).getTime()
                        );

                        const filteredTrainings = sortedTrainings.filter((training) => {
                            const trainingDate = new Date(training.date);
                            trainingDate.setHours(0, 0, 0, 0);
                            return trainingDate.getTime() >= today.getTime();
                        });

                        const monthGroupsMap = new Map<
                            string,
                            { key: string; label: string; monthStart: number; trainings: TrainingDto[] }
                        >();

                        filteredTrainings.forEach((training) => {
                            const trainingDate = new Date(training.date);
                            if (Number.isNaN(trainingDate.getTime())) {
                                return;
                            }

                            const monthKey = `${trainingDate.getFullYear()}-${String(trainingDate.getMonth() + 1).padStart(2, "0")}`;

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
                                {group.trainings.map((training) => (
                                    <TrainingRow key={training.id} training={training} />
                                ))}
                            </React.Fragment>
                        ));
                    })()}
                </ScrollView>
            </ThemedView>
        </SafeAreaView>
    );
}
