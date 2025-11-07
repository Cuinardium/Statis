import React, {useState, forwardRef} from "react";
import ThemedTextInput, {ThemedTextInputProps} from "@/components/shared/ThemedTextInput";

const PasswordInput = forwardRef<any, ThemedTextInputProps>(
    function PasswordInput({placeholder = "Ingresa tu contraseña", ...rest}, ref) {
    const [show, setShow] = useState(false);

    return (
        <ThemedTextInput
            ref={ref}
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
});

export default PasswordInput;
