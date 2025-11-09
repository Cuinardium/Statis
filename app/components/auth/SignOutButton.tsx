import React, { useState } from "react";
import {TouchableOpacity, Modal, View, Text, Pressable, useColorScheme} from "react-native";
import { useRouter } from "expo-router";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useAuth } from "@/providers/AuthProvider";
import Toast from 'react-native-toast-message';
import theme from "tailwindcss/defaultTheme";
import {Colors} from "@/constants/Colors";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {ThemedModal} from "@/components/shared/ThemedModal";
import {ThemedText} from "@/components/shared/ThemedText";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";


interface SignOutButtonProps {
  onSignOut?: () => void;
}

const SignOutButton: React.FC<SignOutButtonProps> = ({ onSignOut }) => {
  const router = useRouter();
  const { signOutUser } = useAuth();
  const [modalVisible, setModalVisible] = useState(false);

  const handleSignOut = () => {
    setModalVisible(true);
  };

  const confirmSignOut = async () => {
    setModalVisible(false);
    try {
      await signOutUser();
      if (onSignOut) {
        onSignOut();
      } else {
        router.replace("/(auth)/login");
      }
    } catch {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: 'No se pudo cerrar sesión. Inténtalo de nuevo.',
      });
    }
  };

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

  return (
    <>
      <Pressable
        style={tw`p-2`}
        onPress={handleSignOut}
      >
        <IconSymbol name="iphone.and.arrow.right.outward" size={24} color={theme.delete} />
      </Pressable>
      <ThemedModal
          title={"Confirmar cerrar sesión"}
        visible={modalVisible}
        onRequestClose={() => setModalVisible(false)}
      >
            <ThemedText type={"body_01_sm"} style={tw`mb-4 text-center`}>
              ¿Estás seguro de que quieres cerrar sesión?
            </ThemedText>
            <View style={tw`flex-row justify-center`}>
              <StatisFilledTextButton
                  text={"Cerrar Sesión"}
                style={[{backgroundColor:theme.delete}, tw`px-6`]}
                onPress={confirmSignOut}
              />
            </View>
      </ThemedModal>
    </>
  );
};

export default SignOutButton;