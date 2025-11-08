import { useRouter } from "expo-router";
import {View, useColorScheme, KeyboardAvoidingView, ScrollView, Platform, TextInput} from "react-native";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import tw from "twrnc";
import { useAuth } from "@/providers/AuthProvider";
import { emailSchema } from "@/api/schemas/common.schemas";
import EmailInput from "@/components/ui/EmailInput";
import PasswordInput from "@/components/ui/PasswordInput";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";
import StatisTextButton from "@/components/buttons/StatisTextButton";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {useRef} from "react";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";
import {ThemedView} from "@/components/shared/ThemedView";

// Zod validation schema
const loginSchema = z.object({
  email: emailSchema,
  password: z.string().min(1, "Por favor, ingresa tu contraseña"),
});

type LoginFormData = z.infer<typeof loginSchema>;

export default function Login() {
  const router = useRouter();
  const { loginUser } = useAuth();

  const passwordRef = useRef<TextInput | null>(null);

  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  const {
    control,
    handleSubmit,
    formState: { errors, isSubmitting, isValid },
    setError,
    clearErrors,
    setValue,
  } = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),
    defaultValues: { email: "", password: "" },
  });

  const onSubmit = async (data: LoginFormData) => {
    clearErrors();
    try {
      await loginUser(data.email.trim(), data.password.trim());
      router.replace("/welcome");
    } catch (e: any) {
      const msg = e?.message ?? "No se pudo iniciar sesión. Intentá de nuevo.";
      setError("root", { message: msg });
      setValue("password", "");
    }
  };

  return (
      <KeyboardAvoidingView behavior="padding" style={[{backgroundColor: theme.background}, tw`flex-1`]} keyboardVerticalOffset={Platform.OS === "ios" ? 0 : 20}>
          <ThemedView style={tw`flex-1`}>
          <ScrollView
            contentContainerStyle={tw`flex-1 justify-center px-6 py-12`}
            keyboardShouldPersistTaps="handled"
            showsVerticalScrollIndicator={false}
            bounces={false}
        >
          <View>
            {/* Header */}
            <View style={tw`pb-6`}>
              <View style={tw`items-center mb-6`}>
                <View style={[{ backgroundColor: theme.greenChipBackground }, tw`p-3 rounded-full mb-3`]}>
                  <IconSymbol name="iphone.and.arrow.right.inward" size={40} color={theme.primary} />
                </View>
                <ThemedText type={"title"} style={tw`mb-2`}>
                  Iniciar sesión
                </ThemedText>
                <ThemedText type={"body_02"} style={[tw`text-center`]}>
                  Ingresa tus credenciales para continuar
                </ThemedText>
              </View>
            </View>

            {/* Form */}
            <View>
              {/* Email */}
              <Controller
                  control={control}
                  name="email"
                  render={({ field: { onChange, onBlur, value } }) => (
                      <EmailInput
                          label={"Correo electrónico"}
                          value={value}
                          onChangeText={onChange}
                          onBlur={onBlur}
                          editable={!isSubmitting}
                          returnKeyType="next"
                          submitBehavior={'submit'}
                          onSubmitEditing={() => passwordRef.current?.focus()}
                      />
                  )}
              />
              {errors.email && (
                  <ThemedText type={"error"} style={tw`mt-1`}>
                    {errors.email.message}
                  </ThemedText>
              )}

              {/* Password */}
              <Controller
                  control={control}
                  name="password"
                  render={({ field: { onChange, onBlur, value } }) => (
                      <PasswordInput
                          ref={passwordRef}
                          label={"Contraseña"}
                          labelStyle={tw`mt-4`}
                          value={value}
                          onChangeText={onChange}
                          onBlur={onBlur}
                          editable={!isSubmitting}
                          returnKeyType="go"
                          onSubmitEditing={handleSubmit(onSubmit)}
                      />
                  )}
              />
              {errors.password && (
                  <ThemedText type={"error"} style={tw`mt-1`}>
                    {errors.password.message}
                  </ThemedText>
              )}

              {/* Login Button */}
              <StatisFilledTextButton
                  text={isSubmitting ? "Iniciando..." : "Iniciar sesión"}
                  onPress={handleSubmit(onSubmit)}
                  style={tw`p-3 rounded-xl items-center my-4 `}
                  disabled={!isValid || isSubmitting}
              />

              {/* Error Message */}
              {errors.root?.message && (
                  <View
                      style={[
                        {
                          backgroundColor: theme.redChipBackground,
                          borderColor: theme.error,
                        },
                        tw`p-3 rounded-xl mb-4 border`,
                      ]}
                  >
                    <ThemedText type={"error"} style={tw`text-center`}>
                      {errors.root.message}
                    </ThemedText>
                  </View>
              )}

              {/* Forgot Password Link */}
              <View style={tw`items-center mb-4`}>
                <StatisTextButton
                    text={"¿Olvidaste tu contraseña?"}
                    onPress={() => router.push("/(auth)/reset-password" as any)}
                    disabled={isSubmitting}
                />
              </View>

              {/* Register Link */}
              <View style={tw`items-center`}>
                <ThemedText type={"body_02"} style={tw`mb-2`}>
                  ¿No tienes una cuenta?
                </ThemedText>
                <StatisTextButton
                    text={"Crear cuenta nueva"}
                    onPress={() => router.push("/(auth)/register")}
                    disabled={isSubmitting}
                />
              </View>
            </View>
          </View>
        </ScrollView>
          </ThemedView>

      </KeyboardAvoidingView>
  )
}