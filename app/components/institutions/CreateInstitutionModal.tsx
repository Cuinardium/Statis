import React from "react";
import {
  View,
  KeyboardAvoidingView,
  Platform,
  Modal, useColorScheme, Pressable
} from "react-native";
import tw from "twrnc";
import CreateInstitutionForm from "@/components/institutions/CreateInstitutionForm";
import {ThemedView} from "@/components/shared/ThemedView";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {Colors} from "@/constants/Colors";
import {ThemedText} from "@/components/shared/ThemedText";

interface CreateInstitutionModalProps {
  visible: boolean;
  onClose: () => void;
  onSubmit: (name: string) => void;
  isLoading: boolean;
}

const CreateInstitutionModal: React.FC<CreateInstitutionModalProps> = ({
  visible,
  onClose,
  onSubmit,
  isLoading,
}) => {

  const colorScheme = useColorScheme()
  const theme = Colors[colorScheme ?? "dark"];

  return (
    <Modal
      visible={visible}
      animationType="slide"
      transparent={true} // by setting it to true the status bar remains the propper color
      onRequestClose={onClose}
    >
      <ThemedView style={tw`flex-1`}>
        <KeyboardAvoidingView
          style={tw`flex-1`}
          behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
          keyboardVerticalOffset={Platform.OS === 'ios' ? 40 : 0}
        >
          <View style={tw`flex-1 px-6 pt-6`}>
            <View style={tw`flex-row items-center justify-between mb-6`}>
              <View style={tw`flex-row items-center`}>
                <View style={[{backgroundColor: theme.greenChipBackground}, tw`p-2 rounded-lg mr-3`]}>
                  <IconSymbol name="building.2.fill" size={20} color={theme.primary} />
                </View>
                <ThemedText type={"headline_03"}>
                  Crear nueva institución
                </ThemedText>
              </View>
              <Pressable
                style={tw`p-2`}
                onPress={onClose}
              >
                <IconSymbol name="xmark" size={24} color={theme.icon} />
              </Pressable>
            </View>

            <CreateInstitutionForm
              onSubmit={onSubmit}
              isLoading={isLoading}
            />
          </View>
        </KeyboardAvoidingView>
      </ThemedView>
    </Modal>
  );
};

export default CreateInstitutionModal;
