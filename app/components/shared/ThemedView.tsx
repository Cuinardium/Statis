import React from "react";
import {View, useColorScheme, ViewProps} from "react-native";
import { StatusBar } from "expo-status-bar";
import { Colors } from "@/constants/Colors";

export function ThemedView({ style, children, ...props }:ViewProps & { children?: React.ReactNode}) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];
    const barStyle = colorScheme === "dark" ? "light" : "dark";

    return (
        <View style={[{ flex: 1, backgroundColor: theme.background }, style]} {...props}>
            <StatusBar style={barStyle} />
            {children}
        </View>
    );
}
