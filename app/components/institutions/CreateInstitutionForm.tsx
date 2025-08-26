import React, { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  ActivityIndicator,
} from 'react-native';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';
import tw from 'twrnc';

interface CreateInstitutionFormProps {
  onSubmit: (institutionName: string) => void;
  onSuccess?: () => void;
  isLoading?: boolean;
  error?: string | null;
}

const CreateInstitutionForm: React.FC<CreateInstitutionFormProps> = ({
  onSubmit,
  onSuccess,
  isLoading = false,
  error = null,
}) => {
  const [institutionName, setInstitutionName] = useState('');
  const [validationError, setValidationError] = useState<string | null>(null);

  const validateInput = (name: string) => {
    if (!name.trim()) {
      setValidationError('El nombre de la institución no puede estar vacío');
      return false;
    }
    if (name.length > 100) {
      setValidationError('El nombre no debe exceder los 100 caracteres');
      return false;
    }
    setValidationError(null);
    return true;
  };

  const handleSubmit = () => {
    if (validateInput(institutionName)) {
      onSubmit(institutionName);
      // Note: Input clearing is now handled by onSuccess callback
      // which is called by the parent when the mutation succeeds
    }
  };

  return (
    <View style={tw`bg-gray-900/70 p-6 rounded-xl border border-green-500/30`}>
      <Text style={tw`text-white text-lg font-medium mb-6`}>
        ¿No encontraste tu institución? Créala aquí
      </Text>

      <View style={tw`mb-6`}>
        <Text style={tw`text-gray-300 mb-3 font-medium`}>
          Nombre de la Institución
        </Text>
        <TextInput
          style={tw`bg-gray-800 text-white p-4 rounded-lg border border-gray-600 text-base`}
          placeholder="Ingresa el nombre de tu institución"
          placeholderTextColor="#9ca3af"
          value={institutionName}
          onChangeText={(text) => {
            setInstitutionName(text);
            validateInput(text);
          }}
          maxLength={100}
        />
        {validationError && (
          <Text style={tw`text-red-400 mt-2 text-sm`}>{validationError}</Text>
        )}
      </View>

      <View style={tw`flex-row items-center justify-between mb-4`}>
        <Text style={tw`text-gray-500 text-sm`}>
          {institutionName.length}/100 caracteres
        </Text>
        <TouchableOpacity
          style={tw`flex-row items-center justify-center px-6 py-3 rounded-lg min-w-[120px] ${
            institutionName.trim() && !validationError
              ? 'bg-green-600'
              : 'bg-gray-700'
          }`}
          onPress={handleSubmit}
          disabled={!institutionName.trim() || !!validationError || isLoading}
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

      {error && (
        <View style={tw`bg-red-900/30 p-3 rounded-lg border border-red-500/30`}>
          <Text style={tw`text-red-400 text-sm`}>{error}</Text>
        </View>
      )}
    </View>
  );
};

export default CreateInstitutionForm;