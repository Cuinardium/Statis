import { useRouter } from 'expo-router';
import { useEffect } from 'react';
import { View, ActivityIndicator, Text } from 'react-native';
import { useUserInstitution } from '@/hooks/institutions.hooks';

interface WithoutInstitutionOnlyProps {
  children?: React.ReactNode;
}

export function WithoutInstitutionOnly({ children }: WithoutInstitutionOnlyProps) {
  const { hasInstitution, isPending } = useUserInstitution();
  const router = useRouter();

  useEffect(() => {
    if (!isPending && hasInstitution) {
      router.replace('/(main)/(tabs)');
    }
  }, [hasInstitution, isPending, router]);

  if (isPending) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: 'black' }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10, color: 'white' }}>Checking institution status...</Text>
      </View>
    );
  }

  // If user has institution, show loading while redirecting
  if (hasInstitution) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: 'black' }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10, color: 'white' }}>Redirecting to dashboard...</Text>
      </View>
    );
  }

  // User doesn't have institution, allow access
  return <>{children}</>;
}