import React, { useEffect } from "react";
import { useRouter } from "expo-router";
import { ActivityIndicator, View } from "react-native";
import { useUserRole } from "@/hooks/institution-members.hooks";

interface AdminOnlyProps {
  children: React.ReactNode;
  redirectTo: string;
}

export function AdminOnly({ children, redirectTo }: AdminOnlyProps) {
  const { role, isLoading } = useUserRole();
  const router = useRouter();

  useEffect(() => {
    if (!isLoading) {
      const isAdmin = role === "ADMIN" || role === "CREATOR";
      if (!isAdmin) {
        router.replace(redirectTo as any); // as any to prevent typecheker yelling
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
