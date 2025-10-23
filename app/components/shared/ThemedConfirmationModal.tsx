import React from 'react';
import { View, TouchableOpacity, Text, ActivityIndicator, useColorScheme } from 'react-native';
import tw from 'twrnc';
import { Colors } from '@/constants/Colors';
import { ThemedModal } from './ThemedModal';
import { ThemedText } from './ThemedText';

interface ThemedConfirmationModalProps {
  visible: boolean;
  onClose: () => void;
  onConfirm: () => void;
  title: string;
  message: string;
  confirmText?: string;
  confirmVariant?: 'primary' | 'danger';
}

export const ThemedConfirmationModal: React.FC<ThemedConfirmationModalProps> = ({
  visible,
  onClose,
  onConfirm,
  title,
  message,
  confirmText = 'Confirmar',
  confirmVariant = 'primary'
}) => {
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];

  const getBackgroundColor = () => {
    switch (confirmVariant) {
      case 'primary': return tw`bg-green-600`;
      case 'danger': return tw`bg-red-600`;
      default: return tw`bg-green-600`;
    }
  };

  return (
    <ThemedModal visible={visible} onClose={onClose} title={title}>
      <ThemedText type={"body_01"} style={tw`mb-6`}>{message}</ThemedText>
      <View style={tw`flex-row`}>
        <TouchableOpacity
          onPress={onClose}
          style={tw`bg-gray-600 rounded-lg px-4 py-3 flex-1 mr-2`}
        >
          <Text style={tw`text-white font-semibold text-center`}>Cancelar</Text>
        </TouchableOpacity>
        <TouchableOpacity
          onPress={onConfirm}
          style={[getBackgroundColor(), tw`rounded-lg px-4 py-3 flex-1`]}
        >
          <Text style={tw`text-white font-semibold text-center`}>{confirmText}</Text>
        </TouchableOpacity>
      </View>
    </ThemedModal>
  );
};

