import { useRouter } from 'expo-router';
import { useEffect } from 'react';
import { View, ActivityIndicator, Text } from 'react-native';
import { useUserInstitution } from '@/hooks/institutions.hooks';
import { logger } from '@/utils/logger';

interface WithinstitutionOnlyProps {
  children?: React.ReactNode;
}

export function WithinstitutionOnly({ children }: WithinstitutionOnlyProps) {
  const { noInstitution, isPending } = useUserInstitution();
  const router = useRouter();

  useEffect(() => {
    if (!isPending) {
      if (noInstitution) {
        logger.debug("No institution, redirecting to /welcome")
        router.replace('/welcome');
      }
    }
  }, [noInstitution, isPending, router]);

  if (isPending) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: 'black' }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10, color: 'white' }}>Checking institution access...</Text>
      </View>
    );
  }

  if (noInstitution) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: 'black' }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10, color: 'white' }}>Redirecting...</Text>
      </View>
    );
  }

  return <>{children}</>;
}
