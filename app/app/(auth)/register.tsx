import { useState } from 'react';
import { View, Text, TextInput, Button, Alert, TouchableOpacity } from 'react-native';
import { createUserWithEmailAndPassword, updateProfile } from 'firebase/auth';
import { auth } from '../../firebase.config'; 
import { useRouter } from 'expo-router';
import tw from 'twrnc';
import { useRegister } from '@/hooks/users.hooks';

export default function Register() {
  const [email, setEmail] = useState('');
  const [name, setName] = useState('');
  const [birthdate, setBirthdate] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const router = useRouter();
  const { mutate: register } = useRegister(); 

  const handleRegister = async () => {
    if (!email || !name || !birthdate || !password) {
      Alert.alert('Error', 'Please fill out all fields.');
      return;
    }

    setLoading(true);

    try {
      const userCredential = await createUserWithEmailAndPassword(auth, email, password);
      await updateProfile(userCredential.user, {
        displayName: name,
      });

      register({name, birthdate});

      Alert.alert('Success', 'Account created!');
      router.replace('/');
    } catch (error: any) {
      console.error('Registration error:', error);
      Alert.alert('Error', error.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <View style={tw`flex-1 justify-center px-6 bg-white`}>
      <Text style={tw`text-2xl font-bold text-center mb-6`}>Create an Account</Text>

      <TextInput
        placeholder="Full Name"
        value={name}
        onChangeText={setName}
        style={tw`border border-gray-300 rounded-lg px-4 py-3 mb-4`}
      />

      <TextInput
        placeholder="Birthdate (YYYY-MM-DD)"
        value={birthdate}
        onChangeText={setBirthdate}
        style={tw`border border-gray-300 rounded-lg px-4 py-3 mb-4`}
      />

      <TextInput
        placeholder="Email"
        value={email}
        onChangeText={setEmail}
        keyboardType="email-address"
        autoCapitalize="none"
        style={tw`border border-gray-300 rounded-lg px-4 py-3 mb-4`}
      />

      <TextInput
        placeholder="Password"
        value={password}
        onChangeText={setPassword}
        secureTextEntry
        style={tw`border border-gray-300 rounded-lg px-4 py-3 mb-6`}
      />

      <TouchableOpacity
        onPress={handleRegister}
        style={tw`bg-blue-600 py-3 rounded-lg`}
        disabled={loading}
      >
        <Text style={tw`text-white text-center font-semibold`}>
          {loading ? 'Registering...' : 'Register'}
        </Text>
      </TouchableOpacity>

      <TouchableOpacity onPress={() => router.replace('/(auth)')}>
        <Text>Hello</Text>
      </TouchableOpacity>
    </View>
  );
}
