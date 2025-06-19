import { useState } from 'react';
import { View, Text, TextInput, TouchableOpacity, Alert } from 'react-native';
import { Picker } from '@react-native-picker/picker';
import tw from 'twrnc';
// import { useCreateOrganization } from '@/hooks/organizations';
// import { useCreateTeam } from '@/hooks/teams';

export default function CreateScreen() {
  const [type, setType] = useState<'organization' | 'team' | null>(null);
  const [orgName, setOrgName] = useState('');
  const [teamName, setTeamName] = useState('');
  const [orgId, setOrgId] = useState('');

  // const createOrganization = useCreateOrganization();
  // const createTeam = useCreateTeam();

  const handleSubmit = () => {
    if (type === 'organization') {
      if (!orgName) return Alert.alert('Error', 'Enter an organization name');
      // createOrganization.mutate({ name: orgName });
    }

    if (type === 'team') {
      if (!teamName || !orgId) return Alert.alert('Error', 'Enter all fields');
      // createTeam.mutate({ name: teamName, orgId });
    }
  };

  return (
    <View style={tw`flex-1 bg-black px-6 py-10`}>
      <Text style={tw`text-white text-2xl font-bold mb-6 text-center`}>Create</Text>

      <Text style={tw`text-white mb-2`}>What do you want to create?</Text>
      <View style={tw`bg-white rounded-lg mb-6`}>
        <Picker
          selectedValue={type}
          onValueChange={(val : any) => setType(val)}
        >
          <Picker.Item label="Select..." value={null} />
          <Picker.Item label="Organization" value="organization" />
          <Picker.Item label="Team" value="team" />
        </Picker>
      </View>

      {type === 'organization' && (
        <>
          <Text style={tw`text-white mb-2`}>Organization Name</Text>
          <TextInput
            value={orgName}
            onChangeText={setOrgName}
            placeholder="Acme Inc."
            style={tw`bg-white rounded-lg px-4 py-3 mb-4`}
          />
        </>
      )}

      {type === 'team' && (
        <>
          <Text style={tw`text-white mb-2`}>Team Name</Text>
          <TextInput
            value={teamName}
            onChangeText={setTeamName}
            placeholder="Growth Team"
            style={tw`bg-white rounded-lg px-4 py-3 mb-4`}
          />

          <Text style={tw`text-white mb-2`}>Organization ID</Text>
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
          Create
        </Text>
      </TouchableOpacity>
    </View>
  );
}
