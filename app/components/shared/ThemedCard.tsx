import tw from "twrnc";
import {useColorScheme, View, ViewProps} from "react-native";
import {Colors} from "@/constants/Colors";

export function ThemedCard({
                               style,
                               ...rest
                           } : ViewProps) {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <View style={[
                {backgroundColor: theme.card},
                tw`rounded-xl p-4`,
                style
              ]}
              {...rest}
        >
        </View>
    );
}
