import {
    GestureResponderEvent,
    Pressable,
    StyleProp, Text,
    TextInput,
    TextInputProps, TextStyle,
    useColorScheme,
    View,
    ViewStyle
} from 'react-native'
import {Colors} from "@/constants/Colors";
import tw from "twrnc";
import React, {forwardRef} from "react";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import {ThemedText} from "@/components/shared/ThemedText";

export interface ThemedTextInputProps extends TextInputProps {
    label?: string
    labelStyle?: StyleProp<TextStyle>
    leftIcon?: keyof typeof MaterialIcons.glyphMap;
    rightIcon?: keyof typeof MaterialIcons.glyphMap;
    onPressRightIcon?: ((event: GestureResponderEvent) => void);
    containerStyle?: StyleProp<ViewStyle>;
}

const ThemedTextInput = forwardRef<TextInput, ThemedTextInputProps>(function ThemedTextInput(
    { style, label, labelStyle, leftIcon, rightIcon, onPressRightIcon, containerStyle, ...props },
    ref
) {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <View>
            {label && <ThemedText type={"body_01_sm"} style={[tw`pl-2 mb-2`, labelStyle]}>
                {label}
            </ThemedText>
            }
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
                    ref={ref}
                    placeholderTextColor={theme.placeholderTextColor}
                    style={
                    [
                        {
                            color: theme.onBackground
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
        </View>
    );
    }
);

export default ThemedTextInput;