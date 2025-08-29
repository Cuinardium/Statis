import React from 'react';
import { View, TextInput } from 'react-native';
import { MaterialIcons } from '@expo/vector-icons';
import tw from 'twrnc';

interface InputProps {
  value: string;
  onChangeText: (text: string) => void;
  placeholder?: string;
  icon?: keyof typeof MaterialIcons.glyphMap;
  secureTextEntry?: boolean;
  keyboardType?: any;
  editable?: boolean;
  returnKeyType?: 'done' | 'go' | 'next' | 'search' | 'send';
  onSubmitEditing?: () => void;
  autoCapitalize?: 'none' | 'sentences' | 'words' | 'characters';
  autoCorrect?: boolean;
  disabled?: boolean;
  rightElement?: React.ReactNode; // For elements like password visibility toggle
}

export default function Input({
  value,
  onChangeText,
  placeholder,
  icon,
  secureTextEntry,
  keyboardType,
  editable = true,
  returnKeyType,
  onSubmitEditing,
  rightElement,
  ...props
}: InputProps) {
  // Hardcoded dark theme colors
  const colors = {
    inputContainer: 'bg-gray-900/50 border-gray-700',
    inputBorder: 'border-gray-700',
    text: '#ffffff',
    placeholder: '#6b7280',
    icon: '#9ca3af',
  };

  return (
    <View style={tw`${colors.inputContainer} border ${colors.inputBorder} rounded-xl p-3 flex-row items-center`}>
      {icon && (
        <MaterialIcons name={icon} size={18} color={colors.icon} />
      )}
      <TextInput
        style={[{ color: colors.text }, tw`flex-1 ${icon ? 'ml-3' : ''} ${rightElement ? 'mr-2' : ''}`]}
        placeholder={placeholder}
        placeholderTextColor={colors.placeholder}
        value={value}
        onChangeText={onChangeText}
        secureTextEntry={secureTextEntry}
        keyboardType={keyboardType}
        editable={editable}
        returnKeyType={returnKeyType}
        onSubmitEditing={onSubmitEditing}
        {...props}
      />
      {rightElement}
    </View>
  );
}
