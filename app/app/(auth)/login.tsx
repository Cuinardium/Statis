import { useRouter } from "expo-router";
 import React from "react";
 import {
   Text,
   TouchableOpacity,
   View,
   ScrollView,
 } from "react-native";
 import { useForm, Controller } from "react-hook-form";
 import { zodResolver } from "@hookform/resolvers/zod";
 import { z } from "zod";
 import MaterialIcons from "@expo/vector-icons/MaterialIcons";
 import tw from "twrnc";
 import { useAuth } from "@/providers/AuthProvider";
import { emailSchema } from "@/api/schemas/common.schemas";
import Input from "@/components/ui/Input";

 // Zod validation schema
 const loginSchema = z.object({
   email: emailSchema,
   password: z
     .string()
     .min(1, "Por favor, ingresa tu contraseña"),
 });

 type LoginFormData = z.infer<typeof loginSchema>;

 export default function Login() {
   const router = useRouter();
   const { loginUser } = useAuth();

    // React Hook Form setup
    const {
      control,
      handleSubmit,
      formState: { errors, isSubmitting, isValid },
      setError,
      clearErrors,
      setValue,
    } = useForm<LoginFormData>({
     resolver: zodResolver(loginSchema),
     defaultValues: {
       email: "",
       password: "",
     },
   });

   const [showPassword, setShowPassword] = React.useState(false);

   // Form submission handler
   const onSubmit = async (data: LoginFormData) => {
     clearErrors();
     try {
       await loginUser(data.email.trim(), data.password.trim());
       router.replace("/(main)/(tabs)");
      } catch (e: any) {
        const msg = e?.message ?? "No se pudo iniciar sesión. Intentá de nuevo.";
        setError("root", { message: msg });
        setValue("email", ""); // Clear email field
        setValue("password", ""); // Clear password field
      }
   };

  return (
    <ScrollView
      contentContainerStyle={tw`flex-grow justify-center bg-black min-h-full`}
      keyboardShouldPersistTaps="handled"
    >
      {/* Header */}
      <View style={tw`pb-6 px-6`}>
        <View style={tw`items-center mb-6`}>
          <View style={tw`bg-green-500/20 p-3 rounded-full mb-3`}>
            <MaterialIcons name="login" size={40} color="#22c55e" />
          </View>
          <Text style={tw`text-white text-2xl font-bold mb-2`}>
            Iniciar Sesión
          </Text>
          <Text style={tw`text-gray-300 text-center text-sm`}>
            Ingresa tus credenciales para continuar
          </Text>
        </View>
      </View>

      {/* Form */}
      <View style={tw`px-6`}>
        {/* Email Input */}
        <Text style={tw`text-white text-sm font-medium mb-1`}>Correo Electrónico</Text>
        <Controller
          control={control}
          name="email"
          render={({ field: { onChange, onBlur, value } }) => (
            <Input
              icon="email"
              value={value}
              onChangeText={onChange}
              placeholder="tu@email.com"
              keyboardType="email-address"
              autoCapitalize="none"
              autoCorrect={false}
              editable={!isSubmitting}
              returnKeyType="next"
            />
          )}
        />
        {errors.email && (
          <Text style={tw`text-red-400 text-sm mt-1`}>{errors.email.message}</Text>
        )}
        <View style={tw`mb-3`} />

        {/* Password Input */}
        <Text style={tw`text-white text-sm font-medium mb-1`}>Contraseña</Text>
        <Controller
          control={control}
          name="password"
          render={({ field: { onChange, onBlur, value } }) => (
            <Input
              icon="lock"
              value={value}
              onChangeText={onChange}
              placeholder="Ingresa tu contraseña"
              secureTextEntry={!showPassword}
              autoCapitalize="none"
              autoCorrect={false}
              editable={!isSubmitting}
              returnKeyType="go"
              onSubmitEditing={handleSubmit(onSubmit)}
              rightElement={
                <TouchableOpacity
                  onPress={() => setShowPassword(!showPassword)}
                  style={tw`ml-2`}
                  disabled={isSubmitting}
                >
                  <MaterialIcons
                    name={showPassword ? "visibility-off" : "visibility"}
                    size={18}
                    color="#9ca3af"
                  />
                </TouchableOpacity>
              }
            />
          )}
        />
        {errors.password && (
          <Text style={tw`text-red-400 text-sm mt-1`}>{errors.password.message}</Text>
        )}
        <View style={tw`mb-4`} />

        {/* Login Button */}
        <TouchableOpacity
          onPress={handleSubmit(onSubmit)}
          style={tw`${!isSubmitting && isValid ? "bg-green-600" : "bg-green-900"} p-3 rounded-xl items-center mb-4 ${(!isValid || isSubmitting) ? "opacity-50" : ""}`}
          disabled={!isValid || isSubmitting}
        >
          <Text style={tw`text-white font-semibold text-base`}>
            {isSubmitting ? "Iniciando..." : "Iniciar Sesión"}
          </Text>
        </TouchableOpacity>

        {/* Error Message - positioned between button and register link */}
        {errors.root?.message && (
          <View style={tw`bg-red-900/30 p-3 rounded-xl mb-4 border border-red-500/30`}>
            <Text style={tw`text-red-400 text-center text-sm`}>{errors.root.message}</Text>
          </View>
        )}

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
    </ScrollView>
  );
}
