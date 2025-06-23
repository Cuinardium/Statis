import { createInstitution, getInstitution } from "@/api/institutions.service";
import getIdFromUrl from "@/app/utils/utils";
import { useMutation, useQuery } from "@tanstack/react-query";
import { useSelf } from "./users.hooks";

export function useCreateInstitution() {
    return useMutation({ mutationFn: createInstitution });
  }

  export function useUserInstitution() {
    const { data: self, isLoading: loadingSelf } = useSelf();
  
    const institutionId = self?.institutionUrl
      ? getIdFromUrl(self.institutionUrl)
      : null;

    console.log(self)
  
    const {
      data: institution,
      isLoading: loadingInstitution,
      error,
    } = useQuery({
      queryKey: ['institution', institutionId],
      queryFn: () => getInstitution(institutionId!),
      enabled: !!institutionId,
    });
  
    return {
      institution,
      isLoading: loadingSelf || loadingInstitution,
      error,
      institutionId,
    };
  }