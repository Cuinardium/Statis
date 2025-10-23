import { useRouter } from 'expo-router';
import { useEffect } from 'react';
import { View, ActivityIndicator, Text } from 'react-native';
import { useUserInstitution } from '@/hooks/institutions.hooks';
import { logger } from '@/utils/logger';

interface WithoutInstitutionOnlyProps {
  children?: React.ReactNode;
}

export function WithoutInstitutionOnly({ children }: WithoutInstitutionOnlyProps) {
  const { hasInstitution, isPending } = useUserInstitution();
  const router = useRouter();

  useEffect(() => {
    if (!isPending && hasInstitution) {
      logger.debug("Has institution, redirecting to /profile")
      router.replace('/profile');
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
        <Text style={{ marginTop: 10, color: 'white' }}>Redirigiendo...</Text>
      </View>
    );
  }

  // User doesn't have institution, allow access
  return <>{children}</>;
}
