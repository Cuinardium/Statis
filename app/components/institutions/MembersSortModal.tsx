import React from "react";
import { View, Text, TouchableOpacity, Modal } from "react-native";
import tw from "twrnc";
import { IconSymbol } from "@/components/ui/IconSymbol";

export type SortBy = "name" | "role" | "date";
export type SortOrder = "asc" | "desc";

interface MembersSortModalProps {
  visible: boolean;
  sortBy: SortBy;
  sortOrder: SortOrder;
  onSortByChange: (sortBy: SortBy) => void;
  onSortOrderChange: (sortOrder: SortOrder) => void;
  onApply: () => void;
  onCancel: () => void;
}

export const MembersSortModal: React.FC<MembersSortModalProps> = ({
  visible,
  sortBy,
  sortOrder,
  onSortByChange,
  onSortOrderChange,
  onApply,
  onCancel,
}) => {
  return (
    <Modal
      visible={visible}
      transparent={true}
      animationType="fade"
      onRequestClose={onCancel}
    >
      <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
        <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
          <Text
            style={tw`text-white text-lg font-semibold mb-4 text-center`}
          >
            Ordenar Miembros
          </Text>

          {/* Sort By Options */}
          <Text style={tw`text-gray-300 mb-3`}>Ordenar por:</Text>
          <View style={tw`mb-4`}>
            <TouchableOpacity
              onPress={() => onSortByChange("name")}
              style={tw`flex-row items-center py-3 px-4 rounded-lg mb-2 ${
                sortBy === "name" ? "bg-green-600/20" : "bg-gray-700"
              }`}
            >
              <IconSymbol
                name={
                  sortBy === "name" ? "checkmark.circle.fill" : "circle"
                }
                size={20}
                color={sortBy === "name" ? "#22c55e" : "#9ca3af"}
              />
              <Text style={tw`text-white ml-3`}>Nombre</Text>
            </TouchableOpacity>

            <TouchableOpacity
              onPress={() => onSortByChange("role")}
              style={tw`flex-row items-center py-3 px-4 rounded-lg mb-2 ${
                sortBy === "role" ? "bg-green-600/20" : "bg-gray-700"
              }`}
            >
              <IconSymbol
                name={
                  sortBy === "role" ? "checkmark.circle.fill" : "circle"
                }
                size={20}
                color={sortBy === "role" ? "#22c55e" : "#9ca3af"}
              />
              <Text style={tw`text-white ml-3`}>Rol</Text>
            </TouchableOpacity>
          </View>

          {/* Sort Order Options */}
          <Text style={tw`text-gray-300 mb-3`}>Orden:</Text>
          <View style={tw`mb-6`}>
            <TouchableOpacity
              onPress={() => onSortOrderChange("asc")}
              style={tw`flex-row items-center py-3 px-4 rounded-lg mb-2 ${
                sortOrder === "asc" ? "bg-green-600/20" : "bg-gray-700"
              }`}
            >
              <IconSymbol
                name={
                  sortOrder === "asc" ? "checkmark.circle.fill" : "circle"
                }
                size={20}
                color={sortOrder === "asc" ? "#22c55e" : "#9ca3af"}
              />
              <Text style={tw`text-white ml-3`}>Ascendente (A-Z)</Text>
            </TouchableOpacity>

            <TouchableOpacity
              onPress={() => onSortOrderChange("desc")}
              style={tw`flex-row items-center py-3 px-4 rounded-lg mb-2 ${
                sortOrder === "desc" ? "bg-green-600/20" : "bg-gray-700"
              }`}
            >
              <IconSymbol
                name={
                  sortOrder === "desc" ? "checkmark.circle.fill" : "circle"
                }
                size={20}
                color={sortOrder === "desc" ? "#22c55e" : "#9ca3af"}
              />
              <Text style={tw`text-white ml-3`}>Descendente (Z-A)</Text>
            </TouchableOpacity>
          </View>

          <View style={tw`flex-row justify-end space-x-3`}>
            <TouchableOpacity
              onPress={onCancel}
              style={tw`bg-gray-600 px-6 py-3 rounded-lg mr-3`}
            >
              <Text style={tw`text-white font-semibold`}>Cancelar</Text>
            </TouchableOpacity>

            <TouchableOpacity
              onPress={onApply}
              style={tw`bg-green-600 px-6 py-3 rounded-lg`}
            >
              <Text style={tw`text-white font-semibold`}>Aplicar</Text>
            </TouchableOpacity>
          </View>
        </View>
      </View>
    </Modal>
  );
};