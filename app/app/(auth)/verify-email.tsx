import React, { useState } from "react";
import { View, Text, TouchableOpacity } from "react-native";
import { useRouter } from "expo-router";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useAuth } from "../../providers/AuthProvider";
import SignOutButton from "@/components/auth/SignOutButton";
import Toast from "react-native-toast-message";
import { SafeAreaView } from "react-native-safe-area-context";

export default function VerifyEmail() {
  const { user, sendVerificationEmail, refreshUser, isEmailVerified } =
    useAuth();
  const [loading, setLoading] = useState(false);
  const [checkingVerification, setCheckingVerification] = useState(false);
  const [emailSent, setEmailSent] = useState(false);
  const router = useRouter();

  const handleResendEmail = async () => {
    if (!user) return;

    setLoading(true);
    try {
      await sendVerificationEmail();
      setEmailSent(true);
      Toast.show({
        type: "success",
        text1: "Email enviado",
        text2: "Revisa tu bandeja de entrada y carpeta de spam.",
      });
    } catch (error: any) {
      if (error.message.includes("too many requests")) {
        Toast.show({
          type: "error",
          text1: "Demasiadas solicitudes",
          text2: "Inténtalo de nuevo más tarde.",
        });
      } else {
        Toast.show({
          type: "error",
          text1: "Error",
          text2: error.message || "No se pudo enviar el email",
        });
      }
    } finally {
      setLoading(false);
    }
  };

  const handleCheckVerification = async () => {
    if (checkingVerification) return;

    setCheckingVerification(true);
    try {
      const refreshed = await refreshUser();

      const verified = refreshed?.emailVerified ?? false;

      if (verified) {
        Toast.show({
          type: "success",
          text1: "Verificado",
          text2: "Tu email ha sido verificado exitosamente.",
        });
        router.replace("/(main)/(tabs)");
      } else {
        Toast.show({
          type: "info",
          text1: "No verificado",
          text2: "Tu email aún no ha sido verificado. Revisa tu correo.",
        });
      }
    } catch (error) {
      Toast.show({
        type: "error",
        text1: "Error",
        text2: "No se pudo verificar el estado del email. Inténtalo de nuevo.",
      });
    } finally {
      setCheckingVerification(false);
    }
  };

  return (
    <SafeAreaView style={tw`flex-1 bg-black`}>
      <View style={tw`items-end p-2`}>
        <SignOutButton />
      </View>

      <View style={tw`flex-1 justify-center px-6 relative`}>
        {/* Mail Icon */}
        <View style={tw`items-center mb-8`}>
          <View
            style={tw`w-24 h-24 bg-green-500/20 rounded-full items-center justify-center mb-4`}
          >
            <MaterialIcons name="email" size={48} color="#22c55e" />
          </View>

          {emailSent && (
            <View
              style={tw`flex-row items-center bg-green-500/20 px-3 py-1 rounded-full`}
            >
              <MaterialIcons name="check-circle" size={16} color="#22c55e" />
              <Text style={tw`text-green-500 text-sm ml-2 font-medium`}>
                Email enviado
              </Text>
            </View>
          )}
        </View>

        {/* Title */}
        <Text style={tw`text-green-500 text-3xl font-bold text-center mb-4`}>
          Verifica tu email
        </Text>

        {/* Subtitle */}
        <Text style={tw`text-gray-300 text-lg text-center mb-2`}>
          Te hemos enviado un enlace de verificación
        </Text>

        {/* Email display */}
        <View style={tw`bg-gray-900 rounded-xl p-4 mb-8`}>
          <Text style={tw`text-white text-center font-medium`}>
            {user?.email}
          </Text>
          <Text style={tw`text-gray-400 text-sm text-center mt-1`}>
            Revisa tu bandeja de entrada y carpeta de spam
          </Text>
        </View>

        {/* Action Buttons */}
        <View>
          {/* Check Verification Button */}
          <TouchableOpacity
            onPress={handleCheckVerification}
            style={tw`py-3 rounded-xl flex-row items-center justify-center mb-4 ${checkingVerification ? "bg-green-600/50" : "bg-green-600"}`}
            disabled={checkingVerification}
          >
            {checkingVerification ? (
              <MaterialIcons name="refresh" size={18} color="#000" />
            ) : (
              <MaterialIcons name="check-circle" size={18} color="#000" />
            )}
            <Text style={tw`text-black text-base font-bold ml-2`}>
              {checkingVerification
                ? "Verificando..."
                : "Ya verifiqué mi email"}
            </Text>
          </TouchableOpacity>

          {/* Resend Email Button */}
          <TouchableOpacity
            onPress={handleResendEmail}
            style={tw`py-3 rounded-xl border-2 border-gray-600 flex-row items-center justify-center ${loading ? "bg-gray-800" : "bg-transparent"}`}
            disabled={loading}
          >
            {loading ? (
              <MaterialIcons name="refresh" size={18} color="#9ca3af" />
            ) : (
              <MaterialIcons name="email" size={18} color="#9ca3af" />
            )}
            <Text style={tw`text-gray-300 text-base font-semibold ml-2`}>
              {loading ? "Enviando..." : "Reenviar email"}
            </Text>
          </TouchableOpacity>
        </View>
      </View>
    </SafeAreaView>
  );
}
