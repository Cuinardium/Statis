import {TextInput, TextInputProps, useColorScheme} from 'react-native'
import {Colors} from "@/constants/Colors";
import tw from "twrnc";

export default function ThemedTextInput({ style, ...props }:TextInputProps) {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    return (
        <TextInput
            placeholderTextColor={theme.placeholderTextColor}
            style={[
                {
                    backgroundColor: theme.uiBackground,
                },
                tw`py-3 px-4 rounded-lg text-white`,
                style
            ]}
            {...props}
        />
    )
}