import React from "react";
import { View, Text, FlatList, ActivityIndicator } from "react-native";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { InvitationDto } from "@/api/types";
import InvitationCard from "../invitations/InvitationCard";

interface InvitationListProps {
  invitations: InvitationDto[];
  onAccept?: (invitationId: number) => void;
  onDecline?: (invitationId: number) => void;
  onCancel?: (invitationId: number) => void;
  textToShow: "inviteeEmail" | "institutionName";
  isLoading?: boolean;
  isProcessing?: boolean;
  error?: string | null;
}

const InvitationList: React.FC<InvitationListProps> = ({
  invitations,
  onAccept,
  onDecline,
  onCancel,
  textToShow,
  isLoading = false,
  isProcessing = false,
  error = null,
}) => {
  const handleAccept = (id: number) => {
    onAccept?.(id);
  };

  const handleDecline = (id: number) => {
    onDecline?.(id);
  };

  const handleCancel = (id: number) => {
    onCancel?.(id);
  };

  if (isLoading) {
    return (
      <View
        style={tw`bg-gray-900/50 p-8 rounded-xl items-center justify-center`}
      >
        <ActivityIndicator size="large" color="#22c55e" />
        <Text style={tw`text-gray-400 mt-3`}>Cargando invitaciones...</Text>
      </View>
    );
  }

  if (error) {
    return (
      <View
        style={tw`bg-red-900/30 p-6 rounded-xl items-center justify-center border border-red-500/30`}
      >
        <MaterialIcons name="error" size={24} color="#ef4444" />
        <Text style={tw`text-red-400 mt-2 text-center`}>Error: {error}</Text>
      </View>
    );
  }

  if (invitations.length === 0) {
    return (
      <View
        style={tw`bg-gray-900/50 p-8 rounded-xl items-center justify-center`}
      >
        <View style={tw`bg-gray-700/50 p-4 rounded-full mb-4`}>
          <MaterialIcons name="mail" size={32} color="#9ca3af" />
        </View>
        <Text style={tw`text-gray-300 text-lg font-medium text-center mb-2`}>
          No tienes invitaciones pendientes
        </Text>
        <Text style={tw`text-gray-500 text-center`}>
          Puedes crear una nueva institución usando el formulario de abajo
        </Text>
      </View>
    );
  }

  return (
    <View style={tw`w-full max-h-80`}>
      <FlatList
        data={invitations}
        keyExtractor={(item) => item.id.toString()}
        showsVerticalScrollIndicator={true}
        renderItem={({ item }) => (
          <InvitationCard
            invitation={item}
            onAccept={onAccept ? handleAccept : undefined}
            onDecline={onDecline ? handleDecline : undefined}
            onCancel={onCancel ? handleCancel : undefined}
            textToShow={textToShow}
            isProcessing={isProcessing}
          />
        )}
      />
    </View>
  );
};

export default InvitationList;
