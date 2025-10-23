import React, {useState} from 'react';
import tw from 'twrnc';
import {ThemedView} from "@/components/shared/ThemedView";
import {ThemedText} from "@/components/shared/ThemedText";
import ThemedButton from "@/components/shared/ThemedButton";
import ThemedTextInput from "@/components/shared/ThemedTextInput";
import {useRouter} from "expo-router";
import {Pressable, Text, useColorScheme, View} from "react-native";
import {useCreateMatch} from "@/hooks/matches.hooks";
import ThemedDropdown from "@/components/shared/ThemedDropdown";
import {useUserInstitution} from "@/hooks/institutions.hooks";
import {useUserTeams} from "@/hooks/teams.hooks";
import ThemedDateTimePicker from "@/components/shared/ThemedDateTimePicker";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {Colors} from "@/constants/Colors";

export default function CreateMatchScreen() {

    const router = useRouter();

    const {institutionId, isPending: isPendingInstitution, error: errorInstitution} = useUserInstitution();

    const {teams, isPending: isPendingTeams, error: errorTeams} = useUserTeams();

    const [team, setTeam] = useState<string>();
    const [location, setLocation] = useState<string>();
    const [opponent, setOpponent] = useState<string>();
    const [date, setDate] = useState<Date>();

    const [errors, setErrors] = useState<Record<string, string>>({});
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const {mutate: createMatch, isPending: isPendingCreateMatch} = useCreateMatch(
        () => {
            console.log("Match created successfully!");
            // reset fields
            setTeam(undefined);
            setOpponent(undefined);
            setDate(undefined);
            setLocation(undefined);
            router.back(); // go back after creating match
        },
        (error) => {
            console.error("Error creating match:", error);
        }
    );

    if(isPendingTeams || isPendingInstitution) {
        return (
            <ThemedView style={tw`items-center justify-center`}>
                <ThemedText>Cargando...</ThemedText>
            </ThemedView>
        );
    }

    const teamNames = teams.filter((t) => !!t).map((t) => t.name);

    const validateFields = () => {
        const newErrors: Record<string, string> = {};

        if (!team) {
            newErrors.team = "Debes seleccionar un equipo.";
        }

        if (!opponent?.trim()) {
            newErrors.opponent = "El oponente no puede estar vacío.";
        } else if (opponent.length > 100) {
            newErrors.opponent = "El nombre del oponente no puede tener más de 100 caracteres.";
        }

        if (!location?.trim()) {
            newErrors.location = "La ubicación no puede estar vacía.";
        } else if (location.length > 200) {
            newErrors.location = "La ubicación no puede tener más de 200 caracteres.";
        }

        if (!date) {
            newErrors.date = "Debe seleccionar una fecha y hora.";
        }

        setErrors(newErrors);

        return Object.keys(newErrors).length === 0;
    };

    const handleSubmit = () => {
        if(!validateFields()) {
            // TODO: remove console.warn?
            console.warn("Validation failed:", errors);
            return;
        }

        const selectedTeam = teams.find((t) => !!t && t.name === team);


        if(!opponent || !location || !institutionId || !selectedTeam?.id || !date) {
            // This should be validated already in validateFields though
            // TODO: remove console.warn?
            console.warn(`One field is null InstitutionId: ${institutionId}, Team: ${selectedTeam?.id}, Opponent: ${opponent}, Date: ${date}, Location: ${location}`);
            return;
        }

        createMatch({
            institutionId,
            teamId: selectedTeam.id,
            data: {
                opponent,
                datetime: date.toISOString(),
                location,
            },
        });
    };

    return (
        <ThemedView style={tw`px-6`}>

            <View style={tw`flex-row items-center justify-between pt-12 pb-4 mb-12`}>
                <Pressable onPress={() => router.back()}>
                    <IconSymbol name="chevron.left" color={theme.onBackground} size={28}/>
                </Pressable>
                <ThemedText type="title">Crear Partido</ThemedText>
                <View style={tw`w-7`}/>
            </View>

            <ThemedDropdown
                leftIcon="groups"
                label="Equipo"
                options={teamNames}
                value={team}
                onChange={setTeam}
            />
            {errors.team && <Text style={[{color: theme.error}, tw`text-sm ml-2 mt-2`]}>{errors.team}</Text>}

            <ThemedTextInput
                label={"Oponente"}
                labelStyle={tw`mt-4`}
                leftIcon={"sports-handball"}
                value={opponent}
                onChangeText={setOpponent}
                placeholder="SAGVB"
            />
            {errors.opponent && <Text style={[{color: theme.error}, tw`text-sm ml-2 mt-2`]}>{errors.opponent}</Text>}



            <ThemedDateTimePicker
                label={"Fecha"}
                labelStyle={tw`mt-4`}
                value={date}
                onChange={setDate}
            />
            {errors.date && <Text style={[{color: theme.error}, tw`text-sm ml-2 mt-2`]}>{errors.date}</Text>}


            <ThemedTextInput
                label={"Ubicación"}
                labelStyle={tw`mt-4`}
                leftIcon={"location-on"}
                value={location}
                onChangeText={setLocation}
                placeholder="SAGVB"
            />
            {errors.location && <Text style={[{color: theme.error}, tw`text-sm ml-2 mt-2`]}>{errors.location}</Text>}


            <ThemedButton onPress={handleSubmit} disabled={isPendingCreateMatch} style={tw`w-full mt-4`}>
                <ThemedText type={"defaultSemiBold"} style={[{color: theme.onPrimary}, tw`text-center`]}>
                    {isPendingCreateMatch ? "Creando..." : "Crear Partido"}
                </ThemedText>
            </ThemedButton>
        </ThemedView>
    );
}
