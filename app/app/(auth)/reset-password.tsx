import { useRouter } from "expo-router";
import React from "react";
import { Text, TouchableOpacity, View, ScrollView } from "react-native";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useAuth } from "@/providers/AuthProvider";
import { emailSchema } from "@/api/schemas/common.schemas";
import EmailInput from "@/components/ui/EmailInput";
import Toast from "react-native-toast-message";
import { SafeAreaView } from "react-native-safe-area-context";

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
    formState: { errors, isSubmitting },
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

  return (
    <SafeAreaView style={tw`flex-1 bg-black`}>
      <ScrollView
        contentContainerStyle={tw`flex-grow justify-center bg-black min-h-full`}
        keyboardShouldPersistTaps="handled"
      >
        {/* Header */}
        <View style={tw`pb-6 px-6`}>
          <View style={tw`flex-row items-center mb-6`}>
            <View style={tw`flex-1 items-center`}>
              <View style={tw`bg-green-500/20 p-3 rounded-full mb-3`}>
                <MaterialIcons name="lock-reset" size={40} color="#22c55e" />
              </View>
            </View>
          </View>
          <View style={tw`items-center`}>
            <Text style={tw`text-white text-2xl font-bold mb-2`}>
              Restablecer Contraseña
            </Text>
            <Text style={tw`text-gray-300 text-center text-sm`}>
              Ingresa tu correo electrónico para recibir un enlace de
              restablecimiento
            </Text>
          </View>
        </View>

        {/* Form */}
        <View style={tw`px-6`}>
          {/* Email */}
          <Text style={tw`text-white text-sm font-medium mb-1`}>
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
                editable={!isSubmitting}
                returnKeyType="send"
                onSubmitEditing={handleSubmit(onSubmit)}
              />
            )}
          />
          <View style={tw`min-h-[20px] mt-1`}>
            {errors.email && (
              <Text style={tw`text-red-400 text-sm`}>
                {errors.email.message}
              </Text>
            )}
          </View>
          <View style={tw`mb-3`} />

          {/* Submit Button */}
          <TouchableOpacity
            onPress={handleSubmit(onSubmit)}
            style={tw`${!isSubmitting ? "bg-green-600" : "bg-green-900"} p-3 rounded-xl items-center mb-4 ${!isSubmitting ? "" : "opacity-50"}`}
            disabled={isSubmitting}
          >
            <Text style={tw`text-white font-semibold text-base`}>
              {isSubmitting ? "Enviando..." : "Enviar"}
            </Text>
          </TouchableOpacity>

          {/* Back to Login Link */}
          <View style={tw`items-center`}>
            <Text style={tw`text-gray-400 mb-1 text-sm`}>
              ¿Recordaste tu contraseña?
            </Text>
            <TouchableOpacity
              onPress={handleBackToLogin}
              disabled={isSubmitting}
            >
              <Text style={tw`text-green-500 font-semibold text-sm`}>
                Volver al inicio de sesión
              </Text>
            </TouchableOpacity>
          </View>
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}
