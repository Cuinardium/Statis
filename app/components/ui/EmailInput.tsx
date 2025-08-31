import React from "react";
import Input from "@/components/ui/Input";

type EmailInputProps = React.ComponentProps<typeof Input>;

export default function EmailInput({
  placeholder = "tu@email.com",
  icon = "email",
  keyboardType = "email-address",
  autoCapitalize = "none",
  autoCorrect = false,
  ...rest
}: EmailInputProps) {
  return (
    <Input
      placeholder={placeholder}
      icon={icon}
      keyboardType={keyboardType}
      autoCapitalize={autoCapitalize}
      autoCorrect={autoCorrect}
      {...rest}
    />
  );
}
