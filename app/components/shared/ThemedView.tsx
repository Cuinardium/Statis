import {useColorScheme, View, type ViewProps} from 'react-native';

import {Colors} from "@/constants/Colors";

export function ThemedView({ style, ...otherProps }: ViewProps) {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

  return <View style={[{ backgroundColor: theme.background }, style]} {...otherProps} />;
}
