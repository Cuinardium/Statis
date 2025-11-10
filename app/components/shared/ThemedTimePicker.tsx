import React, { useState } from "react";
import {
  View,
  Text,
  Platform,
  useColorScheme,
  StyleProp,
  ViewStyle,
  TextStyle,
  Pressable,
} from "react-native";
import DateTimePicker, {
  DateTimePickerEvent,
} from "@react-native-community/datetimepicker";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { Colors } from "@/constants/Colors";

interface ThemedTimePickerProps {
  label?: string;
  labelStyle?: StyleProp<TextStyle>;
  value?: Date;                      
  onChange: (value: Date) => void;   
  placeholder?: string;
  disabled?: boolean;
  containerStyle?: StyleProp<ViewStyle>;
}

export default function ThemedTimePicker({
  label,
  labelStyle,
  value,
  onChange,
  placeholder = "Selecciona hora",
  disabled = false,
  containerStyle,
}: ThemedTimePickerProps) {
  const [showPicker, setShowPicker] = useState(false);
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  const openPicker = () => {
    if (disabled) return;
    setShowPicker(true);
  };

  const handleChange = (event: DateTimePickerEvent, selectedDate?: Date) => {
    if (event.type === "dismissed") {
      setShowPicker(false);
      return;
    }

    // Anchor date: keep existing date part, update only time
    const anchor = value ?? new Date();
    const picked = selectedDate ?? anchor;

    const finalDate = new Date(
      anchor.getFullYear(),
      anchor.getMonth(),
      anchor.getDate(),
      picked.getHours(),
      picked.getMinutes(),
      0,
      0
    );

    setShowPicker(false);
    onChange(finalDate);
  };

  const formatTime = (d?: Date) => {
    if (!d) return "";
    try {
      return new Intl.DateTimeFormat(undefined, {
        hour: "2-digit",
        minute: "2-digit",
        hour12: false,
      }).format(d);
    } catch {
      // Fallback if Intl not available
      const hh = d.getHours().toString().padStart(2, "0");
      const mm = d.getMinutes().toString().padStart(2, "0");
      return `${hh}:${mm}`;
    }
  };

  const displayText = value ? formatTime(value) : placeholder;

  return (
    <View>
      {label && (
        <Text
          style={[
            { color: theme.onBackground },
            tw`text-sm font-medium pl-2 mb-2`,
            labelStyle,
          ]}
        >
          {label}
        </Text>
      )}

      <Pressable
        onPress={openPicker}
        disabled={disabled}
        style={[
          {
            backgroundColor: theme.inputBackground,
            borderColor: theme.inputBorder,
            opacity: disabled ? 0.6 : 1,
          },
          tw`px-3 rounded-xl border flex-row items-center`,
          containerStyle,
        ]}
        accessibilityRole="button"
        accessibilityLabel={label ?? "Selector de hora"}
      >
        <MaterialIcons name="access-time" size={18} color={theme.icon} />
        <Text
          style={[
            tw`flex-1 py-4 ml-2`,
            { color: value ? theme.onBackground : theme.placeholderTextColor },
          ]}
        >
          {displayText}
        </Text>
        <MaterialIcons name="keyboard-arrow-down" size={18} color={theme.icon} />
      </Pressable>

      {showPicker && (
        <DateTimePicker
          value={value ?? new Date()}
          mode="time"
          is24Hour={true}
          display={Platform.OS === "ios" ? "spinner" : "default"}
          onChange={handleChange}
        />
      )}
    </View>
  );
}
