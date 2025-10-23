import { useRouter } from 'expo-router';
import { useEffect } from 'react';
import { useUserInstitution } from '@/hooks/institutions.hooks';
import { logger } from '@/utils/logger';
import { ThemedLoader } from '../shared/ThemedLoader';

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
    return <ThemedLoader/>
  }

  // If user has institution, show loading while redirecting
  if (hasInstitution) {
    return <ThemedLoader message={"Redirigiendo..."}/>;
  }

  // User doesn't have institution, allow access
  return <>{children}</>;
}
