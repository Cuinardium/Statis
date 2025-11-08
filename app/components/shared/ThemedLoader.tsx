import { ActivityIndicator, useColorScheme } from "react-native";
import { ThemedView } from "./ThemedView";

import tw from "twrnc";
import { Colors } from "@/constants/Colors";
import { ThemedText } from "./ThemedText";

interface ThemedLoaderProps {
  message?: string;
  size?: "small" | "large";
}

export function ThemedLoader({
  message = "Cargando...",
  size = "large",
}: ThemedLoaderProps) {
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  const color = theme.primary;

  return (
    <ThemedView style={tw`flex-1 items-center justify-center`}>
      <ActivityIndicator size={size} color={color} />
      {!!message && message.length > 0 && (
        <ThemedText type="subtitle">{message}</ThemedText>
      )}
    </ThemedView>
  );
}
