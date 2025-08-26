import { useRouter } from 'expo-router';
import { useEffect } from 'react';
import { View, ActivityIndicator, Text } from 'react-native';
import { useAuth } from '@/providers/AuthProvider';

interface GuestOnlyProps {
  children?: React.ReactNode;
}

export function GuestOnly({ children }: GuestOnlyProps) {
  const { user, isEmailVerified, isLoading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!isLoading) {
      // If user is authenticated AND verified, redirect to main
      if (user && isEmailVerified) {
        router.replace('/(main)/welcome');
      }
    }
  }, [user, isEmailVerified, isLoading, router]);

  if (isLoading) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: 'black' }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10, color: 'white' }}>Checking authentication...</Text>
      </View>
    );
  }

  // Allow access if: not authenticated OR authenticated but unverified
  if (!user || (user && !isEmailVerified)) {
    return <>{children}</>;
  }

  // If authenticated and verified, show loading while redirecting
  return (
    <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: 'black' }}>
      <ActivityIndicator size="large" />
      <Text style={{ marginTop: 10, color: 'white' }}>Redirecting...</Text>
    </View>
  );
}
