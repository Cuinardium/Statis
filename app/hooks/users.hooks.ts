import { UsersService } from "@/api/users.service";
import { useMutation, useQuery } from "@tanstack/react-query";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { MUTATION_KEYS } from "@/constants/MutationKeys";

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

export function useCurrentUser() {
  return useQuery({
    queryKey: QUERY_KEYS.currentUser,
    queryFn: UsersService.getCurrentUser,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}
