import React from "react";
import {
  View,
  Text,
  KeyboardAvoidingView,
  Platform,
  TouchableOpacity,
  Modal
} from "react-native";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import CreateInstitutionForm from "@/components/institutions/CreateInstitutionForm";
import { SafeAreaView } from "react-native-safe-area-context";

interface CreateInstitutionModalProps {
  visible: boolean;
  onClose: () => void;
  onSubmit: (name: string) => void;
  onSuccess?: () => void;
  isLoading: boolean;
  error: string | null;
}

const CreateInstitutionModal: React.FC<CreateInstitutionModalProps> = ({
  visible,
  onClose,
  onSubmit,
  onSuccess,
  isLoading,
  error,
}) => {
  return (
    <Modal
      visible={visible}
      animationType="slide"
      transparent={false}
      onRequestClose={onClose}
    >
      <SafeAreaView style={tw`flex-1 bg-black`}>
        <KeyboardAvoidingView
          style={tw`flex-1`}
          behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
          keyboardVerticalOffset={Platform.OS === 'ios' ? 40 : 0}
        >
          <View style={tw`flex-1 px-6 pt-6`}>
            <View style={tw`flex-row items-center justify-between mb-6`}>
              <View style={tw`flex-row items-center`}>
                <View style={tw`bg-green-500/20 p-2 rounded-lg mr-3`}>
                  <MaterialIcons name="business" size={20} color="#22c55e" />
                </View>
                <Text style={tw`text-white text-xl font-semibold`}>
                  Crear Nueva Institución
                </Text>
              </View>
              <TouchableOpacity
                style={tw`p-2`}
                onPress={onClose}
              >
                <MaterialIcons name="close" size={24} color="#9ca3af" />
              </TouchableOpacity>
            </View>

            <CreateInstitutionForm
              onSubmit={onSubmit}
              onSuccess={onSuccess}
              isLoading={isLoading}
              error={error}
            />
          </View>
        </KeyboardAvoidingView>
      </SafeAreaView>
    </Modal>
  );
};

export default CreateInstitutionModal;
