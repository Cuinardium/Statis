import { InstitutionMembersService } from "@/api/institution-members.service";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { MUTATION_KEYS } from "@/constants/MutationKeys";
import { useCurrentUser } from "./users.hooks";
import { useUserInstitution } from "./institutions.hooks";

export function useUserRole() {
  const { data: currentUser } = useCurrentUser();
  const { institutionId } = useUserInstitution();
  const { data: member, isLoading } = useInstitutionMember(
    institutionId ?? undefined,
    currentUser?.id,
  );

  return { role: member?.role, isLoading };
}

export function useInstitutionMember(
  institutionId: number | undefined,
  userId: number | undefined,
) {
  return useQuery({
    queryKey: QUERY_KEYS.institutionMember(institutionId, userId),
    queryFn: () =>
      InstitutionMembersService.getMember(
        institutionId as number,
        userId as number,
      ),
    enabled: !!institutionId && !!userId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useInstitutionMembers(
  institutionId: number,
  params?: { page?: number; size?: number },
) {
  return useQuery({
    queryKey: QUERY_KEYS.institutionMembers(institutionId),
    queryFn: () => InstitutionMembersService.getMembers(institutionId, params),
    enabled: !!institutionId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useUpdateInstitutionMember(
  onSuccess?: () => void,
  onError?: (error: Error) => void,
) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.updateInstitutionMember,
    mutationFn: ({
      institutionId,
      userId,
      data,
    }: {
      institutionId: number;
      userId: number;
      data: { role: "CREATOR" | "ADMIN" | "MEMBER" };
    }) => InstitutionMembersService.updateMember(institutionId, userId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["institution-members"] });
      queryClient.invalidateQueries({ queryKey: ["institution-member"] });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useDeleteInstitutionMember(
  onSuccess?: () => void,
  onError?: (error: Error) => void,
) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteInstitutionMember,
    mutationFn: ({
      institutionId,
      userId,
    }: {
      institutionId: number;
      userId: number;
    }) => InstitutionMembersService.deleteMember(institutionId, userId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["institution-members"] });
      queryClient.invalidateQueries({ queryKey: ["institution-member"] });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}
