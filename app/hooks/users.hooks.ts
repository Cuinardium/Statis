import { getSelf, getUser, registerUser } from "@/api/users.service";
import { useMutation, useQuery } from "@tanstack/react-query";

export function useRegister() {
    return useMutation({ mutationFn: registerUser });
  }

export function useUser(id: number) {
  return useQuery({
    queryKey: ['user', id],
    queryFn: () => getUser(id),
    enabled: !!id,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useCurrentUser() {
  return useQuery({
    queryKey: ['current-user'],
    queryFn: getSelf,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useSelf() {
  return useQuery({
    queryKey: ['self'],
    queryFn: getSelf,
    staleTime: 1000 * 60 * 5,
  });
}
  