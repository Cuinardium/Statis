import { useRouter } from "expo-router";
import React from "react";
import {Text, TouchableOpacity, View, ScrollView, useColorScheme, Pressable} from "react-native";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useAuth } from "@/providers/AuthProvider";
import { emailSchema } from "@/api/schemas/common.schemas";
import EmailInput from "@/components/ui/EmailInput";
import PasswordInput from "@/components/ui/PasswordInput";
import {ThemedView} from "@/components/shared/ThemedView";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";

// Zod validation schema
const loginSchema = z.object({
  email: emailSchema,
  password: z.string().min(1, "Por favor, ingresa tu contraseña"),
});

type LoginFormData = z.infer<typeof loginSchema>;

export default function Login() {
  const router = useRouter();
  const { loginUser } = useAuth();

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
      router.replace("/(main)/(tabs)");
    } catch (e: any) {
      const msg = e?.message ?? "No se pudo iniciar sesión. Intentá de nuevo.";
      setError("root", { message: msg });
      setValue("email", "");
      setValue("password", "");
    }
  };

  return (
    <ThemedView
      style={tw`flex-grow justify-center min-h-full`}
    >
      {/* Header */}
      <View style={tw`pb-6 px-6`}>
        <View style={tw`items-center mb-6`}>
          <View style={tw`bg-green-500/20 p-3 rounded-full mb-3`}>
            <MaterialIcons name="login" size={40} color="#22c55e" />
          </View>
          <ThemedText type={"title"} style={tw`mb-2`}>
            Iniciar Sesión
          </ThemedText>
          <ThemedText type={"defaultSemiBold"} style={[tw`text-center`]}>
            Ingresa tus credenciales para continuar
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
              returnKeyType="next"
            />
          )}
        />
        {errors.email && (
          <Text style={[{color: theme.error}, tw`text-sm mt-1`]}>
            {errors.email.message}
          </Text>
        )}
        <View style={tw`mb-3`} />

        {/* Password */}
        <Controller
          control={control}
          name="password"
          render={({ field: { onChange, onBlur, value } }) => (
            <PasswordInput
              label={"Contraseña"}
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
          <Text style={[{color: theme.error}, tw`text-red-400 text-sm mt-1`]}>
            {errors.password.message}
          </Text>
        )}
        <View style={tw`mb-4`} />

        {/* Login Button */}
        <Pressable
          onPress={handleSubmit(onSubmit)}
          style={tw`${!isSubmitting && isValid ? "bg-green-600" : "bg-green-900"} p-3 rounded-xl items-center mb-4 ${!isValid || isSubmitting ? "opacity-50" : ""}`}
          disabled={!isValid || isSubmitting}
        >
          <ThemedText type={"defaultSemiBold"} style={{color: theme.onPrimary}}>
            {isSubmitting ? "Iniciando..." : "Iniciar Sesión"}
          </ThemedText>
        </Pressable>

        {/* Error Message */}
        {errors.root?.message && (
          <View
            style={tw`bg-red-900/30 p-3 rounded-xl mb-4 border border-red-500/30`}
          >
            <Text style={tw`text-red-400 text-center text-sm`}>
              {errors.root.message}
            </Text>
          </View>
        )}

        {/* Forgot Password Link */}
        <View style={tw`items-center mb-4`}>
          <TouchableOpacity
            onPress={() => router.push("/(auth)/reset-password" as any)}
            disabled={isSubmitting}
          >
            <Text style={tw`text-green-500 font-semibold text-sm`}>
              ¿Olvidaste tu contraseña?
            </Text>
          </TouchableOpacity>
        </View>

        {/* Register Link */}
        <View style={tw`items-center`}>
          <Text style={tw`text-gray-400 mb-1 text-sm`}>
            ¿No tienes una cuenta?
          </Text>
          <TouchableOpacity
            onPress={() => router.push("/(auth)/register")}
            disabled={isSubmitting}
          >
            <Text style={tw`text-green-500 font-semibold text-sm`}>
              Crear cuenta nueva
            </Text>
          </TouchableOpacity>
        </View>
      </View>
    </ThemedView>
  );
}
