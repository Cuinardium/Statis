import React, { useState } from "react";
import { View, Text, TouchableOpacity, Platform } from "react-native";
import DateTimePicker from "@react-native-community/datetimepicker";
import { MaterialIcons } from "@expo/vector-icons";
import tw from "twrnc";
import { formatDateToString, parseDateFromString } from "@/utils/dateUtils";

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

  const colors = {
    inputContainer: "bg-gray-900/50 border-gray-700",
    inputBorder: "border-gray-700",
    text: "#ffffff",
    placeholder: "#6b7280",
    icon: "#9ca3af",
    disabled: "opacity-50",
  };

  return (
    <View>
      <TouchableOpacity
        style={tw`${colors.inputContainer} border ${error ? "border-red-500" : colors.inputBorder} rounded-xl p-3 flex-row items-center ${disabled ? colors.disabled : ""}`}
        onPress={showDatepicker}
        disabled={disabled}
      >
        <MaterialIcons name="calendar-today" size={18} color={colors.icon} />
        <Text style={tw`flex-1 ml-3 ${value ? "text-white" : "text-gray-500"}`}>
          {value || placeholder}
        </Text>
        <MaterialIcons name="arrow-drop-down" size={18} color={colors.icon} />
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
          maximumDate={new Date()}
        />
      )}

      {error && <Text style={tw`text-red-400 text-sm mt-1`}>{error}</Text>}
    </View>
  );
}
