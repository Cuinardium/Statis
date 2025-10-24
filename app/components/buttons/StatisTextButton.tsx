import {
    Pressable,
    PressableProps,
} from "react-native";
import React from "react";
import {ThemedText} from "@/components/shared/ThemedText";

export interface StatisTextButtonProps extends PressableProps {
    text: string;
}

function StatisTextButton({text, ...props }: StatisTextButtonProps) {
    return (
        <Pressable
            {...props}
        >
            <ThemedText type={"text_button"}>
                {text}
            </ThemedText>
        </Pressable>
    );
}
export default StatisTextButton;