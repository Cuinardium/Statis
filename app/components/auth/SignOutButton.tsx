import React, { useState } from "react";
import { TouchableOpacity, Modal, View, Text } from "react-native";
import { useRouter } from "expo-router";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useAuth } from "@/providers/AuthProvider";
import Toast from 'react-native-toast-message';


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

  return (
    <>
      <TouchableOpacity
        style={tw`p-2`}
        onPress={handleSignOut}
      >
        <MaterialIcons name="logout" size={24} color="#ef4444" />
      </TouchableOpacity>
      <Modal
        visible={modalVisible}
        animationType="fade"
        transparent={true}
        onRequestClose={() => setModalVisible(false)}
      >
        <View style={tw`flex-1 bg-black/50 justify-center items-center`}>
          <View style={tw`bg-black p-6 rounded-lg mx-4 w-full max-w-sm`}>
            <View style={tw`flex-row items-center justify-between mb-4`}>
              <View style={tw`flex-row items-center`}>
                <View style={tw`bg-red-500/20 p-2 rounded-lg mr-3`}>
                  <MaterialIcons name="logout" size={20} color="#ef4444" />
                </View>
                <Text style={tw`text-white text-xl font-semibold`}>
                  Confirmar Cerrar Sesión
                </Text>
              </View>
              <TouchableOpacity
                style={tw`p-2`}
                onPress={() => setModalVisible(false)}
              >
                <MaterialIcons name="close" size={24} color="#9ca3af" />
              </TouchableOpacity>
            </View>
            <Text style={tw`text-white text-lg mb-6 text-center`}>
              ¿Estás seguro de que quieres cerrar sesión?
            </Text>
            <View style={tw`flex-row justify-center`}>
              <TouchableOpacity
                style={tw`bg-red-600 px-4 py-2 rounded-lg`}
                onPress={confirmSignOut}
              >
                <Text style={tw`text-white text-base`}>Cerrar Sesión</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </>
  );
};

export default SignOutButton;