import { Stack } from 'expo-router';
import { GuestOnly } from '@/components/auth/GuestOnly';

export default function AuthLayout() {
  return (
    <GuestOnly>
      <Stack screenOptions={{ headerShown: false, animation: "none"}}>
        <Stack.Screen name="login" />
        <Stack.Screen name="register" />
        <Stack.Screen name="reset-password" />
        <Stack.Screen name="verify-email" />
      </Stack>
    </GuestOnly>
  );
}
