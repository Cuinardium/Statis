import React, { useState, useCallback } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  ScrollView,
} from "react-native";
import tw from "twrnc";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import { OpponentPicker } from "./OpponentPicker";
import { ThemedButton } from "@/components/match-input/ThemedMatchComponents";
import type {
  PendingEvent,
  Player,
  ParticipantRole,
} from "@/app/(main)/input/types";
import Toast from "react-native-toast-message";

interface SubstitutionFormProps {
  ourPlayers: Player[];
  onSubmit: (event: PendingEvent) => void;
  initialEvent?: PendingEvent;
}

export const SubstitutionForm: React.FC<SubstitutionFormProps> = ({
  ourPlayers,
  onSubmit,
  initialEvent,
}) => {
  const [event, setEvent] = useState<PendingEvent | null>(
    initialEvent || {
      kind: "SUBSTITUTION",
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

  const validateSubstitution = (
    event: PendingEvent,
  ): { valid: boolean; error?: string } => {
    if (event.participants.length !== 2)
      return { valid: false, error: "Se requieren 2 participantes" };
    if (event.participants[0].side !== event.participants[1].side) {
      return {
        valid: false,
        error: "Los participantes deben ser del mismo equipo",
      };
    }
    const hasLeaving = event.participants.some((p) => p.role === "PRIMARY");
    const hasEntering = event.participants.some((p) => p.role === "SECONDARY");
    if (!hasLeaving || !hasEntering) {
      return {
        valid: false,
        error: "Falta el jugador que sale (PRIMARY) o entra (SECONDARY)",
      };
    }

    const leavingPlayer = event.participants.find((p) => p.role === "PRIMARY");
    const enteringPlayer = event.participants.find(
      (p) => p.role === "SECONDARY",
    );
    if (
      leavingPlayer &&
      enteringPlayer &&
      leavingPlayer.userId === enteringPlayer.userId
    ) {
      return {
        valid: false,
        error: "El mismo jugador no puede salir y entrar",
      };
    }

    return { valid: true };
  };

  const handleSubmit = () => {
    if (!event) return;

    const validation = validateSubstitution(event);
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

  const leavingPlayer = event?.participants.find(
    (p: any) => p.role === "PRIMARY",
  );
  const enteringPlayer = event?.participants.find(
    (p: any) => p.role === "SECONDARY",
  );
  const isOurSubstitution = event?.side === "OURS";
  const isOpponentSubstitution = event?.side === "OPPONENT";
  const allOurPlayers = ourPlayers;

  return (
    <View>
      {/* Choose team side if not selected */}
      {!isOurSubstitution && !isOpponentSubstitution && (
        <View>
          <Text style={tw`text-gray-400 text-sm mb-2`}>
            Selecciona el equipo
          </Text>
          <View style={tw`flex-row mb-4 gap-3`}>
            <TouchableOpacity
              onPress={() =>
                setEvent({
                  ...event!,
                  participants: [],
                  side: "OURS",
                })
              }
              style={tw`bg-blue-600 rounded-lg px-4 py-3 flex-1`}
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

      {/* Our team substitution */}
      {isOurSubstitution && (
        <View>
          <View
            style={tw`bg-blue-900 border border-blue-500 rounded-lg p-3 mb-4`}
          >
            <Text style={tw`text-blue-400 font-bold`}>
              Cambio de Nuestro Equipo
            </Text>
            <TouchableOpacity
              onPress={() =>
                setEvent({
                  ...event!,
                  participants: [],
                  side: undefined,
                })
              }
              style={tw`absolute top-2 right-2`}
            >
              <MaterialIcons name="close" size={20} color="#ef4444" />
            </TouchableOpacity>
          </View>

          {/* Player leaving (PRIMARY) */}
          <View style={tw`mb-4`}>
            <Text style={tw`text-white text-base font-bold mb-2`}>
              Jugador que Sale
            </Text>
            {!leavingPlayer ? (
              <ScrollView horizontal showsHorizontalScrollIndicator={false}>
                {allOurPlayers.map((player) => (
                  <TouchableOpacity
                    key={player.id}
                    onPress={() =>
                      handlePlayerSelect(player, "PRIMARY", "OURS", false)
                    }
                    style={tw`bg-blue-600 rounded-lg px-3 py-2 mr-2`}
                  >
                    <Text style={tw`text-white font-semibold`}>
                      #{player.number} {player.name}
                    </Text>
                  </TouchableOpacity>
                ))}
              </ScrollView>
            ) : (
              <View style={tw`bg-gray-700 rounded-lg p-3`}>
                <Text style={tw`text-white`}>{leavingPlayer.displayName}</Text>
              </View>
            )}
          </View>

          {/* Player entering (SECONDARY) */}
          <View style={tw`mb-4`}>
            <Text style={tw`text-white text-base font-bold mb-2`}>
              Jugador que Entra
            </Text>
            {!enteringPlayer ? (
              <ScrollView horizontal showsHorizontalScrollIndicator={false}>
                {allOurPlayers.map((player) => (
                  <TouchableOpacity
                    key={player.id}
                    onPress={() =>
                      handlePlayerSelect(player, "SECONDARY", "OURS", false)
                    }
                    style={tw`bg-green-600 rounded-lg px-3 py-2 mr-2`}
                  >
                    <Text style={tw`text-white font-semibold`}>
                      #{player.number} {player.name}
                    </Text>
                  </TouchableOpacity>
                ))}
              </ScrollView>
            ) : (
              <View style={tw`bg-gray-700 rounded-lg p-3`}>
                <Text style={tw`text-white`}>{enteringPlayer.displayName}</Text>
              </View>
            )}
          </View>
        </View>
      )}

      {/* Opponent substitution */}
      {isOpponentSubstitution && (
        <View>
          <View
            style={tw`bg-orange-900 border border-orange-600 rounded-lg p-3 mb-4`}
          >
            <Text style={tw`text-orange-400 font-bold`}>Cambio del Rival</Text>
            <TouchableOpacity
              onPress={() =>
                setEvent({
                  ...event!,
                  participants: [],
                  side: undefined,
                })
              }
              style={tw`absolute top-2 right-2`}
            >
              <MaterialIcons name="close" size={20} color="#ef4444" />
            </TouchableOpacity>
          </View>

          {/* Player leaving (PRIMARY) */}
          <View style={tw`mb-4`}>
            <Text style={tw`text-white text-base font-bold mb-2`}>
              Jugador Rival que Sale
            </Text>
            {!leavingPlayer ? (
              <OpponentPicker
                role="PRIMARY"
                label="Ingresar Número"
                pendingEvent={event}
                onRemoveParticipant={handleRemoveParticipant}
                onAddOpponent={handleAddOpponent}
              />
            ) : (
              <View style={tw`bg-gray-700 rounded-lg p-3`}>
                <Text style={tw`text-white`}>{leavingPlayer.displayName}</Text>
              </View>
            )}
          </View>

          {/* Player entering (SECONDARY) */}
          <View style={tw`mb-4`}>
            <Text style={tw`text-white text-base font-bold mb-2`}>
              Jugador Rival que Entra
            </Text>
            {!enteringPlayer ? (
              <OpponentPicker
                role="SECONDARY"
                label="Ingresar Número"
                pendingEvent={event}
                onRemoveParticipant={handleRemoveParticipant}
                onAddOpponent={handleAddOpponent}
              />
            ) : (
              <View style={tw`bg-gray-700 rounded-lg p-3`}>
                <Text style={tw`text-white`}>{enteringPlayer.displayName}</Text>
              </View>
            )}
          </View>
        </View>
      )}

      {/* Submit Button */}
      <View style={tw`mt-4`}>
        <ThemedButton
          onPress={handleSubmit}
          title={initialEvent ? "Actualizar Cambio" : "Registrar Cambio"}
          variant="primary"
        />
      </View>
    </View>
  );
};
