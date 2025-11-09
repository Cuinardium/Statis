import React, {useRef, useState} from "react";
import {
    View,
    Text,
    TouchableOpacity,
    ActivityIndicator,
    ScrollView, useColorScheme, TextInput,
} from "react-native";
import { useForm, Controller, FormProvider } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { createUserRequestSchema } from "@/api/types";
import tw from "twrnc";
import DatePickerInput, {DatePickerInputRef} from "@/components/ui/DatePickerInput";
import PasswordInput from "@/components/ui/PasswordInput";
import EmailInput from "@/components/ui/EmailInput";
import { emailSchema } from "@/api/schemas/common.schemas";
import ThemedTextInput from "@/components/shared/ThemedTextInput";
import {Colors} from "@/constants/Colors";
import {ThemedText} from "@/components/shared/ThemedText";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";

// Paso 1
export const step1Schema = z
  .object({
    email: emailSchema,
    password: z
      .string()
      .min(1, { error: "La contraseña es obligatoria" })
      .min(6, { error: "La contraseña debe tener al menos 6 caracteres" }),
    confirmPassword: z.string().min(1, { error: "Confirma tu contraseña" }),
  })
  .refine((d) => d.password === d.confirmPassword, {
    message: "Las contraseñas no coinciden",
    path: ["confirmPassword"],
  });

// Esquema final
const registerFormSchema = step1Schema.safeExtend(createUserRequestSchema.shape);

export type RegisterFormFields = z.infer<typeof registerFormSchema>;

interface RegisterFormProps {
  loading: boolean;
  onSubmit: (data: RegisterFormFields) => Promise<void>;
}

export default function RegisterForm({ loading, onSubmit }: RegisterFormProps) {
  const [step, setStep] = useState<1 | 2>(1);

    const passwordRef = useRef<TextInput | null>(null);
    const confirmPasswordRef = useRef<TextInput | null>(null);
    const datePickerRef = useRef<DatePickerInputRef | null>(null);

    const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  const methods = useForm<RegisterFormFields>({
    resolver: zodResolver(registerFormSchema),
    mode: "onSubmit",
    reValidateMode: "onChange",
    defaultValues: {
      email: "",
      password: "",
      confirmPassword: "",
      name: "",
      birthDate: "",
    },
  });

  const { control, trigger, handleSubmit, formState } = methods;

  const goStep2 = async () => {
    const ok = await trigger(["email", "password", "confirmPassword"]);
    if (ok) setStep(2);
  };

  const backStep1 = () => setStep(1);

  const submit = handleSubmit(async (data) => {
    await onSubmit(data);
  });

  const errorOf = (name: keyof RegisterFormFields) =>
    formState.errors[name]?.message as string | undefined;

  return (
    <FormProvider {...methods}>
        {/* Step Indicators */}
        <View style={tw`items-center mb-6`}>
          <View style={tw`flex-row items-center`}>
            <View style={[{backgroundColor: theme.primary}, tw`w-3 h-3 rounded-full mr-2`]} />
            <View
              style={
                [
                    {
                      backgroundColor: step === 2 ? theme.primary : theme.icon
                    },
                    tw`w-3 h-3 rounded-full`
                ]
              }
            />
          </View>
        </View>

        <View style={tw`px-6`}>
          {step === 1 ? (
            <View key="s1">
              <Controller
                control={control}
                name="email"
                render={({ field: { onChange, onBlur, value } }) => (
                  <EmailInput
                      label={"Correo electrónico"}
                      value={value}
                      onChangeText={onChange}
                      onBlur={onBlur}
                      returnKeyType={"next"}
                      submitBehavior={'submit'}
                      onSubmitEditing={() => passwordRef.current?.focus()}
                  />
                )}
              />
              <View style={tw`h-5 mb-3`}>
                {!!errorOf("email") && (
                  <ThemedText type={"error"}>
                    {errorOf("email")}
                  </ThemedText>
                )}
              </View>

              <Controller
                control={control}
                name="password"
                render={({ field: { onChange, onBlur, value } }) => (
                  <PasswordInput
                      ref={passwordRef}
                      label={"Contraseña"}
                      value={value}
                      onChangeText={onChange}
                      onBlur={onBlur}
                      placeholder="Mínimo 6 caracteres"
                      returnKeyType={"next"}
                      submitBehavior={'submit'}
                      onSubmitEditing={() => confirmPasswordRef.current?.focus()}
                  />
                )}
              />
              <View style={tw`h-5 mb-3`}>
                {!!errorOf("password") && (
                  <ThemedText type={"error"}>
                    {errorOf("password")}
                  </ThemedText>
                )}
              </View>

              <Controller
                control={control}
                name="confirmPassword"
                render={({ field: { onChange, onBlur, value } }) => (
                  <PasswordInput
                      ref={confirmPasswordRef}
                      label={"Confirmar contraseña"}
                      value={value}
                      onChangeText={onChange}
                      onBlur={onBlur}
                      placeholder="Confirma tu contraseña"
                      returnKeyType={"next"}
                      onSubmitEditing={goStep2}
                  />
                )}
              />
              <View style={tw`h-5 mb-4`}>
                {!!errorOf("confirmPassword") && (
                  <ThemedText type={"error"}>
                    {errorOf("confirmPassword")}
                  </ThemedText>
                )}
              </View>

              <StatisFilledTextButton
                  text={"Continuar"}
                  onPress={goStep2}
              />
            </View>
          ) : (
            <View key="s2">
              <Controller
                control={control}
                name="name"
                render={({ field: { onChange, onBlur, value } }) => (
                  <ThemedTextInput
                    label={"Nombre completo"}
                    leftIcon="person"
                    value={value}
                    onChangeText={onChange}
                    onBlur={onBlur}
                    placeholder="Tu nombre completo"
                    autoCapitalize="words"
                    returnKeyType={"next"}
                    onSubmitEditing={() => datePickerRef.current?.showDatepicker?.()}
                  />
                )}
              />
              <View style={tw`h-5 mb-3`}>
                {!!errorOf("name") && (
                  <ThemedText type={"error"}>
                    {errorOf("name")}
                  </ThemedText>
                )}
              </View>

              <Controller
                control={control}
                name="birthDate"
                render={({ field: { value, onChange } }) => (
                    <DatePickerInput
                        ref={datePickerRef}
                        label={"Fecha de nacimiento"}
                        value={value}
                        onChange={onChange}
                        placeholder="Selecciona fecha de nacimiento"
                        error={errorOf("birthDate")}
                    />
                )}
              />
              <View style={tw`h-5 mb-4`} />

              <View style={tw`flex-row gap-3`}>
                <StatisFilledTextButton
                    text={"Atrás"}
                    style={[{backgroundColor: theme.icon}, tw`flex-1`]}
                    onPress={backStep1}
                />

                <StatisFilledTextButton
                    text={"Crear cuenta"}
                    onPress={submit}
                    style={tw`flex-1`}
                    disabled={loading}
                />
              </View>
            </View>
          )}
        </View>
    </FormProvider>
  );
}
