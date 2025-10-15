import React from "react";
import ThemedTextInput, {ThemedTextInputProps} from "@/components/shared/ThemedTextInput";


export default function EmailInput({
  placeholder = "tu@email.com",
  ...rest
}: ThemedTextInputProps) {
  return (
    <ThemedTextInput
      placeholder={placeholder}
      leftIcon={"email"}
      keyboardType={"email-address"}
      autoCapitalize={"none"}
      autoCorrect={false}
      {...rest}
    />
  );
}
