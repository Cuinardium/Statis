import React from "react";
import { View, Text, TouchableOpacity } from "react-native";
import tw from "twrnc";
import { useUser } from "@/hooks/users.hooks";
import { IconSymbol } from "@/components/ui/IconSymbol";

export const AddMemberItem = ({
  member,
  onAddMember,
  isOnTeam = false,
}: {
  member: any;
  onAddMember: (userId: number) => void;
  isOnTeam?: boolean;
}) => {
  const { data: user, isLoading } = useUser(member.userId);

  if (isLoading) {
    return (
      <View
        style={tw`flex-row items-center py-3 px-4 rounded-lg mb-2 bg-gray-700`}
      >
        <View style={tw`w-6 h-6 rounded-full border-2 border-gray-400 mr-3`} />
        <View style={tw`flex-1`}>
          <Text style={tw`text-white text-lg font-medium`}>Cargando...</Text>
        </View>
      </View>
    );
  }

  return (
    <TouchableOpacity
      onPress={() => !isOnTeam && onAddMember(member.userId)}
      style={tw`flex-row items-center py-3 px-4 rounded-lg mb-2 bg-gray-700 ${isOnTeam ? "opacity-50" : ""}`}
      disabled={isOnTeam}
    >
      <View
        style={tw`w-6 h-6 rounded-full border-2 border-gray-400 mr-3 items-center justify-center`}
      >
        {isOnTeam && <View style={tw`w-3 h-3 rounded-full bg-green-500`} />}
      </View>
      <View style={tw`flex-1`}>
        <Text style={tw`text-white text-lg font-medium`}>
          {user?.name || "Usuario desconocido"}
        </Text>
      </View>
      {!isOnTeam && <IconSymbol name="plus" size={20} color="#22c55e" />}
    </TouchableOpacity>
  );
};
