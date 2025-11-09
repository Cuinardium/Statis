import React from 'react';
import { View, useColorScheme } from 'react-native';
import tw from 'twrnc';
import { Colors } from '@/constants/Colors';
import { ThemedModal } from './ThemedModal';
import { ThemedText } from './ThemedText';
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";

interface ThemedConfirmationModalProps {
  visible: boolean;
    onRequestClose: () => void;
  onConfirm: () => void;
  title: string;
  message?: string;
  confirmText?: string;
  confirmVariant?: 'primary' | 'danger';
  confirmDisabled?: boolean;
  children?: React.ReactNode;
}

export const ThemedConfirmationModal: React.FC<ThemedConfirmationModalProps> = ({
  visible,
  onRequestClose,
  onConfirm,
  title,
  message,
  confirmText = 'Confirmar',
  confirmVariant = 'primary',
  confirmDisabled = false,
  children
}) => {
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];

  const getBackgroundColor = () => {
    switch (confirmVariant) {
      case 'primary': return theme.primary;
      case 'danger': return theme.delete;
    }
  };

  return (
    <ThemedModal visible={visible} onRequestClose={onRequestClose} title={title}>
      {message && <ThemedText type={"body_01"} style={tw`mb-6`}>{message}</ThemedText>}
      {children}
      <View style={tw`flex-row gap-2`}>
        <StatisFilledTextButton
            text={"Cancelar"}
            onPress={onRequestClose}
            style={[{backgroundColor:theme.icon}, tw`flex-1`]}
        />
        <StatisFilledTextButton
            text={confirmText}
          onPress={onConfirm}
          disabled={confirmDisabled}
          style={[{backgroundColor: getBackgroundColor()}, tw`flex-1`]}
        />
      </View>
    </ThemedModal>
  );
};

