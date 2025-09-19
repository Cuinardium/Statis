// components/HeaderRow.js
import {View, Text, Pressable, useColorScheme} from "react-native";
import tw from "twrnc";
import {IconSymbol} from "../ui/IconSymbol";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";
import {opacity, rgbaColor} from "react-native-reanimated/lib/typescript/Colors";
import {ThemedCard} from "@/components/shared/ThemedCard"; // adjust import if needed


type ThemedGameRowProps = {
    title: string; // <-- explicitly a string
    active:boolean;
    onLeftPress?: () => void;
    onRightPress?: () => void;
};

export default function ThemedGameRow({
                                      title,
                                      active = false,
                                      onLeftPress,
                                      onRightPress,
                                  }:ThemedGameRowProps) {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    // TODO: use theme colors
    const iconSize = 28;
    const leftIcon = active ? "checkmark.circle":"minus.circle";
    const leftIconColor = active ? "#22c55e":"#FFEB3B";
    const leftIconBackgroundColor = active ? "rgba(34, 197, 94, 0.2)": "rgba(255, 223, 0, 0.2)";
    const rightIcon = "arrow.right";
    const rightIconColor = "#22c55e";
    const rightIconBackgroundColor = "rgba(34, 197, 94, 0.2)";

    return (
        <ThemedCard style={tw`mb-2`}>
        <View style={tw`flex-row items-center justify-between`}>
            <Pressable
                onPress={onLeftPress}
                style={[
                    tw`p-2 rounded-lg`,
                    { backgroundColor: leftIconBackgroundColor}
                ]}
            >
                <IconSymbol size={iconSize} name={leftIcon} color={leftIconColor} />
            </Pressable>

            <ThemedText type={"subtitle"} >
                {title}
            </ThemedText>

            <Pressable
                onPress={onRightPress}
                style={[
                    tw`p-2 rounded-lg`,
                    { backgroundColor: rightIconBackgroundColor}
                ]}
            >
                <IconSymbol size={iconSize} name={rightIcon} color={rightIconColor} />
            </Pressable>
        </View>
        </ThemedCard>
    );
}
