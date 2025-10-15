import {
    GestureResponderEvent,
    Pressable,
    StyleProp,
    TextInput,
    TextInputProps,
    useColorScheme,
    View,
    ViewStyle
} from 'react-native'
import {Colors} from "@/constants/Colors";
import tw from "twrnc";
import React from "react";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";

export interface ThemedTextInputProps extends TextInputProps {
    leftIcon?: keyof typeof MaterialIcons.glyphMap;
    rightIcon?: keyof typeof MaterialIcons.glyphMap;
    onPressRightIcon?: ((event: GestureResponderEvent) => void);
    containerStyle?: StyleProp<ViewStyle>;
}

export default function ThemedTextInput({ style, leftIcon, rightIcon, onPressRightIcon, containerStyle, ...props }: ThemedTextInputProps) {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <View style={
            [
                {
                    backgroundColor: theme.inputBackground,
                    borderColor: theme.inputBorder,

                },
                tw`px-3 rounded-xl border flex-row items-center`,
                containerStyle
            ]
            }>
            {leftIcon && <MaterialIcons name={leftIcon} size={18} color={theme.icon} />}
            <TextInput

                placeholderTextColor={theme.placeholderTextColor}
                style={
                [
                    {
                        color: theme.inputText
                    },
                    tw`flex-1 py-4 ${leftIcon ? 'ml-2' : ''} ${rightIcon ? 'mr-2' : ''}`,
                    style
                ]}
                {...props}
            />
            <Pressable onPress={onPressRightIcon}>
                {rightIcon && <MaterialIcons name={rightIcon} size={18} color={theme.icon} />}
            </Pressable>
        </View>
    )
}