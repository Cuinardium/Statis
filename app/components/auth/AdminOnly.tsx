import React, { useEffect } from "react";
import { Href, useRouter } from "expo-router";
import { ActivityIndicator, View } from "react-native";
import { useUserRole } from "@/hooks/institution-members.hooks";
import { logger } from "@/utils/logger";

interface AdminOnlyProps {
  children: React.ReactNode;
  redirectTo: Href;
}

export function AdminOnly({ children, redirectTo }: AdminOnlyProps) {
  const { role, isLoading } = useUserRole();
  const router = useRouter();

  useEffect(() => {
    if (!isLoading) {
      const isAdmin = role === "ADMIN" || role === "CREATOR";
      if (!isAdmin) {
        logger.debug(`User not admin, redirecting to ${redirectTo}`)
        router.replace(redirectTo);
      }
    }
  }, [role, isLoading, router, redirectTo]);

  if (isLoading || (role !== "ADMIN" && role !== "CREATOR")) {
    return (
        <View style={{ flex: 1, justifyContent: "center", alignItems: "center" }}>
          <ActivityIndicator size="large" />
        </View>
    );
  }

  return <>{children}</>;
}
