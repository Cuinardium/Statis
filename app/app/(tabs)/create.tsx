import { useCreateInstitution } from '@/hooks/institutions.hooks';
import { Picker } from '@react-native-picker/picker';
import React, { useState } from 'react';
import { Alert, Text, TextInput, TouchableOpacity, View } from 'react-native';
import tw from 'twrnc';
// import { useCreateTeam } from '@/hooks/teams';

export default function CreateScreen() {
  const [type, setType] = useState<'institution' | 'team' | null>(null);
  const [orgName, setOrgName] = useState('');
  const [teamName, setTeamName] = useState('');
  const [orgId, setOrgId] = useState('');

  const createInstitution = useCreateInstitution();
  // const createTeam = useCreateTeam();

  const handleSubmit = async () => {
    try {
      if (type === 'institution') {
        if (!orgName) return Alert.alert('Error', 'Por favor ingresa el nombre de la institución');
        await createInstitution.mutateAsync({ name: orgName });
      }

      if (type === 'team') {
        if (!teamName || !orgId) return Alert.alert('Error', 'Por favor completa todos los campos');
        // await createTeam.mutateAsync({ name: teamName, orgId });
      }
    } catch (e: any) {
      if (e.response?.data?.code === "ALREADY_IN_INSTITUTION") {
        Alert.alert("Error", "El usuario ya es parte de una institución");
      } else {
        Alert.alert("Error", e.response?.data?.message || "Ocurrió un error inesperado");
      }
    }
  };

  return (
    <View style={tw`flex-1 bg-black px-6 py-10`}>
      <Text style={tw`text-white text-2xl font-bold mb-6 text-center`}>Crear</Text>

      <Text style={tw`text-white mb-2`}>¿Qué quieres crear?</Text>
      <View style={tw`bg-white rounded-lg mb-6`}>
        <Picker
          selectedValue={type}
          onValueChange={(val: any) => setType(val)}
        >
          <Picker.Item label="Seleccionar..." value={null} />
          <Picker.Item label="Institución" value="institution" />
          <Picker.Item label="Equipo" value="team" />
        </Picker>
      </View>

      {type === 'institution' && (
        <>
          <Text style={tw`text-white mb-2`}>Nombre de la institución</Text>
          <TextInput
            value={orgName}
            onChangeText={setOrgName}
            placeholder="Ej: Colegio San Martín"
            style={tw`bg-white rounded-lg px-4 py-3 mb-4`}
          />
        </>
      )}

      {type === 'team' && (
        <>
          <Text style={tw`text-white mb-2`}>Nombre del equipo</Text>
          <TextInput
            value={teamName}
            onChangeText={setTeamName}
            placeholder="Ej: Equipo de Ciencias"
            style={tw`bg-white rounded-lg px-4 py-3 mb-4`}
          />

          <Text style={tw`text-white mb-2`}>ID de la institución</Text>
          <TextInput
            value={orgId}
            onChangeText={setOrgId}
            placeholder="org_abc123"
            style={tw`bg-white rounded-lg px-4 py-3 mb-6`}
          />
        </>
      )}

      <TouchableOpacity
        onPress={handleSubmit}
        disabled={!type}
        style={tw`bg-green-600 py-3 rounded-lg`}
      >
        <Text style={tw`text-black text-center font-semibold`}>
          Crear
        </Text>
      </TouchableOpacity>
    </View>
  );
}
