import { createInstitution } from "@/api/institutions.service";
import { useMutation } from "@tanstack/react-query";

export function useCreateInstitution() {
    return useMutation({ mutationFn: createInstitution });
  }