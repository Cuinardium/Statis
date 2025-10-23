import { useRouter } from 'expo-router';
import { useEffect } from 'react';
import { useAuth } from '@/providers/AuthProvider';
import { logger } from '@/utils/logger';
import { ThemedLoader } from '../shared/ThemedLoader';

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
        logger.debug("User is authenticated and verified, redirecting to /welcome")
        router.replace('/welcome');
      }
    }
  }, [user, isEmailVerified, isLoading, router]);

  if (isLoading) {
    return <ThemedLoader/>
  }

  // Allow access if: not authenticated OR authenticated but unverified
  if (!user || (user && !isEmailVerified)) {
    return <>{children}</>;
  }

  // If authenticated and verified, show loading while redirecting
  return <ThemedLoader message={"Redirigiendo..."}/>;
}
