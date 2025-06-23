import { useRouter } from 'expo-router';
import { signInWithEmailAndPassword } from 'firebase/auth';
import { useState } from 'react';
import { Alert, Text, TextInput, TouchableOpacity, View } from 'react-native';
import tw from 'twrnc';
import { auth } from '../../firebase.config';

export default function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const router = useRouter();

  const handleLogin = async () => {
    if (!email || !password) {
      Alert.alert('Error', 'Por favor completa todos los campos.');
      return;
    }

    setLoading(true);

    try {
      await signInWithEmailAndPassword(auth, email, password);
      router.replace('/(tabs)');
    } catch (error: any) {
      console.error('Error de inicio de sesión:', error);
      Alert.alert('Inicio de sesión fallido', error.message);
    } finally {
      setLoading(false);
    }
  };

  const goToRegister = () => {
    router.push('/(auth)/register');
  };

  return (
    <View style={tw`flex-1 justify-center px-6 bg-black`}>
      <Text style={tw`text-green-500 text-2xl font-bold text-center mb-6`}>Iniciar sesión</Text>

      <TextInput
        placeholder="Correo electrónico"
        placeholderTextColor="#9ca3af"
        value={email}
        onChangeText={setEmail}
        autoCapitalize="none"
        keyboardType="email-address"
        style={tw`bg-white text-black rounded-lg px-4 py-3 mb-4`}
      />

      <TextInput
        placeholder="Contraseña"
        placeholderTextColor="#9ca3af"
        value={password}
        onChangeText={setPassword}
        secureTextEntry
        style={tw`bg-white text-black rounded-lg px-4 py-3 mb-6`}
      />

      <TouchableOpacity
        onPress={handleLogin}
        style={tw`bg-green-600 py-3 rounded-lg mb-4`}
        disabled={loading}
      >
        <Text style={tw`text-black text-center font-semibold`}>
          {loading ? 'Iniciando...' : 'Iniciar sesión'}
        </Text>
      </TouchableOpacity>

      <TouchableOpacity onPress={goToRegister}>
        <Text style={tw`text-green-500 text-center underline`}>
          ¿No tienes una cuenta? Regístrate
        </Text>
      </TouchableOpacity>
    </View>
  );
}
