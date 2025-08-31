import React, { useState } from "react";
import { TouchableOpacity } from "react-native";
import { MaterialIcons } from "@expo/vector-icons";
import Input from "@/components/ui/Input";

// Accept every prop Input does
type PasswordInputProps = React.ComponentProps<typeof Input>;

export default function PasswordInput({
  value,
  onChangeText,
  placeholder,
  ...rest
}: PasswordInputProps) {
  const [show, setShow] = useState(false);

  return (
    <Input
      icon="lock"
      value={value}
      onChangeText={onChangeText}
      placeholder={placeholder}
      secureTextEntry={!show}
      autoCapitalize="none"
      autoCorrect={false}
      rightElement={
        <TouchableOpacity onPress={() => setShow((s) => !s)}>
          <MaterialIcons
            name={show ? "visibility-off" : "visibility"}
            size={16}
            color="#9ca3af"
          />
        </TouchableOpacity>
      }
      {...rest}
    />
  );
}
