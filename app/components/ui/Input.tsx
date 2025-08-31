import React from 'react';
import {
  View,
  TextInput,
  type StyleProp,
  type ViewStyle,
  type TextStyle,
} from 'react-native';
import { MaterialIcons } from '@expo/vector-icons';
import tw from 'twrnc';

type TIProps = React.ComponentPropsWithoutRef<typeof TextInput>;

type InputProps = TIProps & {
  icon?: keyof typeof MaterialIcons.glyphMap;
  rightElement?: React.ReactNode;
  containerStyle?: StyleProp<ViewStyle>;
  inputStyle?: StyleProp<TextStyle>;
};

const Input = React.forwardRef<TextInput, InputProps>(
  (
    {
      icon,
      rightElement,
      containerStyle,
      inputStyle,
      style,
      placeholderTextColor,
      ...rest
    },
    ref
  ) => {
    const colors = {
      inputContainer: 'bg-gray-900/50 border-gray-700',
      inputBorder: 'border-gray-700',
      text: '#ffffff',
      placeholder: '#6b7280',
      icon: '#9ca3af',
    };

    return (
      <View
        style={[
          tw`${colors.inputContainer} border ${colors.inputBorder} rounded-xl p-3 flex-row items-center`,
          containerStyle,
        ]}
      >
        {icon && <MaterialIcons name={icon} size={18} color={colors.icon} />}

        <TextInput
          ref={ref}
          style={[
            { color: colors.text },
            tw`flex-1 ${icon ? 'ml-3' : ''} ${rightElement ? 'mr-2' : ''}`,
            inputStyle,
            style,
          ]}
          placeholderTextColor={placeholderTextColor ?? colors.placeholder}
          {...rest}
        />

        {rightElement}
      </View>
    );
  }
);

export default Input;
