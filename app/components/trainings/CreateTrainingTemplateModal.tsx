import { CreateTrainingTemplateRequest, TeamDto } from "@/api/types";
import tw from "twrnc";
import { Colors } from "@/constants/Colors";
import React, { useEffect } from "react";
import { useState } from "react";
import { FlatList, Pressable, useColorScheme, View } from "react-native";
import { ThemedConfirmationModal } from "../shared/ThemedConfirmationModal";
import { ThemedText } from "../shared/ThemedText";
import ThemedTimePicker from "../shared/ThemedTimePicker";

const DAY_OPTIONS = [
  { label: "L", value: "MONDAY" },
  { label: "M", value: "TUESDAY" },
  { label: "X", value: "WEDNESDAY" },
  { label: "J", value: "THURSDAY" },
  { label: "V", value: "FRIDAY" },
  { label: "S", value: "SATURDAY" },
  { label: "D", value: "SUNDAY" },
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
export function CreateTrainingTemplateModal({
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

  const [selectedDay, setSelectedDay] = useState<
    (typeof DAY_OPTIONS)[number]["value"]
  >(DAY_OPTIONS[0].value);
  const [time, setTime] = useState<Date | undefined>(undefined);
  const [selectedTeams, setSelectedTeams] = useState<number[]>([]);
  const [localError, setLocalError] = useState<string | null>(null);

  useEffect(() => {
    if (!visible) {
      setSelectedDay(DAY_OPTIONS[0].value);
      setTime(undefined);
      setSelectedTeams([]);
      setLocalError(null);
    }
  }, [visible]);

  const toggleTeam = (teamId: number) => {
    setSelectedTeams((prev) =>
      prev.includes(teamId)
        ? prev.filter((id) => id !== teamId)
        : [...prev, teamId],
    );
  };

  const formatHHMM = (d: Date) => {
    const hh = d.getHours().toString().padStart(2, "0");
    const mm = d.getMinutes().toString().padStart(2, "0");
    return `${hh}:${mm}`;
  };

  const handleSubmit = () => {
    setLocalError(null);
    if (!time) {
      setLocalError("El horario es obligatorio.");
      return;
    }
    if (selectedTeams.length === 0) {
      setLocalError("Debes seleccionar al menos un equipo.");
      return;
    }

    onSubmit({
      day: selectedDay,
      time: formatHHMM(time),
      teams: selectedTeams,
    });
  };

  const combinedError = errorMessage ?? localError;

  return (
    <ThemedConfirmationModal
      visible={visible}
      onRequestClose={onClose}
      onConfirm={handleSubmit}
      confirmText={isSubmitting ? "Creando..." : "Crear"}
      confirmVariant={"primary"}
      confirmDisabled={!time || !selectedTeams.length}
      title="Crear entrenamiento"
    >
      <View style={tw`mt-4`}>
        <ThemedText type="body_01_sm" style={tw`mb-2`}>
          Día de la semana
        </ThemedText>
        <View style={tw`flex-row flex-wrap gap-2 mb-4 justify-between`}>
          {DAY_OPTIONS.map((option) => {
            const isSelected = selectedDay === option.value;
            return (
              <Pressable
                key={option.value}
                onPress={() => setSelectedDay(option.value)}
                style={[
                  tw.style(
                    "items-center justify-center",
                    isSelected
                      ? { backgroundColor: themeColors.primary }
                      : { backgroundColor: themeColors.card },
                  ),
                  {
                    borderRadius: 12,
                    padding: 6,
                    width: "10%",
                    aspectRatio: 1,
                  },
                ]}
              >
                <ThemedText
                  type="body_01"
                  style={[
                    isSelected
                      ? { color: themeColors.onPrimary }
                      : { color: themeColors.text },
                    tw`text-xs`,
                  ]}
                >
                  {option.label}
                </ThemedText>
              </Pressable>
            );
          })}
        </View>

        <ThemedTimePicker
          label={"Horario"}
          value={time}
          onChange={setTime}
          placeholder="Selecciona hora"
          containerStyle={tw`mb-4`}
        />

        <ThemedText type="body_01_sm" style={tw`mb-2 pl-2`}>
          Equipos
        </ThemedText>
        {isLoadingTeams || !teams ? (
          <ThemedText type="body_02" style={tw`mb-4`}>
            Cargando equipos...
          </ThemedText>
        ) : (
          <FlatList
            data={teams.sort((a,b) => a.name.localeCompare(b.name))}
            keyExtractor={(item) => item.id.toString()}
            extraData={teams.length}
            renderItem={({ item }) => (
              <Pressable
                key={item.id}
                onPress={() => toggleTeam(item.id)}
                style={tw.style(
                  "px-3 py-3 rounded-xl border",
                  selectedTeams.includes(item.id)
                    ? {
                        borderColor: themeColors.primary,
                        backgroundColor: themeColors.card,
                      }
                    : { borderColor: themeColors.inputBorder },
                )}
              >
                <View style={tw`flex-row items-center justify-between`}>
                  <ThemedText type="body_01">{item.name}</ThemedText>
                  {selectedTeams.includes(item.id) ? (
                    <ThemedText type="body_02" style={tw`text-xs`}>
                      Seleccionado
                    </ThemedText>
                  ) : null}
                </View>
              </Pressable>
            )}
            showsVerticalScrollIndicator={true}
            style={tw`gap-2 mb-4 max-h-40`}
            ListEmptyComponent={
              <ThemedText type="body_02" style={tw`mb-4`}>
                No se encontraron equipos en tu institución.
              </ThemedText>
            }
            ItemSeparatorComponent={() => <View style={tw`h-2`} />}
          />
        )}

        {combinedError ? (
          <ThemedText type="body_02" style={tw`mb-4 text-red-500`}>
            {combinedError}
          </ThemedText>
        ) : null}
      </View>
    </ThemedConfirmationModal>
  );
}
