import React, {useState} from 'react';
import tw from 'twrnc';
import {ThemedView} from "@/components/shared/ThemedView";
import {ThemedText} from "@/components/shared/ThemedText";
import ThemedButton from "@/components/shared/ThemedButton";
import ThemedTextInput from "@/components/shared/ThemedTextInput";
import DatePickerInput from "@/components/ui/DatePickerInput";
import { useRouter } from "expo-router";
import {Text} from "react-native";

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

            <Text style={tw`text-white text-sm font-medium pl-2 mb-2`}>
                Ubicacion
            </Text>
            <ThemedTextInput
                leftIcon={"location-on"}
                value={location}
                onChangeText={setLocation}
                placeholder="SAGVB"
                autoFocus={true}
                containerStyle={tw`mb-4`}
            />

            <Text style={tw`text-white text-sm font-medium pl-2 mb-2`}>
                Oponente
            </Text>
            <ThemedTextInput
                leftIcon={"sports-handball"}
                value={opponent}
                onChangeText={setOpponent}
                placeholder="SAGVB"
                containerStyle={tw`mb-4`}
            />

            <Text style={tw`text-white text-sm font-medium pl-2 mb-2`}>
                Fecha
            </Text>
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
