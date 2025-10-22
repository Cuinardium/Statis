import { Stack } from 'expo-router';
import { VerifiedOnly } from '@/components/auth/VerifiedOnly';

export default function MainLayout() {
  return (
    <VerifiedOnly>
      <Stack screenOptions={{ headerShown: false }}>
        <Stack.Screen name="welcome/index" />
        <Stack.Screen name="(tabs)" />
        <Stack.Screen name="institution" />
        <Stack.Screen name="match" />
        <Stack.Screen name="stat" />
      </Stack>
    </VerifiedOnly>
  );
}
