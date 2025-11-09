import { useRouter } from "expo-router";
import React, { useEffect, useMemo, useRef } from "react";
import { useAuth } from "@/providers/AuthProvider";
import { UserRecoveryService } from "@/services/userRecovery.service";
import Toast from "react-native-toast-message";
import { logger } from "@/utils/logger";
import { ThemedLoader } from "../shared/ThemedLoader";
import { useCurrentUser } from "@/hooks/users.hooks";

interface VerifiedOnlyProps {
  children?: React.ReactNode;
}

export function VerifiedOnly({ children }: VerifiedOnlyProps) {
  const {
    user,
    isEmailVerified,
    isLoading: isAuthLoading,
    signOutUser,
  } = useAuth();
  const router = useRouter();

  // Redirects based on auth status
  useEffect(() => {
    if (!isAuthLoading) {
      if (!user) {
        logger.debug("User is not authenticated, redirecting to /login");
        router.replace("/login");
      } else if (!isEmailVerified) {
        logger.debug(
          "User is authenticated but not verified, redirecting to /verify-email",
        );
        router.replace("/verify-email");
      }
    }
  }, [user, isEmailVerified, isAuthLoading, router]);

  // Only fetch current user when authenticated & verified
  const canFetchCurrentUser = useMemo(
    () => !!user && isEmailVerified && !isAuthLoading,
    [user, isEmailVerified, isAuthLoading],
  );

  const {
    data: currentUser,
    isLoading: isUserLoading,
    isFetching: isUserFetching,
    isError,
    error,
    refetch,
  } = useCurrentUser(
    canFetchCurrentUser,
    false, // we control the flow for 404 explicitly
  );

  // Persist a single recovery attempt across renders
  const attemptedRecoveryRef = useRef(false);

  // Handle 404 -> recovery (once). Any non-404 error -> sign out.
  useEffect(() => {
    if (!canFetchCurrentUser) return;
    if (!isError) return;

    const status = (error as any)?.response?.status;

    const handleError = async () => {
      // Non-404: show error and sign out
      if (status !== 404) {
        Toast.show({
          type: "error",
          text2: "Ocurrió un error, por favor intente más tarde",
        });
        await signOutUser();
        return;
      }

      // 404: try recovery once
      if (attemptedRecoveryRef.current) {
        Toast.show({
          type: "error",
          text2: "Ocurrió un error, por favor intente más tarde",
        });
        await signOutUser();
        return;
      }

      attemptedRecoveryRef.current = true;

      const shouldRecover = await UserRecoveryService.shouldAttemptRecovery();
      if (!shouldRecover) {
        Toast.show({
          type: "error",
          text2: "Ocurrió un error, por favor intente más tarde",
        });
        await signOutUser();
        return;
      }

      await UserRecoveryService.attemptUserRecovery();
      await refetch();
    };

    handleError();
  }, [canFetchCurrentUser, isError, error, signOutUser, refetch]);

  const checking =
    (canFetchCurrentUser && (isUserLoading || isUserFetching)) || isAuthLoading;

  if (checking) {
    return <ThemedLoader />;
  }

  if (!user || !isEmailVerified) {
    return <ThemedLoader message="Redirigiendo..." />;
  }

  if (canFetchCurrentUser && !currentUser) {
    return <ThemedLoader />;
  }

  return <>{children}</>;
}
