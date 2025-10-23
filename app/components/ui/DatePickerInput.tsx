import React, { useState } from "react";
import {View, Text, TouchableOpacity, Platform, useColorScheme} from "react-native";
import DateTimePicker from "@react-native-community/datetimepicker";
import { MaterialIcons } from "@expo/vector-icons";
import tw from "twrnc";
import { formatDateToString, parseDateFromString } from "@/utils/dateUtils";
import {Colors} from "@/constants/Colors";

interface DatePickerInputProps {
  value: string;
  onChange: (dateString: string) => void;
  placeholder?: string;
  error?: string;
  disabled?: boolean;
}

export default function DatePickerInput({
  value,
  onChange,
  placeholder = "Selecciona una fecha",
  error,
  disabled = false,
}: DatePickerInputProps) {
  const [show, setShow] = useState(false);
  const [date, setDate] = useState(
    value ? parseDateFromString(value) : new Date(),
  );

  const colorScheme = useColorScheme()
  const theme = Colors[colorScheme ?? "dark"];


  const onChangeDate = (_event: any, selectedDate?: Date) => {
    const currentDate = selectedDate || date;
    setShow(Platform.OS === "ios");
    setDate(currentDate);
    onChange(formatDateToString(currentDate));
  };

  const showDatepicker = () => {
    if (disabled) return;
    setShow(true);
  };

  const yesterday = new Date();
  yesterday.setDate(yesterday.getDate() - 1);

  return (
    <View>
      <TouchableOpacity
        style={
          [
            {
              backgroundColor: theme.inputBackground,
              borderColor: error ? theme.error : theme.inputBorder,
            },
            tw`px-3 rounded-xl border flex-row items-center ${disabled ? "opacity-50" : ""}`,
          ]
        }
        onPress={showDatepicker}
        disabled={disabled}
      >
        <MaterialIcons name="calendar-today" size={18} color={theme.icon} />
        <Text style={tw`flex-1 py-4 ml-2 ${value ? "text-white" : "text-gray-500"}`}>
          {value || placeholder}
        </Text>
        <MaterialIcons name="arrow-drop-down" size={18} color={theme.icon} />
      </TouchableOpacity>

      {show && (
        <DateTimePicker
          testID="dateTimePicker"
          value={date}
          mode="date"
          is24Hour={true}
          display="spinner"
          onChange={onChangeDate}
          minimumDate={new Date(1950, 0, 1)} 
          maximumDate={yesterday}
        />
      )}

      {error && <Text style={tw`text-red-400 text-sm mt-1`}>{error}</Text>}
    </View>
  );
}
