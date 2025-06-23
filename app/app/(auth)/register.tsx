import { useRegister } from '@/hooks/users.hooks';
import { useRouter } from 'expo-router';
import { createUserWithEmailAndPassword, updateProfile } from 'firebase/auth';
import { useState } from 'react';
import { Alert, Text, TextInput, TouchableOpacity, View } from 'react-native';
import tw from 'twrnc';
import { auth } from '../../firebase.config';

export default function Register() {
  const [email, setEmail] = useState('');
  const [name, setName] = useState('');
  const [birthDate, setBirthdate] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const router = useRouter();
  const { mutateAsync: register } = useRegister(); 

  const handleRegister = async () => {
    if (!email || !name || !birthDate || !password) {
      Alert.alert('Error', 'Por favor completa todos los campos.');
      return;
    }

    setLoading(true);

    try {
      const userCredential = await createUserWithEmailAndPassword(auth, email, password);
      await updateProfile(userCredential.user, {
        displayName: name,
      });

      const user = await register({ name, birthDate });
      console.log(user);

      Alert.alert('Éxito', '¡Cuenta creada correctamente!');
      router.replace('/');
    } catch (error: any) {
      console.error('Error al registrar:', error);
      Alert.alert('Error', error.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <View style={tw`flex-1 justify-center px-6 bg-black`}>
      <Text style={tw`text-green-500 text-2xl font-bold text-center mb-6`}>Crear una cuenta</Text>

      <TextInput
        placeholder="Nombre completo"
        placeholderTextColor="#9ca3af"
        value={name}
        onChangeText={setName}
        style={tw`bg-white text-black rounded-lg px-4 py-3 mb-4`}
      />

      <TextInput
        placeholder="Fecha de nacimiento (AAAA-MM-DD)"
        placeholderTextColor="#9ca3af"
        value={birthDate}
        onChangeText={setBirthdate}
        style={tw`bg-white text-black rounded-lg px-4 py-3 mb-4`}
      />

      <TextInput
        placeholder="Correo electrónico"
        placeholderTextColor="#9ca3af"
        value={email}
        onChangeText={setEmail}
        keyboardType="email-address"
        autoCapitalize="none"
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
        onPress={handleRegister}
        style={tw`bg-green-600 py-3 rounded-lg`}
        disabled={loading}
      >
        <Text style={tw`text-black text-center font-semibold`}>
          {loading ? 'Registrando...' : 'Registrarse'}
        </Text>
      </TouchableOpacity>

      <TouchableOpacity onPress={() => router.replace('/(auth)')}>
        <Text style={tw`text-green-500 text-center underline mt-4`}>
          ¿Ya tienes una cuenta? Inicia sesión
        </Text>
      </TouchableOpacity>
    </View>
  );
}
