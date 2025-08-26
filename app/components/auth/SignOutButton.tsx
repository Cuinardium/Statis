import React from "react";
import { TouchableOpacity, Alert } from "react-native";
import { useRouter } from "expo-router";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useAuth } from "@/providers/AuthProvider";

interface SignOutButtonProps {
  onSignOut?: () => void;
}

const SignOutButton: React.FC<SignOutButtonProps> = ({ onSignOut }) => {
  const router = useRouter();
  const { signOutUser } = useAuth();

  const handleSignOut = async () => {
    Alert.alert(
      "Cerrar Sesión",
      "¿Estás seguro de que quieres cerrar sesión?",
      [
        { text: "Cancelar", style: "cancel" },
        {
          text: "Cerrar Sesión",
          style: "destructive",
          onPress: async () => {
            try {
              await signOutUser();
              if (onSignOut) {
                onSignOut();
              } else {
                router.replace("/(auth)/login");
              }
            } catch (error) {
              Alert.alert("Error", "No se pudo cerrar sesión. Inténtalo de nuevo.");
            }
          },
        },
      ]
    );
  };

  return (
    <TouchableOpacity
      style={tw`p-2`}
      onPress={handleSignOut}
    >
      <MaterialIcons name="logout" size={24} color="#ef4444" />
    </TouchableOpacity>
  );
};

export default SignOutButton;