import { TrainingDto } from "@/api/schemas/training.schemas";
import { ThemedText } from "../shared/ThemedText";
import { ThemedView } from "../shared/ThemedView";
import tw from "twrnc";
import { View } from "react-native";
import { useColorScheme } from "react-native";
import { Colors } from "@/constants/Colors";

export default function TrainingRow({ training }: { training: TrainingDto }) {

    const colours = useColorScheme();
    const themeColors = Colors[colours ?? 'light'];

    const trainingWeekDay = new Date(training.date).toLocaleDateString('es-ES', { weekday: 'short' });
    const trainingDay = new Date(training.date).toLocaleDateString('es-ES', { day: '2-digit' });

    const currentDay = new Date().getDay();
    const trainingDayNumber = new Date(training.date).getDay();
    return (
        <ThemedView style={tw`flex-row justify-between my-8`}>
            <View style={tw`flex-col items-center justify-center`}>
                <ThemedText type="subtitle">{trainingWeekDay}</ThemedText>
                <View style={tw`${trainingDayNumber === currentDay ? `bg-[${themeColors.primary}]` : 'bg-transparent'} rounded-full mt-1 p-2`}>
                    <ThemedText type="headline_03">{trainingDay}</ThemedText>
                </View>
            </View>
            <ThemedText type="body_01">{training.date}</ThemedText>
        </ThemedView>
    );
}