import { useRegister } from "@/hooks/users.hooks";
import { RegistrationStorage } from "@/utils/registrationStorage";
import { useRouter } from "expo-router";
import React, { useState, useEffect } from "react";
import {KeyboardAvoidingView, Platform, ScrollView, Text, useColorScheme, View} from "react-native";
import { useAuth } from "@/providers/AuthProvider";
import RegisterForm, {
  RegisterFormFields,
} from "@/components/auth/RegisterForm";
import { convertDMYToISO } from "@/utils/dateUtils";
import tw from "twrnc";
import StatisTextButton from "@/components/buttons/StatisTextButton";
import {ThemedText} from "@/components/shared/ThemedText";
import {ThemedView} from "@/components/shared/ThemedView";
import {Colors} from "@/constants/Colors";

export default function Register() {
  const [loading, setLoading] = useState(false);
  const router = useRouter();
  const { registerUser } = useAuth();
  const { mutateAsync: register } = useRegister();

  const [firebaseError, setFirebaseError] = useState<string | null>(null);
  const [apiWarning, setApiWarning] = useState<string | null>(null);

  // Auto-clear error after 6 seconds
  useEffect(() => {
    if (firebaseError) {
      const timeout = setTimeout(() => {
        setFirebaseError(null);
      }, 6000); // 6 seconds

      return () => clearTimeout(timeout);
    }
  }, [firebaseError]);

  const handleRegister = async (data: RegisterFormFields) => {
    setLoading(true);
    setFirebaseError(null);
    setApiWarning(null);

    try {
      // Convert birthDate from DD/MM/YYYY to ISO format (YYYY-MM-DD) for backend
      const isoBirthDate = convertDMYToISO(data.birthDate);
      if (!isoBirthDate) {
        throw new Error("Fecha de nacimiento inválida");
      }
      // Cache registration data before Firebase call
      await RegistrationStorage.cacheRegistrationData({ name: data.name, birthDate: isoBirthDate });

      // Step 1: Firebase registration
      try {
        await registerUser(data.email, data.password, data.name);
      } catch (firebaseErr: any) {
        setFirebaseError(firebaseErr.message || "No se pudo crear la cuenta. Verifica tu correo y contraseña.");
        setLoading(false);
        return;
      }

      // Step 2: API registration
      try {
        await register({ name: data.name, birthDate: isoBirthDate });
        // Clear cached data on success
        await RegistrationStorage.clearCachedData();
        router.replace("/(auth)/verify-email");
      } catch (apiErr: any) {
        setApiWarning("Tu cuenta fue creada, pero hubo un problema configurando tu perfil. Por favor verifica tu correo. Intentaremos recuperarlo automáticamente.");
        router.replace("/(auth)/verify-email");
      }
    } catch (error: any) {
      setFirebaseError(error.message || "Error al crear la cuenta. Inténtalo de nuevo.");
    } finally {
      setLoading(false);
    }
  };


  const handleNavigateToLogin = () => {
    router.replace("/(auth)/login");
  };
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

  return (
      <KeyboardAvoidingView behavior="padding" style={[{backgroundColor: theme.background}, tw`flex-1`]} keyboardVerticalOffset={Platform.OS === "ios" ? 0 : 20}>
    <ThemedView style={tw`flex-1 justify-center px-6`}>
    <ScrollView
        contentContainerStyle={tw`flex-1 justify-center py-12`}
        keyboardShouldPersistTaps="handled"
        showsVerticalScrollIndicator={false}
        bounces={false}
    >
      <View>
        {/* Header */}
        <View style={tw`items-center mb-8`}>
          <ThemedText type={"title"} style={tw`mb-2`}>
            Crear Cuenta
          </ThemedText>
          <ThemedText type={"body_02"}>
            Regístrate para comenzar tu experiencia
          </ThemedText>
        </View>

        <RegisterForm
          loading={loading}
          onSubmit={handleRegister}
        />

        {/* Firebase Error Message */}
        {firebaseError && (
          <View style={tw`bg-red-900/30 p-3 rounded-xl mt-6 mb-4 border border-red-500/30`}>
            <Text style={tw`text-red-400 text-center text-sm`}>{firebaseError}</Text>
          </View>
        )}

        {/* API Warning Message */}
        {apiWarning && (
          <View style={tw`bg-yellow-900/30 p-3 rounded-xl mt-6 mb-4 border border-yellow-500/30`}>
            <Text style={tw`text-yellow-400 text-center text-sm`}>{apiWarning}</Text>
          </View>
        )}

        {/* Login Link */}
        <View style={tw`items-center mt-8`}>
          <ThemedText type={"body_02"} style={tw`mb-2`}>¿Ya tienes una cuenta?</ThemedText>
          <StatisTextButton
              text={"Iniciar sesión"}
              onPress={handleNavigateToLogin}
          />
        </View>
      </View>
    </ScrollView>
    </ThemedView>
      </KeyboardAvoidingView>
  );
}
