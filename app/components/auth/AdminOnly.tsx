import React, { useEffect } from "react";
import { useRouter } from "expo-router";
import { ActivityIndicator, View } from "react-native";
import { useUserRole } from "@/hooks/institution-members.hooks";

interface AdminOnlyProps {
  children: React.ReactNode;
}

export function AdminOnly({ children }: AdminOnlyProps) {
  const { role, isLoading } = useUserRole();
  const router = useRouter();

  useEffect(() => {
    if (!isLoading) {
      if (role !== "ADMIN" && role !== "CREATOR") {
        router.replace("/(main)/(tabs)");
      }
    }
  }, [role, isLoading, router]);

  if (isLoading || (role !== "ADMIN" && role !== "CREATOR")) {
    return (
      <View style={{ flex: 1, justifyContent: "center", alignItems: "center" }}>
        <ActivityIndicator size="large" />
      </View>
    );
  }

  return <>{children}</>;
}
