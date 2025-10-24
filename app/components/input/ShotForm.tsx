import React, { useState, useCallback } from "react";
import { View, Text, TouchableOpacity, useColorScheme } from "react-native";
import tw from "twrnc";
import { ThemedText } from "@/components/shared/ThemedText";
import { PlayerPicker } from "./PlayerPicker";
import { OpponentPicker } from "./OpponentPicker";
import { ThemedButton } from "@/components/match-input/ThemedMatchComponents";
import type {
  PendingEvent,
  Player,
  ShotResult,
  Zone,
  ParticipantRole,
} from "@/app/(main)/input/types";
import Toast from "react-native-toast-message";
import { Colors } from "@/constants/Colors";

interface ShotFormProps {
  ourPlayers: Player[];
  onSubmit: (event: PendingEvent) => void;
  initialEvent?: PendingEvent;
}

const zoneLabels: Record<Zone, string> = {
  LEFT: "Izquierda",
  CENTER_LEFT: "Centro-Izq",
  CENTER: "Centro",
  CENTER_RIGHT: "Centro-Der",
  RIGHT: "Derecha",
  PENALTY_POINT: "7m",
};

export const ShotForm: React.FC<ShotFormProps> = ({
  ourPlayers,
  onSubmit,
  initialEvent,
}) => {
  const [event, setEvent] = useState<PendingEvent | null>(
    initialEvent || {
      kind: "SHOT",
      participants: [],
    }
  );

  const colorScheme = useColorScheme()
  const theme = Colors[colorScheme ?? "dark"];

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
              ...prev.participants.filter((p) => p.role !== role),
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
            (p) => !(p.role === role && p.side === side),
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
            ...prev.participants.filter((p) => p.role !== role),
            newParticipant,
          ],
        };
      });
    },
    [],
  );

  const validateShot = (
    event: PendingEvent,
  ): { valid: boolean; error?: string } => {
    if (!event.shotResult)
      return { valid: false, error: "Selecciona el resultado del tiro" };
    if (!event.shotZone)
      return { valid: false, error: "Selecciona la zona del tiro" };
    if (event.shotConverted === undefined)
      return { valid: false, error: "Error en conversión del tiro" };
    if (event.participants.length !== 2)
      return {
        valid: false,
        error: "Se requieren 2 participantes (tirador y defensor)",
      };

    const hasShooter = event.participants.some((p) => p.role === "PRIMARY");
    const hasDefender = event.participants.some((p) => p.role === "SECONDARY");
    if (!hasShooter || !hasDefender)
      return { valid: false, error: "Falta tirador o defensor" };

    const shooter = event.participants.find((p) => p.role === "PRIMARY");
    const defender = event.participants.find((p) => p.role === "SECONDARY");
    if (shooter && defender && shooter.side === defender.side) {
      return {
        valid: false,
        error: "El tirador y defensor deben ser de equipos diferentes",
      };
    }

    return { valid: true };
  };

  const handleSubmit = () => {
    if (!event) return;

    const validation = validateShot(event);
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

  const shooter = event?.participants.find((p) => p.role === "PRIMARY");
  const hasSelectedShooterSide = event?.side;

  return (
    <View>
      {/* Team Selection for Shooter */}
      {!shooter && !hasSelectedShooterSide && (
        <View style={tw`mb-4`}>
          <ThemedText type="subtitle" style={tw`mb-2`}>
            Tirador
          </ThemedText>
          <ThemedText type="body_01_sm" style={tw`mb-2 opacity-60`}>
            Selecciona el equipo del tirador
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
          label="Tirador (Nuestro)"
          color="bg-blue-600"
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
          label="Tirador (Rival)"
          pendingEvent={event}
          onRemoveParticipant={handleRemoveParticipant}
          onAddOpponent={handleAddOpponent}
        />
      )}

      {/* Defender - Only show after shooter is selected */}
      {event?.side === "OURS" && (
        <OpponentPicker
          role="SECONDARY"
          label="Defensor (Rival)"
          pendingEvent={event}
          onRemoveParticipant={handleRemoveParticipant}
          onAddOpponent={handleAddOpponent}
        />
      )}

      {event?.side === "OPPONENT" && (
        <PlayerPicker
          role="SECONDARY"
          side="OURS"
          label="Defensor (Nuestro)"
          ourPlayers={ourPlayers}
          onPlayerSelect={handlePlayerSelect}
          onRemoveParticipant={handleRemoveParticipant}
          pendingEvent={event}
        />
      )}

      {/* Shot Zone */}
      <ThemedText type="subtitle" style={tw`mb-2`}>
        Zona del Tiro
      </ThemedText>
      <View style={tw`flex-row flex-wrap mb-4`}>
        {(Object.keys(zoneLabels) as Zone[]).map((zone) => (
          <TouchableOpacity
            key={zone}
            onPress={() =>
              setEvent({ ...event!, shotZone: zone })
            }
            style={tw`${event?.shotZone === zone ? "bg-green-600" : "bg-gray-700"} rounded-lg px-3 py-2 m-1`}
          >
            <Text style={tw`text-white font-semibold text-xs`}>
              {zoneLabels[zone]}
            </Text>
          </TouchableOpacity>
        ))}
      </View>

      {/* Shot Converted - Big prominent buttons */}
      <ThemedText type="subtitle" style={tw`mb-2`}>
        ¿Fue Gol?
      </ThemedText>
      <View style={tw`flex-row mb-4`}>
        <TouchableOpacity
          onPress={() =>
            setEvent({
              ...event!,
              shotConverted: true,
              shotResult:
                event?.shotResult &&
                !["OUTSIDE", "CLANK"].includes(event.shotResult)
                  ? event.shotResult
                  : undefined,
            })
          }
          style={tw`${event?.shotConverted === true ? "bg-green-600" : "bg-gray-700"} rounded-lg px-6 py-4 mr-2 flex-1`}
        >
          <Text style={tw`text-white font-bold text-lg text-center`}>GOL</Text>
        </TouchableOpacity>
        <TouchableOpacity
          onPress={() =>
            setEvent({
              ...event!,
              shotConverted: false,
              shotResult: undefined,
            })
          }
          style={tw`${event?.shotConverted === false ? "bg-red-600" : "bg-gray-700"} rounded-lg px-6 py-4 flex-1`}
        >
          <Text style={tw`text-white font-bold text-lg text-center`}>
            NO GOL
          </Text>
        </TouchableOpacity>
      </View>

      {/* Shot Result - Always show goal grid */}
      {event?.shotConverted !== undefined && (
        <View>
          <ThemedText type="body_01" style={tw`mb-2`}>
            Resultado del Tiro
          </ThemedText>

          {/* Goal grid - 3x3 always visible */}
          <View style={tw`items-center mb-4`}>
            <View
              style={[
                tw`border-4 rounded-lg p-1`,
                { borderColor: theme.text, backgroundColor: theme.card },
              ]}
            >
              {[
                ["TOP_LEFT", "TOP_CENTER", "TOP_RIGHT"],
                ["CENTER_LEFT", "CENTER", "CENTER_RIGHT"],
                ["BOTTOM_LEFT", "BOTTOM_CENTER", "BOTTOM_RIGHT"],
              ].map((row, rowIndex) => (
                <View key={rowIndex} style={tw`flex-row`}>
                  {row.map((result) => (
                    <TouchableOpacity
                      key={result}
                      onPress={() =>
                        setEvent({
                          ...event!,
                          shotResult: result as ShotResult,
                        })
                      }
                      style={[
                        tw`w-20 h-16 border items-center justify-center`,
                        { borderColor: theme.icon },
                        event?.shotResult === result
                          ? tw`bg-green-500`
                          : { backgroundColor: theme.card },
                      ]}
                    >
                      <ThemedText
                        type="body_01"
                        style={[
                          tw`font-bold text-lg`,
                          event?.shotResult === result && tw`text-white`,
                        ]}
                      >
                        {rowIndex * 3 + row.indexOf(result) + 1}
                      </ThemedText>
                    </TouchableOpacity>
                  ))}
                </View>
              ))}
            </View>
          </View>

          {/* Additional options for missed shots (Poste y Fuera) - only for NO GOL */}
          {event.shotConverted === false && (
            <View>
              <ThemedText type="body_01_sm" style={tw`mb-2 opacity-60`}>
                O selecciona:
              </ThemedText>
              <View style={tw`flex-row mb-4`}>
                <TouchableOpacity
                  onPress={() =>
                    setEvent({
                      ...event!,
                      shotResult: "OUTSIDE",
                    })
                  }
                  style={tw`${event?.shotResult === "OUTSIDE" ? "bg-purple-600" : "bg-gray-700"} rounded-lg px-4 py-3 mr-2 flex-1`}
                >
                  <Text style={tw`text-white font-semibold text-center`}>
                    Fuera
                  </Text>
                </TouchableOpacity>
                <TouchableOpacity
                  onPress={() =>
                    setEvent({
                      ...event!,
                      shotResult: "CLANK",
                    })
                  }
                  style={tw`${event?.shotResult === "CLANK" ? "bg-purple-600" : "bg-gray-700"} rounded-lg px-4 py-3 flex-1`}
                >
                  <Text style={tw`text-white font-semibold text-center`}>
                    Poste
                  </Text>
                </TouchableOpacity>
              </View>
            </View>
          )}
        </View>
      )}

      {/* Submit Button */}
      <View style={tw`mt-4`}>
        <ThemedButton
          onPress={handleSubmit}
          title={initialEvent ? "Actualizar Tiro" : "Registrar Tiro"}
          variant="primary"
        />
      </View>
    </View>
  );
};
