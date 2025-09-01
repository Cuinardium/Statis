import { useRegister } from "@/hooks/users.hooks";
import { useRouter } from "expo-router";
import React, { useState, useEffect } from "react";
import { TouchableOpacity, Text, View } from "react-native";
import { useAuth } from "@/providers/AuthProvider";
import RegisterForm, {
  RegisterFormFields,
} from "@/components/auth/RegisterForm";
import { convertDMYToISO } from "@/utils/dateUtils";
import tw from "twrnc";

export default function Register() {
  const [loading, setLoading] = useState(false);
  const router = useRouter();
  const { registerUser } = useAuth();
  const { mutateAsync: register } = useRegister();

  const [firebaseError, setFirebaseError] = useState<string | null>(null);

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
    try {
      await registerUser(data.email, data.password, data.name);
      
      // Convert birthDate from DD/MM/YYYY to ISO format (YYYY-MM-DD) for backend
      const isoBirthDate = convertDMYToISO(data.birthDate);
      if (!isoBirthDate) {
        throw new Error("Fecha de nacimiento inválida");
      }
      
      await register({ name: data.name, birthDate: isoBirthDate });
      router.replace("/(auth)/verify-email");
    } catch (error: any) {
      const errorMessage = error.message || "Error al crear la cuenta. Inténtalo de nuevo.";
      setFirebaseError(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const handleNavigateToLogin = () => {
    router.replace("/(auth)/login");
  };

  return (
    <View style={tw`flex-1 bg-black justify-center px-6`}>
      <View style={tw`w-full max-w-md mx-auto`}>
        {/* Header */}
        <View style={tw`items-center mb-8`}>
          <Text style={tw`text-white text-3xl font-bold mb-2`}>
            Crear Cuenta
          </Text>
          <Text style={tw`text-gray-300 text-center`}>
            Regístrate para comenzar tu experiencia
          </Text>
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

        {/* Login Link */}
        <View style={tw`items-center mt-8`}>
          <Text style={tw`text-gray-400 mb-2`}>¿Ya tienes una cuenta?</Text>
          <TouchableOpacity onPress={handleNavigateToLogin}>
            <Text style={tw`text-green-500 font-semibold`}>Iniciar sesión</Text>
          </TouchableOpacity>
        </View>
      </View>
    </View>
  );
}
