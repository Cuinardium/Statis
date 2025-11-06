import tw from "twrnc";
import {Pressable, PressableProps, useColorScheme, ViewStyle, StyleProp} from "react-native";
import {Colors} from "@/constants/Colors";
import React from "react";
import {ThemedText} from "@/components/shared/ThemedText";

export interface StatisFilledTextButtonProps extends PressableProps {
    text: string;
}

function StatisFilledTextButton({ style, text, disabled, ...rest }: StatisFilledTextButtonProps) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <Pressable
            style={({ pressed }): StyleProp<ViewStyle> => [
                { backgroundColor: theme.primary },
                tw`rounded-xl p-3 items-center`,
                (pressed || disabled) && tw`opacity-50`,
                style as StyleProp<ViewStyle>,
            ]}
            disabled={disabled}
            {...rest}
        >
            <ThemedText type={"button"} >
                {text}
            </ThemedText>
        </Pressable>
    );
}

export default StatisFilledTextButton;