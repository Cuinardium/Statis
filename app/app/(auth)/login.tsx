import { useRouter } from "expo-router";
import React, { useCallback } from "react";
import { Alert, Text, TextInput, TouchableOpacity, View } from "react-native";
import tw from "twrnc";
import { useAuth } from "@/providers/AuthProvider";
import { authErrorEs } from "@/utils/authErrors";


export default function Login() {
  const router = useRouter();
  const { loginUser } = useAuth();

  const [email, setEmail] = React.useState("");
  const [password, setPassword] = React.useState("");
  const [error, setError] = React.useState("");
  const [isSubmitting, setIsSubmitting] = React.useState(false);

  const onSubmit = useCallback(async () => {
    setError("");
    setIsSubmitting(true);
    try {
      await loginUser(email.trim(), password.trim());
      router.replace("/(main)/(tabs)");
    } catch (e: any) {
      const msg = e?.message ?? "No se pudo iniciar sesión. Intentá de nuevo.";
      setError(msg);
    } finally {
      setIsSubmitting(false);
    }
  }, [loginUser, router, email, password]);

  return (
    <View style={tw`flex-1 justify-center px-6 bg-black`}>
      <Text style={tw`text-green-500 text-2xl font-bold text-center mb-6`}>
        Iniciar sesión
      </Text>

      {/* Email */}
      <TextInput
        placeholder="Correo electrónico"
        placeholderTextColor="#9ca3af"
        value={email}
        onChangeText={setEmail}
        autoCapitalize="none"
        autoComplete="email"
        keyboardType="email-address"
        editable={!isSubmitting}
        returnKeyType="next"
        style={tw`bg-white text-black rounded-lg px-4 py-3 mb-2 ${isSubmitting ? "opacity-70" : ""}`}
      />

      {/* Password */}
      <TextInput
        placeholder="Contraseña"
        placeholderTextColor="#9ca3af"
        value={password}
        onChangeText={setPassword}
        secureTextEntry
        autoComplete="password"
        editable={!isSubmitting}
        returnKeyType="go"
        onSubmitEditing={onSubmit}
        style={tw`bg-white text-black rounded-lg px-4 py-3 mb-2 ${isSubmitting ? "opacity-70" : ""}`}
      />

      {/* Error del servidor (Firebase) */}
      {error ? (
        <Text style={tw`text-red-400 mb-4`}>
          {error}
        </Text>
      ) : (
        <Text style={tw`mb-4`}>{/* separador visual */}</Text>
      )}

      {/* Submit */}
      <TouchableOpacity
        onPress={onSubmit}
        style={tw`${!isSubmitting ? "bg-green-600" : "bg-green-900"} py-3 rounded-lg mb-4`}
        disabled={isSubmitting}
      >
        <Text style={tw`text-black text-center font-semibold`}>
          {isSubmitting ? "Iniciando..." : "Iniciar sesión"}
        </Text>
      </TouchableOpacity>

      <TouchableOpacity
        onPress={() => router.push("/(auth)/register")}
        disabled={isSubmitting}
      >
        <Text style={tw`text-green-500 text-center underline`}>
          ¿No tienes una cuenta? Regístrate
        </Text>
      </TouchableOpacity>
    </View>
  );
}
