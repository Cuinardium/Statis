import React from "react";
import { View, Text, TouchableOpacity, ActivityIndicator } from "react-native";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import {
  createInstitutionRequestSchema,
  type CreateInstitutionRequest,
} from "../../api/schemas/institution.schemas";
import Input from "../ui/Input";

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
    <View style={tw`bg-gray-900/70 p-6 rounded-xl border border-green-500/30`}>
      <Text style={tw`text-white text-lg font-medium mb-6`}>
        Crea tu institución aquí
      </Text>

      <View style={tw`mb-6`}>
        <Text style={tw`text-gray-300 mb-3 font-medium`}>
          Nombre de la Institución
        </Text>
        <Controller
          control={control}
          name="name"
          render={({ field: { onChange, onBlur, value } }) => (
            <>
              <Input
                icon="home"
                placeholder="Nombre"
                placeholderTextColor="#9ca3af"
                value={value}
                onChangeText={onChange}
                onBlur={onBlur}
                maxLength={100}
              />
              <Text style={tw`text-red-400 mt-2 text-sm h-5`}>
                {errors.name?.message || ""}
              </Text>
            </>
          )}
        />
      </View>

      <View style={tw`items-end`}>
        <TouchableOpacity
          style={tw`flex-row justify-center ${!isSubmitting && isValid ? "bg-green-600" : "bg-green-900"} p-4 rounded-xl items-center ${!isValid || isSubmitting ? "opacity-50" : ""}`}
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
        </TouchableOpacity>
      </View>
    </View>
  );
};

export default CreateInstitutionForm;
