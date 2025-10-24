import React, { useState, useCallback } from "react";
import { View, Text, TouchableOpacity } from "react-native";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { PlayerPicker } from "./PlayerPicker";
import { ThemedButton } from "@/components/match-input/ThemedMatchComponents";
import type {
  PendingEvent,
  Player,
  TurnoverReason,
  ParticipantRole,
} from "@/app/(main)/input/types";
import Toast from "react-native-toast-message";

interface TurnoverFormProps {
  ourPlayers: Player[];
  onSubmit: (event: PendingEvent) => void;
  initialEvent?: PendingEvent;
}

const turnoverReasonLabels: Record<TurnoverReason, string> = {
  BAD_PASS: "Mal Pase",
  BAD_CONTROL: "Mal Control",
};

export const TurnoverForm: React.FC<TurnoverFormProps> = ({
  ourPlayers,
  onSubmit,
  initialEvent,
}) => {
  const [event, setEvent] = useState<PendingEvent | null>(
    initialEvent || {
      kind: "TURNOVER",
      participants: [],
    }
  );

  const handlePlayerSelect = useCallback(
    (
      player: Player,
      role: ParticipantRole,
      side: "OURS",
      replaceExisting: boolean,
    ) => {
      const newParticipant = {
        role,
        side,
        userId: player.id,
        displayName: `${player.name} (#${player.number})`,
      };

      setEvent((prev) => {
        if (!prev) return null;
        if (replaceExisting) {
          return {
            ...prev,
            participants: [newParticipant],
          };
        } else {
          return {
            ...prev,
            participants: [
              ...prev.participants.filter((p: any) => p.role !== role),
              newParticipant,
            ],
          };
        }
      });
    },
    [],
  );

  const handleRemoveParticipant = useCallback(
    (role: ParticipantRole, side: "OURS" | "OPPONENT") => {
      setEvent((prev) => {
        if (!prev) return null;
        return {
          ...prev,
          participants: prev.participants.filter(
            (p: any) => !(p.role === role && p.side === side),
          ),
        };
      });
    },
    [],
  );

  const validateTurnover = (
    event: PendingEvent,
  ): { valid: boolean; error?: string } => {
    if (!event.turnoverReason)
      return { valid: false, error: "Selecciona la razón de la pérdida" };
    if (event.participants.length !== 1)
      return { valid: false, error: "Se requiere 1 participante" };
    if (event.participants[0].role !== "PRIMARY")
      return { valid: false, error: "El participante debe ser PRIMARY" };
    return { valid: true };
  };

  const handleSubmit = () => {
    if (!event) return;

    const validation = validateTurnover(event);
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
      <PlayerPicker
        role="PRIMARY"
        side="OURS"
        label="Jugador que Perdió el Balón"
        color="bg-purple-600"
        replaceExisting
        ourPlayers={ourPlayers}
        onPlayerSelect={handlePlayerSelect}
        onRemoveParticipant={handleRemoveParticipant}
        pendingEvent={event}
      />

      {/* Turnover Reason */}
      <ThemedText type="subtitle" style={tw`mb-2`}>
        Razón
      </ThemedText>
      <View style={tw`flex-row mb-4`}>
        {(Object.keys(turnoverReasonLabels) as TurnoverReason[]).map(
          (reason) => (
            <TouchableOpacity
              key={reason}
              onPress={() =>
                setEvent({ ...event!, turnoverReason: reason })
              }
              style={tw`${event?.turnoverReason === reason ? "bg-purple-600" : "bg-gray-700"} rounded-lg px-4 py-3 mr-2 flex-1`}
            >
              <Text style={tw`text-white font-semibold text-center`}>
                {turnoverReasonLabels[reason]}
              </Text>
            </TouchableOpacity>
          ),
        )}
      </View>

      {/* Submit Button */}
      <View style={tw`mt-4`}>
        <ThemedButton
          onPress={handleSubmit}
          title={initialEvent ? "Actualizar Pérdida" : "Registrar Pérdida"}
          variant="primary"
        />
      </View>
    </View>
  );
};
