import React, { useState } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  ActivityIndicator,
  ScrollView,
} from "react-native";
import { useForm, Controller, FormProvider } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { createUserRequestSchema } from "@/api/types";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import DatePickerInput from "@/components/ui/DatePickerInput";
import PasswordInput from "@/components/ui/PasswordInput";
import EmailInput from "@/components/ui/EmailInput";
import Input from "@/components/ui/Input"; // still used for "name"
import { emailSchema } from "@/api/schemas/common.schemas";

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

export type RegisterForm = z.infer<typeof registerFormSchema>;
export type RegisterFormFields = z.infer<typeof registerFormSchema>;

interface RegisterFormProps {
  loading: boolean;
  onSubmit: (data: RegisterFormFields) => Promise<void>;
}

export default function RegisterForm({ loading, onSubmit }: RegisterFormProps) {
  const [step, setStep] = useState<1 | 2>(1);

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
      <ScrollView
        contentContainerStyle={tw`bg-black`}
        keyboardShouldPersistTaps="handled"
      >
        {/* Step Indicators */}
        <View style={tw`items-center mb-6`}>
          <View style={tw`flex-row items-center`}>
            <View style={tw`w-3 h-3 rounded-full mr-2 bg-green-500`} />
            <View
              style={tw`w-3 h-3 rounded-full ${
                step === 2 ? "bg-green-500" : "bg-gray-600"
              }`}
            />
          </View>
        </View>

        <View style={tw`px-6`}>
          {step === 1 ? (
            <View key="s1">
              <Text style={tw`text-white text-sm font-medium mb-2`}>
                Correo Electrónico
              </Text>
              <Controller
                control={control}
                name="email"
                render={({ field: { onChange, onBlur, value } }) => (
                  <EmailInput
                    value={value}
                    onChangeText={onChange}
                    onBlur={onBlur}
                  />
                )}
              />
              <View style={tw`h-5 mb-3`}>
                {!!errorOf("email") && (
                  <Text style={tw`text-red-400 text-sm`}>
                    {errorOf("email")}
                  </Text>
                )}
              </View>

              <Text style={tw`text-white text-sm font-medium mb-2`}>
                Contraseña
              </Text>
              <Controller
                control={control}
                name="password"
                render={({ field: { onChange, onBlur, value } }) => (
                  <PasswordInput
                    value={value}
                    onChangeText={onChange}
                    onBlur={onBlur}
                    placeholder="Mínimo 6 caracteres"
                  />
                )}
              />
              <View style={tw`h-5 mb-3`}>
                {!!errorOf("password") && (
                  <Text style={tw`text-red-400 text-sm`}>
                    {errorOf("password")}
                  </Text>
                )}
              </View>

              <Text style={tw`text-white text-sm font-medium mb-2`}>
                Confirmar Contraseña
              </Text>
              <Controller
                control={control}
                name="confirmPassword"
                render={({ field: { onChange, onBlur, value } }) => (
                  <PasswordInput
                    value={value}
                    onChangeText={onChange}
                    onBlur={onBlur}
                    placeholder="Confirma tu contraseña"
                  />
                )}
              />
              <View style={tw`h-5 mb-4`}>
                {!!errorOf("confirmPassword") && (
                  <Text style={tw`text-red-400 text-sm`}>
                    {errorOf("confirmPassword")}
                  </Text>
                )}
              </View>

              <TouchableOpacity
                style={tw`bg-green-600 py-2.5 rounded-xl items-center`}
                onPress={goStep2}
              >
                <Text style={tw`text-white font-semibold text-lg`}>
                  Continuar
                </Text>
              </TouchableOpacity>
            </View>
          ) : (
            <View key="s2">
              <Text style={tw`text-white text-sm font-medium mb-2`}>
                Nombre Completo
              </Text>
              <Controller
                control={control}
                name="name"
                render={({ field: { onChange, onBlur, value } }) => (
                  <Input
                    icon="person"
                    value={value}
                    onChangeText={onChange}
                    onBlur={onBlur}
                    placeholder="Tu nombre completo"
                    autoCapitalize="words"
                  />
                )}
              />
              <View style={tw`h-5 mb-3`}>
                {!!errorOf("name") && (
                  <Text style={tw`text-red-400 text-sm`}>
                    {errorOf("name")}
                  </Text>
                )}
              </View>

              <Text style={tw`text-white text-sm font-medium mb-2`}>
                Fecha de Nacimiento
              </Text>
              <Controller
                control={control}
                name="birthDate"
                render={({ field: { value, onChange } }) => (
                  <DatePickerInput
                    value={value}
                    onChange={onChange}
                    placeholder="Selecciona fecha de nacimiento"
                    error={errorOf("birthDate")}
                  />
                )}
              />
              <View style={tw`h-5 mb-4`} />

              <View style={tw`flex-row gap-3`}>
                <TouchableOpacity
                  style={tw`flex-1 bg-gray-700 py-2.5 rounded-xl items-center flex-row justify-center`}
                  onPress={backStep1}
                >
                  <MaterialIcons name="arrow-back" size={16} color="white" />
                  <Text style={tw`text-white font-semibold text-lg ml-2`}>
                    Atrás
                  </Text>
                </TouchableOpacity>

                <TouchableOpacity
                  style={tw`flex-1 bg-green-600 py-2.5 rounded-xl items-center justify-center ${
                    loading ? "opacity-50" : ""
                  }`}
                  onPress={submit}
                  disabled={loading}
                >
                  {loading ? (
                    <ActivityIndicator color="white" />
                  ) : (
                    <Text style={tw`text-white font-semibold text-lg`}>
                      Crear Cuenta
                    </Text>
                  )}
                </TouchableOpacity>
              </View>
            </View>
          )}
        </View>
      </ScrollView>
    </FormProvider>
  );
}
