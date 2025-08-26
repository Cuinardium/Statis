import { useRouter } from 'expo-router';
import { useEffect } from 'react';
import { View, ActivityIndicator, Text } from 'react-native';
import { useAuth } from '@/providers/AuthProvider';

interface VerifiedOnlyProps {
  children?: React.ReactNode;
}

export function VerifiedOnly({ children }: VerifiedOnlyProps) {
  const { user, isEmailVerified, isLoading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!isLoading) {
      if (!user) {
        router.replace('/(auth)/login');
      } else if (!isEmailVerified) {
        router.replace('/(auth)/verify-email');
      }
    }
  }, [user, isEmailVerified, isLoading, router]);

  if (isLoading) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center' }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10 }}>Checking authentication...</Text>
      </View>
    );
  }

  if (!user || !isEmailVerified) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center' }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10 }}>Redirecting...</Text>
      </View>
    );
  }

  return <>{children}</>;
}