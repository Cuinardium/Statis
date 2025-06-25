import { createInstitution, getInstitution } from "@/api/institutions.service";
import getIdFromUrl from "@/utils/utils";
import { useMutation, useQuery } from "@tanstack/react-query";
import { useSelf } from "./users.hooks";

export function useCreateInstitution() {
    return useMutation({ mutationFn: createInstitution });
  }

  export function useUserInstitution() {
    const { data: self, isPending: isPendingSelf } = useSelf();
  
    const institutionId = self?.institutionUrl
      ? getIdFromUrl(self.institutionUrl)
      : null;

  
    const {
      data: institution,
      isPending: isPendingInstitution,
      error,
    } = useQuery({
      queryKey: ['institution', institutionId],
      queryFn: () => getInstitution(institutionId!),
      enabled: !!institutionId,
    });
  
    return {
      institution,
      isPending: isPendingSelf || isPendingInstitution,
      error,
      institutionId,
    };
  }