import React from 'react';
import { View, Modal, useColorScheme } from 'react-native';
import tw from 'twrnc';
import { Colors } from '@/constants/Colors';
import { ThemedText } from './ThemedText';

interface ThemedModalProps {
  visible: boolean;
  onClose: () => void;
  title: string;
  children: React.ReactNode;
}

export const ThemedModal: React.FC<ThemedModalProps> = ({ visible, onClose, title, children }) => {
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];

  return (
    <Modal
      visible={visible}
      transparent
      animationType="fade"
      onRequestClose={onClose}
    >
      <View style={tw`flex-1 justify-center items-center bg-black/80`}>
        <View style={[tw`rounded-xl p-6 w-80`, { backgroundColor: theme.modalBackground }]}>
          <ThemedText type="title" style={tw`mb-4`}>
            {title}
          </ThemedText>
          {children}
        </View>
      </View>
    </Modal>
  );
};

