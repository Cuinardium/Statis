import React from "react";
import { useColorScheme, View, type ViewProps } from "react-native";
import { StatusBar } from "expo-status-bar";
import { Colors } from "@/constants/Colors";

export function ThemedView({ style, children, ...rest }: ViewProps & { children?: React.ReactNode }) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const statusBarStyle = colorScheme === "dark" ? "light" : "dark";

    return (
        <>
            <StatusBar style={statusBarStyle} backgroundColor={theme.background} />
            <View
                style={[
                    { flex: 1, backgroundColor: theme.background },
                    style
                ]}
                {...rest}
            >
                {children}
            </View>
        </>
    );
}
