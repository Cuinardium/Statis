import { InstitutionMembersService } from "@/api/institution-members.service";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

export function useInstitutionMember(institutionId: number, userId: number) {
  return useQuery({
    queryKey: ['institution-member', institutionId, userId],
    queryFn: () => InstitutionMembersService.getMember(institutionId, userId),
    enabled: !!institutionId && !!userId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useInstitutionMembers(institutionId: number, params?: { page?: number; size?: number }) {
  return useQuery({
    queryKey: ['institution-members', institutionId, params],
    queryFn: () => InstitutionMembersService.getMembers(institutionId, params),
    enabled: !!institutionId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useUpdateInstitutionMember() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, userId, data }: {
      institutionId: number;
      userId: number;
      data: { role: 'CREATOR' | 'ADMIN' | 'MEMBER' }
    }) => InstitutionMembersService.updateMember(institutionId, userId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['institution-members'] });
      queryClient.invalidateQueries({ queryKey: ['institution-member'] });
    },
  });
}

export function useDeleteInstitutionMember() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, userId }: { institutionId: number; userId: number }) =>
      InstitutionMembersService.deleteMember(institutionId, userId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['institution-members'] });
      queryClient.invalidateQueries({ queryKey: ['institution-member'] });
    },
  });
}