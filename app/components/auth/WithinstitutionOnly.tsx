import { useRouter } from 'expo-router';
import { useEffect } from 'react';
import { useUserInstitution } from '@/hooks/institutions.hooks';
import { logger } from '@/utils/logger';
import { ThemedLoader } from '../shared/ThemedLoader';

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
    return <ThemedLoader/>
  }

  if (noInstitution) {
    return <ThemedLoader message="Redirigiendo..."/>
  }

  return <>{children}</>;
}
