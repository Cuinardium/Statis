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
            date: "2025-11-04",
            time: "10:00",
            trainingTemplateId: 1,
            teamIds: [1, 2],
        },
        {
            id: 2,
            date: "2025-01-02",
            time: "11:00",
            trainingTemplateId: 2,
            teamIds: [3, 4],
        }
        , {
            id: 3,
            date: "2025-01-03",
            time: "12:00",
            trainingTemplateId: 3,
            teamIds: [5, 6],
        }
    ] as TrainingDto[];


    const currentDate = new Date();


    return (
        <SafeAreaView style={tw`flex-1`}>
            <ThemedView style={tw`flex-1 w-full px-5 py-5 flex-col justify-between`}>
                <ThemedText type="title">Entrenamientos</ThemedText>
                <ScrollView style={tw`flex-1 w-full mt-10`}>
                    {isLoadingTrainings ? (
                        <ThemedText type="body_01">Cargando entrenamientos...</ThemedText>
                    ) : (
                        trainings?.sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime())
                        .slice(0, 10)
                        .filter((training: TrainingDto) => new Date(training.date).getDay() <= currentDate.getDay())
                        .map((training: TrainingDto) => (
                            <TrainingRow key={training.id} training={training} />
                        ))
                    )}

                </ScrollView>
            </ThemedView>
        </SafeAreaView>
    );
}
