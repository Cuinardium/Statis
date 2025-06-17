import { registerUser } from "@/api/users.service";
import { useMutation } from "@tanstack/react-query";

export function useRegister() {
    return useMutation({ mutationFn: registerUser });
  }