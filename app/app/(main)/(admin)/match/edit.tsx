import React, { useEffect, useState } from "react";
import tw from "twrnc";
import { ThemedView } from "@/components/shared/ThemedView";
import { ThemedText } from "@/components/shared/ThemedText";
import ThemedTextInput from "@/components/shared/ThemedTextInput";
import { useLocalSearchParams, useRouter } from "expo-router";
import {
  KeyboardAvoidingView,
  Platform,
  Pressable,
  ScrollView,
  useColorScheme,
  View,
} from "react-native";
import { useMatchDetails, useUpdateMatch } from "@/hooks/matches.hooks";
import ThemedDropdown from "@/components/shared/ThemedDropdown";
import { useTeam } from "@/hooks/teams.hooks";
import ThemedDateTimePicker from "@/components/shared/ThemedDateTimePicker";
import { IconSymbol } from "@/components/ui/IconSymbol";
import { Colors } from "@/constants/Colors";
import Toast from "react-native-toast-message";
import { formatLocalDateTime } from "@/utils/dateUtils";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";

export default function EditMatchScreen() {
  const router = useRouter();

  const { institutionId, teamId, matchId } = useLocalSearchParams();

  const { match, isPending: isPendingMatch } = useMatchDetails(
    +teamId,
    +matchId,
  );
  const { data: team, isPending: isPendingTeam } = useTeam(
    +institutionId,
    +teamId,
  );

  const [location, setLocation] = useState<string>();
  const [opponent, setOpponent] = useState<string>();
  const [date, setDate] = useState<Date>();

  const [errors, setErrors] = useState<Record<string, string>>({});
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  const onUpdateMatchSuccess = () => {
    Toast.show({
      type: "success",
      text1: "Partido actualizado",
    });
    router.back();
  };

  const onUpdateMatchError = () => {
    Toast.show({
      type: "error",
      text1: "No se pudo actualizar el partido",
    });
  };

  const { mutate: updateMatch, isPending: isPendingUpdateMatch } =
    useUpdateMatch(onUpdateMatchSuccess, onUpdateMatchError);

  useEffect(() => {
    if (match) {
      setDate(new Date(match.datetime));
      setLocation(match.location);
      setOpponent(match.opponent);
    }
  }, [match]);

  if (isPendingMatch || isPendingTeam || isPendingUpdateMatch) {
    return (
      <ThemedView style={tw`flex-1 items-center justify-center`}>
        <ThemedText type={"body_01"}>Cargando...</ThemedText>
      </ThemedView>
    );
  }

  const validateFields = () => {
    const newErrors: Record<string, string> = {};

    if (!opponent?.trim()) {
      newErrors.opponent = "El oponente no puede estar vacío.";
    } else if (opponent.length > 100) {
      newErrors.opponent =
        "El nombre del oponente no puede tener más de 100 caracteres.";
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
    if (!validateFields()) {
      // TODO: remove console.warn?
      console.warn("Validation failed:", errors);
      return;
    }

    if (!opponent || !location || !institutionId || !team?.id || !date) {
      // This should be validated already in validateFields though
      // TODO: remove console.warn?
      console.warn(
        `One field is null InstitutionId: ${institutionId}, Team: ${team?.id}, Opponent: ${opponent}, Date: ${date}, Location: ${location}`,
      );
      return;
    }

    updateMatch({
      institutionId: +institutionId,
      teamId: team.id,
      matchId: +matchId,
      data: {
        opponent,
        datetime: formatLocalDateTime(date),
        location,
      },
    });
  };

return (
    <KeyboardAvoidingView
      behavior="padding"
      style={[{ backgroundColor: theme.background }, tw`flex-1`]}
      keyboardVerticalOffset={Platform.OS === "ios" ? 0 : 20}
    >
      <ThemedView style={tw`flex-1 px-6`}>
        {/* 1. HEADER  */}
        <View
          style={tw`flex-row items-center justify-between pt-12 pb-4 mb-12`}
        >
          <Pressable onPress={() => router.back()}>
            <IconSymbol
              name="chevron.left"
              color={theme.onBackground}
              size={28}
            />
          </Pressable>
          <ThemedText type="title">Editar Partido</ThemedText>
          <View style={tw`w-7`} />
        </View>

        {/* 2. SCROLLABLE AREA  */}
        <ScrollView
          style={tw`flex-1`}
          contentContainerStyle={tw`pb-4`}
          keyboardShouldPersistTaps="handled"
          showsVerticalScrollIndicator={false}
          bounces={false}
        >
          <ThemedDropdown
            leftIcon="groups"
            label="Equipo"
            options={[team?.name!]}
            value={team?.name}
            onChange={() => {}}
          />
          {errors.team && (
            <ThemedText type={"error"} style={tw`ml-2 mt-2`}>
              {errors.team}
            </ThemedText>
          )}
          <ThemedTextInput
            label={"Oponente"}
            labelStyle={tw`mt-4`}
            leftIcon={"sports-handball"}
            value={opponent}
            onChangeText={setOpponent}
            placeholder="SAGVB"
          />
          {errors.opponent && (
            <ThemedText type={"error"} style={tw`ml-2 mt-2`}>
              {errors.opponent}
            </ThemedText>
          )}

          <ThemedDateTimePicker
            label={"Fecha"}
            labelStyle={tw`mt-4`}
            value={date}
            onChange={setDate}
          />
          {errors.date && (
            <ThemedText type={"error"} style={tw`ml-2 mt-2`}>
              {errors.date}
            </ThemedText>
          )}

          <ThemedTextInput
            label={"Ubicación"}
            labelStyle={tw`mt-4`}
            leftIcon={"location-on"}
            value={location}
            onChangeText={setLocation}
            placeholder="SAGVB"
          />
          {errors.location && (
            <ThemedText type={"error"} style={tw`ml-2 mt-2`}>
              {errors.location}
            </ThemedText>
          )}
        </ScrollView>

        {/* 3. BUTTON  */}
        <StatisFilledTextButton
          text={isPendingUpdateMatch ? "Guardando..." : "Guardar cambios"}
          onPress={handleSubmit}
          disabled={isPendingUpdateMatch}
          style={tw`w-full my-4`}
        />
      </ThemedView>
    </KeyboardAvoidingView>
  );
}
