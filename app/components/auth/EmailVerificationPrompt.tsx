import React, { useState } from 'react';
import { View, Text, TouchableOpacity, Alert } from 'react-native';
import tw from 'twrnc';
import Toast from 'react-native-toast-message';
import { useAuth } from '../../providers/AuthProvider';

interface EmailVerificationPromptProps {
  message?: string;
  showResendButton?: boolean;
}

export const EmailVerificationPrompt: React.FC<EmailVerificationPromptProps> = ({
  message = "Por favor verifica tu email para acceder a todas las funciones.",
  showResendButton = true,
}) => {
  const { user, sendVerificationEmail } = useAuth();
  const [loading, setLoading] = useState(false);

  const handleResendEmail = async () => {
    if (!user) return;

    setLoading(true);
    try {
      await sendVerificationEmail();
      Toast.show({
        type: 'success',
        text1: 'Email enviado',
        text2: 'Revisa tu bandeja de entrada y carpeta de spam.'
      });
    } catch (error: any) {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: error.message
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <View style={tw`bg-yellow-900 p-4 rounded-lg mb-4`}>
      <Text style={tw`text-yellow-100 text-center mb-2`}>
        {message}
      </Text>

      {showResendButton && (
        <TouchableOpacity
          onPress={handleResendEmail}
          style={tw`bg-yellow-600 py-2 px-4 rounded mt-2`}
          disabled={loading}
        >
          <Text style={tw`text-black text-center font-semibold`}>
            {loading ? 'Enviando...' : 'Reenviar verificación'}
          </Text>
        </TouchableOpacity>
      )}
    </View>
  );
};