import React, { useState, forwardRef, useImperativeHandle } from "react";
import { View, Text, Pressable, Platform, useColorScheme, StyleProp, TextStyle } from "react-native";
import DateTimePicker from "@react-native-community/datetimepicker";
import { MaterialIcons } from "@expo/vector-icons";
import tw from "twrnc";
import { formatDateToString, parseDateFromString } from "@/utils/dateUtils";
import { Colors } from "@/constants/Colors";
import { ThemedText } from "@/components/shared/ThemedText";

interface DatePickerInputProps {
    label?: string;
    labelStyle?: StyleProp<TextStyle>;
    value: string;
    onChange: (dateString: string) => void;
    placeholder?: string;
    error?: string;
    disabled?: boolean;
}

export type DatePickerInputRef = { showDatepicker: () => void };

const DatePickerInput = forwardRef<DatePickerInputRef, DatePickerInputProps>( function DatePickerInput
    ({ label, labelStyle, value, onChange, placeholder = "Selecciona una fecha", error, disabled = false }, ref) {
        const [show, setShow] = useState(false);
        const [date, setDate] = useState(value ? parseDateFromString(value) : new Date());
        const colorScheme = useColorScheme();
        const theme = Colors[colorScheme ?? "dark"];

        const showDatepicker = () => {
            if (disabled) return;
            setShow(true);
        };

        useImperativeHandle(ref, () => ({ showDatepicker }));

        const onChangeDate = (_event: any, selectedDate?: Date) => {
            const currentDate = selectedDate || date;
            setShow(Platform.OS === "ios");
            setDate(currentDate);
            onChange(formatDateToString(currentDate));
        };

        const yesterday = new Date();
        yesterday.setDate(yesterday.getDate() - 1);

        return (
            <View>
                {label && <ThemedText type="body_01_sm" style={[tw`pl-2 mb-2`, labelStyle]}>{label}</ThemedText>}
                <Pressable
                    style={[
                        {
                            backgroundColor: theme.inputBackground,
                            borderColor: error ? theme.error : theme.inputBorder,
                        },
                        tw`px-3 rounded-xl border flex-row items-center ${disabled ? "opacity-50" : ""}`,
                    ]}
                    onPress={showDatepicker}
                    disabled={disabled}
                >
                    <MaterialIcons name="calendar-today" size={18} color={theme.icon} />
                    <ThemedText type={value ? "body_01":"body_02"} style={tw`flex-1 py-4 ml-2`}>
                        {value || placeholder}
                    </ThemedText>
                    <MaterialIcons name="arrow-drop-down" size={18} color={theme.icon} />
                </Pressable>

                {show && (
                    <DateTimePicker
                        testID="dateTimePicker"
                        value={date}
                        mode="date"
                        is24Hour
                        display="spinner"
                        onChange={onChangeDate}
                        minimumDate={new Date(1950, 0, 1)}
                        maximumDate={yesterday}
                    />
                )}

                {error && <Text style={tw`text-red-400 text-sm mt-1`}>{error}</Text>}
            </View>
        );
    });

export default DatePickerInput;
