import React, {useEffect, useState} from "react";
import {
    Modal,
    View,
    Text,
    TouchableOpacity,
    FlatList,
    useColorScheme,
    StyleProp,
    ViewStyle, TextStyle, Pressable,
} from "react-native";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import {Colors} from "@/constants/Colors";
import {ThemedText} from "@/components/shared/ThemedText";
import {ThemedModal} from "@/components/shared/ThemedModal";

interface ThemedDropdownProps {
    label?: string;
    labelStyle?: StyleProp<TextStyle>;
    value?: string;
    options: string[];
    onChange: (value: string) => void;
    leftIcon?: keyof typeof MaterialIcons.glyphMap;
    containerStyle?: StyleProp<ViewStyle>;
    placeholder?: string;
}

export default function ThemedDropdown({
                                           label,
                                           labelStyle,
                                           value,
                                           options,
                                           onChange,
                                           leftIcon,
                                           containerStyle,
                                           placeholder = "Seleccionar...",
                                       }: ThemedDropdownProps) {
    const [visible, setVisible] = useState(false);
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];
    const isLocked = options.length === 1;

    const handleSelect = (option: string) => {
        onChange(option);
        setVisible(false);
    };

    useEffect(() => {
        if (isLocked) {
            onChange(options[0]);
        }
    }, [isLocked]);

    return (
        <View>
            {label && <ThemedText type={"body_01_sm"} style={[tw`pl-2 mb-2`, labelStyle]}>
                {label}
            </ThemedText>
            }

            <Pressable
                disabled={isLocked}
                onPress={() => !isLocked && setVisible(true)}
                style={[
                    {
                        backgroundColor: theme.inputBackground,
                        borderColor: theme.inputBorder,
                        opacity: isLocked ? 0.6 : 1,
                    },
                    tw`px-3 py-4 rounded-xl border flex-row items-center`,
                    containerStyle,
                ]}
            >
                {leftIcon && (
                    <MaterialIcons name={leftIcon} size={18} color={theme.icon}/>
                )}

                <ThemedText type={value ? "body_01" : "body_02"} style={tw`flex-1 py-1ß ml-2`}>
                    {value || placeholder}
                </ThemedText>

                <MaterialIcons
                    name={isLocked ? "lock" : "arrow-drop-down"}
                    size={18}
                    color={theme.icon}
                />
            </Pressable>

            {/* Modal dropdown */}
            <ThemedModal
                title={"Seleccione un equipo"}
                visible={visible}
                onRequestClose={() => setVisible(false)}
            >
                <View style={tw`max-h-60`}>
                    <FlatList
                        data={options}
                        keyExtractor={(item) => item}
                        renderItem={({item}) => (
                            <Pressable
                                onPress={() => handleSelect(item)}
                                style={[{backgroundColor: item === value ? theme.greenChipBackground : theme.card}, tw`p-3 rounded-lg`]}
                            >
                                <ThemedText type={item === value ? "body_01_sm":"body_01"}>
                                    {item}
                                </ThemedText>
                            </Pressable>
                        )}
                        contentContainerStyle={tw`gap-2`}
                    />
                </View>
            </ThemedModal>
        </View>
    );
}
