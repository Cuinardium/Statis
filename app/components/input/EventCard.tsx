import {
  AssignmentDto,
  EventDto,
  EventKind,
  FoulType,
  Sanction,
  Side,
  TurnoverReason,
} from "@/api/types";
import tw from "twrnc";
import React, { useCallback } from "react";
import { ThemedCard } from "../shared/ThemedCard";
import {
  View,
  useColorScheme,
  Pressable,
} from "react-native";
import { ThemedText } from "../shared/ThemedText";
import { Colors } from "@/constants/Colors";
import { IconSymbol } from "../ui/IconSymbol";

interface EventCardProps {
  event: EventDto;
  ourPlayers: AssignmentDto[];
  deleteEvent: (eventId: number, clientId?: number) => void;
  editEvent: (event: EventDto) => void;
}

// Translation helpers
const eventKindLabels: Record<EventKind, string> = {
  SHOT: "Tiro",
  SANCTION: "Sanción",
  FOUL: "Falta",
  SUBSTITUTION: "Cambio",
  TURNOVER: "Pérdida",
  TIMEOUT: "Tiempo Muerto",
  ONE_V_ONE: "1v1",
  BLOCK: "Bloqueo",
};


const sanctionLabels: Record<Sanction, string> = {
  YELLOW: "Amarilla",
  TWO_MIN: "2 Min",
  RED: "Roja",
  BLUE: "Azul",
};

const foulTypeLabels: Record<FoulType, string> = {
  WALKING: "Pasos",
  DOUBLE_DRIBBLE: "Doble Bote",
  FOOT: "Pie",
  THREE_SECONDS: "3 Segundos",
  STEP_IN: "Pisa",
  PASSIVE: "Pasivo",
  FOUL: "Falta",
  ATTACK_FOUL: "Falta en ataque",
  PENALTY: "Penalti (7m)",
};

const turnoverReasonLabels: Record<TurnoverReason, string> = {
  BAD_PASS: "Mal Pase",
  BAD_CONTROL: "Mal Control",
  BALL_STEAL: "Robo de pelota",
};

