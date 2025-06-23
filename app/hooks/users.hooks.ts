import { getSelf, registerUser } from "@/api/users.service";
import { useMutation, useQuery } from "@tanstack/react-query";

export function useRegister() {
    return useMutation({ mutationFn: registerUser });
  }

  
  export function useSelf() {
    return useQuery({
      queryKey: ['self'],
      queryFn: getSelf,
      staleTime: 1000 * 60 * 5,
    });
  }
  