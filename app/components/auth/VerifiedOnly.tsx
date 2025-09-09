import { useRouter } from "expo-router";
import React, { useEffect, useState } from "react";
import { View, ActivityIndicator, Text } from "react-native";
import { useAuth } from "@/providers/AuthProvider";
import { UsersService } from "@/api/users.service";
import { UserRecoveryService } from "@/services/userRecovery.service";
import Toast from "react-native-toast-message";
import { logger } from "@/utils/logger";

interface VerifiedOnlyProps {
  children?: React.ReactNode;
}

export function VerifiedOnly({ children }: VerifiedOnlyProps) {
  const { user, isEmailVerified, isLoading, signOutUser } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!isLoading) {
      if (!user) {
        router.replace("/(auth)/login");
      } else if (!isEmailVerified) {
        router.replace("/(auth)/verify-email");
      }
    }
  }, [user, isEmailVerified, isLoading, router]);

  if (isLoading) {
    return (
      <View style={{ flex: 1, justifyContent: "center", alignItems: "center" }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10 }}>Checking authentication...</Text>
      </View>
    );
  }

  const [checking, setChecking] = useState(true);
  const [counter, setCounter] = useState(0);

  useEffect(() => {
    let attemptedRecovery = false;
    logger.debug(counter);
    setCounter(counter + 1);
    async function verifyOrRecoverUser() {
      // Only run if user is authenticated and verified
      if (!user || !isEmailVerified || isLoading) return;

      setChecking(true);

      // Step 1: Try to fetch user from API
      try {
        await UsersService.getCurrentUser();
        setChecking(false);
        return;
      } catch (err: any) {
        // If not a 404, show error and redirect
        if (err?.response?.status !== 404) {
          Toast.show({
            type: "error",
            text2: "Ocurrio un error, por favor intente mas tarde",
          });
          await signOutUser();
          return;
        }
      }

      // Step 2: If 404, attempt recovery ONCE
      if (attemptedRecovery) {
        Toast.show({
          type: "error",
          text2: "Ocurrio un error, por favor intente mas tarde",
        });
        await signOutUser();
        return;
      }
      attemptedRecovery = true;

      // Step 3: Check if recovery is possible
      const shouldRecover = await UserRecoveryService.shouldAttemptRecovery();
      if (!shouldRecover) {
        Toast.show({
          type: "error",
          text2: "Ocurrio un error, por favor intente mas tarde",
        });
        await signOutUser();
        return;
      }
    }

    if (checking && user && isEmailVerified && !isLoading) {
      verifyOrRecoverUser();
    }
  }, [user, isEmailVerified, isLoading, checking, router]);

  if (isLoading || checking) {
    return (
      <View style={{ flex: 1, justifyContent: "center", alignItems: "center" }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10 }}>Verificando cuenta...</Text>
      </View>
    );
  }

  if (!user || !isEmailVerified) {
    return (
      <View style={{ flex: 1, justifyContent: "center", alignItems: "center" }}>
        <ActivityIndicator size="large" />
        <Text style={{ marginTop: 10 }}>Redirecting...</Text>
      </View>
    );
  }

  return <>{children}</>;
}
