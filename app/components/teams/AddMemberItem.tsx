import React from "react";
import { View, Text, TouchableOpacity } from "react-native";
import tw from "twrnc";
import { IconSymbol } from "@/components/ui/IconSymbol";
import { InstitutionMemberDto, TeamRole } from "@/api/types";

export const AddMemberItem = ({
  member,
  onAddMember,
  isOnTeam = false,
}: {
  member: InstitutionMemberDto;
  onAddMember: (userId: number, role: TeamRole) => void;
  isOnTeam?: boolean;
}) => {
  return (
    <View
      style={tw`flex-row items-center py-3 px-4 rounded-lg mb-2 bg-gray-700 ${isOnTeam ? "opacity-50" : ""}`}
    >
      <View style={tw`flex-1`}>
        <Text style={tw`text-white text-lg font-medium`}>
          {member?.name || "Usuario desconocido"}
        </Text>
      </View>
      {!isOnTeam && (
        <View style={tw`flex-row items-center`}>
          <TouchableOpacity
            onPress={() => onAddMember(member.userId, "PLAYER")}
            style={tw`w-7 h-7 bg-green-600 rounded-full items-center justify-center mx-1`}
            accessibilityLabel="Agregar como jugador"
            disabled={isOnTeam}
          >
            <IconSymbol name="figure.handball.circle.fill" size={16} color="#fff" />
          </TouchableOpacity>
          <TouchableOpacity
            onPress={() => onAddMember(member.userId, "GOALKEEPER")}
            style={tw`w-7 h-7 bg-blue-600 rounded-full items-center justify-center mx-1`}
            accessibilityLabel="Agregar como arquero"
            disabled={isOnTeam}
          >
            <IconSymbol name="hands.and.sparkles" size={16} color="#fff" />
          </TouchableOpacity>
        </View>
      )}
    </View>
  );
};
