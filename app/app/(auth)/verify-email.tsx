import React, { useState } from "react";
import { View, Text, TouchableOpacity, Alert } from "react-native";
import { useRouter } from "expo-router";
import tw from "twrnc";
import { useAuth } from "../../providers/AuthProvider";

export default function VerifyEmail() {
  const { user, sendVerificationEmail, refreshUser, isEmailVerified } = useAuth();
  const [loading, setLoading] = useState(false);
  const [checkingVerification, setCheckingVerification] = useState(false);
  const router = useRouter();

  const handleResendEmail = async () => {
    if (!user) return;

    setLoading(true);
    try {
      await sendVerificationEmail();
      Alert.alert(
        "Email enviado",
        "Revisa tu bandeja de entrada y carpeta de spam.",
      );
    } catch (error: any) {
      Alert.alert("Error", error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleCheckVerification = async () => {
    if (checkingVerification) return;

    setCheckingVerification(true);
    try {
      await refreshUser();

      if (isEmailVerified) {
        router.replace('/');
      } else {
        Alert.alert('No verificado', 'Tu email aún no ha sido verificado. Revisa tu correo.');
      }
    } catch (error) {
      Alert.alert('Error', 'No se pudo verificar el estado del email. Inténtalo de nuevo.');
    } finally {
      setCheckingVerification(false);
    }
  };

  return (
    <View style={tw`flex-1 justify-center px-6 bg-black`}>
      <Text style={tw`text-green-500 text-2xl font-bold text-center mb-6`}>
        Verifica tu email
      </Text>

      <Text style={tw`text-white text-center mb-6`}>
        Hemos enviado un enlace de verificación a {user?.email}. Haz clic en el
        enlace para verificar tu cuenta.
      </Text>

      <TouchableOpacity
        onPress={handleCheckVerification}
        style={tw`bg-green-600 py-3 rounded-lg mb-4`}
        disabled={checkingVerification}
      >
        <Text style={tw`text-black text-center font-semibold`}>
          {checkingVerification ? 'Verificando...' : 'Ya verifiqué mi email'}
        </Text>
      </TouchableOpacity>

      <TouchableOpacity
        onPress={handleResendEmail}
        style={tw`bg-gray-600 py-3 rounded-lg mb-4`}
        disabled={loading}
      >
        <Text style={tw`text-white text-center font-semibold`}>
          {loading ? "Enviando..." : "Reenviar email de verificación"}
        </Text>
      </TouchableOpacity>
    </View>
  );
}
