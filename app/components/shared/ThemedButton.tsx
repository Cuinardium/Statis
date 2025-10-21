import tw from "twrnc";
import {Pressable, PressableProps, useColorScheme, ViewStyle, StyleProp} from "react-native";
import {Colors} from "@/constants/Colors";
import React from "react";

function ThemedButton({ style, ...rest }: PressableProps) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <Pressable
            style={({ pressed }): StyleProp<ViewStyle> => [
                { backgroundColor: theme.primary },
                tw`rounded-xl p-3 my-4`,
                pressed && tw`opacity-50`,
                style as StyleProp<ViewStyle>,
            ]}
            {...rest}
        />
    );
}

export default ThemedButton;