import { UsersService } from "@/api/users.service";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { MUTATION_KEYS } from "@/constants/MutationKeys";
import { useAuth } from "@/providers/AuthProvider";
import { useState } from "react";
import { UserRecoveryService } from "@/services/userRecovery.service";
import { logger } from "@/utils/logger";
import Toast from "react-native-toast-message";

export function useRegister(onSuccess?: () => void, onError?: (error: Error) => void) {
  return useMutation({
    mutationKey: MUTATION_KEYS.createUser,
    mutationFn: UsersService.createUser,
    onSuccess: () => {
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useUser(id: number) {
  return useQuery({
    queryKey: QUERY_KEYS.user(id),
    queryFn: () => UsersService.getUser(id),
    enabled: !!id,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useCurrentUser(
  enabled?: boolean,
  retry?: boolean,
) {
  return useQuery({
    queryKey: QUERY_KEYS.currentUser,
    queryFn: UsersService.getCurrentUser,
    staleTime: 1000 * 60 * 60, // 60 minutes
    enabled: enabled ?? true,
    retry
  });
}
