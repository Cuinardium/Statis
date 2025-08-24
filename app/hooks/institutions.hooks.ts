import { InstitutionsService } from "@/api/institutions.service";
import getIdFromUrl from "@/utils/utils";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useCurrentUser } from "./users.hooks";

export function useCreateInstitution() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: InstitutionsService.createInstitution,
    onSuccess: () => {
      // Invalidate user-related queries since creating an institution
      // updates the user's institutionUrl
      queryClient.invalidateQueries({ queryKey: ['self'] });
      queryClient.invalidateQueries({ queryKey: ['current-user'] });
      queryClient.invalidateQueries({ queryKey: ['user'] });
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
    queryKey: ["institution", institutionId],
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
