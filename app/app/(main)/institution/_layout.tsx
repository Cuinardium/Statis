
import { Stack } from 'expo-router';

export default function InstitutionLayout() {
  return (
    <Stack screenOptions={{ headerShown: false }}>
      <Stack.Screen name="team-details" />
      <Stack.Screen name="manage-invitations" />
    </Stack>
  );
}