export const EventCard: React.FC<EventCardProps> = ({
  event,
  ourPlayers,
  deleteEvent,
  editEvent,
}) => {
  const scheme = useColorScheme();
  const theme = Colors[scheme ?? "dark"];

  const formatTime = useCallback((totalSeconds: number): string => {
    const mins = Math.floor(totalSeconds / 60);
    const secs = Math.floor(totalSeconds % 60);
    return `${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
  }, []);

  const getEventSide = (event: EventDto): Side | undefined => {
    switch (event.kind) {
      case "SHOT":
        // Determine shooter side from participants
        const shooterSide = event.participants
          ? event.participants.find((p) => p.role === "PRIMARY")?.side
          : undefined;
        return shooterSide;
      case "SANCTION":
        return (
          event.participants?.find((p) => p.role === "PRIMARY")?.side ??
          undefined
        );
      case "FOUL":
        return (
          event.participants?.find((p) => p.role === "PRIMARY")?.side ??
          undefined
        );
      case "TURNOVER":
        return (
          event.participants?.find((p) => p.role === "PRIMARY")?.side ??
          undefined
        );
      case "TIMEOUT":
        return event.side ?? undefined;
      case "ONE_V_ONE":
        return (
          event.participants?.find((p) => p.role === "PRIMARY")?.side ??
          undefined
        );
      case "BLOCK":
        return (
          event.participants?.find((p) => p.role === "PRIMARY")?.side ??
          undefined
        );
    }
  };

  const getEventSummary = (event: EventDto): string => {
    let summary = "";

    switch (event.kind) {
      case "SHOT":
        // Determine shooter side from participants
        summary += `${event.shotConverted ? "Gol" : "No Gol"}`;
        break;
      case "SANCTION":
        summary += `${event.sanction ? sanctionLabels[event.sanction] : "?"}`;
        break;
      case "FOUL":
        summary += `${event.foulType ? foulTypeLabels[event.foulType] : "?"}`;
        break;
      case "TURNOVER":
        summary += `${event.turnoverReason ? turnoverReasonLabels[event.turnoverReason] : "?"}`;
        break;
      case "TIMEOUT":
        break;
      case "ONE_V_ONE":
        summary += `${event.actionSuccessful ? "Exitoso" : "Fallido"}`;
        break;
      case "BLOCK":
        summary += `${event.actionSuccessful ? "Exitoso" : "Fallido"}`;
        break;
    }

    return summary;
  };

  const getEventParticipant = (event: EventDto): string => {
    let description = "";

    // Determine shooter side from participants
    const ourParticipant = event.participants?.find((p) => p.side === "OURS");
    const name = ourPlayers.find(
      (p) => p.userId === ourParticipant?.userId,
    )?.name;

    switch (event.kind) {
      case "SHOT":
        description +=
          ourParticipant?.role === "PRIMARY"
            ? `Tirador: ${name}`
            : `Arquero: ${name}`;

        break;
      case "SANCTION":
        description += `Sancionado: ${name}`;
        break;
      case "FOUL":
        description +=
          ourParticipant?.role === "PRIMARY"
            ? `Causó: ${name}`
            : `Recibió: ${name}`;
        break;
      case "TURNOVER":
        description +=
          ourParticipant?.role === "PRIMARY"
            ? `Perdió: ${name}`
            : `Robó: ${name}`;
        break;
      case "TIMEOUT":
        break;
      case "ONE_V_ONE":
        description +=
          ourParticipant?.role === "PRIMARY"
            ? `Atacante: ${name}`
            : `Defensor: ${name}`;
        break;
      case "BLOCK":
        description +=
          ourParticipant?.role === "PRIMARY"
            ? `Bloqueó: ${name}`
            : `Bloqueado: ${name}`;
    }

    return description;
  };

  return (
    <ThemedCard style={tw`mb-3 mx-4`}>
      <View style={tw`flex-row items-start justify-between`}>
        <View style={tw`flex-1 mr-3`}>
          <View style={tw`flex-row items-center mb-2`}>
            <View
              style={[
                tw`rounded-lg px-2 py-1 mr-2`,
                { backgroundColor: theme.blue },
              ]}
            >
              <ThemedText type="button">
                {formatTime(event.clockSeconds)}
              </ThemedText>
            </View>

            <View
              style={[
                tw`rounded-lg px-2 py-1 items-center mr-2`,
                {
                  backgroundColor:
                    getEventSide(event) === "OURS"
                      ? theme.greenChipBackground
                      : theme.redChipBackground,
                },
              ]}
            >
              <ThemedText type="button">
                {getEventSide(event) === "OURS" ? "Nuestro" : "Rival"}
              </ThemedText>
            </View>
          </View>
          <View style={tw`flex-row gap-2`}>
            <ThemedText type={"subtitle"}>
              {eventKindLabels[event.kind]}
              {event.kind !== "TIMEOUT" ? ":" : ""}
            </ThemedText>
            <ThemedText type={"subtitle"}>{getEventSummary(event)}</ThemedText>
          </View>
          {event.kind !== "TIMEOUT" && (
            <ThemedText type={"body_02"}>
              {getEventParticipant(event)}
            </ThemedText>
          )}
        </View>
        <View>
          <View style={tw`flex-row`}>
            <Pressable
              onPress={() => editEvent(event)}
              style={[
                tw`rounded-lg p-2 mr-2`,
                { backgroundColor: theme.primary },
              ]}
            >
              <IconSymbol name="pencil" size={20} color={theme.onPrimary} />
            </Pressable>
            <Pressable
              onPress={() => {
                if (event.id < 0) {
                  deleteEvent(event.id, event.clientId);
                } else {
                  deleteEvent(event.id);
                }
              }}
              style={[tw`rounded-lg p-2`, { backgroundColor: theme.red }]}
            >
              <IconSymbol name="trash" size={20} color="white" />
            </Pressable>
          </View>
        </View>
      </View>
    </ThemedCard>
  );
};
