import React, { useState } from "react";
import ThemedTextInput, {ThemedTextInputProps} from "@/components/shared/ThemedTextInput";

export default function PasswordInput({
  placeholder="Ingresa tu contraseña",
  ...rest
}: ThemedTextInputProps) {
  const [show, setShow] = useState(false);

  return (
    <ThemedTextInput
      leftIcon="lock"
      rightIcon={show ? "visibility-off" : "visibility"}
      onPressRightIcon={() => setShow((s) => !s)}
      placeholder={placeholder}
      secureTextEntry={!show}
      autoCapitalize="none"
      autoCorrect={false}
      {...rest}
    />
  );
}
