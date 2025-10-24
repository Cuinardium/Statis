import React, { useState, useCallback } from "react";
import { View, Text, TouchableOpacity } from "react-native";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { PlayerPicker } from "./PlayerPicker";
import { OpponentPicker } from "./OpponentPicker";
import { ThemedButton } from "@/components/match-input/ThemedMatchComponents";
import type {
  PendingEvent,
  Player,
  Sanction,
  ParticipantRole,
} from "@/app/(main)/input/types";
import Toast from "react-native-toast-message";

interface SanctionFormProps {
  ourPlayers: Player[];
  onSubmit: (event: PendingEvent) => void;
  initialEvent?: PendingEvent;
}

const sanctionLabels: Record<Sanction, string> = {
  YELLOW: "Amarilla",
  TWO_MIN: "2 Min",
  RED: "Roja",
  BLUE: "Azul",
  DISQUALIFICATION: "Descalificación",
};

export const SanctionForm: React.FC<SanctionFormProps> = ({
  ourPlayers,
  onSubmit,
  initialEvent,
}) => {
  const [event, setEvent] = useState<PendingEvent | null>(
    initialEvent || {
      kind: "SANCTION",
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

  const handleAddOpponent = useCallback(
    (role: ParticipantRole, number: number) => {
      const newParticipant = {
        role,
        side: "OPPONENT" as const,
        opponentShirtNumber: number,
        displayName: `Rival #${number}`,
      };

      setEvent((prev) => {
        if (!prev) return null;
        return {
          ...prev,
          participants: [
            ...prev.participants.filter((p: any) => p.role !== role),
            newParticipant,
          ],
        };
      });
    },
    [],
  );

  const validateSanction = (
    event: PendingEvent,
  ): { valid: boolean; error?: string } => {
    if (!event.sanction)
      return { valid: false, error: "Selecciona el tipo de sanción" };
    if (event.participants.length !== 1)
      return { valid: false, error: "Se requiere 1 participante" };
    if (event.participants[0].role !== "PRIMARY")
      return { valid: false, error: "El participante debe ser PRIMARY" };
    return { valid: true };
  };

  const handleSubmit = () => {
    if (!event) return;

    const validation = validateSanction(event);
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

  const sanctionedPlayer = event?.participants.find(
    (p: any) => p.role === "PRIMARY",
  );
  const hasSelectedSide = event?.side;

  return (
    <View>
      {/* Team Selection */}
      {!sanctionedPlayer && !hasSelectedSide && (
        <View style={tw`mb-4`}>
          <ThemedText type="subtitle" style={tw`mb-2`}>
            Jugador Sancionado
          </ThemedText>
          <ThemedText type="body_01_sm" style={tw`mb-2 opacity-60`}>
            Selecciona el equipo del jugador
          </ThemedText>
          <View style={tw`flex-row`}>
            <TouchableOpacity
              onPress={() =>
                setEvent({
                  ...event!,
                  participants: [],
                  side: "OURS",
                })
              }
              style={tw`bg-blue-600 rounded-lg px-4 py-3 mr-2 flex-1`}
            >
              <Text style={tw`text-white font-semibold text-center`}>
                Nuestro Equipo
              </Text>
            </TouchableOpacity>
            <TouchableOpacity
              onPress={() =>
                setEvent({
                  ...event!,
                  participants: [],
                  side: "OPPONENT",
                })
              }
              style={tw`bg-orange-700 rounded-lg px-4 py-3 flex-1`}
            >
              <Text style={tw`text-white font-semibold text-center`}>
                Rival
              </Text>
            </TouchableOpacity>
          </View>
        </View>
      )}

      {/* Player pickers based on selected side */}
      {event?.side === "OURS" && (
        <PlayerPicker
          role="PRIMARY"
          side="OURS"
          label="Jugador Sancionado (Nuestro)"
          replaceExisting
          ourPlayers={ourPlayers}
          onPlayerSelect={handlePlayerSelect}
          onRemoveParticipant={handleRemoveParticipant}
          pendingEvent={event}
        />
      )}

      {event?.side === "OPPONENT" && (
        <OpponentPicker
          role="PRIMARY"
          label="Jugador Sancionado (Rival)"
          pendingEvent={event}
          onRemoveParticipant={handleRemoveParticipant}
          onAddOpponent={handleAddOpponent}
        />
      )}

      {/* Sanction Type */}
      <ThemedText type="subtitle" style={tw`mb-2`}>
        Tipo de Sanción
      </ThemedText>
      <View style={tw`flex-row flex-wrap mb-4`}>
        {(Object.keys(sanctionLabels) as Sanction[]).map((sanction) => (
          <TouchableOpacity
            key={sanction}
            onPress={() => setEvent({ ...event!, sanction })}
            style={tw`${event?.sanction === sanction ? "bg-red-600" : "bg-gray-700"} rounded-lg px-3 py-2 m-1`}
          >
            <Text style={tw`text-white font-semibold`}>
              {sanctionLabels[sanction]}
            </Text>
          </TouchableOpacity>
        ))}
      </View>

      {/* Submit Button */}
      <View style={tw`mt-4`}>
        <ThemedButton
          onPress={handleSubmit}
          title={initialEvent ? "Actualizar Sanción" : "Registrar Sanción"}
          variant="primary"
        />
      </View>
    </View>
  );
};
