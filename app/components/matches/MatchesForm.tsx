import React from "react";
import {View, Text, ActivityIndicator, Pressable} from "react-native";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import tw from "twrnc";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import {
    createMatchRequestSchema,
    type CreateMatchRequest,
} from "../../api/schemas/match.schemas";
import Input from "../ui/Input";
import DatePickerInput from "@/components/ui/DatePickerInput";

interface CreateMatchFormProps {
    onSubmit: (opponent: string, dateTime: string, location: string) => void;
    isLoading?: boolean;
}

const CreateMatchForm: React.FC<CreateMatchFormProps> = ({
                                                                         onSubmit,
                                                                         isLoading = false,
                                                                     }) => {
    const {
        control,
        handleSubmit,
        formState: { errors, isValid, isSubmitting },
    } = useForm<CreateMatchRequest>({
        resolver: zodResolver(createMatchRequestSchema),
        mode: "onChange",
    });

    const onFormSubmit = (data: CreateMatchRequest) => {
        onSubmit(data.opponent, data.datetime, data.location);
    };


    return (
        <View style={tw`bg-gray-900/70 p-6 rounded-xl border border-green-500/30`}>
            <Text style={tw`text-white text-lg font-medium mb-6`}>
                Crear partido
            </Text>

            <View style={tw`mb-6`}>
                <Text style={tw`text-gray-300 mb-3 font-medium`}>
                    Nombre de la Institución
                </Text>
                <Controller
                    control={control}
                    name="opponent"
                    render={({ field: { onChange, onBlur, value } }) => (
                        <>
                            <Input
                                icon="home"
                                placeholder="Oponente"
                                placeholderTextColor="#9ca3af"
                                value={value}
                                onChangeText={onChange}
                                onBlur={onBlur}
                                maxLength={100}
                            />
                            <Text style={tw`text-red-400 mt-2 text-sm h-5`}>
                                {errors.opponent?.message || ""}
                            </Text>
                        </>
                    )}
                />
            </View>

            <View style={tw`mb-6`}>
                <Text style={tw`text-gray-300 mb-3 font-medium`}>
                    Nombre de la Institución
                </Text>
                <Controller
                    control={control}
                    name="opponent"
                    render={({ field: { onChange, onBlur, value } }) => (
                        <>
                            <Input
                                icon="home"
                                placeholder="Oponente"
                                placeholderTextColor="#9ca3af"
                                value={value}
                                onChangeText={onChange}
                                onBlur={onBlur}
                                maxLength={100}
                            />
                            <Text style={tw`text-red-400 mt-2 text-sm h-5`}>
                                {errors.opponent?.message || ""}
                            </Text>
                        </>
                    )}
                />
            </View>

            <View style={tw`mb-6`}>
                <Text style={tw`text-gray-300 mb-3 font-medium`}>
                    Nombre de la Institución
                </Text>
                <Controller
                    control={control}
                    name="datetime"
                    render={({ field: { onChange, value } }) => (
                        <>
                            <DatePickerInput
                                placeholder="Selecciona la fecha del partido"
                                value={value}
                                onChange={onChange}
                                error={errors.datetime?.message}
                            />
                        </>
                    )}
                />

            </View>

            <View style={tw`mb-6`}>
                <Text style={tw`text-gray-300 mb-3 font-medium`}>
                    Nombre de la Institución
                </Text>
                <Controller
                    control={control}
                    name="location"
                    render={({ field: { onChange, onBlur, value } }) => (
                        <>
                            <Input
                                icon="home"
                                placeholder="Ubicación"
                                placeholderTextColor="#9ca3af"
                                value={value}
                                onChangeText={onChange}
                                onBlur={onBlur}
                                maxLength={100}
                            />
                            <Text style={tw`text-red-400 mt-2 text-sm h-5`}>
                                {errors.location?.message || ""}
                            </Text>
                        </>
                    )}
                />
            </View>

            <View style={tw`items-end`}>
                <Pressable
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
                </Pressable>
            </View>
        </View>
    );
};

export default CreateMatchForm;
