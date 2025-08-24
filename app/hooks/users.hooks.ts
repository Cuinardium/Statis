import { UsersService } from "@/api/users.service";
import { useMutation, useQuery } from "@tanstack/react-query";

export function useRegister() {
    return useMutation({ mutationFn: UsersService.createUser });
  }

export function useUser(id: number) {
  return useQuery({
    queryKey: ['user', id],
    queryFn: () => UsersService.getUser(id),
    enabled: !!id,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useCurrentUser() {
  return useQuery({
    queryKey: ['current-user'],
    queryFn: UsersService.getCurrentUser,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}
