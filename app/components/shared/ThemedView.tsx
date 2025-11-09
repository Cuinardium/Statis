import React from "react";
import {View, useColorScheme, ViewProps} from "react-native";
import { StatusBar } from "expo-status-bar";
import { Colors } from "@/constants/Colors";
import {useSafeAreaInsets} from "react-native-safe-area-context";

interface ThemedViewProps extends ViewProps {
    safe?: boolean;
}

export function ThemedView({ style, safe = false, children, ...props }:ThemedViewProps) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];
    const barStyle = colorScheme === "dark" ? "light" : "dark";

    const insets = useSafeAreaInsets()

    if (!safe) return (
        <View style={[{backgroundColor: theme.background }, style]} {...props}>
            <StatusBar style={barStyle} />
            {children}
        </View>
    );


    return (
        <View style={[{
                backgroundColor: theme.background,
                paddingTop: insets.top,
                paddingBottom: insets.bottom,
            }, style]} {...props}>
            <StatusBar style={barStyle} />
            {children}
        </View>
    );
}
