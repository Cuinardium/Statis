import React, {useState} from 'react';
import tw from 'twrnc';
import {ThemedView} from "@/components/shared/ThemedView";
import {ThemedText} from "@/components/shared/ThemedText";
import ThemedButton from "@/components/shared/ThemedButton";
import ThemedTextInput from "@/components/shared/ThemedTextInput";
import DatePickerInput from "@/components/ui/DatePickerInput";
import { useRouter } from "expo-router";

export default function CreateMatchScreen() {

    const router = useRouter();

    const [location, setLocation] = useState<string>();
    const [opponent, setOpponent] = useState<string>();
    const [date, setDate] = useState<string>();

    const handleSubmit = () => {
        console.log("Create Match");
        router.back();
    }

    return (
        <ThemedView style={tw`flex-1 px-6`}>

            <ThemedText type={"title"} style={tw`pb-2 pt-12 mb-12`}>
                Crear Partido
            </ThemedText>

            <ThemedTextInput
                value={location}
                onChangeText={setLocation}
                placeholder="SAGVB"
                autoFocus={true}
                style={tw`mb-4`}
            />

            <ThemedTextInput
                value={opponent}
                onChangeText={setOpponent}
                placeholder="SAGVB"
                style={tw`mb-4`}
            />

            <DatePickerInput
                value={date}
                onChange={setDate}
                placeholder="Seleccione una fecha para el partido"
            />


            <ThemedButton onPress={handleSubmit} style={tw`w-full`}>
                <ThemedText type={"defaultSemiBold"} style={tw`text-white text-center`}>
                    Crear Partido
                </ThemedText>
            </ThemedButton>
        </ThemedView>
    );
}
