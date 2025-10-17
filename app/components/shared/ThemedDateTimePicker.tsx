import React, { useState } from "react";
import {
    View,
    Text,
    TouchableOpacity,
    Platform,
    useColorScheme,
    StyleProp,
    ViewStyle, TextStyle,
} from "react-native";
import DateTimePicker, {
    DateTimePickerEvent,
} from "@react-native-community/datetimepicker";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { Colors } from "@/constants/Colors";

interface ThemedDateTimePickerProps {
    label?: string;
    labelStyle?: StyleProp<TextStyle>
    value?: Date;
    onChange: (value: Date) => void;
    placeholder?: string;
    error?: string;
    disabled?: boolean;
    containerStyle?: StyleProp<ViewStyle>;
}

export default function ThemedDateTimePicker({
                                                 label,
                                                 labelStyle,
                                                 value,
                                                 onChange,
                                                 placeholder = "Selecciona fecha y hora",
                                                 error,
                                                 disabled = false,
                                                 containerStyle,
                                             }: ThemedDateTimePickerProps) {
    const [showPicker, setShowPicker] = useState(false);
    const [tempDate, setTempDate] = useState(new Date());
    const [mode, setMode] = useState<"date" | "time">("date");
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const openPicker = () => {
        if (disabled) return;
        setMode("date");
        setShowPicker(true);
    };

    const handleChange = (event: DateTimePickerEvent, selectedDate?: Date) => {
        if (event.type === "dismissed") {
            setShowPicker(false);
            return;
        }

        if (mode === "date") {
            const newDate = selectedDate || tempDate;
            setTempDate(newDate);

            // Now show time picker
            setMode("time");
            setShowPicker(true);
        } else if (mode === "time") {
            const finalDate = new Date(
                tempDate.getFullYear(),
                tempDate.getMonth(),
                tempDate.getDate(),
                selectedDate?.getHours() ?? tempDate.getHours(),
                selectedDate?.getMinutes() ?? tempDate.getMinutes()
            );

            setShowPicker(false);
            setTempDate(finalDate);

            onChange(finalDate);
        }
    };

    return (
        <View>
            {label && (
                <Text style={[tw`text-white text-sm font-medium pl-2 mb-2`, labelStyle]}>{label}</Text>
            )}

            <TouchableOpacity
                onPress={openPicker}
                disabled={disabled}
                style={[
                    {
                        backgroundColor: theme.inputBackground,
                        borderColor: error ? theme.error : theme.inputBorder,
                        opacity: disabled ? 0.6 : 1,
                    },
                    tw`px-3 rounded-xl border flex-row items-center`,
                    containerStyle
                ]}
            >
                <MaterialIcons name="calendar-today" size={18} color={theme.icon} />
                <Text
                    style={[
                        tw`flex-1 py-4 ml-2`,
                        { color: value ? theme.inputText : theme.placeholderTextColor },
                    ]}
                >
                    {value?.toLocaleString() || placeholder}
                </Text>
                <MaterialIcons name="access-time" size={18} color={theme.icon} />
            </TouchableOpacity>

            {showPicker && (
                <DateTimePicker
                    value={tempDate}
                    mode={mode}
                    is24Hour
                    display={Platform.OS === "ios" ? "spinner" : "default"}
                    onChange={handleChange}
                />
            )}

            {error && <Text style={tw`text-red-400 text-sm mt-1`}>{error}</Text>}
        </View>
    );
}
