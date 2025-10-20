import React from 'react';
import { View, Text, TouchableOpacity, ActivityIndicator, useColorScheme } from 'react-native';
import tw from 'twrnc';
import { Colors } from '@/constants/Colors';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';

interface ThemedButtonProps {
  onPress: () => void;
  title: string;
  variant?: 'primary' | 'secondary' | 'danger' | 'success';
  disabled?: boolean;
  isLoading?: boolean;
  style?: any;
}

export const ThemedButton: React.FC<ThemedButtonProps> = ({ 
  onPress, 
  title, 
  variant = 'primary', 
  disabled = false,
  isLoading = false,
  style 
}) => {
  const getBackgroundColor = () => {
    if (disabled) return tw`bg-gray-600`;
    switch (variant) {
      case 'primary': return tw`bg-green-600`;
      case 'secondary': return tw`bg-gray-600`;
      case 'danger': return tw`bg-red-600`;
      case 'success': return tw`bg-blue-600`;
      default: return tw`bg-green-600`;
    }
  };

  return (
    <TouchableOpacity
      onPress={onPress}
      disabled={disabled || isLoading}
      style={[
        getBackgroundColor(),
        tw`rounded-lg px-4 py-3 flex-1`,
        disabled && tw`opacity-50`,
        style
      ]}
    >
      {isLoading ? (
        <ActivityIndicator color="white" />
      ) : (
        <Text style={tw`text-white font-semibold text-center`}>{title}</Text>
      )}
    </TouchableOpacity>
  );
};

interface ThemedPlayerCardProps {
  playerName: string;
  onRemove: () => void;
}

export const ThemedPlayerCard: React.FC<ThemedPlayerCardProps> = ({ playerName, onRemove }) => {
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];

  return (
    <View style={[tw`flex-row items-center justify-between px-4 py-3 rounded-lg mb-2`, { backgroundColor: theme.card }]}>
      <Text style={[tw`font-semibold`, { color: theme.text }]}>{playerName}</Text>
      <TouchableOpacity onPress={onRemove}>
        <MaterialIcons name="close" size={20} color={theme.icon} />
      </TouchableOpacity>
    </View>
  );
};
