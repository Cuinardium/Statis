import { InstitutionsService } from "@/api/institutions.service";
import getIdFromUrl from "@/utils/utils";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useCurrentUser } from "./users.hooks";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { MUTATION_KEYS } from "@/constants/MutationKeys";

export function useCreateInstitution(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.createInstitution,
    mutationFn: InstitutionsService.createInstitution,
    onSuccess: () => {
      // Invalidate user-related queries since creating an institution
      // updates the user's institutionUrl
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.currentUser });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useUpdateInstitution(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.updateInstitution,
    mutationFn: ({ institutionId, data }: { institutionId: number; data: { name: string } }) =>
      InstitutionsService.updateInstitution(institutionId, data),
    onSuccess: (_, variables) => {
      // Invalidate the specific institution query
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.institution(variables.institutionId) });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useUserInstitution() {
  const { data: self, isPending: isPendingSelf } = useCurrentUser();

  const institutionId = self?.institutionUrl
    ? getIdFromUrl(self.institutionUrl)
    : null;

  const {
    data: institution,
    isPending: isPendingInstitution,
    error,
  } = useQuery({
    queryKey: institutionId ? QUERY_KEYS.institution(institutionId) : ['institution'],
    queryFn: () => InstitutionsService.getInstitution(institutionId!),
    enabled: !!institutionId,
  });

  // Clear state indicators
  const hasInstitutionUrl = !!self?.institutionUrl;
  const hasInstitution = !!institution;
  const noInstitution = !hasInstitutionUrl;
  const isLoadingInstitution = hasInstitutionUrl && isPendingInstitution;

  return {
    // Data
    institution,
    institutionId,

    // Clear state indicators
    hasInstitutionUrl, // User has institution URL in their profile
    hasInstitution, // User has valid institution data loaded
    noInstitution, // User has no institution URL

    // Loading states
    isPending: isPendingSelf || isLoadingInstitution,
    isPendingSelf,
    isPendingInstitution: isLoadingInstitution,

    // Error
    error,
  };
}
