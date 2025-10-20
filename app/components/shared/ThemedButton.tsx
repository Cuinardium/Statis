import tw from "twrnc";
import {Pressable, PressableProps, useColorScheme} from "react-native";
import {Colors} from "@/constants/Colors";
import React from "react";

function ThemedButton({
                               style,
                               ...rest
                           }:PressableProps) {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <Pressable
            style={({pressed}) => [
                {backgroundColor: theme.primary},
                tw`rounded-xl p-3 my-4`,
                pressed && tw`opacity-50`,
                style]}
            {...rest}
        >
        </Pressable>
    );
}

export default ThemedButton;