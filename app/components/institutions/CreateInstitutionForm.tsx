import React from "react";
import { View, Text, ActivityIndicator } from "react-native";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import {
  createInstitutionRequestSchema,
  type CreateInstitutionRequest,
} from "../../api/schemas/institution.schemas";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {ThemedText} from "@/components/shared/ThemedText";
import ThemedTextInput from "@/components/shared/ThemedTextInput";
import ThemedButton from "@/components/shared/ThemedButton";

interface CreateInstitutionFormProps {
  onSubmit: (institutionName: string) => void;
  isLoading?: boolean;
}

const CreateInstitutionForm: React.FC<CreateInstitutionFormProps> = ({
  onSubmit,
  isLoading = false,
}) => {
  const {
    control,
    handleSubmit,
    formState: { errors, isValid, isSubmitting },
  } = useForm<CreateInstitutionRequest>({
    resolver: zodResolver(createInstitutionRequestSchema),
    mode: "onChange",
  });

  const onFormSubmit = (data: CreateInstitutionRequest) => {
    onSubmit(data.name);
  };

  return (
    <ThemedCard style={tw`p-6`}>
      <View style={tw`mb-2`}>
        <Controller
          control={control}
          name="name"
          render={({ field: { onChange, onBlur, value } }) => (
            <>
              <ThemedTextInput
                leftIcon="home"
                label={"Nombre de la institución"}
                placeholder="Nombre"
                value={value}
                onChangeText={onChange}
                onBlur={onBlur}
                maxLength={100}
              />
              <ThemedText type={"error"} style={tw`mt-2 h-5`}>
                {errors.name?.message || ""}
              </ThemedText>
            </>
          )}
        />
      </View>

      <View style={tw`items-end`}>
        <ThemedButton
          style={tw`flex-row justify-center p-4 rounded-xl items-center`}
          onPress={handleSubmit(onFormSubmit)}
          disabled={!isValid || isSubmitting}
        >
          {isLoading ? (
            <ActivityIndicator size="small" color="#fff" />
          ) : (
            <>
              <MaterialIcons name="add" size={18} color="#fff" />
              <Text style={tw`text-white ml-2 font-medium`}>Crear</Text>
            </>
          )}
        </ThemedButton>
      </View>
    </ThemedCard>
  );
};

export default CreateInstitutionForm;
