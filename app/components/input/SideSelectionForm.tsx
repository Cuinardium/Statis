import React, { useState } from "react";
import { View, Text, TouchableOpacity } from "react-native";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedButton } from "@/components/match-input/ThemedMatchComponents";
import type { PendingEvent } from "@/app/(main)/input/types";
import Toast from "react-native-toast-message";

interface SideSelectionFormProps {
  onSubmit: (event: PendingEvent) => void;
  eventKind: "TIMEOUT" | "THROW_IN";
  initialEvent?: PendingEvent;
}

export const SideSelectionForm: React.FC<SideSelectionFormProps> = ({
  onSubmit,
  eventKind,
  initialEvent,
}) => {
  const [event, setEvent] = useState<PendingEvent | null>(
    initialEvent || {
      kind: eventKind,
      participants: [],
    }
  );

  const validateSideSelection = (
    event: PendingEvent,
  ): { valid: boolean; error?: string } => {
    if (!event.side) return { valid: false, error: "Selecciona el equipo" };
    return { valid: true };
  };

  const handleSubmit = () => {
    if (!event) return;

    const validation = validateSideSelection(event);
    if (!validation.valid) {
      Toast.show({
        type: 'error',
        text1: 'Error de Validación',
        text2: validation.error
      });
      return;
    }

    onSubmit(event);
  };

  return (
    <View>
      <ThemedText type="subtitle" style={tw`mb-2`}>
        Equipo
      </ThemedText>
      <View style={tw`flex-row mb-4`}>
        <TouchableOpacity
          onPress={() => setEvent({ ...event!, side: "OURS" })}
          style={tw`${event?.side === "OURS" ? "bg-blue-600" : "bg-gray-700"} rounded-lg px-4 py-3 mr-2 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Nuestro</Text>
        </TouchableOpacity>
        <TouchableOpacity
          onPress={() =>
            setEvent({ ...event!, side: "OPPONENT" })
          }
          style={tw`${event?.side === "OPPONENT" ? "bg-red-600" : "bg-gray-700"} rounded-lg px-4 py-3 flex-1`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Rival</Text>
        </TouchableOpacity>
      </View>

      {/* Submit Button */}
      <View style={tw`mt-4`}>
        <ThemedButton
          onPress={handleSubmit}
          title={
            initialEvent
              ? eventKind === "TIMEOUT"
                ? "Actualizar Tiempo Muerto"
                : "Actualizar Lateral"
              : eventKind === "TIMEOUT"
                ? "Registrar Tiempo Muerto"
                : "Registrar Lateral"
          }
          variant="primary"
        />
      </View>
    </View>
  );
};
