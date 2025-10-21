import React, { useEffect, useState } from "react";
import {
    Modal,
    View,
    Text,
    TouchableOpacity,
    FlatList,
    useColorScheme,
    StyleProp,
    ViewStyle, TextStyle,
} from "react-native";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { Colors } from "@/constants/Colors";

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
            {label && (
                <Text style={[{color: theme.text}, tw`text-sm font-medium pl-2 mb-2`, labelStyle]}>
                    {label}
                </Text>
            )}

            <TouchableOpacity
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
                    <MaterialIcons name={leftIcon} size={18} color={theme.icon} />
                )}

                <Text
                    style={[
                        tw`flex-1 ml-2`,
                        { color: value ? theme.onBackground : theme.placeholderTextColor },
                    ]}
                >
                    {value || placeholder}
                </Text>

                <MaterialIcons
                    name={isLocked ? "lock" : "arrow-drop-down"}
                    size={18}
                    color={theme.icon}
                />
            </TouchableOpacity>

            {/* Modal dropdown */}
            <Modal
                visible={visible}
                transparent
                animationType="fade"
                onRequestClose={() => setVisible(false)}
            >
                <TouchableOpacity
                    style={[{backgroundColor: theme.activeModalBackground}, tw`flex-1 justify-center`]}
                    activeOpacity={1}
                    onPressOut={() => setVisible(false)}
                >
                    <View
                        style={[
                            {
                                backgroundColor: theme.modalBackground,
                            },
                            tw`mx-6 rounded-xl p-2`,
                        ]}
                    >
                        <FlatList
                            data={options}
                            keyExtractor={(item) => item}
                            renderItem={({ item }) => (
                                <TouchableOpacity
                                    onPress={() => handleSelect(item)}
                                    style={[{backgroundColor: item === value ? theme.activeDropdownItem : ""}, tw`p-3 rounded-lg`]}
                                >
                                    <Text style={[tw`text-base`, { color: theme.onBackground }]}>
                                        {item}
                                    </Text>
                                </TouchableOpacity>
                            )}
                        />
                    </View>
                </TouchableOpacity>
            </Modal>
        </View>
    );
}
