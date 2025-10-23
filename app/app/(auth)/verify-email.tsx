import React, { useState } from "react";
import {View, useColorScheme} from "react-native";
import { useRouter } from "expo-router";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useAuth } from "../../providers/AuthProvider";
import SignOutButton from "@/components/auth/SignOutButton";
import Toast from "react-native-toast-message";
import ThemedButton from "@/components/shared/ThemedButton";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {ThemedView} from "@/components/shared/ThemedView";

export default function VerifyEmail() {
  const { user, sendVerificationEmail, refreshUser } =
    useAuth();
  const [resendingEmail, setResendingEmail] = useState(false);
  const [checkingVerification, setCheckingVerification] = useState(false);
  const [emailSent, setEmailSent] = useState(false);
  const router = useRouter();
  const colorScheme = useColorScheme()
  const theme = Colors[colorScheme ?? "dark"];

  const handleResendEmail = async () => {
    if (!user) return;

    setResendingEmail(true);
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
      setResendingEmail(false);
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
        router.replace("/welcome");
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
    <ThemedView style={tw`py-6`}>
      <View style={tw`items-end p-2`}>
        <SignOutButton />
      </View>

      <View style={tw`flex-1 justify-center px-6`}>
        {/* Mail Icon */}
        <View style={tw`items-center mb-8`}>
          <View
            style={[{backgroundColor: theme.greenChipBackground}, tw`w-24 h-24 rounded-full items-center justify-center mb-4`]}
          >
            <MaterialIcons name="email" size={48} color={theme.primary} />
          </View>

          {emailSent && (
            <View
              style={[{backgroundColor: theme.greenChipBackground}, tw`flex-row items-center px-3 py-1 rounded-full`]}
            >
              <MaterialIcons name="check-circle" size={16} color={theme.primary} />
              <ThemedText type={"body_01_sm"} style={[{color:theme.primary}, tw` ml-2`]}>
                Email enviado
              </ThemedText>
            </View>
          )}
        </View>

        {/* Title */}
        <ThemedText type={"title"} style={[{color: theme.primary}, tw`text-center mb-4`]}>
          Verifica tu email
        </ThemedText>

        {/* Subtitle */}
        <ThemedText type={"subtitle"} style={tw`text-center mb-2`}>
          Te hemos enviado un enlace de verificación
        </ThemedText>

        {/* Email display */}
        <ThemedCard style={tw`mb-4`}>
          <ThemedText type={"body_01_sm"} style={tw`text-center`}>
            {user?.email}
          </ThemedText>
          <ThemedText type={"body_02"} style={tw`text-center mt-1`}>
            Revisa tu bandeja de entrada y carpeta de spam
          </ThemedText>
        </ThemedCard>

        {/* Action Buttons */}
        <View>
          {/* Check Verification Button */}
          <ThemedButton
              onPress={handleCheckVerification}
              style={tw`flex-row items-center justify-center mb-4`}
              disabled={checkingVerification}
          >
            <MaterialIcons name={checkingVerification ? "refresh":"check-circle"} size={18} color={theme.onPrimary} />
            <ThemedText type={"button"} style={tw`ml-2`}>
              {checkingVerification
                  ? "Verificando..."
                  : "Ya verifiqué mi email"}
            </ThemedText>
          </ThemedButton>

          {/* Resend Email Button */}
          <ThemedButton
            onPress={handleResendEmail}
            style={
              [
                  {
                    backgroundColor: theme.inputBackground,
                    borderColor: theme.inputBorder
                  },
                tw`border-2 flex-row items-center justify-center`
              ]
          }
            disabled={resendingEmail}
          >
            <MaterialIcons name={resendingEmail ? "refresh":"email"} size={18} color={theme.onBackground} />
            <ThemedText type={"button"} style={[{color:theme.onBackground},tw`ml-2`]}>
              {resendingEmail ? "Enviando..." : "Reenviar email"}
            </ThemedText>
          </ThemedButton>
        </View>
      </View>
    </ThemedView>
  );
}
