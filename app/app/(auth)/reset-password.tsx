import { useRouter } from "expo-router";
import React from "react";
import {View, useColorScheme, Pressable, Platform, ScrollView, KeyboardAvoidingView} from "react-native";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import tw from "twrnc";
import { useAuth } from "@/providers/AuthProvider";
import { emailSchema } from "@/api/schemas/common.schemas";
import EmailInput from "@/components/ui/EmailInput";
import Toast from "react-native-toast-message";
import {ThemedText} from "@/components/shared/ThemedText";
import ThemedButton from "@/components/shared/ThemedButton";
import {ThemedView} from "@/components/shared/ThemedView";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {Colors} from "@/constants/Colors";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";

// Zod validation schema
const resetPasswordSchema = z.object({
  email: emailSchema,
});

type ResetPasswordFormData = z.infer<typeof resetPasswordSchema>;

export default function ResetPassword() {
  const router = useRouter();
  const { resetPassword } = useAuth();

  const {
    control,
    handleSubmit,
    formState: { errors, isSubmitting, isValid},
    setValue,
  } = useForm<ResetPasswordFormData>({
    resolver: zodResolver(resetPasswordSchema),
    defaultValues: { email: "" },
  });

  const onSubmit = async (data: ResetPasswordFormData) => {
    try {
      await resetPassword(data.email.trim());
      Toast.show({
        type: "success",
        text1: "Email enviado",
        text2: "Recibirás un enlace para restablecer tu contraseña.",
      });
      setValue("email", "");
    } catch (e: any) {
      const msg = e?.message ?? "No se pudo enviar el email. Intentá de nuevo.";
      Toast.show({
        type: "error",
        text1: "Error",
        text2: msg,
      });
      setValue("email", "");
    }
  };

  const handleBackToLogin = () => {
    router.replace("/(auth)/login");
  };

  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  return (
      <KeyboardAvoidingView behavior="padding" style={[{backgroundColor: theme.background}, tw`flex-1`]} keyboardVerticalOffset={Platform.OS === "ios" ? 0 : 20}>
          <ThemedView style={tw`flex-1`}>
          <ScrollView
            contentContainerStyle={tw`flex-1 justify-center py-12`}
            keyboardShouldPersistTaps="handled"
            showsVerticalScrollIndicator={false}
            bounces={false}
        >
          <View>
            {/* Header */}
            <View style={tw`pb-6 px-6`}>
              <View style={tw`flex-row items-center mb-6`}>
                <View style={tw`flex-1 items-center`}>
                  <View style={[{backgroundColor: theme.greenChipBackground}, tw`p-3 rounded-full mb-3`]}>
                    <IconSymbol name="lock.rotation" size={40} color={theme.primary} />
                  </View>
                </View>
              </View>
              <View style={tw`items-center`}>
                <ThemedText type={"headline_02"} style={tw`mb-2`}>
                  Restablecer Contraseña
                </ThemedText>
                <ThemedText type={"body_02"} style={tw`text-center`}>
                  Ingresa tu correo electrónico para recibir un enlace de
                  restablecimiento
                </ThemedText>
              </View>
            </View>

            {/* Form */}
            <View style={tw`px-6`}>
              {/* Email */}
              <Controller
                  control={control}
                  name="email"
                  render={({ field: { onChange, onBlur, value } }) => (
                      <EmailInput
                          label={"Correo Electrónico"}
                          value={value}
                          onChangeText={onChange}
                          onBlur={onBlur}
                          editable={!isSubmitting}
                          returnKeyType="send"
                          onSubmitEditing={handleSubmit(onSubmit)}
                      />
                  )}
              />
              <View style={tw`min-h-[8px] mt-1 mb-3`}>
                {errors.email && (
                    <ThemedText type={"error"}>
                      {errors.email.message}
                    </ThemedText>
                )}
              </View>

              {/* Submit Button */}
              <StatisFilledTextButton
                  text={isSubmitting ? "Enviando..." : "Enviar"}
                  onPress={handleSubmit(onSubmit)}
                  style={tw`p-3 rounded-xl items-center mb-4`}
                  disabled={isSubmitting || !isValid}
              />

              {/* Back to Login Link */}
              <View style={tw`items-center`}>
                <ThemedText type={"body_02"} style={tw`mb-2`}>
                  ¿Recordaste tu contraseña?
                </ThemedText>
                <Pressable
                    onPress={handleBackToLogin}
                    disabled={isSubmitting}
                >
                  <ThemedText type={"text_button"}>
                    Volver al inicio de sesión
                  </ThemedText>
                </Pressable>
              </View>
            </View>
          </View>
        </ScrollView>
          </ThemedView>
      </KeyboardAvoidingView>
  );
}