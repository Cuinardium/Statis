import React from 'react';
import { View, Text, ScrollView, Linking, TouchableOpacity, ActivityIndicator, Alert } from 'react-native';
import { useCurrentUser } from '@/hooks/users.hooks';
import { useUserInstitution } from '@/hooks/institutions.hooks';
import { useUserTeams } from '@/hooks/teams.hooks';
import { useAuth } from '@/providers/AuthProvider';
import tw from 'twrnc';
import { SafeAreaView } from 'react-native-safe-area-context';

export default function ProfileScreen() {
  const { data: user, isPending: isPendingUser } = useCurrentUser();
  const { institution, isPending: isPendingInstitution } = useUserInstitution();
  const { teams: userTeams, isPending: isPendingTeams } = useUserTeams();
  const { signOutUser } = useAuth();

  const handleSignOut = async () => {
    Alert.alert(
      'Cerrar sesión',
      '¿Estás seguro de que quieres cerrar sesión?',
      [
        {
          text: 'Cancelar',
          style: 'cancel',
        },
        {
          text: 'Cerrar sesión',
          style: 'destructive',
          onPress: async () => {
            try {
              await signOutUser();
            } catch (error) {
              Alert.alert('Error', 'No se pudo cerrar la sesión. Inténtalo de nuevo.');
            }
          },
        },
      ]
    );
  };

  if (isPendingUser || !user) {
    return (
      <View style={tw`flex-1 items-center justify-center bg-black`}>
        <ActivityIndicator size="large" color="#22c55e" />
        <Text style={tw`text-green-500 text-lg mt-4`}>Cargando perfil...</Text>
      </View>
    );
  }

  return (
    <SafeAreaView style={tw`flex-1 h-full w-full bg-black`}>
        <ScrollView style={tw`flex-1 bg-black px-6 py-8`}>
            <Text style={tw`text-green-500 text-3xl font-bold mb-6`}>Tu perfil</Text>

            {/* Nombre */}
            <View style={tw`mb-4`}>
                <Text style={tw`text-green-400 text-base`}>Nombre</Text>
                <Text style={tw`text-white text-xl`}>{user.name}</Text>
            </View>

            {/* Email */}
            <View style={tw`mb-4`}>
                <Text style={tw`text-green-400 text-base`}>Correo electrónico</Text>
                <Text style={tw`text-white text-xl`}>{user.email}</Text>
            </View>

            {/* Fecha de nacimiento */}
            <View style={tw`mb-4`}>
                <Text style={tw`text-green-400 text-base`}>Fecha de nacimiento</Text>
                <Text style={tw`text-white text-xl`}>{user.birthDate}</Text>
            </View>

            {/* Institución */}
            <View style={tw`mb-4`}>
                <Text style={tw`text-green-400 text-base`}>Institución</Text>
                {isPendingInstitution || !institution ? (
                <Text style={tw`text-white text-xl`}>No pertences a una institución</Text>
                ) : (
                <TouchableOpacity>
                    <Text style={tw`text-white text-xl`}>{institution.name}</Text>
                </TouchableOpacity>
                )}
            </View>

            {/* Equipos */}
            <View style={tw`mb-4`}>
                <Text style={tw`text-green-400 text-base`}>Equipos</Text>
                {isPendingTeams ? (
                <ActivityIndicator size="small" color="#22c55e" />
                ) : userTeams.length === 0 ? (
                <Text style={tw`text-white text-xl`}>Sin equipos</Text>
                ) : (
                userTeams.map((team, idx) => (
                    <TouchableOpacity key={idx}>
                    <Text style={tw`text-green-300 underline`}>{team?.name ?? '—'}</Text>
                    </TouchableOpacity>
                ))
                )}
            </View>

            {/* Sign Out Button */}
            <View style={tw`mt-8`}>
                <TouchableOpacity
                    onPress={handleSignOut}
                    style={tw`bg-red-600 py-3 rounded-lg`}
                >
                    <Text style={tw`text-white text-center font-semibold`}>
                        Cerrar sesión
                    </Text>
                </TouchableOpacity>
            </View>
        </ScrollView>
    </SafeAreaView>
   
  );
}
